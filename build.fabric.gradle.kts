import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipFile
import net.minecheck.gradle.LaunchDescriptor

plugins {
  id("xyz.wagyourtail.unimined")
  id("net.minecheck")
  id("com.gradleup.shadow") version "8.3.0"
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }

// Node script for every fabric node: same configuration as the 1.21.4 module, with the Minecraft
// version taken from the node Stonecutter created instead of from gradle.properties.
val mcVersion = stonecutter.current.version

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-fabric-$mcVersion") }

// Stonecutter creates node projects before the root's `subprojects { }` block reaches them, so the
// identity a release jar carries has to be set here too.
group = rootProject.group
// Node projects are created while settings are read, so the root project's `version` is still
// "unspecified" by the time this script is configured; read the version from its single source.
version = providers.gradleProperty("minecheck.version").get()


// The compatible range the mod metadata declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  mcVersion.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else mcVersion
  }

// 1.21.4 publishes no EMI build for any loader and no Fabric build of JEI, so REI is the one
// viewer this line can install on Fabric.
val reiVersion = "18.0.815+fabric"

// REI does not declare these in its fabric.mod.json, but its own bytecode references them
// (`dev/architectury/**`, `me/shedaniel/clothconfig2/**`), so they must be loaded at runtime.
val clothConfigVersion = "17.0.144+fabric"
val architecturyVersion = "15.0.3+fabric"

unimined.minecraft {
  version(mcVersion)
  mappings { yarn(8) }
  fabric { loader("0.20.1") }
  mods { modImplementation {} }
  defaultRemapJar = false
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
}

// fabric.mod.json is templated so the version range cannot drift from gradle.properties; without
// this the placeholders reach the loader verbatim and every dev run dies at mod discovery.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  filesMatching("fabric.mod.json") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
      "minecraft_next" to mcNext,
    )
  }
}

// Cloth Config for Fabric ships its `me.shedaniel.math` library as a nested jar, and a Fabric
// development run does not expand Jar-in-Jar for classpath mods — while REI links against those
// classes directly (`me/shedaniel/math/Point` in `ClientInternals`). So the dev launch is handed
// the library as a mod of its own. The Forge build of the same Cloth version has the classes
// merged in, so only this loader needs it.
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
  implementation(project(":common"))
  implementation(project(":platform-api"))
  add("modImplementation", "net.fabricmc.fabric-api:fabric-api:0.119.4+1.21.4")
  add("modImplementation", "maven.modrinth:rei:$reiVersion") { isTransitive = false }
  add("modImplementation", "maven.modrinth:cloth-config:$clothConfigVersion") {
    isTransitive = false
  }
  add("modImplementation", "maven.modrinth:architectury-api:$architecturyVersion") {
    isTransitive = false
  }
  // A plain library (no Minecraft classes), so it goes on the classpath rather than through
  // unimined's mod remapping; the development loader still discovers it by its fabric.mod.json.
  implementation(files(basicMathJar).builtBy(extractBasicMath))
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
  exclude("mezz/jei/**")
  exclude("assets/jei/**")
  exclude("jei.mixins.json")
  exclude("jei.refmap.json")
  exclude("jei.accesswidener")
  exclude("dev/emi/**")
  exclude("assets/emi/**")
  exclude("emi.mixins.json")
  exclude("emi-fabric.mixins.json")
  // REI and the two mods it links against (Cloth Config, Architectury API) are dev-only
  // dependencies, exactly like EMI/JEI: never ship a viewer.
  exclude("me/shedaniel/**")
  exclude("assets/roughlyenoughitems/**")
  exclude("assets/cloth-config2/**")
  exclude("dev/architectury/**")
  exclude("rei.mixins.json")
  exclude("RoughlyEnoughItems-fabric-refmap.json")
  exclude("roughlyenoughitems.accessWidener")
  exclude("architectury-common-refmap.json")
  exclude("architectury-common.mixins.json")
  exclude("architectury-fabric-refmap.json")
  exclude("architectury.accessWidener")
  exclude("architectury.mixins.json")
  exclude("META-INF/jars/**")
}

tasks.named("jar") {
  dependsOn(tasks.named("shadowJar"))
  enabled = false
}

// The published jar has to be in the loader's *production* namespace (intermediary for Fabric): a
// jar built against Yarn names loads in the Gradle plugin's dev runtime and dies in a production
// instance (issue #23). unimined's own remap task targets the plain `jar`, which this module
// disables because the shadowJar is the mod, so the remap is registered against the shadow jar
// instead: shadow -> remap -> the one jar this loader ships.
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

sourceSets.main.get().resources.srcDir(rootProject.file("src/fabric/mod/resources"))
sourceSets.main.get().java.srcDir(rootProject.file("src/fabric/mod/src/main/java"))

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

// The guarded root sources are preprocessed into this node's copies (see the script).
apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))
