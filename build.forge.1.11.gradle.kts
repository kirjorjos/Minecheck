import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.jar.Attributes
import java.util.jar.JarFile
import java.util.jar.Manifest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import net.minecheck.gradle.LaunchDescriptor
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withGroovyBuilder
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
  // No Mojang mappings this far back: 1.11 is mapped by MCP, and stable_32 is its newest mapping
  // set. FG 2.x suffixes the mapping version with the game version, so the artifact is
  // `mcp_stable:32-1.11`; without the suffix nothing publishes that coordinate. Forge resolves
  // its production members by SRG name, so the remapped jar is still checked by
  // `checkProductionJars`.
  mappings { mcp("stable", "32-1.11") }
  // 13.19.1.2199 is the latest 1.11 build and publishes its universal, userdev and installer
  // jars; the promotions file's recommended build is the older 13.19.1.2189.
  minecraftForge { loader("13.19.1.2199") }
  mods { modImplementation {} }
  defaultRemapJar = false
}

// Forge on 1.11 is Java 8 and only Java 8, and it predates ModLauncher entirely: it loads mods
// through FML. The repo compiles at 17, so this line's bytecode is downgraded to class file 52
// (root build.gradle.kts, `minecheck.downgradeTo`) and the runs use a pinned JDK 8 build rather
// than whichever one happens to be installed. The line also has no Mixin at all — Mixin only
// reaches Forge with 1.15 — so its client hooks are native Forge events.
val runJavaVersion = providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(8)

// The runs launch through the toolchain, not through a hand-set `executable`: Gradle rejects a
// task that carries both, and unimined sets the launcher from `javaVersion`. 1.11 predates
// ModLauncher, so any Java 8 works here (the pinned build is for the ModLauncher-era lines).
tasks
  .matching { it.name == "runClient" || it.name == "runServer" }
  .configureEach {
    (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
      JavaVersion.toVersion(runJavaVersion.get())
  }

// 1.11 runs on LWJGL 2, whose native libraries are not put on the run classpath by default: the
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

// Staged under the names the JVM loads, not the platform-suffixed file names the release uses. LWJGL
// 2 appends `64` to that name on a 64-bit JVM (`System.loadLibrary("lwjgl64")`), so a 64-bit host
// needs `liblwjgl64.so`; staging `liblwjgl.so` there is exactly the "no lwjgl64 in java.library.path"
// this block was added for.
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
      // The 32-bit architectures the archive carries take the bare name; every other one takes the
      // `64` suffix LWJGL 2 asks for.
      val nativeSuffix = if (arch.get() in setOf("i386", "armhf", "armel")) "" else "64"
      project.copy {
        from(zipTree(natives.singleFile)) {
          include("liblwjgl-linux-" + arch.get() + ".so")
          rename { "liblwjgl$nativeSuffix.so" }
        }
        from(zipTree(natives.singleFile)) {
          include("libopenal-" + arch.get() + ".so")
          rename { "libopenal$nativeSuffix.so" }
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
        val run = this
        // At execution, not configuration: unimined fills the run's library path later in the build.
        doFirst { run.setJvmArgs(mergedLwjgl2JvmArgs(run)) }
      }
    }
}

/**
 * The run's JVM arguments with the staged LWJGL 2 natives merged into `java.library.path`.
 *
 * <p>A second `-Djava.library.path` does not add a directory: the JVM keeps the last one. Appending
 * one therefore dropped unimined's own `run/client/natives` instead of joining it, so the game asked
 * for `lwjgl64` in a path that never held it. The staged natives come first so the 64-bit Legacy
 * Fabric build wins over the nightly's 32-bit one, and a task unimined gave no library path (the
 * dedicated server) is left exactly as configured.
 */
fun mergedLwjgl2JvmArgs(task: JavaExec): List<String> {
  val ours = lwjgl2NativeDir.get().asFile.absolutePath
  val args = task.jvmArgs
  val existing =
    args
      .filter { it.startsWith("-Djava.library.path=") }
      .flatMap { it.removePrefix("-Djava.library.path=").split(File.pathSeparator) }
      .filter { it.isNotBlank() }
  if (existing.isEmpty()) return args
  val merged = (listOf(ours) + existing).distinct()
  return args.filterNot { it.startsWith("-Djava.library.path=") } +
    ("-Djava.library.path=" + merged.joinToString(File.pathSeparator))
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

// --- Forge jar manifest --------------------------------------------------------------------
/**
 * The merged Forge jar keeps the `TweakClass` attribute of the published distribution's manifest,
 * and FML adds every jar's declared tweak class to the launch on top of the one unimined passes. On
 * a dedicated server that builds FMLTweaker twice — FMLServerTweaker is a subclass, so its
 * constructor already installed the FML security manager — and the second install is refused with
 * "Cannot replace the FML security manager". The attribute is dropped from a copy of the jar, and
 * the runs use that copy in its place.
 */
val strippedForgeJar = layout.buildDirectory.file("minecheck/forge/forge-run.jar")

/**
 * The Forge jar whose manifest is copied. Taken from unimined's cache: task configuration order
 * decides whether a run task's classpath already holds the jar by the time this runs, and the cache
 * lookup keeps the copy independent of that order. The run classpaths are the fallback, for a cache
 * layout that moved.
 */
fun forgeJarSource(): File {
  fileTree(gradle.gradleUserHomeDir.resolve("caches/unimined")) {
      include("**/forge-$mcVersion-*-mcp-at.jar")
    }
    .files
    .maxByOrNull { it.lastModified() }
    ?.let {
      return it
    }
  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .filterIsInstance<JavaExec>()
    .forEach { run ->
      run.classpath.files
        .firstOrNull { it.name.endsWith("-mcp-at.jar") }
        ?.let {
          return it
        }
    }
  throw GradleException("Minecheck: no Forge jar to copy the TweakClass out of")
}

/**
 * Swaps the Forge jar for the copy without `TweakClass`, so the launch keeps one Forge classpath
 * entry and one tweak class.
 */
fun useStrippedForgeJar(run: JavaExec) {
  val entries = run.classpath.files
  if (entries.none { it.name.endsWith("-mcp-at.jar") }) return
  val stripped = strippedForgeJar.get().asFile
  run.classpath =
    files(entries.map { entry -> if (entry.name.endsWith("-mcp-at.jar")) stripped else entry })
}

val stripForgeTweakClass by
  tasks.registering {
    group = "minecheck"
    description = "Drops the Forge jar's TweakClass attribute so FML builds one tweaker"
    // Always repack: the jar is a copy of a cache artefact, and the task has to follow whatever
    // version that artefact is. A stale copy is a launch that silently loads the unpatched
    // manifest again.
    outputs.file(strippedForgeJar)
    outputs.upToDateWhen { false }
    doLast {
      val from = forgeJarSource()
      val target = strippedForgeJar.get().asFile
      target.parentFile.mkdirs()
      JarFile(from).use { jar ->
        val manifest = Manifest(jar.manifest)
        manifest.mainAttributes.remove(Attributes.Name("TweakClass"))
        ZipOutputStream(target.outputStream()).use { out ->
          out.putNextEntry(ZipEntry("META-INF/MANIFEST.MF"))
          manifest.write(out)
          out.closeEntry()
          for (entry in jar.entries()) {
            if (entry.isDirectory || entry.name.equals("META-INF/MANIFEST.MF", ignoreCase = true)) {
              continue
            }
            out.putNextEntry(ZipEntry(entry.name))
            jar.getInputStream(entry).use { it.copyTo(out) }
            out.closeEntry()
          }
        }
      }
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
    // This platform takes the same Temurin 8u514 build.
    ("linux" to "aarch64") to
      PinnedJdkArchive(
        "https://github.com/adoptium/temurin8-binaries/releases/download/jdk8u514-b01/OpenJDK8U-jdk_aarch64_linux_hotspot_8u514b01.tar.gz",
        "41e3284f630ba8d3543e7f7395ae433406bedff926c23ce70a97373aa8930f92",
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
    "jvmArgs" to join(mergedLwjgl2JvmArgs(task)),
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
    stripForgeTweakClass,
    "downgradedRuntime",
    "downgradedRuntime",
    tasks.named("classes"),
    configurations.runtimeClasspath,
    tasks.named("devHelperDownloadAssets"),
    extractLwjgl2Natives,
    // The descriptor launch bypasses runClient, so its own dependency on this check never runs here.
    checkLwjgl2NativeDeps,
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
    stripForgeTweakClass,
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
        // Timeouts and one retry, for the reason the Stylua download has them (root build): a bare
        // openStream() hangs until the socket gives up, and the build then reports a timeout that
        // names neither the archive nor its URL.
        var attempt = 0
        while (true) {
          attempt++
          try {
            val connection =
              URI(pinnedJdkArchive.url).toURL().openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 30_000
            connection.readTimeout = 600_000
            connection.instanceFollowRedirects = true
            connection.inputStream.use { input -> archive.outputStream().use { input.copyTo(it) } }
            break
          } catch (e: Exception) {
            archive.delete()
            if (attempt >= 3) {
              throw GradleException(
                "Minecheck: could not download ${pinnedJdkArchive.url}: ${e.message}",
                e,
              )
            }
            logger.warn(
              "Minecheck: downloading ${pinnedJdkArchive.url} failed (attempt $attempt/3): ${e.message}"
            )
            Thread.sleep(2_000L * attempt)
          }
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

// LWJGL 2's natives link the X11 and OpenGL libraries of the host, and a machine that lacks them
// finds out from the JVM rather than from the build: the client loads the world, registers every
// mod and only then dies with `UnsatisfiedLinkError: no lwjgl64 in java.library.path` or
// `libXcursor.so.1: cannot open shared object file`, a minute into the boot. Ask the loader first,
// and name what is missing while the message can still say how to fix it.
val checkLwjgl2NativeDeps by
  tasks.registering {
    group = "minecheck"
    description = "Fails with the missing system libraries when the staged LWJGL 2 natives cannot load"
    dependsOn(installPinnedJdk, extractLwjgl2Natives)
    val natives = lwjgl2NativeDir
    val jdk = pinnedJdkDir
    // Always run: a host that gained a library since the last build must not read a cached verdict.
    outputs.upToDateWhen { false }
    doLast {
      if (!org.gradle.internal.os.OperatingSystem.current().isLinux) return@doLast
      // The JVM resolves its own libraries (libjvm.so, libjawt.so) out of the runtime it launches
      // with, which ldd knows nothing about: without these directories the check would report the
      // JDK itself as a missing package. The runtime's own LD_LIBRARY_PATH still applies on top.
      val jdkLibDirs =
        fileTree(jdk.get().asFile) { include("**/libjvm.so", "**/libjawt.so") }
          .files
          .map { it.parentFile.absolutePath }
      val searchPath =
        (jdkLibDirs + listOfNotNull(System.getenv("LD_LIBRARY_PATH")))
          .distinct()
          .joinToString(File.pathSeparator)
      val unresolved = linkedMapOf<String, List<String>>()
      val staged = natives.get().asFile.listFiles { file -> file.name.endsWith(".so") }.orEmpty()
      for (native in staged.sortedBy { it.name }) {
        val report =
          try {
            val process =
              ProcessBuilder("ldd", native.absolutePath)
                .redirectErrorStream(true)
                .apply { environment()["LD_LIBRARY_PATH"] = searchPath }
                .start()
            process.inputStream.bufferedReader().readText().also { process.waitFor() }
          } catch (e: java.io.IOException) {
            logger.info("Minecheck: no ldd on this host; skipping the LWJGL 2 dependency check")
            return@doLast
          }
        val missing =
          report
            .lines()
            .filter { it.contains("not found") }
            .map { it.trim().substringBefore(' ') }
            .filter { it.isNotEmpty() }
            // One native can need the same library through several paths.
            .distinct()
        if (missing.isNotEmpty()) unresolved[native.name] = missing
      }
      // Sound is optional — the suites run muted and the client falls back to No Sound — so a native
      // that only binds ALSA is a warning. The display is what the client cannot boot without.
      unresolved
        .filterKeys { !it.startsWith("liblwjgl") }
        .forEach { (native, missing) ->
          logger.warn(
            "Minecheck: {} cannot resolve {}; the client will run without sound",
            native,
            missing.joinToString(", "),
          )
        }
      val blocking = unresolved.filterKeys { it.startsWith("liblwjgl") }
      if (blocking.isNotEmpty()) {
        throw GradleException(
          buildString {
            append("Minecheck: the $mcVersion client cannot start on this host: the staged LWJGL 2")
            append(" natives cannot load, and the JVM only says so once the game has booted, as")
            append(" UnsatisfiedLinkError or \"cannot open shared object file\".\n")
            blocking.forEach { (native, missing) ->
              append("  $native needs: ").append(missing.joinToString(", ")).append('\n')
            }
            append("Install this machine's X11 and OpenGL runtime packages - on Debian/Ubuntu:")
            append(" libx11-6 libxcursor1 libxrandr2 libxxf86vm1 libgl1 - or point LD_LIBRARY_PATH")
            append(" at a tree that has them.")
          }
        )
      }
    }
  }

gradle.projectsEvaluated {
  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .configureEach {
      if (this is JavaExec) {
        dependsOn(installPinnedJdk, stripForgeTweakClass)
        // Only the client opens a window; the dedicated server has no natives to satisfy beyond
        // libjawt, which the JVM brings itself.
        if (name == "runClient") dependsOn(checkLwjgl2NativeDeps)
        // The stripped copy takes the place of the jar it was made from, so the launch keeps one
        // Forge classpath entry and one tweak class. Read here rather than while configuring:
        // unimined fills the run classpath later in the build, and this action runs when the task
        // is realised, by which point it is complete.
        doFirst { setExecutable(runJdkJavaFile.absolutePath) }
        useStrippedForgeJar(this)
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
