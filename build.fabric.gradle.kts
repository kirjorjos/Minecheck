import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipFile
import net.minecheck.gradle.LaunchDescriptor

plugins {
  java
  id("xyz.wagyourtail.unimined")
  id("net.minecheck")
  id("com.gradleup.shadow") version "8.3.0"
}

/**
 * The fabric nodes' shared script.
 *
 * The loaders stay separate and only the Minecraft version is switched, so there is one script
 * for every fabric node and the values that move between lines - the Yarn build, the loader, the
 * Fabric API and viewer versions - are one table instead of a copy of this script per node.
 */
data class FabricNode(
  val toolchain: Int,
  val loader: String,
  val fabricApi: String,
  val yarn: Int? = null,
  /** JEI as a Modrinth file, for lines that predate the `mezz.jei` modules. */
  val jei: String? = null,
  /** The `mezz.jei` module for the line, or null when JEI comes from Modrinth. */
  val jeiModule: String? = null,
  val emi: String? = null,
  val rei: String? = null,
  val cloth: String? = null,
  val architectury: String? = null,
  /**
   * 1.21.4 reads the shared modules as projects: its toolchain matches their bytecode. Every older
   * line compiles the shared sources itself, because a Java 21 `:common` cannot feed a Java 17 or
   * Java 25 node.
   */
  val projectModules: Boolean = false,
  val arm64Natives: Boolean = false,
  val mixinRemapper: Boolean = false,
  val catchAccessWidener: Boolean = false,
  val shortShadowExcludes: Boolean = false,
  /** Older Minecraft metadata pins dev runs to Java 8; this module and its mixins need Java 17. */
  val runJava: Int? = null,
)

val fabric = stonecutter.current.version
val node =
  when (fabric) {
    "1.14.4" ->
      FabricNode(
        toolchain = 17,
        yarn = 18,
        loader = "0.15.11",
        fabricApi = "0.28.5+1.14",
        arm64Natives = true,
        runJava = 17,
      )
    "1.15.2" ->
      FabricNode(
        toolchain = 17,
        yarn = 17,
        loader = "0.15.11",
        fabricApi = "0.28.5+1.15",
        arm64Natives = true,
        runJava = 17,
      )
    "1.16.4" ->
      FabricNode(
        toolchain = 17,
        yarn = 9,
        loader = "0.15.11",
        fabricApi = "0.29.3+1.16",
        arm64Natives = true,
        runJava = 17,
      )
    "1.16.5" ->
      FabricNode(
        toolchain = 17,
        yarn = 10,
        loader = "0.15.11",
        fabricApi = "0.42.0+1.16",
        arm64Natives = true,
        runJava = 17,
      )
    "1.18.1" ->
      FabricNode(
        toolchain = 17,
        yarn = 22,
        loader = "0.15.11",
        fabricApi = "0.46.6+1.18",
        arm64Natives = true,
      )
    "1.18.2" ->
      FabricNode(
        toolchain = 17,
        yarn = 4,
        loader = "0.15.11",
        fabricApi = "0.77.0+1.18.2",
        jei = "10.2.1.1002",
        emi = "0.7.3+1.18.2",
        rei = "8.4.778+fabric",
        cloth = "6.5.102",
        architectury = "4.12.94+fabric",
        arm64Natives = true,
      )
    "1.19" ->
      FabricNode(
        toolchain = 17,
        yarn = 4,
        loader = "0.15.11",
        fabricApi = "0.58.0+1.19",
        jei = "11.1.1.239",
        emi = "0.4.3+1.19",
        rei = "9.2.784+fabric",
        cloth = "8.3.134+fabric",
        architectury = "5.14.84+fabric",
        arm64Natives = true,
      )
    "1.19.2" ->
      FabricNode(
        toolchain = 17,
        yarn = 11,
        loader = "0.15.11",
        fabricApi = "0.77.0+1.19.2",
        jei = "11.6.0.1024",
        emi = "1.1.24+1.19.2+fabric",
        rei = "9.2.784+fabric",
        cloth = "8.3.134+fabric",
        architectury = "6.6.92+fabric",
        arm64Natives = true,
      )
    "1.19.3" ->
      FabricNode(
        toolchain = 17,
        yarn = 5,
        loader = "0.15.11",
        fabricApi = "0.76.1+1.19.3",
        jei = "12.4.0.22",
        emi = "1.1.22+1.19.3+fabric",
        rei = "10.0.646+fabric",
        cloth = "9.1.104+fabric",
        architectury = "7.1.86+fabric",
        arm64Natives = true,
      )
    "1.19.4" ->
      FabricNode(
        toolchain = 17,
        yarn = 2,
        loader = "0.15.11",
        fabricApi = "0.87.2+1.19.4",
        jei = "13.1.0.19",
        emi = "1.1.22+1.19.4+fabric",
        rei = "11.1.769+fabric",
        cloth = "10.1.135+fabric",
        architectury = "8.2.91+fabric",
        arm64Natives = true,
      )
    "1.20.1" ->
      FabricNode(
        toolchain = 17,
        yarn = 10,
        loader = "0.16.14",
        fabricApi = "0.92.2+1.20.1",
        jei = "15.20.0.106",
        jeiModule = "jei-1.20.1-fabric",
        emi = "1.1.24+1.20.1+fabric",
        rei = "12.1.785+fabric",
        cloth = "11.1.136+fabric",
        architectury = "9.2.14+fabric",
        arm64Natives = true,
      )
    "1.20.4" ->
      FabricNode(
        toolchain = 17,
        yarn = 3,
        loader = "0.16.14",
        fabricApi = "0.97.3+1.20.4",
        jei = "17.3.1.5",
        jeiModule = "jei-1.20.4-fabric",
        emi = "1.1.22+1.20.4+fabric",
        rei = "14.1.786+fabric",
        cloth = "13.0.138+fabric",
        architectury = "11.1.17+fabric",
        arm64Natives = true,
      )
    "1.21" ->
      FabricNode(
        toolchain = 21,
        yarn = 9,
        loader = "0.16.14",
        fabricApi = "0.102.0+1.21",
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-fabric",
        emi = "1.1.12+1.21+fabric",
        rei = "16.0.799+fabric",
        cloth = "15.0.140+fabric",
        architectury = "13.0.12+fabric",
      )
    "1.21.1" ->
      FabricNode(
        toolchain = 21,
        yarn = 3,
        loader = "0.16.14",
        fabricApi = "0.116.18+1.21.1",
        jei = "19.8.2.99",
        jeiModule = "jei-1.21-fabric",
        emi = "1.1.24+1.21.1+fabric",
        rei = "16.0.799+fabric",
        cloth = "15.0.140+fabric",
        architectury = "13.0.12+fabric",
      )
    "1.21.4" ->
      FabricNode(
        toolchain = 21,
        yarn = 8,
        loader = "0.20.1",
        fabricApi = "0.119.4+1.21.4",
        rei = "18.0.815+fabric",
        cloth = "17.0.144+fabric",
        architectury = "15.0.3+fabric",
        projectModules = true,
        arm64Natives = true,
      )
    "1.21.6" ->
      FabricNode(
        toolchain = 21,
        yarn = 1,
        loader = "0.16.14",
        fabricApi = "0.128.2+1.21.6",
        cloth = "19.0.147+fabric",
        mixinRemapper = true,
      )
    "1.21.7" ->
      FabricNode(
        toolchain = 21,
        yarn = 1,
        loader = "0.16.14",
        fabricApi = "0.129.0+1.21.7",
        cloth = "19.0.147+fabric",
        mixinRemapper = true,
      )
    "1.21.8" ->
      FabricNode(
        toolchain = 21,
        yarn = 1,
        loader = "0.16.14",
        fabricApi = "0.136.1+1.21.8",
        cloth = "19.0.147+fabric",
        mixinRemapper = true,
      )
    "1.21.10" ->
      FabricNode(
        toolchain = 21,
        yarn = 1,
        loader = "0.17.0",
        fabricApi = "0.138.4+1.21.10",
        cloth = "20.0.149+fabric",
        mixinRemapper = true,
        catchAccessWidener = true,
      )
    "1.21.11" ->
      FabricNode(
        toolchain = 21,
        yarn = 1,
        loader = "0.19.5",
        fabricApi = "0.141.6+1.21.11",
        rei = "21.11.816+fabric",
        cloth = "21.11.153+fabric",
        architectury = "19.0.1+fabric",
        mixinRemapper = true,
        catchAccessWidener = true,
      )
    "26.1" ->
      FabricNode(
        toolchain = 25,
        loader = "0.20.1",
        fabricApi = "0.145.1+26.1",
        catchAccessWidener = true,
        shortShadowExcludes = true,
      )
    "26.1.1" ->
      FabricNode(
        toolchain = 25,
        loader = "0.20.1",
        fabricApi = "0.145.4+26.1.1",
        catchAccessWidener = true,
        shortShadowExcludes = true,
      )
    "26.1.2" ->
      FabricNode(
        toolchain = 25,
        loader = "0.20.1",
        fabricApi = "0.155.3+26.1.2",
        catchAccessWidener = true,
        shortShadowExcludes = true,
      )
    "26.2" ->
      FabricNode(
        toolchain = 25,
        loader = "0.20.1",
        fabricApi = "0.161.0+26.2",
        catchAccessWidener = true,
        shortShadowExcludes = true,
      )
    "26.3" ->
      FabricNode(
        toolchain = 25,
        loader = "0.20.1",
        fabricApi = "0.168.0+26.3",
        catchAccessWidener = true,
        shortShadowExcludes = true,
      )
    else -> error("no fabric node for Minecraft $fabric")
  }

java { toolchain { languageVersion.set(JavaLanguageVersion.of(node.toolchain)) } }

// Release naming: MineCheck-<loader>-<mc>-<version>.jar, the order the 3.x releases used.
base { archivesName.set("MineCheck-fabric-$fabric") }

// Stonecutter creates node projects before the root's `subprojects { }` block reaches them, so the
// identity a release jar carries has to be set here too.
group = rootProject.group
// Node projects are created while settings are read, so the root project's `version` is still
// "unspecified" by the time this script is configured; read the version from its single source.
version = providers.gradleProperty("minecheck.version").get()

// The compatible range the mod metadata declares, from the same single source of truth: "1.18.2"
// accepts 1.18.x, "26.1" accepts 26.1.x.
val mcNext =
  fabric.split('.').let { parts ->
    if (parts.size >= 2) "${parts[0]}.${parts[1].toInt() + 1}" else fabric
  }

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
sourceSets.main.get().java.srcDir(
  rootProject.layout.projectDirectory.dir("src/fabric/mod/src/main/java"))
sourceSets.main.get().resources.srcDir(rootProject.file("src/fabric/mod/resources"))

unimined.minecraft {
  version(fabric)
  if (node.yarn != null) {
    mappings { yarn(node.yarn) }
  }
  if (fabric == "1.21.4") {
    // Spelled out so the packaged-boot check reads this literal.
    fabric { loader("0.20.1") }
  } else {
    fabric { loader(node.loader) }
  }
  mods {
    modImplementation {
      if (node.catchAccessWidener) catchAWNamespaceAssertion()
      if (node.mixinRemapper) {
        remapper { extension(net.fabricmc.tinyremapper.extension.mixin.MixinExtension()) }
      }
    }
  }
  defaultRemapJar = false
}

repositories {
  maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
  maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
}

// Older Minecraft metadata pins dev runs to Java 8; this module and its mixins need Java 17.
if (node.runJava != null) {
  val runJavaVersion =
    providers.gradleProperty("minecheck.runJava").map(String::toInt).orElse(node.runJava)
  tasks
    .matching { it.name == "runClient" || it.name == "runServer" }
    .configureEach {
      (this as? xyz.wagyourtail.unimined.api.runs.RunConfig)?.javaVersion =
        JavaVersion.toVersion(runJavaVersion.get())
    }
}

// fabric.mod.json is templated so the version range cannot drift from the node's Minecraft version;
// without this the placeholders reach the loader verbatim and every dev run dies at mod discovery.
tasks.processResources {
  // The one declaration of the flat world (also written into the dedicated server's
  // `generator-settings` by the lifecycle plugin), parsed by FlatWorldSettings at world creation.
  from(rootProject.file("tests/flat-world.json"))
  inputs.property("minecraftVersion", fabric)
  inputs.property("modVersion", project.version)
  filesMatching("fabric.mod.json") {
    expand(
      "licence" to providers.gradleProperty("licence").get(),
      "version" to project.version.toString(),
      "minecraft_version" to fabric,
      "minecraft_next" to mcNext,
    )
  }
}

if (!node.projectModules) {
  dependencies {
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.luaj:luaj-jse:3.0.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  }
}

val basicMathVersion = "0.6.1"
val basicMathJar = layout.buildDirectory.file("minecheck/cloth-basic-math-$basicMathVersion.jar")
val extractBasicMath =
  if (node.cloth != null) {
    tasks.register("extractBasicMath") {
      val cloth =
        configurations.detachedConfiguration(
          dependencies.create("maven.modrinth:cloth-config:${node.cloth}") {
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
  } else null

dependencies {
  if (fabric == "1.21.4") {
    // Spelled out so the packaged-boot check reads this literal.
    add("modImplementation", "net.fabricmc.fabric-api:fabric-api:0.119.4+1.21.4")
  } else {
    add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${node.fabricApi}")
  }
  node.jei?.let { version ->
    val coordinate =
      node.jeiModule?.let { module -> "mezz.jei:$module:$version" } ?: "maven.modrinth:jei:$version"
    add("modImplementation", coordinate) { isTransitive = false }
  }
  node.emi?.let { version ->
    add("modImplementation", "maven.modrinth:emi:$version") { isTransitive = false }
  }
  node.rei?.let { version ->
    add("modImplementation", "maven.modrinth:rei:$version") { isTransitive = false }
  }
  // On 1.21.6-1.21.10 Cloth Config is only the source of the nested basic-math library the dev
  // launch needs; the viewer and its other dependencies are absent from those lines.
  if (node.cloth != null && fabric !in setOf("1.21.6", "1.21.7", "1.21.8", "1.21.10")) {
    add("modImplementation", "maven.modrinth:cloth-config:${node.cloth}") { isTransitive = false }
  }
  node.architectury?.let { version ->
    add("modImplementation", "maven.modrinth:architectury-api:$version") { isTransitive = false }
  }
  // A plain library (no Minecraft classes), so it goes on the classpath rather than through
  // unimined's mod remapping; the development loader still discovers it by its fabric.mod.json.
  if (extractBasicMath != null) {
    implementation(files(basicMathJar).builtBy(extractBasicMath))
  }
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
  if (!node.shortShadowExcludes) {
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
  }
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
