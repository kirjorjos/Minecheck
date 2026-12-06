import java.io.File
import java.io.FileInputStream
import net.minecheck.gradle.LaunchDescriptor

plugins {
  java
  id("xyz.wagyourtail.unimined")
  id("net.minecheck")
  id("com.gradleup.shadow") version "8.3.0"
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }

// Node script for the quilt nodes: the module's configuration with the Minecraft version taken
// from the Stonecutter node and the sources shared from src/quilt/mod.
val mcVersion = stonecutter.current.version

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-quilt-$mcVersion") }

group = rootProject.group
version = providers.gradleProperty("minecheck.version").get()


unimined.minecraft {
  version(mcVersion)
  mappings { yarn(8) }
  quilt { loader("0.30.2") }
  mods { modImplementation {} }
  defaultRemapJar = false
}

// The Yarn platform classes the quilt entrypoint builds on come from the fabric module's compiled
// output. They are addressed by path, not through its source sets: this script is configured while
// settings are read, before the sibling projects exist.
//
// Classes only, never the fabric module's resources: its fabric.mod.json declares the same mod id as
// this node's quilt.mod.json, and Quilt Loader refuses a development classpath with two mods for one
// id (Fabric tolerates it, which is why only this loader ever needed the narrower input).
val fabricClasses =
  project(":fabric-mod")
    .files(project(":fabric-mod").layout.buildDirectory.dir("classes/java/main"))

// `fabricClasses` is a path, not a task output, so nothing ordered the module's compilation before
// this node's. Only `shadowJar` asked for it, which left a clean tree reaching `compileJava` with an
// empty directory and every `net.minecheck.platform.yarn` import unresolved.
tasks.named("compileJava") { dependsOn(":fabric-mod:classes") }
repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.fabricmc.net/") { content { includeGroup("net.fabricmc.fabric-api") } }
}

// quilt.mod.json is templated so its Minecraft bound cannot drift from gradle.properties.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  filesMatching("quilt.mod.json") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
    )
  }
}

dependencies {
  implementation(project(":common"))
  implementation(project(":platform-api"))
  implementation(fabricClasses)
  // Fabric API, not QFAPI: QFAPI has no release past 1.21.1, so this line could not install what a
  // jar built against it demands. Quilt Loader loads Fabric API as-is.
  add("modImplementation", "net.fabricmc.fabric-api:fabric-api:0.119.4+1.21.4")
  // No QSL either: QSL stopped at 1.21.1, so the entrypoint uses Quilt Loader's own `main` phase
  // and nothing is nested in the jar for Quilt Loader to expand.
}

tasks.shadowJar {
  dependsOn(":fabric-mod:classes")
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  exclude("com/mojang/brigadier/**")
  exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  exclude("net/fabricmc/fabric/**")
  exclude("META-INF/jars/**")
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

sourceSets.main.get().resources.srcDir(rootProject.file("src/quilt/mod/resources"))
sourceSets.main.get().java.srcDir(rootProject.file("src/quilt/mod/src/main/java"))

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
  // Linux/aarch64 hosts get no Minecraft natives from Mojang's metadata (it only publishes the
  // x64 LWJGL jars), so a descriptor launch on this host appends the same LWJGL version's arm64
  // natives after the x64 entries. They are only on the launch classpath, never on the shadow or
  // remap inputs, so the published jar is unchanged.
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
