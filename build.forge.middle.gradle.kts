import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import net.minecheck.gradle.LaunchDescriptor
import org.gradle.api.Project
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


/**
 * The Forge 1.14-1.16 nodes' shared script.
 *
 * The loaders stay separate and only the Minecraft version is switched, so there is one script
 * for every Forge line before 1.16.5; the loader version and the launch differences are one table.
 */
data class ForgeMiddleNode(
  val loader: String,
  val hasMixin: Boolean = true,
  val arm64Dir: String = "build/lwjgl-arm64-3.2.3",
  val filterX64Natives: Boolean = true,
)

val mcVersion = stonecutter.current.version
val node =
  when (mcVersion) {
    "1.14.4" ->
      ForgeMiddleNode(
        loader = "28.2.30",
        hasMixin = false,
        arm64Dir = "build/lwjgl-arm64",
        filterX64Natives = false,
      )
    "1.15.2" -> ForgeMiddleNode(loader = "31.2.57")
    "1.16.4" -> ForgeMiddleNode(loader = "35.1.37")
    else -> error("no Forge 1.14-1.16 node for Minecraft $mcVersion")
  }

sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/forge/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/forge/mod/resources"))

val commonOutput = files()
val platformApiOutput = files()
val fabricClasses = files()

java { toolchain { languageVersion.set(JavaLanguageVersion.of(17)) } }

extra["minecraft_version"] = mcVersion

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-forge-$mcVersion") }

// The compatible range `mods.toml` declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  mcVersion.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else mcVersion
  }

unimined.minecraft {
  version(mcVersion)
  mappings { mojmap() }
  minecraftForge { loader(node.loader) }
  mods { modImplementation {} }
  defaultRemapJar = false
}

// Forge 31 (1.15.2) runs on Java 8 and only Java 8. Two independent reasons: its Mixin is 0.8.2
// (compatibility levels stop at JAVA_11, and this line's mixin config asks for JAVA_8), and its
// ModLauncher calls sun.security.util.ManifestEntryVerifier(Manifest), a constructor that later
// JDK 8 builds no longer have. The repo compiles at 17, so this line's bytecode is downgraded to
// class file 52 (root build.gradle.kts, `minecheck.downgradeTo`) and the runs use a pinned JDK 8
// build rather than whichever one happens to be installed.
val runJavaVersion = providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(8)

tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
      JavaVersion.toVersion(runJavaVersion.get())
  }

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
  maven("https://maven.shedaniel.me/") { content { includeGroup("me.shedaniel.cloth") } }
  maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
}

tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", mcVersion)
  inputs.property("modVersion", project.version)
  // Only 1.15.2+ has Mixin; the guarded metadata files emit nothing on 1.14.4.
  exclude("mcmod.info")
  if (!node.hasMixin) {
    exclude("META-INF/MANIFEST.MF")
    exclude("minecheck.mixins.json")
  }
  filesMatching("META-INF/mods.toml") {
    expand("licence" to providers.gradleProperty("licence").get(),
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
}

tasks.shadowJar {
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  // Forge's mixin loader is started from this manifest attribute, not from mods.toml: it is what
  // tells FML to apply minecheck.mixins.json before the client constructs its window.
  if (node.hasMixin) {
    manifest.attributes["MixinConfigs"] = "minecheck.mixins.json"
  }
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

// The published jar has to be in the loader's *production* namespace, or it dies in a production
// instance (issue #23). unimined's own remap targets the plain `jar`, which this module disables
// because the shadowJar is the mod, so the remap is registered against the shadow jar instead:
// shadow (-deobf) -> remap -> the jar a launcher gets.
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

// A Forge dev client loads this module as a directory on the classpath, and FML decides whether to
// apply minecheck.mixins.json from the mod's *filesystem* manifest — a classes directory carries
// none unless one of its resources does. With it missing the client starts normally with every
// mixin silently inert: the camera's idle body and Ctrl+scroll were dead that way, and a suite that
// only drives Lua still passed. Fail the build instead of the run.
if (node.hasMixin) {
  val mixinConfigName = "minecheck.mixins.json"
  val verifyMixinRegistration by
    tasks.registering {
      group = "verification"
      description = "Fails when a Forge dev client would start without $mixinConfigName applied."
      dependsOn(tasks.named("processResources"))
      val resourcesDir = layout.buildDirectory.dir("resources/main")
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

// This line's game runtime is Java 8; the 3.x branch declared that in its own
// gradle.properties, which the single tree does not have per node.
val downgradeTo: Int? = 8
extra["minecheck.downgradeTo"] = downgradeTo

val downgradedModuleProjects = listOf(project)

fun downgradedRuntimeDir(owner: Project): File =
  owner.layout.buildDirectory.dir("minecheck/java" + downgradeTo!!).get().asFile

/**
 * Maps a runtime-classpath entry onto its downgraded replacement: each project's compiled classes
 * and processed resources become that module's downgraded runtime directory, and the two project
 * jars are dropped because that directory replaces them. Everything else (Minecraft, Forge, LuaJ)
 * is already loadable on Java 8 and is left alone. Returns null for an entry to drop.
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

/**
 * Points unimined's MOD_CLASSES at the downgraded directories. It is rewritten when the descriptor
 * is written, not at configuration time, because unimined only puts MOD_CLASSES on the run task
 * later; Forge loads the mod from these paths rather than from the classpath.
 */
fun rewriteModClasses(key: String, value: String): String {
  if (key != "MOD_CLASSES" || downgradeTo == null) return value
  return value.split(File.pathSeparator).joinToString(File.pathSeparator) { entry ->
    val parts = entry.split("%%", limit = 2)
    if (parts.size != 2) entry
    else "${parts[0]}%%${mapToDowngraded(File(parts[1]))?.absolutePath ?: parts[1]}"
  }
}

// The run JDK is pinned rather than taken from whichever Java 8 the machine or CI happens to have:
// Forge 35 ships ModLauncher 8.0.9, which calls sun.security.util.ManifestEntryVerifier(Manifest);
// later JDK 8 builds no longer have that constructor, so the pin stays on AdoptOpenJDK 8u292 — the
// predecessor of Temurin's Java 8 builds and the newest 8u292 archive every platform published.
data class PinnedJdkArchive(val url: String, val sha256: String)

val pinnedJdkVersion = "8.0.292"

val pinnedJdkArchives =
  mapOf(
    ("linux" to "x86_64") to
      PinnedJdkArchive(
        "https://github.com/AdoptOpenJDK/openjdk8-binaries/releases/download/jdk8u292-b10/OpenJDK8U-jdk_x64_linux_hotspot_8u292b10.tar.gz",
        "0949505fcf42a1765558048451bb2a22e84b3635b1a31dd6191780eeccaa4ada",
      ),
    ("macos" to "x86_64") to
      PinnedJdkArchive(
        "https://github.com/AdoptOpenJDK/openjdk8-binaries/releases/download/jdk8u292-b10/OpenJDK8U-jdk_x64_mac_hotspot_8u292b10.tar.gz",
        "5646fbe9e4138c902c910bb7014d41463976598097ad03919e4848634c7e8007",
      ),
    // Neither Temurin nor AdoptOpenJDK publishes a macOS/aarch64 Java 8 build; keep the
    // Zulu 8u292 archive for this platform only.
    ("macos" to "aarch64") to
      PinnedJdkArchive(
        "https://cdn.azul.com/zulu/bin/zulu8.54.0.21-ca-jdk8.0.292-macosx_aarch64.tar.gz",
        "2cf0af3118dd4b6244724308b190587804a76ad7919b6da5c377392a1d4f8817",
      ),
    ("windows" to "x86_64") to
      PinnedJdkArchive(
        "https://github.com/AdoptOpenJDK/openjdk8-binaries/releases/download/jdk8u292-b10/OpenJDK8U-jdk_x64_windows_hotspot_8u292b10.zip",
        "2405e11f9f3603e506cf7ab01fcb67a3e3a1cf3e7858e14d629a72c9a24c6c42",
      ),
  )

fun pinnedJdkOs(): String =
  when {
    org.gradle.internal.os.OperatingSystem.current().isLinux -> "linux"
    org.gradle.internal.os.OperatingSystem.current().isMacOsX -> "macos"
    org.gradle.internal.os.OperatingSystem.current().isWindows -> "windows"
    else -> throw GradleException("Minecheck: unknown platform for the pinned JDK")
  }

fun pinnedJdkArch(): String =
  when (val arch = System.getProperty("os.arch")) {
    "aarch64",
    "arm64" -> "aarch64"
    "x86_64",
    "amd64" -> "x86_64"
    else -> throw GradleException("Minecheck: no pinned JDK $pinnedJdkVersion for $arch")
  }

// Lazy: a host without this build must still be able to configure the tree and run the
// nodes that do not need it; the failure belongs to the run that actually wants this JDK,
// not to every build.
val pinnedJdkArchive: PinnedJdkArchive by lazy {
  pinnedJdkArchives[pinnedJdkOs() to pinnedJdkArch()]
    ?: throw GradleException(
      "Minecheck: no pinned JDK $pinnedJdkVersion archive for ${pinnedJdkOs()}/${pinnedJdkArch()}; " +
        "add one to pinnedJdkArchives."
    )
}

val pinnedJdkDir = layout.buildDirectory.dir("jdk/$pinnedJdkVersion")

val pinnedJdkJavaFile =
  pinnedJdkDir
    .get()
    .file(
      if (org.gradle.internal.os.OperatingSystem.current().isWindows) "bin/java.exe" else "bin/java"
    )
    .asFile

val localJdk8Override =
  providers
    .gradleProperty("minecheck.jdk8")
    .orElse(providers.environmentVariable("MINECHECK_JDK8"))

fun resolveJdk8Java(path: String): File {
  val root = file(path)
  val candidate =
    if (root.isDirectory)
      File(
        root,
        if (org.gradle.internal.os.OperatingSystem.current().isWindows) "bin/java.exe"
        else "bin/java",
      )
    else root
  if (!candidate.isFile) {
    throw GradleException(
      "Minecheck: JDK 8 override '$path' does not name a java executable (looked for $candidate)"
    )
  }
  return candidate
}

val overrideJdk8JavaFile: File? =
  localJdk8Override.orNull?.takeIf { it.isNotBlank() }?.let(::resolveJdk8Java)

val runJdkJavaFile: File = overrideJdk8JavaFile ?: pinnedJdkJavaFile

fun jdk8Version(java: File): String? {
  val release = File(java.parentFile?.parentFile, "release")
  if (release.isFile) {
    Regex("JAVA_VERSION=\"([^\"]+)\"")
      .find(release.readText())
      ?.groupValues
      ?.get(1)
      ?.let {
        return it
      }
  }
  return try {
    val process = ProcessBuilder(java.absolutePath, "-version").redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().use { it.readText() }
    process.waitFor()
    Regex("version \"([^\"]+)\"").find(output)?.groupValues?.get(1)
  } catch (e: Exception) {
    null
  }
}

if (overrideJdk8JavaFile != null) {
  val version = jdk8Version(overrideJdk8JavaFile)
  if (version == null || !version.startsWith("1.8.0_292")) {
    logger.warn(
      "Minecheck: JDK 8 override $overrideJdk8JavaFile reports Java ${version ?: "unknown"}; " +
        "this Forge node uses ModLauncher 8.0.9, which needs an 8u292 build " +
        "(ManifestEntryVerifier(Manifest))."
    )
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
        .file(node.arm64Dir)
        .listFiles()
        ?.filter { it.isFile && it.name.endsWith(".jar") }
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
  return linkedMapOf(
    "classpath" to launchClasspath,
    "javaExecutable" to
      (overrideJdk8JavaFile?.absolutePath
        ?: pinnedJdkJavaFile.takeIf { it.isFile }?.absolutePath
        ?: task.javaLauncher.get().executablePath.asFile.absolutePath),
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
        task.environment.mapValues { (k, v) ->
          rewriteModClasses(k, resolvePlaceholders(v?.toString() ?: "", props))
        }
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

tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    if (this is JavaExec) {
      val exec = this
      doFirst { patchGameLayerClasspath(exec) }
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
    installPinnedJdk,
    "downgradedRuntime",
    "downgradedRuntime",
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
  dependsOn(
    installPinnedJdk,
    "downgradedRuntime",
    "downgradedRuntime",
    tasks.named("classes"),
    configurations.runtimeClasspath,
  )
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

// --- Java 8 runtime wiring (gradle.properties: minecheck.downgradeTo) -------------------------
// The mod is compiled at 17 and downgraded to class file 52 in root build.gradle.kts. Both the dev
// runs and the shadow jar have to read that downgraded output instead of the raw compile output: a
// Java 8 JVM cannot load class file 61 at all, and Mixin 0.8.2 cannot prepare a mixin class above
// its compatibility level.
if (downgradeTo != null) {
  // The shipped jar is the shadow jar, so its input is the downgraded output rather than the 17
  // classes: `assemble`, the release assets and the remap then all carry Java 8 bytecode without a
  // second pass over a finished jar.
  // shadow copies `configurations` and asks each for its resolved artifacts, so the downgraded
  // inputs are declared as one: the runtime classpath minus the project outputs, plus the
  // downgraded directories that replace them.
  val downgradedRuntimeInput =
    configurations.create("downgradedRuntimeInput") {
      isCanBeConsumed = false
      isCanBeResolved = true
    }
  dependencies.add(
    downgradedRuntimeInput.name,
    files(
      downgradedModuleProjects.map { downgradedRuntimeDir(it) } +
        project.configurations.runtimeClasspath.get().files.filter { mapToDowngraded(it) === it }
    ),
  )

  tasks.shadowJar {
    dependsOn(
      "downgradedRuntime",
      "downgradedRuntime",
    )
    configurations = listOf(downgradedRuntimeInput)
  }

  // The dev runs (and the descriptors the lifecycle tests launch from) get the same treatment:
  // their classpath and unimined's MOD_CLASSES both point at the downgraded directories.
  gradle.projectsEvaluated {
    tasks
      .matching { it.name == "runClient" || it.name == "runServer" }
      .configureEach {
        if (this is JavaExec) {
          dependsOn(
            "downgradedRuntime",
            "downgradedRuntime",
          )
          classpath = files(classpath.files.mapNotNull { mapToDowngraded(it) })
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

// The pinned JDK is downloaded once and checksum-verified; every later run reuses it.
val installPinnedJdk by
  tasks.registering {
    group = "minecheck"
    description = "Downloads and verifies the JDK $pinnedJdkVersion the Forge runs launch with"
    onlyIf { overrideJdk8JavaFile == null }
    outputs.dir(pinnedJdkDir)
    doLast {
      val dir = pinnedJdkDir.get().asFile
      if (pinnedJdkJavaFile.isFile) return@doLast
      val archive =
        layout.buildDirectory
          .file("jdk/${pinnedJdkArchive.url.substringAfterLast('/')}")
          .get()
          .asFile
      archive.parentFile.mkdirs()
      if (!archive.isFile) {
        URI(pinnedJdkArchive.url).toURL().openStream().use { input ->
          archive.outputStream().use { input.copyTo(it) }
        }
      }
      val actual =
        MessageDigest.getInstance("SHA-256").digest(archive.readBytes()).joinToString("") {
          "%02x".format(it)
        }
      if (actual != pinnedJdkArchive.sha256) {
        archive.delete()
        throw GradleException("Minecheck: pinned JDK checksum mismatch: got $actual")
      }
      dir.mkdirs()
      if (archive.name.endsWith(".zip")) {
        // The Windows archive carries a single top-level directory; the others are tarred with
        // --strip-components=1 and land straight in dir.
        val staging = layout.buildDirectory.dir("jdk/.extract-$pinnedJdkVersion").get().asFile
        staging.deleteRecursively()
        staging.mkdirs()
        copy {
          from(zipTree(archive))
          into(staging)
        }
        val root =
          staging.listFiles()?.singleOrNull()
            ?: throw GradleException("Minecheck: unexpected layout in $archive")
        copy {
          from(root)
          into(dir)
        }
        staging.deleteRecursively()
      } else {
        val tar =
          ProcessBuilder(
              "tar",
              "xzf",
              archive.absolutePath,
              "-C",
              dir.absolutePath,
              "--strip-components=1",
            )
            .inheritIO()
            .start()
        tar.waitFor()
        if (tar.exitValue() != 0) {
          throw GradleException(
            "Minecheck: extracting the pinned JDK failed (tar ${tar.exitValue()})"
          )
        }
      }
      if (!pinnedJdkJavaFile.isFile) {
        throw GradleException(
          "Minecheck: pinned JDK has no ${pinnedJdkJavaFile.name} at $pinnedJdkJavaFile"
        )
      }
    }
  }

gradle.projectsEvaluated {
  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .configureEach {
      if (this is JavaExec) {
        dependsOn(installPinnedJdk)
        doFirst { setExecutable(runJdkJavaFile.absolutePath) }
      }
    }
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
