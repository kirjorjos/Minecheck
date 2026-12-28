// GitHub Packages: every node's remapped jar is published under the empty classifier and its
// `-deobf` twin under the `deobf` classifier, as
// `net.minecheck:minecheck-<loader>-<mc>:<version>`. The release workflow stages exactly those jars
// under `build/artifacts` before it invokes `publish`, so this project publishes the reviewed
// release set without configuring all 93 Unimined nodes. The staged set is verified first, so a
// release cannot publish a tag that is missing a Minecraft version's regular or deobf jar or that
// accidentally carries the Gradle plugin as a release asset.
import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins { `maven-publish` }

val releaseVersion = providers.gradleProperty("minecheck.version").get()
val rootDir = rootProject.layout.projectDirectory.asFile
val stagedArtifacts = rootDir.resolve("build/artifacts")
val allNodeNames =
  Regex("\"([A-Za-z0-9._-]+):([0-9][A-Za-z0-9._-]*):([^\"]+)\"")
    .findAll(rootDir.resolve("versions.json").readText())
    .map { it.groupValues[1] }
    .toList()

@Suppress("UNCHECKED_CAST")
val releaseMetadata =
  ((JsonSlurper().parse(rootDir.resolve(".github/metadata.json")) as Map<String, Any?>)["release"]
    as? Map<String, Any?>) ?: emptyMap()
val prefix = releaseMetadata["prefix"] as? String ?: ""
val nameFormat = releaseMetadata["nameFormat"] as? String ?: "{loader}-{mc}-{version}{deobf}.jar"
@Suppress("UNCHECKED_CAST")
val variants = releaseMetadata["variants"] as? List<String> ?: listOf("")

val expectedJarNames =
  allNodeNames
    .flatMap { node ->
      val mc = node.substringBeforeLast('-')
      val loader = node.substringAfterLast('-')
      variants.map { variant ->
        prefix +
          nameFormat
            .replace("{loader}", loader)
            .replace("{mc}", mc)
            .replace("{version}", releaseVersion)
            .replace("{deobf}", variant)
      }
    }
    .toSortedSet()

val verifyReleaseArtifacts =
  tasks.register("verifyReleaseArtifacts") {
    group = "publishing"
    description =
      "Fails unless build/artifacts holds exactly every node's regular and deobf jar for v$releaseVersion"
    doLast {
      if ("" !in variants || "-deobf" !in variants) {
        throw GradleException(
          ".github/metadata.json release.variants must list both the regular jar (\"\") and \"-deobf\""
        )
      }
      val staged =
        stagedArtifacts.listFiles { file -> file.isFile && file.name.endsWith(".jar") }
          ?.map { it.name }
          ?.toSortedSet()
          ?: sortedSetOf()
      val missing = expectedJarNames - staged
      val unexpected = staged - expectedJarNames
      if (missing.isNotEmpty() || unexpected.isNotEmpty()) {
        throw GradleException(
          buildString {
            append("build/artifacts does not hold exactly the jars v$releaseVersion ships.")
            if (missing.isNotEmpty()) {
              append("\nMissing (${missing.size}): ")
              append(missing.joinToString(", "))
            }
            if (unexpected.isNotEmpty()) {
              append("\nUnexpected (${unexpected.size}): ")
              append(unexpected.joinToString(", "))
            }
            append(
              "\nEvery node in versions.json must have its regular and deobf jar staged; " +
                "the Gradle plugin is published only to GitHub Packages, never as a release asset."
            )
          }
        )
      }
      logger.lifecycle(
        "build/artifacts holds all ${expectedJarNames.size} release jars for v$releaseVersion."
      )
    }
  }

configure<PublishingExtension> {
  publications {
    allNodeNames.forEach { node ->
      val mc = node.substringBeforeLast('-')
      val loader = node.substringAfterLast('-')
      create<MavenPublication>("minecheck-${node.replace(Regex("[^A-Za-z0-9]"), "_")}") {
        groupId = "net.minecheck"
        artifactId = "minecheck-$loader-$mc"
        version = releaseVersion
        artifact(File(stagedArtifacts, "MineCheck-$loader-$mc-$releaseVersion.jar")) {
          classifier = ""
        }
        artifact(File(stagedArtifacts, "MineCheck-$loader-$mc-$releaseVersion-deobf.jar")) {
          classifier = "deobf"
        }
        pom {
          name.set("MineCheck $loader for Minecraft $mc")
          description.set("Minecheck: scripted Minecraft testing harness (Lua-driven)")
        }
      }
    }
  }
  repositories {
    maven {
      name = "GitHubPackages"
      url = uri("https://maven.pkg.github.com/kirjorjos/Minecheck")
      credentials {
        username = System.getenv("GITHUB_ACTOR") ?: "github-actions"
        password = System.getenv("GITHUB_TOKEN") ?: ""
      }
    }
  }
}

tasks.matching {
    it.name == "publish" || it.name.endsWith("ToGitHubPackagesRepository")
  }
  .configureEach { dependsOn(verifyReleaseArtifacts) }
