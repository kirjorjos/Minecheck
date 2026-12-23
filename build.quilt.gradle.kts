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

/**
 * The quilt nodes' shared script.
 *
 * The loaders stay separate and only the Minecraft version is switched, so there is one script for
 * every quilt node and the values that move between lines - the yarn build, the loader version, the
 * view mods, the QSL base the entrypoint phase comes from - are one table instead of a copy of this
 * script per node.
 */
data class QuiltNode(
  val yarn: Int,
  val loader: String,
  val toolchain: Int,
  val fabricApi: String,
  val rei: String,
  val cloth: String,
  val architectury: String,
  /** JEI as a Modrinth file, for the lines that predate the `mezz.jei` modules. */
  val jei: String? = null,
  /** The `mezz.jei` module for the line, or null when JEI comes from Modrinth. */
  val jeiModule: String? = null,
  val emi: String? = null,
  /** QSL base, the library whose `init` phase the loader's entrypoint registers in. */
  val qslBase: String? = null,
  /**
   * QFAPI's 1.19.3+ modules ship their access wideners in the `named` (yarn) namespace instead of
   * intermediary, so unimined's intermediary->yarn pass has nothing to convert and refuses the jar.
   */
  val accessWidenerInNamedNamespace: Boolean = false,
  /**
   * 1.21.4 reads the shared modules as projects: its toolchain matches their bytecode. Every older
   * line compiles the shared sources itself, because a Java 21 `:common` cannot feed a Java 8 node.
   */
  val projectModules: Boolean = false,
  /** From 1.21.4 the viewer and its libraries are compile-time only, so the shipped jar drops them. */
  val viewerCompileOnly: Boolean = false,
)

val quilt = stonecutter.current.version
// One branch per Minecraft version; the version comes from gradle.properties (overridable with
// -Pminecraft_version=<mc>).
extra["minecraft_version"] = quilt
val mcVersion = property("minecraft_version") as String

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-quilt-$mcVersion") }

val node =
  when (quilt) {
    "1.18.2" ->
      QuiltNode(
        yarn = 4,
        loader = "0.20.2",
        toolchain = 17,
        fabricApi = "0.77.0+1.18.2",
        jei = "10.2.1.1002",
        emi = "0.7.3+1.18.2",
        rei = "8.4.778+fabric",
        cloth = "6.5.102",
        architectury = "4.12.94+fabric",
        qslBase = "1.1.0-beta.26+1.18.2",
      )
    "1.19" ->
      QuiltNode(
        yarn = 4,
        loader = "0.20.2",
        toolchain = 17,
        fabricApi = "0.58.0+1.19",
        jei = "11.1.1.239",
        emi = "0.4.3+1.19",
        rei = "9.2.784+fabric",
        cloth = "8.3.134+fabric",
        architectury = "5.14.84+fabric",
        qslBase = "2.0.0-beta.16+1.19",
      )
    "1.19.2" ->
      QuiltNode(
        yarn = 11,
        loader = "0.30.2",
        toolchain = 17,
        fabricApi = "0.77.0+1.19.2",
        jei = "11.6.0.1024",
        emi = "1.1.24+1.19.2+fabric",
        rei = "9.2.784+fabric",
        cloth = "8.3.134+fabric",
        architectury = "6.6.92+fabric",
        qslBase = "3.0.0-beta.29+1.19.2",
      )
    "1.19.3" ->
      QuiltNode(
        yarn = 5,
        loader = "0.30.2",
        toolchain = 17,
        fabricApi = "0.76.1+1.19.3",
        jei = "12.4.0.22",
        emi = "1.1.22+1.19.3+fabric",
        rei = "10.0.646+fabric",
        cloth = "9.1.104+fabric",
        architectury = "7.1.86+fabric",
        qslBase = "4.0.0-beta.13+1.19.3",
        accessWidenerInNamedNamespace = true,
      )
    "1.19.4" ->
      QuiltNode(
        yarn = 2,
        loader = "0.30.2",
        toolchain = 17,
        fabricApi = "0.87.2+1.19.4",
        jei = "13.1.0.19",
        emi = "1.1.22+1.19.4+fabric",
        rei = "11.1.769+fabric",
        cloth = "10.1.135+fabric",
        architectury = "8.2.91+fabric",
        qslBase = "5.0.0-beta.11+1.19.4",
        accessWidenerInNamedNamespace = true,
      )
    "1.20.1" ->
      QuiltNode(
        yarn = 10,
        loader = "0.30.2",
        toolchain = 17,
        fabricApi = "0.92.2+1.20.1",
        jei = "15.20.0.106",
        jeiModule = "jei-1.20.1-fabric",
        emi = "1.1.24+1.20.1+fabric",
        rei = "12.1.785+fabric",
        cloth = "11.1.136+fabric",
        architectury = "9.2.14+fabric",
        qslBase = "6.3.0+1.20.1",
        accessWidenerInNamedNamespace = true,
      )
    "1.20.4" ->
      QuiltNode(
        yarn = 3,
        loader = "0.30.2",
        toolchain = 17,
        fabricApi = "0.97.3+1.20.4",
        jei = "17.3.1.5",
        jeiModule = "jei-1.20.4-fabric",
        emi = "1.1.22+1.20.4+fabric",
        rei = "14.1.786+fabric",
        cloth = "13.0.138+fabric",
        architectury = "11.1.17+fabric",
        qslBase = "8.0.0-alpha.13+1.20.4",
        accessWidenerInNamedNamespace = true,
      )
    "1.21" ->
      QuiltNode(
        yarn = 9,
        loader = "0.30.2",
        toolchain = 21,
        fabricApi = "0.102.0+1.21",
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-fabric",
        emi = "1.1.12+1.21+fabric",
        rei = "16.0.799+fabric",
        cloth = "15.0.140+fabric",
        architectury = "13.0.12+fabric",
        qslBase = "10.0.0-alpha.1+1.21",
        accessWidenerInNamedNamespace = true,
      )
    "1.21.1" ->
      QuiltNode(
        yarn = 3,
        loader = "0.30.2",
        toolchain = 21,
        fabricApi = "0.116.18+1.21.1",
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-fabric",
        emi = "1.1.24+1.21.1+fabric",
        rei = "16.0.799+fabric",
        cloth = "15.0.140+fabric",
        architectury = "13.0.12+fabric",
        qslBase = "10.0.0-alpha.5+1.21.1",
      )
    "1.21.4" ->
      QuiltNode(
        yarn = 8,
        loader = "0.30.2",
        toolchain = 21,
        fabricApi = "0.119.4+1.21.4",
        rei = "18.0.815+fabric",
        cloth = "17.0.144+fabric",
        architectury = "15.0.3+fabric",
        projectModules = true,
        viewerCompileOnly = true,
      )
    else -> error("no quilt node for Minecraft $quilt")
  }

java { toolchain { languageVersion.set(JavaLanguageVersion.of(node.toolchain)) } }

if (node.projectModules) {
  dependencies {
    implementation(project(":common"))
    implementation(project(":platform-api"))
  }
} else {
  sourceSets.main.get().java.srcDir(
    rootProject.layout.projectDirectory.dir("src/common/src/main/java"))
  sourceSets.main.get().java.srcDir(
    rootProject.layout.projectDirectory.dir("src/platform-api/src/main/java"))
}
// The fabric platform classes are quilt sources in this tree: the quilt entrypoint builds on them.
sourceSets.main.get().java.srcDir(rootProject.file("src/quilt/mod/src/main/java"))
sourceSets.main.get().java.srcDir(rootProject.file("src/fabric/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/quilt/mod/resources"))

unimined.minecraft {
  version(mcVersion)
  mappings { yarn(node.yarn) }
  quilt { loader(node.loader) }
  mods {
    modImplementation {
      if (node.accessWidenerInNamedNamespace) catchAWNamespaceAssertion()
    }
  }
  defaultRemapJar = false
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.fabricmc.net/") {
    content {
      // Yarn and intermediary mappings live in the `net.fabricmc` group here; the Central
      // mirrors do not carry them, and a Central rate limit on their nonexistent POM would abort
      // resolution before this repository was consulted.
      includeGroup("net.fabricmc")
      includeGroup("net.fabricmc.fabric-api")
    }
  }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
  maven("https://maven.quiltmc.org/repository/release") {
    content { includeGroup("org.quiltmc.qsl.core") }
  }
}

// QSL base is the one Quilt library this loader links against (its `init` entrypoint), and QFAPI
// cannot share a runtime with plain Fabric API: both provide the same mod ids, so the loader
// refuses the pair. Fabric API, which the mod itself compiles against, stays on the classpath; QSL
// base is compiled against directly and ships as a nested mod (see shadowJar).
val qslBaseVersion = node.qslBase
val qslBaseJarEntry = qslBaseVersion?.let { "META-INF/jars/qsl_base-$it.jar" } ?: ""
val qslBaseMod: FileCollection? =
  qslBaseVersion?.let { version ->
    configurations.detachedConfiguration(
      dependencies.create("org.quiltmc.qsl.core:qsl_base:$version") { isTransitive = false }
    )
  }

// The nested mod has to exist on the development classpath too: Quilt Loader reads `jars` out of
// quilt.mod.json there, and a listed jar it cannot open is a hard failure. The shipped archive gets
// it from the shadow jar instead, which drops jar files it copies.
if (qslBaseMod != null) {
  tasks.processResources { from(qslBaseMod) { into("META-INF/jars") } }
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
      "qsl_base_jar" to qslBaseJarEntry,
    )
  }
}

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
        dependencies.create("maven.modrinth:cloth-config:${node.cloth}") { isTransitive = false }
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
  if (!node.projectModules) {
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.luaj:luaj-jse:3.0.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  }

  // Fabric API, not QFAPI: QFAPI stopped at 1.21.1, so these lines could not install what a jar
  // built against it demands. Quilt Loader loads Fabric API as-is.
  add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${node.fabricApi}")
  node.jei?.let { version ->
    val coordinate =
      node.jeiModule?.let { module -> "mezz.jei:$module:$version" }
        ?: "maven.modrinth:jei:$version"
    add("modImplementation", coordinate) { isTransitive = false }
  }
  node.emi?.let { version ->
    add("modImplementation", "maven.modrinth:emi:$version") { isTransitive = false }
  }
  add("modImplementation", "maven.modrinth:rei:${node.rei}") { isTransitive = false }
  add("modImplementation", "maven.modrinth:cloth-config:${node.cloth}") {
    isTransitive = false
  }
  add("modImplementation", "maven.modrinth:architectury-api:${node.architectury}") {
    isTransitive = false
  }
  // A plain library (no Minecraft classes), so it goes on the classpath rather than through
  // unimined's mod remapping; the development loader still discovers it by its fabric.mod.json.
  implementation(files(basicMathJar).builtBy(extractBasicMath))
  // QSL base provides the `init` entrypoint phase this loader's entrypoint is registered in; it is
  // compiled against but never on the runtime classpath, or it would load once as a nested mod and
  // once as a classpath mod.
  qslBaseVersion?.let { compileOnly("org.quiltmc.qsl.core:qsl_base:$it") }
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
  // The development classpath carries the nested mod as a plain file; Shadow would unpack it and
  // collide with this mod's own quilt.mod.json. The shipped archive gets the jar from `doLast`.
  exclude("META-INF/jars/**")
  if (node.viewerCompileOnly) {
    // The viewer and the libraries it links against are compile-time only on the 1.21.4 line.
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
  } else {
    exclude("dev/emi/**")
    exclude("assets/emi/**")
    exclude("emi.mixins.json")
    exclude("emi-fabric.mixins.json")
  }
  // QSL base ships beside the mod as a nested mod jar (Quilt Loader expands those): its `init`
  // entrypoint phase is the only reason this loader's entrypoint is registered there. Shadow
  // unpacks, or drops, every jar it copies, so the archive is extended after it is written.
  qslBaseMod?.let { nestedMod ->
    inputs.files(nestedMod)
    doLast {
      val jar = archiveFile.get().asFile
      val nested = nestedMod.singleFile
      check(nested.name == qslBaseJarEntry.substringAfterLast('/')) {
        "quilt.mod.json names $qslBaseJarEntry but $nested resolved"
      }
      val rewritten = File(jar.parentFile, "${jar.name}.tmp")
      ZipInputStream(jar.inputStream().buffered()).use { input ->
        ZipOutputStream(rewritten.outputStream().buffered()).use { output ->
          var entry = input.nextEntry
          while (entry != null) {
            if (entry.name != qslBaseJarEntry) {
              output.putNextEntry(ZipEntry(entry.name))
              if (!entry.isDirectory) input.copyTo(output)
              output.closeEntry()
            }
            input.closeEntry()
            entry = input.nextEntry
          }
          output.putNextEntry(ZipEntry(qslBaseJarEntry))
          nested.inputStream().use { it.copyTo(output) }
          output.closeEntry()
        }
      }
      jar.delete()
      rewritten.renameTo(jar)
    }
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
