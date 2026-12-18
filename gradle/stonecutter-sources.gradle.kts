// Turns the guarded sources in the root `src/` into this node's copies.
//
// Stonecutter preprocesses the source directories of a node project, but it only adopts the ones
// inside that project: a directory a node script adds from the root tree (`src/common`,
// `src/fabric/mod`, ...) is compiled as-is, guards and all, and `stonecutterGenerate` reports
// NO-SOURCE for it. That is why every version's code used to live in its own `versions/<node>/`
// copy instead of behind a guard.
//
// The plugin's preprocessor is reachable directly (`stonecutter.process(file, version)`), so this
// script runs it over those root directories before the node compiles: each guarded file becomes
// the same file with the other versions' blocks commented out, written to this node's build
// directory, and the root directory is replaced by that copy on the source set. The same guards
// cover the loader metadata files (fabric.mod.json, mods.toml, ...); those are strict formats, so
// the preprocessor's comment markers and directives are stripped from the result afterwards and
// only the active variant is left in the emitted file.
//
// Apply it at the end of a node's build script, once every source directory that script needs has
// been added: `apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))`.

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.tasks.SourceSetContainer

val sourcesBuild = project.extensions.getByType(StonecutterBuildExtension::class.java)
val sourcesVersion = sourcesBuild.current.version
val sourcesSet = project.extensions.getByType(SourceSetContainer::class.java).getByName("main")
val rootDirPath = rootProject.projectDir.toPath()

// The directories this node reads out of the root tree: everything the script added from
// `rootProject` rather than out of its own project directory.
fun guardedDirs(set: SourceDirectorySet): List<File> =
  set.srcDirs.filter { it.toPath().startsWith(rootDirPath) }

val guardedJavaDirs = guardedDirs(sourcesSet.java)
val guardedResourceDirs = guardedDirs(sourcesSet.resources)
val guardedAll = guardedJavaDirs + guardedResourceDirs

val guardedResourceExtensions = setOf("json", "toml", "mcmeta", "info", "mf", "MF")

/** Leaves only the active branch of a guarded metadata file, without Stonecutter's markers. */
fun cleanGuardedResource(text: String): String {
  // An inactive branch is wrapped in a block comment; no metadata file here has block comments of
  // its own, so removing every `/* ... */` drops exactly those branches. Active branches keep
  // their `//? if ... {` and `//?}` lines, and all directive lines are removed below.
  val withoutComments = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL).replace(text, "")
  val lines =
    withoutComments.lineSequence().filterNot { it.trimStart().startsWith("//?") }.toList()
  return lines.joinToString("\n").trimEnd() + "\n"
}

if (guardedAll.isNotEmpty()) {
  val processedRoot = layout.buildDirectory.dir("minecheck/guarded/$sourcesVersion")
  logger.lifecycle(
    "Minecheck: $name reads ${guardedAll.size} guarded source director${if (guardedAll.size == 1) "y" else "ies"} from the root tree"
  )
  val processGuarded =
    project.tasks.register("processGuardedSources") {
      description = "Writes this node's copies of the guarded sources in the root src/ tree"
      inputs.files(guardedAll)
      inputs.property("stonecutterVersion", sourcesVersion)
      outputs.dir(processedRoot)
      doLast {
        val outRoot = processedRoot.get().asFile
        outRoot.deleteRecursively()
        guardedAll.forEachIndexed { index, dir ->
          // Each input directory gets its own subdirectory: `src/common/src/main/java` and
          // `src/fabric/mod/resources` can both end in `java` or `resources`, and the source set
          // reads the copies back by their position in the same list.
          val target = outRoot.resolve("$index-${dir.name}")
          dir.walkTopDown().filter { it.isFile }.forEach { file ->
            val destination = target.resolve(file.relativeTo(dir).path)
            destination.parentFile.mkdirs()
            if (file.extension == "java") {
              // `process` writes its result into the node's project directory under a fixed name
              // (`versions/<node>/<version>`); the text is what this task wants, not the file, so
              // it is read and removed rather than left as an untracked artifact in the tree.
              val processed = sourcesBuild.process(file, sourcesVersion)
              destination.writeText(processed.readText())
              processed.delete()
            } else if (file.extension in guardedResourceExtensions) {
              val processed = sourcesBuild.process(file, sourcesVersion)
              destination.writeText(cleanGuardedResource(processed.readText()))
              processed.delete()
            } else {
              // Anything else is copied untouched: the preprocessor only rewrites the files that
              // carry guards, and a binary read as text is not one of them.
              file.copyTo(destination, overwrite = true)
            }
          }
        }
      }
    }

  fun processedDir(index: Int, dir: File) = processedRoot.get().dir("$index-${dir.name}").asFile

  sourcesSet.java.setSrcDirs(
    sourcesSet.java.srcDirs.filterNot { it.toPath().startsWith(rootDirPath) } +
      guardedJavaDirs.mapIndexed { index, dir -> processedDir(index, dir) }
  )
  sourcesSet.resources.setSrcDirs(
    sourcesSet.resources.srcDirs.filterNot { it.toPath().startsWith(rootDirPath) } +
      guardedResourceDirs.mapIndexed { index, dir -> processedDir(guardedJavaDirs.size + index, dir) }
  )

  project.tasks.named("compileJava") { dependsOn(processGuarded) }
  project.tasks.named("processResources") { dependsOn(processGuarded) }
}
