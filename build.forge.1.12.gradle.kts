import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.net.URI
import java.security.MessageDigest
import java.util.jar.Attributes
import java.util.jar.Manifest
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import net.minecheck.gradle.LaunchDescriptor
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withGroovyBuilder
import java.net.URLClassLoader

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
  rootProject.layout.projectDirectory.dir("src/forge/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/forge/mod/resources"))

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
base { archivesName.set("MineCheck-forge-$mcVersion") }

// The compatible range `mods.toml` declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  mcVersion.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else mcVersion
  }

unimined.minecraft {
  version(mcVersion)
  // No Mojang mappings this far back: 1.12 is mapped by MCP, and stable_39 is the last stable
  // release for it (the 1.12 artifact, which FG 2.x asks for with the game version suffixed).
  // Forge resolves its production members by SRG name, so the remapped jar is still checked by
  // `checkProductionJars`.
  mappings { mcp("stable", "39-1.12") }
  // 14.21.1.2443 is the last 1.12 Forge build, and the one a user on this version installs.
  minecraftForge {
    loader("14.21.1.2443")
    // FML 1.12 installs its security manager in the tweaker's constructor and rejects any later
    // `System.setSecurityManager`. The merged jar's manifest names the client tweaker too, so a
    // server launch builds one twice and dies before the game starts ("Cannot replace the FML
    // security manager"). 1.12.2's FML dedupes them, so the sibling line never needed this;
    // unimined's FG3 path ships juuxel's unprotect agent for the same reason, its FG2 path does
    // not, and this line asks for it explicitly.
    unprotectRuntime = true
  }
  mods { modImplementation {} }
  defaultRemapJar = false
}

// Forge on 1.12 is Java 8 and only Java 8, and it predates ModLauncher entirely: it loads mods
// through FML. The repo compiles at 17, so this line's bytecode is downgraded to class file 52
// (root build.gradle.kts, `minecheck.downgradeTo`) and the runs use a pinned JDK 8 build rather
// than whichever one happens to be installed. The line also has no Mixin at all — Mixin only
// reaches Forge with 1.15 — so its client hooks are native Forge events.
val runJavaVersion = providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(8)

tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
      JavaVersion.toVersion(runJavaVersion.get())
  }

// 1.12 runs on LWJGL 2, whose native libraries are not put on the run classpath by default: the
// client died with "no lwjgl64 in java.library.path" before it could open a window. Extract them
// from the published natives artefact and point the client's library path at the directory.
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
        into(target)
      }
    }
  }

// The lifecycle tests launch from a descriptor written by `devHelperClientLaunch`, which reads
// `runClient` and never executes it, so `runClient`'s own dependencies never run there. Wiring the
// extraction here as well means the directory exists in both launch paths.
gradle.projectsEvaluated {
  tasks
    .matching { it.name == "runClient" }
    .configureEach {
      if (this is JavaExec) {
        dependsOn(extractLwjgl2Natives)
        jvmArgs("-Djava.library.path=" + lwjgl2NativeDir.get().asFile.absolutePath)
      }
    }
}

repositories {
  // The Legacy Fabric build of LWJGL 2 (the one that carries arm64 natives) is published here.
  maven("https://maven.legacyfabric.net")
  // LWJGL 2's natives are published by Mojang, not on Central.
  maven("https://libraries.minecraft.net/") { content { includeGroup("org.lwjgl.lwjgl") } }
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
  // 1.12.2's FML reads mcmod.info, not mods.toml; the version and game version are stamped in
  // from the same single source (`gradle.properties` and the project version).
  // Only mcmod.info and pack.mcmeta are active this far back; the guarded metadata files emit
  // nothing for these lines.
  exclude("META-INF/MANIFEST.MF")
  exclude("META-INF/mods.toml")
  exclude("minecheck.mixins.json")
  filesMatching("mcmod.info") {
    expand("licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(), "minecraft_version" to mcVersion)
  }
}


dependencies {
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
 * The jar that replaces a downgraded class directory on a launch classpath, or null for an entry
 * that is not one of those directories.
 *
 * <p>FML 1.12.2 walks the launch classpath looking for coremods and opens every entry with {@code
 * new ZipFile}; handed a directory it throws {@code FileNotFoundException: ... (Is a directory)} on
 * every launch. The directories stay on MOD_CLASSES — Forge loads the mod from them — but the
 * classpath carries a jar of the same classes, which FML can read.
 *
 * <p>The jar holds the classes because the launch classloader must be able to see them (mixins and
 * coremod hooks resolve mod types from it), which is also why a stale jar is worse than useless: it
 * shadows the directories. The task that writes it therefore always reruns.
 */
fun downgradedJarFor(entry: File): File? {
  if (downgradeTo == null) return null
  val owner =
    downgradedModuleProjects.firstOrNull { downgradedRuntimeDir(it) == entry } ?: return null
  return layout.buildDirectory.file("minecheck/java8-jars/${owner.name}-java8.jar").get().asFile
}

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
// This Forge line predates ModLauncher, so the pin is Eclipse Temurin's latest Java 8 (8u514).
data class PinnedJdkArchive(val url: String, val sha256: String)

val pinnedJdkVersion = "8.0.514"

val pinnedJdkArchives =
  mapOf(
    ("linux" to "x86_64") to
      PinnedJdkArchive(
        "https://github.com/adoptium/temurin8-binaries/releases/download/jdk8u514-b01/OpenJDK8U-jdk_x64_linux_hotspot_8u514b01.tar.gz",
        "27eda854481d20806d918b30cdd417c6bed4fd15882e24f3595dc8ae7fb5d095",
      ),
    ("macos" to "x86_64") to
      PinnedJdkArchive(
        "https://github.com/adoptium/temurin8-binaries/releases/download/jdk8u514-b01/OpenJDK8U-jdk_x64_mac_hotspot_8u514b01.tar.gz",
        "c365dded7ceab54c69de6834ba59ff9405c21731770bd929c19b82106e72c7fd",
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
        "https://github.com/adoptium/temurin8-binaries/releases/download/jdk8u514-b01/OpenJDK8U-jdk_x64_windows_hotspot_8u514b01.zip",
        "c26f8d03fdebd096851fd1affedf1bffea065073931caa898ea4af64d06e8a47",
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
  return linkedMapOf(
    "classpath" to
      task.classpath.files.joinToString(File.pathSeparator) { entry ->
        (downgradedJarFor(entry)?.takeIf { it.isFile } ?: entry).absolutePath
      },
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

// --- the server's copy of the dev game jar ------------------------------------------------------
// The 1.12 dev runs use unimined's FG2 merge of the Forge server jar and Minecraft, and it inherits
// that jar's `TweakClass: FMLTweaker`. FML 1.12's CoreModManager scans `java.class.path` for tweak
// classes and launches every one it finds, so the dedicated server builds FMLTweaker (from the
// merged jar) beside the FMLServerTweaker the launch asks for, and the second constructor dies with
// "Cannot replace the FML security manager". The client wants FMLTweaker and is unaffected; the
// server runs against a copy of the jar with just that attribute dropped.
val serverGameDir = layout.buildDirectory.dir("minecheck/server-games")

/** Whether [jar]'s manifest declares a tweak class, i.e. FML would launch it from the classpath. */
fun declaresTweakClass(jar: File): Boolean {
  if (!jar.isFile || !jar.name.endsWith(".jar")) return false
  return try {
    ZipFile(jar).use { zip ->
      val entry = zip.getEntry("META-INF/MANIFEST.MF") ?: return@use false
      Manifest(zip.getInputStream(entry)).mainAttributes.getValue("TweakClass") != null
    }
  } catch (e: IOException) {
    false
  }
}

fun copyWithoutTweakClass(source: File, target: File) {
  ZipFile(source).use { zip ->
    ZipOutputStream(target.outputStream().buffered()).use { out ->
      for (entry in zip.entries()) {
        val data: ByteArray
        if (entry.name == "META-INF/MANIFEST.MF") {
          val manifest = Manifest(zip.getInputStream(entry))
          manifest.mainAttributes.remove(Attributes.Name("TweakClass"))
          val buffer = ByteArrayOutputStream()
          manifest.write(buffer)
          data = buffer.toByteArray()
        } else {
          data = zip.getInputStream(entry).use { stream -> stream.readBytes() }
        }
        out.putNextEntry(ZipEntry(entry.name))
        out.write(data)
        out.closeEntry()
      }
    }
  }
}

/**
 * The server's stand-in for [entry] when the game jar declares a tweak class.
 *
 * <p>The copy is written here rather than only by [prepareServerGameJars]: the launch descriptor
 * is built from the patched classpath at configuration time, so the jar has to exist by then or
 * the server starts with a classpath entry that is not there ("ClassNotFoundException:
 * FMLServerTweaker"). The task still keeps the directory in the build's output bookkeeping.
 */
fun serverGameJarFor(entry: File): File {
  if (!declaresTweakClass(entry)) return entry
  val target = File(serverGameDir.get().asFile, entry.name)
  if (!target.isFile) {
    target.parentFile.mkdirs()
    copyWithoutTweakClass(entry, target)
  }
  return target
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
    extractLwjgl2Natives,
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
// Java 8 JVM cannot load class file 61 at all.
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

  val downgradedJarDir = layout.buildDirectory.dir("minecheck/java8-jars")

  val packageDowngradedRuntime by
    tasks.registering {
      group = "minecheck"
      description = "Packages the downgraded class directories so FML can scan them as jars"
      dependsOn(
        "downgradedRuntime",
        "downgradedRuntime",
      )
      outputs.dir(downgradedJarDir)
      // Always repackage. The task declares no inputs (its content comes from other projects'
      // outputs), so Gradle judged it up to date while the directories underneath had been rebuilt
      // — and the stale jars sat on the launch classpath, where parent-first delegation made the
      // game load yesterday's mod classes instead of the directories on MOD_CLASSES.
      outputs.upToDateWhen { false }
      doLast {
        val out = downgradedJarDir.get().asFile
        out.mkdirs()
        for (owner in downgradedModuleProjects) {
          val dir = downgradedRuntimeDir(owner)
          val jar = File(out, owner.name + "-java8.jar")
          jar.delete()
          ant.withGroovyBuilder { "zip"("destfile" to jar, "basedir" to dir) }
        }
      }
    }

  // The descriptors are written from the run tasks without executing them, so the jar packaging
  // has to be a dependency of the descriptor tasks too.
  tasks
    .matching { it.name == "devHelperClientLaunch" || it.name == "devHelperServerLaunch" }
    .configureEach { dependsOn(packageDowngradedRuntime) }

  // The dev runs (and the descriptors the lifecycle tests launch from) get the same treatment:
  // their classpath and unimined's MOD_CLASSES both point at the downgraded directories.
  gradle.projectsEvaluated {
    tasks
      .matching { it.name == "runClient" || it.name == "runServer" }
      .configureEach {
        if (this is JavaExec) {
          dependsOn(
            packageDowngradedRuntime,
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

// Which jars the patch copies is only known once `runServer` exists, so the list is filled when the
// task is realized and the copy task reads it then.
val serverGameJarSources = mutableListOf<File>()

val prepareServerGameJars =
  tasks.register("prepareServerGameJars") {
    group = "minecheck"
    description = "Copies the dev game jars the server must not read a tweak class from"
    inputs.files(providers.provider { serverGameJarSources })
    outputs.dir(serverGameDir)
    // The list is only filled when `runServer` is realized, which can happen after Gradle has
    // already decided this task is up to date on an empty input list. The copy is then never
    // written, the server's classpath still names the missing jar, and the launch dies with
    // "ClassNotFoundException: FMLServerTweaker". Re-run every time and copy what the list holds
    // by then.
    outputs.upToDateWhen { false }
    doLast {
      val out = serverGameDir.get().asFile
      out.mkdirs()
      for (jar in serverGameJarSources) {
        copyWithoutTweakClass(jar, File(out, jar.name))
      }
    }
  }

// Runs after the downgrade mapping above, so it only ever swaps the game jar itself. The wiring is
// lazy on purpose: realizing `runServer` from a `projectsEvaluated` listener makes unimined resolve
// its configurations while no project holds the lock, which Gradle 9 refuses with "Resolution of
// the configuration ':1.12-forge:detachedConfiguration3' was attempted without an exclusive lock".
// `configure` runs when the task is realized for the graph instead, where resolving is expected.
gradle.projectsEvaluated {
  tasks.named("runServer", JavaExec::class.java).configure {
    val entries = classpath.files.toList()
    val mapped = entries.map { serverGameJarFor(it) }
    val sources = entries.filterIndexed { index, entry -> mapped[index] != entry }
    classpath = files(mapped)
    if (sources.isEmpty()) return@configure
    serverGameJarSources.clear()
    serverGameJarSources += sources
    dependsOn(prepareServerGameJars)
  }
}

// The descriptor the lifecycle tests launch from never executes `runServer`, so it needs the patched
// jars as a dependency of its own.
tasks.configureEach {
  if (name == "devHelperServerLaunch") dependsOn(prepareServerGameJars)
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
