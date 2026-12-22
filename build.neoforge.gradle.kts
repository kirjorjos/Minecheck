import java.io.File
import java.io.FileInputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.jar.Manifest
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import net.minecheck.gradle.LaunchDescriptor

plugins {
  java
  id("xyz.wagyourtail.unimined")
  id("net.minecheck")
  id("com.gradleup.shadow") version "8.3.0"
}

/**
 * The neoforge nodes' shared script.
 *
 * The loaders stay separate and only the Minecraft version is switched, so there is one script
 * for every neoforge node and the values that move between lines - the loader, view mods and
 * launch workarounds - are one table instead of a copy of this script per node.
 */
data class NeoForgeNode(
  val toolchain: Int,
  val loader: String,
  val mappingsMojmap: Boolean = true,
  val arm64Natives: Boolean = true,
  val projectModules: Boolean = false,
  val moveResourcesToClasses: Boolean = true,
  val excludeArchitecturyData: Boolean = true,
  val ensureMinecraftDists: Boolean = false,
  val jei: String? = null,
  val jeiModule: String? = null,
  val emi: String? = null,
  val rei: String? = null,
  val cloth: String? = null,
  val architectury: String? = null,
)

val mcVersion = stonecutter.current.version
val node =
  when (mcVersion) {
    "1.20.1" ->
      NeoForgeNode(
        toolchain = 17,
        loader = "47.1.106",
        moveResourcesToClasses = false,
        excludeArchitecturyData = false,
        jei = "15.20.0.106",
        jeiModule = "jei-1.20.1-forge",
        emi = "1.1.24+1.20.1+forge",
        rei = "12.1.785+forge",
        cloth = "11.1.136+forge",
        architectury = "9.2.14+forge",
      )
    "1.20.4" ->
      NeoForgeNode(
        toolchain = 17,
        loader = "253",
        excludeArchitecturyData = false,
        jei = "17.3.1.5",
        jeiModule = "jei-1.20.4-neoforge",
        emi = "1.1.22+1.20.4+neoforge",
        rei = "14.1.786+neoforge",
        cloth = "13.0.138+neoforge",
        architectury = "11.1.17+neoforge",
      )
    "1.21" ->
      NeoForgeNode(
        toolchain = 21,
        loader = "167",
        arm64Natives = false,
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-neoforge",
        emi = "1.1.12+1.21+neoforge",
        rei = "16.0.799+neoforge",
        cloth = "15.0.140+neoforge",
        architectury = "13.0.12+neoforge",
      )
    "1.21.1" ->
      NeoForgeNode(
        toolchain = 21,
        loader = "268",
        arm64Natives = false,
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-neoforge",
        emi = "1.1.24+1.21.1+neoforge",
        rei = "16.0.799+neoforge",
        cloth = "15.0.140+neoforge",
        architectury = "13.0.12+neoforge",
      )
    "1.21.4" ->
      NeoForgeNode(
        toolchain = 21,
        loader = "161",
        projectModules = true,
        jei = "20.0.0.4",
        jeiModule = "jei-1.21.4-neoforge",
        rei = "18.0.815+neoforge",
        cloth = "17.0.144+neoforge",
        architectury = "15.0.3+neoforge",
      )
    "1.21.6" -> NeoForgeNode(toolchain = 21, loader = "20-beta")
    "1.21.7" -> NeoForgeNode(toolchain = 21, loader = "25-beta", ensureMinecraftDists = true)
    "1.21.8" -> NeoForgeNode(toolchain = 21, loader = "57", ensureMinecraftDists = true)
    "1.21.10" -> NeoForgeNode(toolchain = 21, loader = "64", ensureMinecraftDists = true)
    "1.21.11" -> NeoForgeNode(toolchain = 21, loader = "45", ensureMinecraftDists = true)
    "26.1.2" ->
      NeoForgeNode(
        toolchain = 25,
        loader = "130",
        mappingsMojmap = false,
        ensureMinecraftDists = true,
      )
    "26.2" ->
      NeoForgeNode(
        toolchain = 25,
        loader = "95",
        mappingsMojmap = false,
        ensureMinecraftDists = true,
      )
    "26.3" ->
      NeoForgeNode(
        toolchain = 25,
        loader = "119",
        mappingsMojmap = false,
        ensureMinecraftDists = true,
      )
    else -> error("no neoforge node for Minecraft $mcVersion")
  }

java { toolchain { languageVersion.set(JavaLanguageVersion.of(node.toolchain)) } }

// Node script for the neoforge nodes: the module's configuration with the Minecraft version taken
// from the Stonecutter node and the sources shared from src/neoforge/mod.

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-neoforge-$mcVersion") }

group = rootProject.group
version = providers.gradleProperty("minecheck.version").get()


// The compatible range the mod metadata declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  mcVersion.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else mcVersion
  }

unimined.minecraft {
  version(mcVersion)
  if (node.mappingsMojmap) {
    mappings { mojmap() }
  }
  if (mcVersion == "1.21.4") {
    // Spelled out so the packaged-boot check reads this literal.
    neoForged { loader("161") }
  } else {
    // Unimined expands the bare build number with the line's Minecraft version (1.21 -> 21.0).
    neoForged { loader(node.loader) }
  }
  mods { modImplementation {} }
  defaultRemapJar = false
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
}

val commonOutput: FileCollection =
  if (node.projectModules)
    // Path-based, not read through the sibling projects' source sets: this script is configured
    // while settings are read, before those projects exist. The classes tasks are wired explicitly
    // below.
    project(":common")
      .files(
        project(":common").layout.buildDirectory.dir("classes/java/main"),
        project(":common").layout.buildDirectory.dir("resources/main"),
      )
  else files()
val platformApiOutput: FileCollection =
  if (node.projectModules)
    project(":platform-api")
      .files(
        project(":platform-api").layout.buildDirectory.dir("classes/java/main"),
        project(":platform-api").layout.buildDirectory.dir("resources/main"),
      )
  else files()
if (node.projectModules) {
  tasks.named<JavaCompile>("compileJava") {
    dependsOn(":common:classes", ":platform-api:classes")
  }
} else {
  sourceSets.main.get().java.srcDir(
    rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
  sourceSets.main.get().java.srcDir(
    rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
}

dependencies {
  if (!node.projectModules) {
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.luaj:luaj-jse:3.0.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  }
  // Direct, so it is definitely on this module's runtime classpath for the game-layer patch below:
  // unimined's Forge dev launch gives Forge's module classloader this module's classes and not the
  // libraries they link against, so a library needed during mod construction has to be put on the
  // game layer by hand. Without that, every Forge dev client died at construction with
  // `NoClassDefFoundError: org/luaj/vm2/Varargs` (crash reports from 2026-08 onwards).
  if (node.projectModules) {
    implementation("org.luaj:luaj-jse:3.0.1")
    implementation(files(commonOutput))
    implementation(files(platformApiOutput))
  }
  if (node.jei != null) {
    if (mcVersion == "1.20.1") {
      // The viewers are the 1.20.1 Forge artifacts: this NeoForge line keeps Forge's packages and
      // `forge` mod id, so those are the jars a 1.20.1 NeoForge pack actually installs.
      node.emi?.let {
        add("modImplementation", "maven.modrinth:emi:$it") { isTransitive = false }
      }
      add("modImplementation", "mezz.jei:${node.jeiModule}:${node.jei}") { isTransitive = false }
      node.rei?.let {
        add("modImplementation", "maven.modrinth:rei:$it") { isTransitive = false }
      }
      node.cloth?.let {
        add("modImplementation", "maven.modrinth:cloth-config:$it") { isTransitive = false }
      }
      node.architectury?.let {
        add("modImplementation", "maven.modrinth:architectury-api:$it") {
          isTransitive = false
        }
      }
    } else {
      implementation("mezz.jei:${node.jeiModule}:${node.jei}")
      node.emi?.let {
        implementation("maven.modrinth:emi:$it") { isTransitive = false }
      }
      node.rei?.let {
        implementation("maven.modrinth:rei:$it") { isTransitive = false }
      }
      node.cloth?.let {
        implementation("maven.modrinth:cloth-config:$it") { isTransitive = false }
      }
      node.architectury?.let {
        implementation("maven.modrinth:architectury-api:$it") { isTransitive = false }
      }
    }
  }
}

tasks.shadowJar {
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  // 1.20.x uses Forge's mods.toml and reads this manifest attribute; newer NeoForge reads
  // `[[mixins]]` from neoforge.mods.toml instead. Keep it for the 1.20.x nodes.
  manifest.attributes["MixinConfigs"] = "minecheck.mixins.json"
  exclude("com/mojang/brigadier/**")
  exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  if (mcVersion == "1.20.1") {
    exclude("net/minecraftforge/**")
  } else {
    exclude("net/neoforged/**")
  }
  exclude("dev/emi/**")
  exclude("assets/emi/**")
  exclude("emi.mixins.json")
  if (mcVersion == "1.20.1") {
    exclude("emi-forge.mixins.json")
  } else {
    exclude("emi-neoforge.mixins.json")
  }
  exclude("mezz/jei/**")
  exclude("assets/jei/**")
  exclude("jei.mixins.json")
  exclude("jei.refmap.json")
  exclude("META-INF/accesstransformer.cfg")
  exclude("META-INF/services/mezz.jei.**")
  // REI and the two mods it requires (Cloth Config, Architectury API) are dev-only dependencies.
  exclude("me/shedaniel/**")
  exclude("assets/roughlyenoughitems/**")
  exclude("assets/cloth-config2/**")
  exclude("dev/architectury/**")
  // Its 1.21 data pack registers a biome-modifier codec that only its own mod class provides; the
  // jar carries the data but not the mod, so a packaged server dies loading registries.
  if (node.excludeArchitecturyData) {
    exclude("data/architectury/**")
  }
  exclude("rei.mixins.json")
  exclude("rei.refmap.json")
  exclude("roughlyenoughitems.accessWidener")
  exclude("architectury-common-refmap.json")
  exclude("architectury-common.mixins.json")
  exclude("architectury-forge-refmap.json")
  exclude("architectury.accessWidener")
  exclude("architectury.mixins.json")
  exclude("META-INF/services/dev.architectury.**")
  exclude("META-INF/jars/**")
}

tasks.named("jar") {
  dependsOn(tasks.named("shadowJar"))
  enabled = false
}

// The published jar has to be in the loader's *production* namespace. NeoForge 20.2+ runs on the
// Mojang names this module compiles against, so the remap has nothing to change; the task is kept
// (and the jar checked below) so the release plumbing is the same as every other loader. unimined's
// own remap task targets the plain `jar`, which this
// module disables because the shadowJar is the mod, so the remap is registered against the shadow
// jar instead: shadow -> remap -> the one jar this loader ships.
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

sourceSets.main.get().resources.srcDir(rootProject.file("src/neoforge/mod/resources"))
sourceSets.main.get().java.srcDir(rootProject.file("src/neoforge/mod/src/main/java"))

// NeoForge 20.2+ discovers a development mod by scanning one classpath entry for both its
// `neoforge.mods.toml` and the `@Mod` class that file declares. Gradle's default split (classes
// under
// `build/classes`, resources under `build/resources`) hands FML a resource-only folder, which it
// rejects with "constructed 0 mods" and "has mods that were not found". Writing the resources
// beside the classes puts them back into the one entry FML scans; the shipped jar is unaffected.
// Only the main resources move: `processTestResources` shares this task type, and sending it to
// the class output too made `shadowJar` read another task's output (Gradle rejects that as an
// implicit dependency).
if (node.moveResourcesToClasses) {
  tasks.named<org.gradle.language.jvm.tasks.ProcessResources>("processResources") {
    destinationDirectory.set(layout.buildDirectory.dir("classes/java/main"))
  }
}

// A NeoForge dev client loads this module as a directory on the classpath, and FML decides whether
// to apply minecheck.mixins.json from the mod's *filesystem* metadata: neoforge.mods.toml's
// `[[mixins]]` for 1.21+, and the filesystem manifest for the 1.20.x nodes that use mods.toml.
// With it missing the client starts normally with every mixin silently inert, and a suite that only
// drives Lua still passed. Fail the build instead of the run.
val mixinConfigName = "minecheck.mixins.json"
val verifyMixinRegistration by
  tasks.registering {
    group = "verification"
    description = "Fails when a NeoForge dev client would start without $mixinConfigName applied."
    dependsOn(tasks.named("processResources"))
    val resourcesDir =
      layout.buildDirectory.dir(
        if (node.moveResourcesToClasses) "classes/java/main" else "resources/main"
      )
    val classesDir = layout.buildDirectory.dir("classes/java/main")
    doLast {
      val res = resourcesDir.get().asFile
      val usesNeoForgeMetadata = mcVersion != "1.20.1" && mcVersion != "1.20.4"
      if (usesNeoForgeMetadata) {
        val metadata = res.resolve("META-INF/neoforge.mods.toml")
        val fix =
          "Add `[[mixins]]` with `config = \"$mixinConfigName\"` to " +
            "src/neoforge/mod/resources/META-INF/neoforge.mods.toml."
        if (!metadata.isFile) {
          throw GradleException(
            "NeoForge dev run would load no mixin config: $metadata is missing. $fix"
          )
        }
        var inMixins = false
        var registered = false
        for (rawLine in metadata.readLines()) {
          val line = rawLine.trim()
          if (line.startsWith("[[") || line.startsWith("[")) {
            inMixins = line == "[[mixins]]"
          } else if (
            inMixins &&
              Regex("^config\\s*=\\s*\"${Regex.escape(mixinConfigName)}\"$").matches(line)
          ) {
            registered = true
            break
          }
        }
        if (!registered) {
          throw GradleException(
            "NeoForge dev run would load no mixin config: $metadata does not list " +
              "$mixinConfigName in [[mixins]]. $fix"
          )
        }
      } else {
        val manifest = res.resolve("META-INF/MANIFEST.MF")
        val fix =
          "Add `MixinConfigs: $mixinConfigName` to src/neoforge/mod/resources/META-INF/MANIFEST.MF " +
            "(the shipped jar declares the same attribute)."
        if (!manifest.isFile) {
          throw GradleException(
            "NeoForge dev run would load no mixin config: $manifest is missing. $fix"
          )
        }
        val declared =
          manifest
            .readLines()
            .map { it.trim() }
            .firstOrNull { it.startsWith("MixinConfigs:") }
            ?.substringAfter(':')
            ?.split(',')
            ?.map { it.trim() }
            .orEmpty()
        if (mixinConfigName !in declared) {
          throw GradleException(
            "NeoForge dev run would load no mixin config: $manifest declares MixinConfigs=$declared. $fix"
          )
        }
      }
      val config = res.resolve(mixinConfigName)
      if (!config.isFile) {
        throw GradleException(
          "$mixinConfigName is registered but not in the processed resources: $config"
        )
      }
      @Suppress("UNCHECKED_CAST")
      val json = groovy.json.JsonSlurper().parse(config) as Map<String, Any?>
      val pkg = json["package"] as String
      @Suppress("UNCHECKED_CAST") val listed = json["client"] as List<String>? ?: emptyList()
      for (name in listed) {
        val compiled = classesDir.get().asFile.resolve(pkg.replace('.', '/') + "/$name.class")
        if (!compiled.isFile) {
          throw GradleException(
            "$mixinConfigName lists $name but nothing compiled it: $compiled is missing, so the " +
              "config would fail or silently skip it."
          )
        }
      }
    }
  }

tasks.named("check") { dependsOn(verifyMixinRegistration) }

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
  val launchClasspath =
    if (node.arm64Natives) {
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
      if (arm64Natives.isEmpty()) task.classpath.asPath
      else task.classpath.asPath + File.pathSeparator + arm64Natives
    } else task.classpath.asPath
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

/**
 * The classpath file Forge's game module layer is built from.
 *
 * <p>Found through the run's own `minecraft_classpath_file` property when unimined exposes one, and
 * otherwise at unimined's documented location. The fallback matters: the property is not always
 * present on the run task this early, and the old code simply returned in that case — silently, so
 * the client died at mod construction instead of at build time.
 */
fun legacyClasspathFile(runTask: JavaExec?): File {
  val props =
    (runTask as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.properties
      ?: emptyMap<String, () -> String>()
  val configured = props["minecraft_classpath_file"]?.invoke()
  if (configured != null) {
    return File(configured)
  }
  return layout.projectDirectory.file(".gradle/unimined/local/legacy_classpath.txt").asFile
}

/**
 * Puts this module's plain libraries (currently LuaJ) on the game layer.
 *
 * <p>Unimined only merges the mod's own classes into the module it launches; a library the mod
 * needs at construction time is on the Gradle runtime classpath but invisible to Forge's {@code
 * ModuleClassLoader}, which is why the mod could never construct in a dev client. The file below is
 * regenerated on every configuration of this project — even a {@code gradlew help} — so a patch
 * made by an earlier, separate invocation is always gone by launch time; the hooks at the bottom of
 * this file re-apply it in the build that actually runs the game.
 */
fun patchGameLayerClasspath(runTask: JavaExec? = null) {
  val file = legacyClasspathFile(runTask)
  if (!file.isFile) {
    logger.warn(
      "Minecheck: no NeoForge legacy classpath file at {} — LuaJ will not be on the game layer",
      file,
    )
    return
  }
  val text = file.readText()
  val missing =
    configurations.runtimeClasspath
      .get()
      .files
      .filter { !it.isDirectory && it.name.contains("luaj") }
      .filter { !text.contains(it.absolutePath) }
  if (missing.isEmpty()) {
    return
  }
  val sb = StringBuilder(if (text.endsWith("\n")) text else text + "\n")
  for (dep in missing) {
    sb.append(dep.absolutePath).append('\n')
  }
  file.writeText(sb.toString())
  logger.lifecycle("Minecheck: added {} to the Forge game layer", missing.joinToString { it.name })
}

fun ensureGameLayerRuntimeDeps(runTask: JavaExec) {
  patchGameLayerClasspath(runTask)
}

/**
 * Declares `Minecraft-Dists` on the jar FML 10 takes Minecraft's resources from.
 *
 * <p>FancyModLoader 10 (NeoForge 1.21.9 and later) only creates the `minecraft` mod in a dev
 * environment when the classpath root carrying `data/.mcassetsroot` - for this node, unimined's
 * `client-extra` jar - names the distributions it holds in a `Minecraft-Dists` manifest attribute.
 * Without it the game dies before Minecraft loads with "NeoForge dev environment Minecraft jar does
 * not have a Minecraft-Dists attribute in its manifest", then reports that the `minecraft` mod is
 * not installed. ModDevGradle writes the attribute while it assembles its dev jar; unimined only
 * started doing so in 2.x (wagyourtail/unimined#227), and this tree cannot take that major version
 * yet.
 *
 * <p>The jar is a build cache artifact shared by every run of the node, so the rewrite is additive
 * and skipped once the attribute is there: both distributions are declared because the resources
 * jar holds the client's and the server's, and FML masks nothing when a jar names both.
 */
fun ensureMinecraftDists(runTask: JavaExec) {
  val attribute = "Minecraft-Dists"
  val resourceMarkers = listOf("data/.mcassetsroot", "assets/.mcassetsroot")
  for (jar in runTask.classpath.files.filter { it.isFile && it.name.endsWith(".jar") }) {
    val needsAttribute =
      try {
        ZipFile(jar).use { zip ->
          val carriesMinecraftResources = resourceMarkers.any { zip.getEntry(it) != null }
          if (!carriesMinecraftResources) return@use false
          val entry = zip.getEntry("META-INF/MANIFEST.MF")
          val manifest =
            entry?.let { zip.getInputStream(it).use { stream -> Manifest(stream) } } ?: Manifest()
          manifest.mainAttributes.getValue(attribute) == null
        }
      } catch (e: Exception) {
        logger.warn("Minecheck: could not read {} for $attribute: {}", jar, e.message)
        false
      }
    if (!needsAttribute) {
      continue
    }
    val rewritten = File(jar.parentFile, jar.name + ".minecheck-dists")
    try {
      ZipFile(jar).use { zip ->
        ZipOutputStream(rewritten.outputStream().buffered()).use { out ->
          val manifest =
            zip.getEntry("META-INF/MANIFEST.MF")?.let { entry ->
              zip.getInputStream(entry).use { stream -> Manifest(stream) }
            } ?: Manifest()
          manifest.mainAttributes.putValue(attribute, "client server")
          if (manifest.mainAttributes.getValue("Manifest-Version") == null) {
            manifest.mainAttributes.putValue("Manifest-Version", "1.0")
          }
          out.putNextEntry(ZipEntry("META-INF/MANIFEST.MF"))
          manifest.write(out)
          out.closeEntry()
          for (entry in zip.entries()) {
            if (entry.name == "META-INF/MANIFEST.MF") {
              continue
            }
            val copy = ZipEntry(entry.name)
            copy.time = entry.time
            out.putNextEntry(copy)
            if (!entry.isDirectory) {
              zip.getInputStream(entry).use { it.copyTo(out) }
            }
            out.closeEntry()
          }
        }
      }
      Files.move(
        rewritten.toPath(),
        jar.toPath(),
        StandardCopyOption.REPLACE_EXISTING,
        StandardCopyOption.ATOMIC_MOVE,
      )
      logger.lifecycle("Minecheck: declared $attribute on {}", jar.name)
    } catch (e: Exception) {
      rewritten.delete()
      throw GradleException(
        "Could not declare $attribute on ${jar}, so a NeoForge 1.21.9+ dev run would fail to find " +
          "the minecraft mod",
        e,
      )
    }
  }
}


// After every project has configured (i.e. after unimined wrote the file), and again immediately
// before a dev run starts, so the patch belongs to the invocation that launches the game.
gradle.projectsEvaluated { patchGameLayerClasspath() }

tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    if (this is JavaExec) {
      val exec = this
      doFirst {
        patchGameLayerClasspath(exec)
        if (node.ensureMinecraftDists) ensureMinecraftDists(exec)
      }
    }
  }

tasks.register("devHelperDownloadAssets") {
  doLast {
    val ext =
      project.extensions.getByType(xyz.wagyourtail.unimined.api.UniminedExtension::class.java)
        as xyz.wagyourtail.unimined.UniminedExtensionImpl
    val mainSourceSet =
      project.extensions
        .getByType(org.gradle.api.tasks.SourceSetContainer::class.java)
        .named("main")
        .get()
    val mc = ext.minecrafts[mainSourceSet] ?: return@doLast
    val data =
      mc.minecraftData as? xyz.wagyourtail.unimined.internal.minecraft.resolver.MinecraftDownloader
        ?: return@doLast
    val assetIndex = data.metadata.assetIndex ?: return@doLast
    xyz.wagyourtail.unimined.internal.minecraft.resolver.AssetsDownloader.downloadAssets(
      project,
      assetIndex,
    )
  }
}

tasks.register("devHelperClientLaunch") {
  dependsOn(
    tasks.named("classes"),
    configurations.runtimeClasspath,
    tasks.named("devHelperDownloadAssets"),
  )
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runClient` itself, so it must depend on this.
  dependsOn(tasks.named("preRunClient"))
  val out = layout.buildDirectory.file("minecheck/client-launch.txt")
  outputs.file(out)
  doLast {
    val client = tasks.named("runClient").get() as JavaExec
    writeDescriptor(client, out.get().asFile)
    ensureGameLayerRuntimeDeps(client)
  }
}

tasks.register("devHelperServerLaunch") {
  dependsOn(tasks.named("classes"), configurations.runtimeClasspath)
  // Unimined's pre-run step extracts the platform natives into the run directory; a
  // descriptor launch bypasses `runServer` itself, so it must depend on this.
  dependsOn(tasks.named("preRunServer"))
  val out = layout.buildDirectory.file("minecheck/server-launch.txt")
  outputs.file(out)
  doLast {
    val server = tasks.named("runServer").get() as JavaExec
    writeDescriptor(server, out.get().asFile)
    ensureGameLayerRuntimeDeps(server)
  }
}

// neoforge.mods.toml declares the mod version; expand it from the project version so the metadata
// tracks the release rather than a hand-maintained literal.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("modVersion", project.version)
  // 1.20.1/1.20.4 use Forge's mods.toml name; 1.21+ uses NeoForge's neoforge.mods.toml. Only the
  // active metadata file may reach the jar.
  if (mcVersion == "1.20.1" || mcVersion == "1.20.4") {
    exclude("META-INF/neoforge.mods.toml")
  } else {
    exclude("META-INF/mods.toml")
  }
  filesMatching("META-INF/mods.toml") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
      "minecraft_next" to mcNext,
    )
  }
  filesMatching("META-INF/neoforge.mods.toml") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
      "minecraft_next" to mcNext,
    )
  }
}

// The guarded sources live in the root tree; this node reads processed copies of them.
apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))
