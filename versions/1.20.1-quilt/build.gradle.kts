import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import java.util.zip.ZipFile
import net.minecheck.gradle.LaunchDescriptor

plugins {
  java
  id("net.minecheck")
  id("xyz.wagyourtail.unimined")
  id("com.gradleup.shadow") version "8.3.0"
}

group = rootProject.group
version = providers.gradleProperty("minecheck.version").get()


// Sources vendored from the 1.20.1-quilt branch, so this node builds exactly what shipped.
val nodeRoot = layout.projectDirectory.dir(".")
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/quilt/mod/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/fabric/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(nodeRoot.dir("quilt/resources"))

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

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-quilt-$mcVersion") }

val emiVersion = "1.1.24+1.20.1+fabric"

unimined.minecraft {
  version(mcVersion)
  mappings { yarn(10) }
  quilt { loader("0.30.2") }
  mods {
    modImplementation {
      // QFAPI's 1.19.3 modules ship their access wideners in the `named` (yarn) namespace instead
      // of intermediary, so unimined's intermediary->yarn pass has nothing to convert and refuses
      // the jar outright. Quilt Loader remaps an access widener from the namespace its header
      // declares, so passing it through untouched is correct in the dev runtime (the game is
      // already named there) and in production alike.
      catchAWNamespaceAssertion()
    }
  }
  defaultRemapJar = false
}



repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }

  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
}

// QSL base is the one Quilt library this loader links against (its `init` entrypoint), and QFAPI
// cannot share a runtime with plain Fabric API: both provide the same mod ids, so the loader
// refuses the pair. Fabric API, which the mod itself compiles against, stays on the classpath; QSL
// base is compiled against directly and ships as a nested mod (see shadowJar).
repositories {
  maven("https://maven.quiltmc.org/repository/release") {
    content { includeGroup("org.quiltmc.qsl.core") }
  }
}

val qslBaseVersion = "6.3.0+1.20.1"
val qslBaseJarEntry = "META-INF/jars/qsl_base-$qslBaseVersion.jar"

/** QSL base as the mod jar the shipped jar nests, rather than as classes it unpacks. */
val qslBaseMod: FileCollection =
  configurations.detachedConfiguration(
    dependencies.create("org.quiltmc.qsl.core:qsl_base:$qslBaseVersion") { isTransitive = false }
  )

// The nested mod has to exist on the development classpath too: Quilt Loader reads `jars` out of
// quilt.mod.json there, and a listed jar it cannot open is a hard failure. The shipped archive gets
// it from the shadow jar instead, which drops jar files it copies.
tasks.processResources { from(qslBaseMod) { into("META-INF/jars") } }

// quilt.mod.json is templated so its Minecraft bound cannot drift from gradle.properties.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  filesMatching("quilt.mod.json") {
    expand("qsl_base_jar" to qslBaseJarEntry,
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(), "minecraft_version" to mcVersion)
  }
}

val jeiVersion = "15.20.0.106"
val reiVersion = "12.1.785+fabric"
val clothConfigVersion = "11.1.136+fabric"
val architecturyVersion = "9.2.14+fabric"

// Cloth Config ships its `me.shedaniel.math` library as a nested jar, and a development run does
// not expand Jar-in-Jar for classpath mods — while REI links against those classes directly
// (`me.shedaniel/math/Point` in `ClientInternals`). So the dev launch is handed the library as a
// mod of its own. The Forge build of the same Cloth version has the classes merged in, so only the
// loaders Quilt shares its dependencies with need it.
val basicMathVersion = "0.6.1"
val basicMathJar = layout.buildDirectory.file("minecheck/cloth-basic-math-$basicMathVersion.jar")
val extractBasicMath =
  tasks.register("extractBasicMath") {
    val cloth =
      configurations.detachedConfiguration(
        dependencies.create("maven.modrinth:cloth-config:$clothConfigVersion") {
          isTransitive = false
        }
      )
    inputs.files(cloth)
    outputs.file(basicMathJar)
    doLast {
      val out = basicMathJar.get().asFile
      out.parentFile.mkdirs()
      val nested = "META-INF/jars/basic-math-$basicMathVersion.jar"
      ZipFile(cloth.singleFile).use { zip ->
        val entry =
          zip.getEntry(nested)
            ?: throw GradleException("$nested is not in ${cloth.singleFile.name}")
        zip.getInputStream(entry).use { input -> out.outputStream().use { input.copyTo(it) } }
      }
    }
  }

dependencies {

  implementation("com.google.code.gson:gson:2.11.0")
  implementation("org.luaj:luaj-jse:3.0.1")

  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")

  add("modImplementation", "net.fabricmc.fabric-api:fabric-api:0.92.2+1.20.1")
  add("modImplementation", "mezz.jei:jei-1.20.1-fabric:$jeiVersion") { isTransitive = false }
  add("modImplementation", "maven.modrinth:emi:$emiVersion") { isTransitive = false }
  add("modImplementation", "maven.modrinth:rei:$reiVersion") { isTransitive = false }
  add("modImplementation", "maven.modrinth:cloth-config:$clothConfigVersion") {
    isTransitive = false
  }
  add("modImplementation", "maven.modrinth:architectury-api:$architecturyVersion") {
    isTransitive = false
  }
  // A plain library (no Minecraft classes), so it goes on the classpath rather than through
  // unimined's mod remapping; the development loader still discovers it by its fabric.mod.json.
  implementation(fabricClasses)
  // A plain library (no Minecraft classes), so it goes on the classpath rather than through
  // unimined's mod remapping; the development loader still discovers it by its quilt.mod.json.
  implementation(files(basicMathJar).builtBy(extractBasicMath))
  // QFAPI bundles QSL base, but a development classpath does not expand Jar-in-Jar, so the
  // entrypoint interface is compiled against the artifact the shipped jar nests.
  compileOnly("org.quiltmc.qsl.core:qsl_base:$qslBaseVersion")
  add("modImplementation", "maven.modrinth:emi:$emiVersion") { isTransitive = false }
}

tasks.shadowJar {
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  exclude("com/mojang/brigadier/**")
  exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  exclude("net/fabricmc/fabric/**")
  exclude("org/quiltmc/qsl/**")
  exclude("org/quiltmc/quilted-fabric-api/**")
  exclude("dev/emi/**")
  exclude("assets/emi/**")
  exclude("emi.mixins.json")
  exclude("emi-fabric.mixins.json")
}

// Shadow unpacks, or drops, every jar file it copies, and the development classpath carries the
// nested mod it read from quilt.mod.json as a plain file. So the archive is extended after it is
// written, with the same jar of the same name the shipped metadata lists.
tasks.shadowJar {
  inputs.files(qslBaseMod)
  exclude("META-INF/jars/**")
  doLast {
    val jar = archiveFile.get().asFile
    val nested = qslBaseMod.singleFile
    val entryName = qslBaseJarEntry
    check(nested.name == entryName.substringAfterLast('/')) {
      "quilt.mod.json names $entryName but $nested resolved"
    }
    val rewritten = File(jar.parentFile, "${jar.name}.tmp")
    ZipInputStream(jar.inputStream().buffered()).use { input ->
      ZipOutputStream(rewritten.outputStream().buffered()).use { output ->
        var entry = input.nextEntry
        while (entry != null) {
          if (entry.name != entryName) {
            output.putNextEntry(ZipEntry(entry.name))
            if (!entry.isDirectory) input.copyTo(output)
            output.closeEntry()
          }
          input.closeEntry()
          entry = input.nextEntry
        }
        output.putNextEntry(ZipEntry(entryName))
        nested.inputStream().use { it.copyTo(output) }
        output.closeEntry()
      }
    }
    jar.delete()
    rewritten.renameTo(jar)
  }
}

tasks.named("jar") {
  dependsOn(tasks.named("shadowJar"))
  enabled = false
}

// The published jar has to be in the loader's *production* namespace (intermediary for Quilt), for
// the same reason as Fabric: a jar built against Yarn names loads in the dev runtime and dies in a
// production instance (issue #23). The remap is registered against the shadow jar because this
// module disables the plain `jar`: shadow -> remap -> the one jar this loader ships.
val minecraftConfig =
  extensions
    .getByType(xyz.wagyourtail.unimined.api.UniminedExtension::class.java)
    .minecrafts[sourceSets.main.get()]
    ?: error("unimined registered no minecraft config for the main source set")

// The jar a standard instance is handed: unclassified in CI, `-dev-<n>` in a local build. The tag
// comes from the root project, which takes the next free number across every loader, so one build
// pairs its three jars under one tag and the next build never overwrites them.
val localDevTag =
  rootProject.providers.provider { (rootProject.extra.properties["localDevTag"] as? Int) ?: 0 }

val productionJar =
  minecraftConfig.remap(tasks.shadowJar.get(), "productionJar") {
    asJar { archiveClassifier.set(localDevTag.map { if (it == 0) "" else "dev-$it" }) }
  }

tasks.named("assemble") { dependsOn(productionJar) }

tasks.withType<JavaCompile>().configureEach {
}

// The mixin config is declared as `quilt_loader.mixin`, which is the key Quilt Loader reads into a
// mod's mixin list — a `mixin` *entrypoint* parses fine but registers nothing. Loader 0.20.2's
// strict metadata parser does not list that key among the ones it accepts, so it refuses the mod
// outright and no test can start. This is the relaxation the loader's own error suggests, and the
// 1.18.2 module already passes it for the same reason (QFAPI ships metadata the parser rejects).
// It only loosens how strictly mod metadata is parsed.
tasks.withType<JavaExec>().configureEach {
  jvmArgs("-Dloader.workaround.disable_strict_parsing=true")
}

tasks.register("printServerClasspath") {
  doLast { println(configurations.runtimeClasspath.get().asPath) }
}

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

private val placeholderRegex = Regex("\\$\\{([^}]+)}")

private fun resolvePlaceholders(s: String, props: Map<String, () -> String>): String {
  return placeholderRegex.replace(s) { m ->
    val key = m.groupValues[1]
    props[key]?.invoke() ?: m.value
  }
}

private fun javaExecFields(task: JavaExec): Map<String, String> {
  val props = (task as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.properties ?: emptyMap()
  fun join(c: List<String>): String =
    LaunchDescriptor.joinList(c.map { resolvePlaceholders(it, props) })
  // Mojang's metadata has no Linux/aarch64 natives, so a local host launch adds the matching
  // LWJGL release's arm64 jars after the x64 entries. They never enter the published jar.
  val linuxArm64 =
    System.getProperty("os.name").lowercase().contains("linux") &&
      System.getProperty("os.arch").lowercase() in setOf("aarch64", "arm64")
  val arm64Natives =
    if (linuxArm64)
      rootProject
        .file("build/lwjgl-arm64")
        .listFiles()
        ?.filter { it.isFile && it.name.endsWith(".jar") }
        ?.sortedBy { it.name }
        ?.joinToString(File.pathSeparator) { it.absolutePath }
        .orEmpty()
    else ""
  val launchClasspath =
    if (arm64Natives.isEmpty()) task.classpath.asPath
    else task.classpath.asPath + File.pathSeparator + arm64Natives
  return linkedMapOf(
    "classpath" to launchClasspath,
    "javaExecutable" to task.javaLauncher.get().executablePath.asFile.absolutePath,
    "mainClass" to task.mainClass.get(),
    "args" to join(task.args.orEmpty()),
    "jvmArgs" to join(task.jvmArgs.orEmpty()),
    "systemProperties" to
      join(
        task.systemProperties.map { (k, v) ->
          "${resolvePlaceholders(k, props)}=${resolvePlaceholders(v?.toString() ?: "", props)}"
        }
      ),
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
  dependsOn(tasks.named("classes"), configurations.runtimeClasspath)
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runClient` itself, so it must depend on this.
  dependsOn(tasks.named("preRunClient"))
  val out = layout.buildDirectory.file("minecheck/client-launch.txt")
  outputs.file(out)
  doLast { writeDescriptor(tasks.named("runClient").get() as JavaExec, out.get().asFile) }
}

tasks.register("devHelperServerLaunch") {
  dependsOn(tasks.named("classes"), configurations.runtimeClasspath)
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runServer` itself, so it must depend on this.
  dependsOn(tasks.named("preRunServer"))
  val out = layout.buildDirectory.file("minecheck/server-launch.txt")
  outputs.file(out)
  doLast { writeDescriptor(tasks.named("runServer").get() as JavaExec, out.get().asFile) }
}
// The guarded sources live in the root tree; this node reads processed copies of them.
apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))
