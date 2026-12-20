// GitHub Packages: every node's remapped jar is published under the empty classifier and its
// `-deobf` twin under the `deobf` classifier, as
// `net.minecheck:minecheck-<loader>-<mc>:<version>`. The release workflow stages exactly those jars
// under `build/artifacts` before it invokes `publish`, so this project publishes the reviewed
// release set without configuring all 93 Unimined nodes.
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
