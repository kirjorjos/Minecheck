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

java { toolchain { languageVersion.set(JavaLanguageVersion.of(25)) } }

// Node script for the neoforge nodes: the module's configuration with the Minecraft version taken
// from the Stonecutter node and the sources vendored beside it, because the shared src/ tree is not
// preprocessed for this Minecraft version.
val mcVersion = stonecutter.current.version

val nodeRoot = layout.projectDirectory.dir(".")
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/neoforge/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(nodeRoot.dir("neoforge/resources"))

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

// 1.21.10 publishes no NeoForge build of any of the three viewers, so this loader ships without a
// recipe viewer.

unimined.minecraft {
  version(mcVersion)
  // 26.1 ships unobfuscated: there is no Mojang mapping to apply, and nothing to remap.
  // Unimined prefixes a bare build number with the node's Minecraft version, and 26.x NeoForge
  // names its artifacts `<mc>.<build>`, so "119" resolves to 26.3.0.119.
  neoForged { loader("119") }
  mods { modImplementation {} }
  defaultRemapJar = false
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
}

// The node compiles its own copy of the shared sources (see the source sets at the top), so the
// sibling projects are only needed for the library dependencies they declare.
val commonOutput = files()
val platformApiOutput = files()

dependencies {
  // Only the class directories, never the sibling projects' jars: unimined hands the dev run all
  // three outputs under one mod id (MOD_CLASSES), so Forge 1.20.2+ builds a single JPMS module from
  // them. Adding the jars too puts the same packages in a second module (`common`, `platform.api`)
  // and ModLauncher dies resolving the layer with a split-package error.
  // Direct, so it is definitely on this module's runtime classpath for the game-layer patch below:
  // unimined's Forge dev launch gives Forge's module classloader this module's classes and not the
  // libraries they link against, so a library needed during mod construction has to be put on the
  // game layer by hand. Without that, every Forge dev client died at construction with
  // `NoClassDefFoundError: org/luaj/vm2/Varargs` (crash reports from 2026-08 onwards).
  implementation("org.luaj:luaj-jse:3.0.1")
  implementation("com.google.code.gson:gson:2.11.0")
  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  implementation(files(commonOutput))
  implementation(files(platformApiOutput))
}

tasks.shadowJar {
  configurations = listOf(project.configurations.runtimeClasspath.get())
  // The deobfuscated view of the shipped jar: attached to the release for reading stack traces
  // and writing mixins, never loaded by a game.
  archiveClassifier.set("deobf")
  // NeoForge's mixin loader is started from this manifest attribute, not from the mod metadata: it
  // is what
  // tells FML to apply minecheck.mixins.json before the client constructs its window.
  manifest.attributes["MixinConfigs"] = "minecheck.mixins.json"
  exclude("com/mojang/brigadier/**")
  exclude("com/google/gson/**")
  exclude("com/google/errorprone/**")
  exclude("net/neoforged/**")
  exclude("dev/emi/**")
  exclude("assets/emi/**")
  exclude("emi.mixins.json")
  exclude("emi-neoforge.mixins.json")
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
  exclude("data/architectury/**")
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


// NeoForge 20.2+ discovers a development mod by scanning one classpath entry for both its
// `neoforge.mods.toml` and the `@Mod` class that file declares. Gradle's default split (classes
// under
// `build/classes`, resources under `build/resources`) hands FML a resource-only folder, which it
// rejects with "constructed 0 mods" and "has mods that were not found". Writing the resources
// beside the classes puts them back into the one entry FML scans; the shipped jar is unaffected.
// Only the main resources: the test source set's are not FML's to scan, and moving them here too
// makes shadowJar read a directory another task also writes.
tasks.named<org.gradle.language.jvm.tasks.ProcessResources>("processResources") {
  destinationDirectory.set(layout.buildDirectory.dir("classes/java/main"))
}

// A NeoForge dev client loads this module as a directory on the classpath, and FML decides whether
// to
// apply minecheck.mixins.json from the mod's *filesystem* manifest — a classes directory carries
// none unless one of its resources does. With it missing the client starts normally with every
// mixin silently inert: the camera's idle body and Ctrl+scroll were dead that way, and a suite that
// only drives Lua still passed. Fail the build instead of the run.
val mixinConfigName = "minecheck.mixins.json"
val verifyMixinRegistration by
  tasks.registering {
    group = "verification"
    description = "Fails when a NeoForge dev client would start without $mixinConfigName applied."
    dependsOn(tasks.named("processResources"))
    // The resources are written beside the classes (see processResources above) — that one entry is
    // what FML scans for a development mod — so the manifest and the mixin config live there too.
    val resourcesDir = layout.buildDirectory.dir("classes/java/main")
    val classesDir = layout.buildDirectory.dir("classes/java/main")
    doLast {
      val res = resourcesDir.get().asFile
      val manifest = res.resolve("META-INF/MANIFEST.MF")
      val fix =
        "Add `MixinConfigs: $mixinConfigName` to neoforge/resources/META-INF/MANIFEST.MF " +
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
  ensureMinecraftDists(runTask)
}

/**
 * Declares `Minecraft-Dists` on the jar FML 10 takes Minecraft's resources from.
 *
 * <p>FancyModLoader 10 (NeoForge 1.21.9 and later) only creates the `minecraft` mod in a dev
 * environment when the classpath root carrying `data/.mcassetsroot` — for this node, unimined's
 * `client-extra` jar — names the distributions it holds in a `Minecraft-Dists` manifest attribute.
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
        ensureMinecraftDists(exec)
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
