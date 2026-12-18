import java.io.File
import java.io.FileInputStream
import net.minecheck.gradle.LaunchDescriptor
import java.net.URLClassLoader
import java.util.zip.ZipFile

plugins {
  java
  id("net.minecheck")
  id("xyz.wagyourtail.unimined")
  id("com.gradleup.shadow") version "8.3.0"
  id("xyz.wagyourtail.jvmdowngrader") version "2.0.1"
}

group = rootProject.group
version = providers.gradleProperty("minecheck.version").get()


// The guarded sources live in the root tree; this node reads processed copies of them.
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/legacyfabric/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/legacyfabric/mod/resources"))

// The shared sources come from the root tree, so the sibling projects are only
val commonOutput = files()
val platformApiOutput = files()
val fabricClasses = files()
// needed for the library dependencies they declare.

java { toolchain { languageVersion.set(JavaLanguageVersion.of(17)) } }

// One branch per Minecraft version; the version comes from gradle.properties (overridable with
// -Pminecraft_version=<mc>). Everything else that differs per version lives beside it.
extra["minecraft_version"] = stonecutter.current.version
val mcVersion = property("minecraft_version") as String

// Lines other than 1.7.10 use the newest legacy yarn build; 1.7.10 does not have it.
val legacyYarnBuild = if (mcVersion == "1.7.10") 603 else 604
val is147 = mcVersion == "1.4.7"

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-legacyfabric-$mcVersion") }

// No Fabric module here: Fabric's loader starts at 1.14. Legacy Fabric is the intermediary family
// that covers 1.12.2, so this module is the line's Fabric-shaped loader rather than a reuse of
// `src/fabric`, whose platform classes are written against 1.14+ API.
unimined.minecraft {
  version(mcVersion)
  // Legacy Fabric's intermediary generation 1 and its own yarn fork are the only mappings that
  // cover this line: upstream intermediary starts at 1.14.
  mappings {
    legacyIntermediary()
    // Version-specific legacy yarn build (meta.legacyfabric.net/v2/versions/yarn).
    legacyYarn(legacyYarnBuild)
  }
  // 0.20.1 is the newest loader release that still supports 1.12.2.
  legacyFabric { loader("0.20.1") }
  mods { modImplementation {} }
  defaultRemapJar = false
}

repositories {
  maven("https://maven.legacyfabric.net")
  maven("https://maven.fabricmc.net")
  // LWJGL 2's natives are published by Mojang, not on Central.
  maven("https://libraries.minecraft.net/") { content { includeGroup("org.lwjgl.lwjgl") } }
}

// 1.12.2 runs on Java 8: the repo compiles at 17 (root build.gradle.kts, `minecheck.downgradeTo`)
// and the runs use a pinned JDK 8 build rather than whichever one happens to be installed.
val runJavaVersion = providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(8)

tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
      JavaVersion.toVersion(runJavaVersion.get())
  }

// --- Java 8 wiring (gradle.properties: minecheck.downgradeTo) -----------------------------------
// The mod is compiled at 17 and downgraded to class file 52 in root build.gradle.kts. The dev runs
// and the descriptors the lifecycle tests launch from have to read that downgraded output instead
// of the raw compile output: a Java 8 JVM cannot load class file 61 at all.
// 1.4.7's game runtime is Java 7; every other line's is Java 8.
val downgradeTo: Int? = if (is147) 7 else 8
extra["minecheck.downgradeTo"] = downgradeTo

val downgradedModuleProjects = listOf(project)

fun downgradedRuntimeDir(owner: Project): File =
  owner.layout.buildDirectory.dir("minecheck/java" + downgradeTo!!).get().asFile

/**
 * Maps a runtime-classpath entry onto its downgraded replacement: each project's compiled classes
 * and processed resources become that module's downgraded runtime directory, and the other modules'
 * jars are dropped because those directories carry the same classes. Everything else (Minecraft,
 * the loader, LuaJ) is already loadable on Java 8 and is left alone.
 */
fun mapToDowngraded(file: File): File? {
  if (downgradeTo == null) return file
  for (owner in downgradedModuleProjects) {
    val build = owner.layout.buildDirectory.get().asFile
    if (file == File(build, "classes/java/main") || file == File(build, "resources/main")) {
      return downgradedRuntimeDir(owner)
    }
    if (owner != project && file.parentFile == File(build, "libs")) return null
  }
  return file
}

// The world-handoff suite hands this server a save the client generated: the harness stages it and
// passes the directory in, and the server run has to start from it. Without this the server builds
// a world of its own and the marker the client placed is not there — which is exactly what the
// handoff suite checks for.
val dhServerInput = System.getProperty("dh.serverInput")

if (dhServerInput != null) {
  tasks
    .matching { it.name == "runServer" }
    .configureEach {
      if (this is JavaExec) {
        standardInput = FileInputStream(File(dhServerInput))
      }
    }
}

val dhServerSetupDir = System.getProperty("dh.serverSetupDir")

if (dhServerSetupDir != null) {
  tasks
    .matching { it.name == "runServer" }
    .configureEach {
      doFirst {
        val setupDir = file(dhServerSetupDir)
        val target: File =
          when (this) {
            is JavaExec ->
              when (val wd = workingDir) {
                is File -> wd
                else -> file(wd.toString())
              }
            else -> throw IllegalStateException("runServer is not a JavaExec")
          }
        target.mkdirs()
        copy {
          from(setupDir) { include("**") }
          into(target)
        }
      }
    }
}

// 1.12.2 runs on LWJGL 2, whose native libraries are not on the run classpath by default: the
// client dies with "no lwjgl64 in java.library.path" before it can open a window. Extract them from
// the published natives artefact and point the client's library path at the directory.
val lwjgl2Natives by configurations.creating

dependencies {
  implementation("com.google.code.gson:gson:2.11.0")
  implementation("org.luaj:luaj-jse:3.0.1")

  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  // The published nightly carries x86 natives only, which a 64-bit JVM cannot load (the client
  // dies with `wrong ELF class: ELFCLASS32`). The Legacy Fabric build of the same LWJGL 2.9.4
  // release ships amd64 and aarch64 as well, so the tests open a window on every host they run on.
  lwjgl2Natives("org.lwjgl.lwjgl:lwjgl-platform:2.9.4+legacyfabric.8:natives-linux")
}

val lwjgl2NativeDir = layout.buildDirectory.dir("lwjgl2-natives")

/** The natives suffix this host needs, as the Legacy Fabric LWJGL 2 release names its files. */
val lwjgl2Arch =
  providers.systemProperty("os.arch").map { arch ->
    when (arch.lowercase()) {
      "aarch64",
      "arm64" -> "aarch64"
      "amd64",
      "x86_64" -> "amd64"
      "x86",
      "i386",
      "i686" -> "i386"
      else -> throw GradleException("Minecheck: LWJGL 2 has no natives for os.arch=$arch")
    }
  }

// Staged under the fixed names the JVM loads (`liblwjgl.so`, `libopenal.so`): LWJGL 2 asks for the
// library by name, not by the platform-suffixed file name the release uses.
val extractLwjgl2Natives by
  tasks.registering {
    val natives = lwjgl2Natives
    val output = lwjgl2NativeDir
    val arch = lwjgl2Arch
    inputs.files(natives)
    inputs.property("arch", arch)
    outputs.dir(output)
    doLast {
      val target = output.get().asFile
      target.deleteRecursively()
      target.mkdirs()
      project.copy {
        from(zipTree(natives.singleFile)) {
          include("liblwjgl-linux-" + arch.get() + ".so")
          rename { "liblwjgl.so" }
        }
        from(zipTree(natives.singleFile)) {
          include("libopenal-" + arch.get() + ".so")
          rename { "libopenal.so" }
        }
        // One 1.4.7 JVM can ask for either fixed file name, so stage that host's build under both.
        if (is147) {
          from(zipTree(natives.singleFile)) {
            include("liblwjgl-linux-" + arch.get() + ".so")
            rename { "liblwjgl64.so" }
          }
          from(zipTree(natives.singleFile)) {
            include("libopenal-" + arch.get() + ".so")
            rename { "libopenal64.so" }
          }
        }
        into(target)
      }
    }
  }

// The lifecycle tests launch from a descriptor written by `devHelperClientLaunch`, which reads
// `runClient` and never executes it, so `runClient`'s own dependencies never run there.
//
// Both runs need the downgraded classes, not just the client: the dedicated server is the same Java
// 8 runtime, and without the mapping it is handed this module's Java 17 compile output and dies on
// `UnsupportedClassVersionError: ... MinecraftServer ... class file version 61.0` before the world
// loads.
gradle.projectsEvaluated {
  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .configureEach {
      if (this is JavaExec) {
        dependsOn(extractLwjgl2Natives)
        jvmArgs("-Djava.library.path=" + lwjgl2NativeDir.get().asFile.absolutePath)
        if (downgradeTo != null) {
          dependsOn(
            "downgradedRuntime",
          )
          classpath = files(classpath.files.mapNotNull { mapToDowngraded(it) })
          // unimined hands the mod to the loader through MOD_CLASSES; the loader reads those
          // paths rather than the classpath, so they point at the downgraded directories too.
          val modClasses = environment["MOD_CLASSES"]
          if (modClasses != null) {
            environment["MOD_CLASSES"] =
              modClasses.toString().split(File.pathSeparator).joinToString(File.pathSeparator) {
                entry ->
                val parts = entry.split("%%", limit = 2)
                if (parts.size != 2) entry
                else "${parts[0]}%%${mapToDowngraded(File(parts[1]))?.absolutePath ?: parts[1]}"
              }
          }
        }
      }
    }
}


dependencies {
  // On the runtime classpath directly, not only via the project dependency: the dev launch gives
  // the game's classloader this module's classes and not the libraries they link against, so the
  // script engine's own dependency has to be there by hand.
  implementation("org.luaj:luaj-jse:3.0.1")
  // 1.4.7 ships gson 2.2.2 inside the game jar; the compile classpath does not carry it, so the
  // flat-world reader and the JSON-to-NBT reader link against the same version explicitly.
  if (is147) implementation("com.google.code.gson:gson:2.2.2")
  implementation(files(commonOutput))
  implementation(files(platformApiOutput))
}

tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  filesMatching("fabric.mod.json") {
    expand("licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
    )
  }
}

// shadow copies `configurations` and asks each for its resolved artifacts, so the downgraded
// inputs are declared as one: the runtime classpath minus the project outputs, plus the
// downgraded directories that replace them.
val downgradedRuntimeInput =
  configurations.create("downgradedRuntimeInput") {
    isCanBeConsumed = false
    isCanBeResolved = true
  }

if (downgradeTo != null) {
  dependencies.add(
    downgradedRuntimeInput.name,
    files(
      downgradedModuleProjects.map { downgradedRuntimeDir(it) } +
        project.configurations.runtimeClasspath.get().files.filter { mapToDowngraded(it) === it }
    ),
  )
}

tasks.shadowJar {
  configurations =
    listOf(
      if (downgradeTo == null) project.configurations.runtimeClasspath.get()
      else downgradedRuntimeInput
    )
  if (downgradeTo != null) {
    // The configuration is a plain `files(...)` list, which Gradle cannot trace back to the tasks
    // that write those directories, so the dependency has to be declared by hand (build
    // validation refuses the task otherwise).
    dependsOn(
      "downgradedRuntime",
    )
  }
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces and
  // writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  exclude("com/mojang/brigadier/**")
  // 1.4.7's jar has no gson and the Legacy Fabric launcher adds none, so the 2.2.2 copy has to ride along.
  if (!is147) exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  exclude("net/minecraft/**")
  exclude("net/legacyfabric/**")
  exclude("net/fabricmc/**")
  exclude("META-INF/jars/**")
}

tasks.named("jar") {
  dependsOn(tasks.named("shadowJar"))
  enabled = false
}

// The published jar has to be in the loader's production namespace, or it dies in a production
// instance. unimined's own remap targets the plain `jar`, which is disabled here, so the remap is
// registered against the shadow jar instead.
val minecraftConfig =
  extensions
    .getByType(xyz.wagyourtail.unimined.api.UniminedExtension::class.java)
    .minecrafts[sourceSets.main.get()]
    ?: error("unimined registered no minecraft config for the main source set")

val productionJar =
  minecraftConfig.remap(tasks.shadowJar.get(), "productionJar") {
    asJar { archiveClassifier.set("") }
  }

tasks.named("assemble") { dependsOn(productionJar) }

private val placeholderRegex = Regex("\\$\\{([^}]+)}")

private fun resolvePlaceholders(s: String, props: Map<String, () -> String>): String =
  placeholderRegex.replace(s) { m -> props[m.groupValues[1]]?.invoke() ?: m.value }

private fun join(c: List<String>, props: Map<String, () -> String>): String =
  LaunchDescriptor.joinList(c.map { resolvePlaceholders(it, props) })

private fun javaExecFields(task: JavaExec): Map<String, String> {
  val props = (task as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.properties ?: emptyMap()
  return linkedMapOf(
    "classpath" to task.classpath.asPath,
    "javaExecutable" to task.javaLauncher.get().executablePath.asFile.absolutePath,
    "mainClass" to task.mainClass.get(),
    "args" to join(task.args.orEmpty(), props),
    "jvmArgs" to join(task.jvmArgs.orEmpty(), props),
    "systemProperties" to
      join(task.systemProperties.map { (k, v) -> "$k=${v?.toString() ?: ""}" }, props),
    "environment" to
      LaunchDescriptor.encodeEnvironment(
        task.environment.mapValues { (_, v) -> resolvePlaceholders(v?.toString() ?: "", props) }
      ),
    "workingDir" to (task.workingDir as File).absolutePath,
  )
}

fun writeDescriptor(task: JavaExec, out: File) {
  out.parentFile.mkdirs()
  val sb = StringBuilder()
  javaExecFields(task).forEach { (k, v) -> sb.append(k).append('=').append(v).append('\n') }
  out.writeText(sb.toString())
}

tasks.register("devHelperClientLaunch") {
  dependsOn(
    tasks.named("classes"),
    configurations.runtimeClasspath,
    "downgradedRuntime",
  )
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runClient` itself, so it must depend on this.
  dependsOn(tasks.named("preRunClient"))
  val out = layout.buildDirectory.file("minecheck/client-launch.txt")
  outputs.file(out)
  doLast { writeDescriptor(tasks.named("runClient").get() as JavaExec, out.get().asFile) }
}

tasks.register("devHelperServerLaunch") {
  dependsOn(
    tasks.named("classes"),
    configurations.runtimeClasspath,
    "downgradedRuntime",
  )
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runServer` itself, so it must depend on this.
  dependsOn(tasks.named("preRunServer"))
  val out = layout.buildDirectory.file("minecheck/server-launch.txt")
  outputs.file(out)
  doLast { writeDescriptor(tasks.named("runServer").get() as JavaExec, out.get().asFile) }
}
// --- Java 8 bytecode for the runs and the shipped jar -------------------------------------
// The 3.x root registered these producer tasks beside each named module; in the single tree the node
// compiles that module's sources itself, so it registers them here. Its run and shadow wiring above
// reads build/minecheck/java8, which `downgradedRuntime` writes.
val downgradeTarget = org.gradle.api.JavaVersion.toVersion(downgradeTo!!.toString())
val downgradeMain =
  extensions
    .getByType(org.gradle.api.plugins.JavaPluginExtension::class.java)
    .sourceSets
    .getByName("main")
val downgradeBundleDir = layout.buildDirectory.dir("minecheck/downgrade")

// The stubs the downgraded code links against, taken from the published jar for the target version:
// left to itself the plugin generates one for the JVM running Gradle, which cannot be shaded down.
val jvmdgApi = configurations.create("jvmdgApi") {
  isCanBeConsumed = false
  isCanBeResolved = true
}
// Upstream publishes 8 and above, so the Java 7 target uses the class-51 jar vendored in libs/.
val vendoredJvmdgApi =
  rootProject.layout.projectDirectory.file(
    "libs/jvmdowngrader-java-api-2.0.1-downgraded-${downgradeTarget.majorVersion}.jar"
  )
dependencies.add(
  jvmdgApi.name,
  if (vendoredJvmdgApi.asFile.isFile) files(vendoredJvmdgApi)
  else
    "xyz.wagyourtail.jvmdowngrader:jvmdowngrader-java-api:2.0.1:downgraded-" +
      downgradeTarget.majorVersion,
)

val classesBundle = tasks.register("classesBundle", org.gradle.api.tasks.bundling.Jar::class.java) {
  // Classes *and* resources: FML reads a dev mod's mods.toml, mixin config and manifest from the
  // MOD_CLASSES directories, so a classes-only bundle leaves the mod invisible.
  from(downgradeMain.output.classesDirs)
  from(layout.buildDirectory.dir("resources/main"))
  dependsOn(tasks.named("processResources"))
  destinationDirectory.set(downgradeBundleDir)
  archiveClassifier.set("bundle")
}

val downgradedBundle =
  tasks.register("downgradedBundle", xyz.wagyourtail.jvmdg.gradle.task.DowngradeJar::class.java) {
    inputFile.set(classesBundle.flatMap { it.archiveFile })
    downgradeTo.set(downgradeTarget)
    apiJar.set(jvmdgApi.files.toList())
    classpath = downgradeMain.compileClasspath
    destinationDirectory.set(downgradeBundleDir)
    archiveClassifier.set("downgraded")
  }

val shadedBundle =
  tasks.register("shadedBundle", xyz.wagyourtail.jvmdg.gradle.task.ShadeJar::class.java) {
    inputFile.set(downgradedBundle.flatMap { it.archiveFile })
    shadePath.set("jvmdg/stubs/")
    apiJar.set(jvmdgApi.files.toList())
    destinationDirectory.set(downgradeBundleDir)
    archiveClassifier.set("shaded")
  }

// Downgrading is a rewrite, and a rewrite can miss: a class can compile, pass its unit tests and
// still fail the verifier the moment a game loads it. Loading every class here reports that in the
// ordinary build instead.
val verifyDowngradedClasses = tasks.register("verifyDowngradedClasses") {
  group = "verification"
  description =
    "Loads every class of the Java ${downgradeTarget.majorVersion} bundle so a VerifyError fails the build"
  val bundle = shadedBundle.flatMap { it.archiveFile }
  inputs.file(bundle)
  val major = downgradeTarget.majorVersion
  doLast {
    val jar = bundle.get().asFile
    val loader =
      URLClassLoader(arrayOf(jar.toURI().toURL()), ClassLoader.getPlatformClassLoader())
    var verified = 0
    var skipped = 0
    val broken = mutableListOf<String>()
    try {
      ZipFile(jar).use { zip ->
        zip
          .entries()
          .asSequence()
          .filter { !it.isDirectory && it.name.endsWith(".class") }
          .filterNot {
            it.name.startsWith("jvmdg/") ||
              it.name.startsWith("META-INF/") ||
              it.name.endsWith("module-info.class")
          }
          .map { it.name }
          .sorted()
          .forEach { path ->
            val name = path.removeSuffix(".class").replace('/', '.')
            try {
              // Without initialising: this asks the verifier about the method bodies, not about
              // whether a game is running underneath them.
              Class.forName(name, false, loader)
              verified++
            } catch (e: NoClassDefFoundError) {
              skipped++
            } catch (e: ClassNotFoundException) {
              skipped++
            } catch (e: LinkageError) {
              broken += "$path: ${e.javaClass.simpleName}: ${e.message}"
            } catch (e: ClassFormatError) {
              broken += "$path: ${e.javaClass.simpleName}: ${e.message}"
            }
          }
      }
    } finally {
      loader.close()
    }
    logger.lifecycle(
      "Java $major bundle: verified $verified classes, skipped $skipped whose dependencies are not in the bundle"
    )
    if (broken.isNotEmpty()) {
      throw GradleException(
        "$name has ${broken.size} class(es) that do not verify as Java $major:" +
          broken.joinToString("\n  ", prefix = "\n  ")
      )
    }
  }
}

tasks.register("downgradedRuntime", org.gradle.api.tasks.Sync::class.java) {
  group = "minecheck"
  description =
    "Unpacks $name compiled at Java 17 as Java ${downgradeTarget.majorVersion} bytecode for the runs"
  dependsOn(shadedBundle, verifyDowngradedClasses)
  from(shadedBundle.map { zipTree(it.archiveFile) })
  into(layout.buildDirectory.dir("minecheck/java" + downgradeTarget.majorVersion))
}

// The guarded sources live in the root tree; this node reads processed copies of them.
apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))
