import java.io.File
import java.io.FileInputStream
import net.minecheck.gradle.LaunchDescriptor

plugins {
  java
  id("net.minecheck")
  id("xyz.wagyourtail.unimined")
  id("com.gradleup.shadow") version "8.3.0"
}

group = rootProject.group
version = providers.gradleProperty("minecheck.version").get()

/**
 * The Forge 1.16.5-1.21 nodes' shared script.
 *
 * The loaders stay separate and only the Minecraft version is switched, so there is one script
 * for the long 1.16.5-1.21 stretch; the loader, the viewer modules and the launch
 * workarounds are one table instead of a copy of this script per node.
 */
data class ForgeClassicNode(
  val toolchain: Int = 17,
  val forgeVersion: String,
  val jei: String? = null,
  val jeiModule: String? = null,
  val jeiImplementation: Boolean = false,
  val emi: String? = null,
  val rei: String? = null,
  val cloth: String? = null,
  val architectury: String? = null,
  val clothArchMaven: Boolean = false,
  val moveResourcesToClasses: Boolean = false,
  val arm64Natives: Boolean = true,
  val arm64Dir: String = "build/lwjgl-arm64",
  val filterX64Natives: Boolean = false,
  val jvmArgsNativePath: Boolean = false,
  val filterFreetype: Boolean = false,
  val runJavaVersionProperty: Boolean = false,
  val disableConfigWatcher: Boolean = false,
  /** 1.20.4's early display races FMLConfig on startup and can crash the client on a null key. */
  val disableEarlyWindow: Boolean = false,
)

val mcVersion = stonecutter.current.version
val node =
  when (mcVersion) {
    "1.16.5" ->
      ForgeClassicNode(
        forgeVersion = "36.2.42",
        arm64Dir = "build/lwjgl-arm64-3.2.3",
        filterX64Natives = true,
        runJavaVersionProperty = true,
      )
    "1.18.1" ->
      ForgeClassicNode(
        forgeVersion = "39.1.0",
        jei = "9.4.1.276",
        jeiModule = "jei-1.18.1",
        filterX64Natives = true,
        jvmArgsNativePath = true,
      )
    "1.18.2" ->
      ForgeClassicNode(
        forgeVersion = "40.3.12",
        jei = "10.2.1.1002",
        jeiModule = "jei-1.18.2-forge",
        rei = "8.4.778+forge",
        cloth = "6.5.102",
        architectury = "4.12.94",
        clothArchMaven = true,
        filterX64Natives = true,
        jvmArgsNativePath = true,
      )
    "1.19" ->
      ForgeClassicNode(
        forgeVersion = "41.1.0",
        jei = "11.1.1.239",
        jeiModule = "jei-1.19-forge",
        rei = "9.2.784+forge",
        cloth = "8.3.134+forge",
        architectury = "5.14.84+forge",
      )
    "1.19.2" ->
      ForgeClassicNode(
        forgeVersion = "43.4.0",
        jei = "11.6.0.1024",
        jeiModule = "jei-1.19.2-forge",
        emi = "1.1.24+1.19.2+forge",
        rei = "9.2.784+forge",
        cloth = "8.3.134+forge",
        architectury = "6.6.92+forge",
      )
    "1.19.3" ->
      ForgeClassicNode(
        forgeVersion = "44.1.23",
        jei = "12.4.0.22",
        jeiModule = "jei-1.19.3-forge",
        emi = "1.1.22+1.19.3+forge",
        rei = "10.0.646+forge",
        cloth = "9.1.104+forge",
        architectury = "7.1.86+forge",
      )
    "1.19.4" ->
      ForgeClassicNode(
        forgeVersion = "45.4.5",
        jei = "13.1.0.19",
        jeiModule = "jei-1.19.4-forge",
        emi = "1.1.22+1.19.4+forge",
        rei = "11.1.769+forge",
        cloth = "10.1.135+forge",
        architectury = "8.2.91+forge",
      )
    "1.20.1" ->
      ForgeClassicNode(
        forgeVersion = "47.4.28",
        jei = "15.20.0.106",
        jeiModule = "jei-1.20.1-forge",
        emi = "1.1.24+1.20.1+forge",
        rei = "12.1.785+forge",
        cloth = "11.1.136+forge",
        architectury = "9.2.14+forge",
      )
    "1.20.4" ->
      ForgeClassicNode(
        forgeVersion = "49.2.13",
        jei = "17.3.1.5",
        jeiModule = "jei-1.20.4-forge",
        rei = "14.1.786+forge",
        cloth = "13.0.138+forge",
        architectury = "11.1.17+minecraftforge",
        moveResourcesToClasses = true,
        filterFreetype = true,
        disableEarlyWindow = true,
      )
    "1.21" ->
      ForgeClassicNode(
        toolchain = 21,
        forgeVersion = "51.0.33",
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-forge",
        jeiImplementation = true,
        moveResourcesToClasses = true,
        arm64Natives = false,
        disableConfigWatcher = true,
      )
    else -> error("no Forge 1.16.5-1.21 node for Minecraft $mcVersion")
  }

sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/forge/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/forge/mod/resources"))

// The shared sources come from the root tree, so the sibling projects are only
val commonOutput = files()
val platformApiOutput = files()
val fabricClasses = files()
// needed for the library dependencies they declare.

java { toolchain { languageVersion.set(JavaLanguageVersion.of(node.toolchain)) } }

extra["minecraft_version"] = mcVersion

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-forge-$mcVersion") }

// The compatible range the mod metadata declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  mcVersion.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else mcVersion
  }

unimined.minecraft {
  version(mcVersion)
  mappings { mojmap() }
  minecraftForge { loader(node.forgeVersion) }
  mods { modImplementation {} }
  defaultRemapJar = false
}

if (node.runJavaVersionProperty) {
  val runJavaVersion = providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(17)

  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .configureEach {
      (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
        JavaVersion.toVersion(runJavaVersion.get())
    }
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
  if (node.clothArchMaven) {
    maven("https://maven.shedaniel.me/") { content { includeGroup("me.shedaniel.cloth") } }
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
  }
}

tasks.processResources {
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  // Only 1.12.2 and earlier use mcmod.info; the guarded file is blank on 1.14+.
  exclude("mcmod.info")
  filesMatching("META-INF/mods.toml") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
      "minecraft_next" to mcNext,
    )
  }
}

dependencies {
  implementation("com.google.code.gson:gson:2.11.0")
  implementation("org.luaj:luaj-jse:3.0.1")

  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  // Direct, so it is definitely on this module's runtime classpath for the game-layer patch below:
  // unimined's Forge dev launch gives Forge's module classloader this module's classes and not the
  // libraries they link against, so a library needed during mod construction has to be put on the
  // game layer by hand. Without that, every Forge dev client died at construction with
  // `NoClassDefFoundError: org/luaj/vm2/Varargs` (crash reports from 2026-08 onwards).
  implementation("org.luaj:luaj-jse:3.0.1")
  implementation(files(commonOutput))
  implementation(files(platformApiOutput))
  if (node.jei != null) {
    if (node.jeiImplementation) {
      implementation("mezz.jei:${node.jeiModule}:${node.jei}") { isTransitive = false }
    } else {
      add("modImplementation", "mezz.jei:${node.jeiModule}:${node.jei}") { isTransitive = false }
    }
  }
  node.emi?.let {
    add("modImplementation", "maven.modrinth:emi:$it") { isTransitive = false }
  }
  node.rei?.let {
    add("modImplementation", "maven.modrinth:rei:$it") { isTransitive = false }
  }
  if (node.clothArchMaven) {
    node.cloth?.let {
      add("modImplementation", "me.shedaniel.cloth:cloth-config-forge:$it") { isTransitive = false }
    }
    node.architectury?.let {
      add("modImplementation", "dev.architectury:architectury-forge:$it") { isTransitive = false }
    }
  } else {
    node.cloth?.let {
      add("modImplementation", "maven.modrinth:cloth-config:$it") { isTransitive = false }
    }
    node.architectury?.let {
      add("modImplementation", "maven.modrinth:architectury-api:$it") { isTransitive = false }
    }
  }
}

tasks.shadowJar {
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  // Forge's mixin loader is started from this manifest attribute, not from mods.toml: it is what
  // tells FML to apply minecheck.mixins.json before the client constructs its window.
  manifest.attributes["MixinConfigs"] = "minecheck.mixins.json"
  exclude("com/mojang/brigadier/**")
  exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  exclude("net/minecraftforge/**")
  exclude("dev/emi/**")
  exclude("assets/emi/**")
  exclude("emi.mixins.json")
  exclude("emi-forge.mixins.json")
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

// The published jar has to be in the loader's *production* namespace. A Forge jar built against
// Mojang names loads fine in the Gradle plugin's dev runtime and dies on a real client's first tick
// with `NoSuchMethodError: 'Minecraft Minecraft.getInstance()'` (issue #23), because production
// Forge resolves members by SRG name. unimined's own remap task targets the plain `jar`, which this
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

if (node.moveResourcesToClasses) {
  tasks.named<org.gradle.language.jvm.tasks.ProcessResources>("processResources") {
    destinationDirectory.set(layout.buildDirectory.dir("classes/java/main"))
  }
}

// A Forge dev client loads this module as a directory on the classpath, and FML decides whether to
// apply minecheck.mixins.json from the mod's *filesystem* manifest — a classes directory carries
// none unless one of its resources does. With it missing the client starts normally with every
// mixin silently inert: the camera's idle body and Ctrl+scroll were dead that way, and a suite that
// only drives Lua still passed. Fail the build instead of the run.
val mixinConfigName = "minecheck.mixins.json"
val verifyMixinRegistration by
  tasks.registering {
    group = "verification"
    description = "Fails when a Forge dev client would start without $mixinConfigName applied."
    dependsOn(tasks.named("processResources"))
    val resourcesDir =
      layout.buildDirectory.dir(
        if (node.moveResourcesToClasses) "classes/java/main" else "resources/main"
      )
    val classesDir = layout.buildDirectory.dir("classes/java/main")
    doLast {
      val res = resourcesDir.get().asFile
      val manifest = res.resolve("META-INF/MANIFEST.MF")
      val fix =
        "Add `MixinConfigs: $mixinConfigName` to src/forge/mod/resources/META-INF/MANIFEST.MF " +
          "(the shipped jar declares the same attribute)."
      if (!manifest.isFile) {
        throw GradleException(
          "Forge dev run would load no mixin config: $manifest is missing. $fix"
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
          "Forge dev run would load no mixin config: $manifest declares MixinConfigs=$declared. $fix"
        )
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
  // Mojang's metadata has no Linux/aarch64 natives, so a local host launch adds the matching
  // LWJGL release's arm64 jars after the x64 entries. They never enter the published jar.
  val linuxArm64 =
    System.getProperty("os.name").lowercase().contains("linux") &&
      System.getProperty("os.arch").lowercase() in setOf("aarch64", "arm64")
  val arm64Natives =
    if (linuxArm64 && node.arm64Natives)
      rootProject
        .file(node.arm64Dir)
        .listFiles()
        ?.filter { it.isFile && it.name.endsWith(".jar") }
        ?.filter { !node.filterFreetype || !it.name.contains("freetype") }
        ?.sortedBy { it.name }
        ?.joinToString(File.pathSeparator) { it.absolutePath }
        .orEmpty()
    else ""
  val launchClasspath =
    if (arm64Natives.isEmpty()) task.classpath.asPath
    else if (node.filterX64Natives) {
      val withoutX64Natives =
        task.classpath.asPath
          .split(File.pathSeparator)
          .filterNot { it.contains("natives-linux.jar") }
          .joinToString(File.pathSeparator)
      arm64Natives + File.pathSeparator + withoutX64Natives
    } else task.classpath.asPath + File.pathSeparator + arm64Natives
  val jvmArgs =
    task.jvmArgs.orEmpty() +
      if (linuxArm64 && node.jvmArgsNativePath)
        listOf(
          "-Dorg.lwjgl.librarypath=" +
            rootProject.file("build/lwjgl-arm64/natives").absolutePath,
          "-Djava.library.path=" +
            rootProject.file("build/lwjgl-arm64/natives").absolutePath,
          "-DnativesDirectory=" +
            rootProject.file("build/lwjgl-arm64/natives").absolutePath
        )
      else emptyList()
  return linkedMapOf(
    "classpath" to launchClasspath,
    "javaExecutable" to task.javaLauncher.get().executablePath.asFile.absolutePath,
    "mainClass" to task.mainClass.get(),
    "args" to join(task.args.orEmpty()),
    "jvmArgs" to join(jvmArgs),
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
      "Minecheck: no Forge legacy classpath file at {} — LuaJ will not be on the game layer",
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

// After every project has configured (i.e. after unimined wrote the file), and again immediately
// before a dev run starts, so the patch belongs to the invocation that launches the game.
gradle.projectsEvaluated { patchGameLayerClasspath() }

/**
 * Turns off FML's config file watcher in the run's `config/fml.toml`.
 *
 * <p>Forge 1.21 never stops NightConfig's `FileWatcher`: the watcher's scheduled executor is a
 * non-daemon thread, so a dedicated server that ran `stop` saves every dimension and then sits in
 * the JVM for ever while the harness waits for the process to exit. The watcher only reloads a
 * config edited on disk mid-run, which no test does.
 */
fun disableConfigWatcher(runTask: JavaExec) {
  val configDir = (runTask.workingDir as File).resolve("config")
  configDir.mkdirs()
  val file = configDir.resolve("fml.toml")
  val lines = if (file.isFile) file.readLines().toMutableList() else mutableListOf()
  val key = "disableConfigWatcher"
  val index = lines.indexOfFirst { it.trimStart().startsWith(key) }
  if (index >= 0) {
    lines[index] = "$key = true"
  } else {
    lines.add("$key = true")
  }
  file.writeText(lines.joinToString("\n", postfix = "\n"))
  logger.lifecycle("Minecheck: turned off FML's config watcher in {}", file)
}

/**
 * Turns off Forge 1.20.4's early display in the run's `config/fml.toml`.
 *
 * <p>That version's early display thread reads `earlyWindowSquir` from FML's config while the main
 * thread is still writing the file, and on a busy runner the client wins the race and crashes with
 * a null `Boolean` before any mod starts. The splash screen is never needed by these headless runs.
 */
fun disableEarlyWindow(runTask: JavaExec) {
  val configDir = (runTask.workingDir as File).resolve("config")
  configDir.mkdirs()
  val file = configDir.resolve("fml.toml")
  val lines = if (file.isFile) file.readLines().toMutableList() else mutableListOf()
  val key = "earlyWindowControl"
  val index = lines.indexOfFirst { it.trimStart().startsWith(key) }
  if (index >= 0) {
    lines[index] = "$key = false"
  } else {
    lines.add("$key = false")
  }
  file.writeText(lines.joinToString("\n", postfix = "\n"))
  logger.lifecycle("Minecheck: turned off Forge's early display in {}", file)
}


tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    if (this is JavaExec) {
      val exec = this
      doFirst {
        patchGameLayerClasspath(exec)
        if (node.disableEarlyWindow) {
          disableEarlyWindow(exec)
        }
        if (node.disableConfigWatcher && exec.name == "runServer") {
          disableConfigWatcher(exec)
        }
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
    if (node.disableEarlyWindow) {
      disableEarlyWindow(client)
    }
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
    if (node.disableEarlyWindow) {
      disableEarlyWindow(server)
    }
    writeDescriptor(server, out.get().asFile)
    ensureGameLayerRuntimeDeps(server)
    if (node.disableConfigWatcher) {
      disableConfigWatcher(server)
    }
  }
}

// mods.toml declares the mod version; expand it from the project version so the metadata
// tracks the release rather than a hand-maintained literal.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("modVersion", project.version)
  filesMatching("META-INF/mods.toml") {
    expand("licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to mcVersion,
      "minecraft_next" to mcNext,
    )
  }
}
// The guarded sources live in the root tree; this node reads processed copies of them.
apply(from = rootProject.file("gradle/stonecutter-sources.gradle.kts"))
