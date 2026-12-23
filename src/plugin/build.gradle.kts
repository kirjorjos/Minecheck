import org.gradle.api.publish.maven.MavenPublication

plugins {
  `java-gradle-plugin`
  `maven-publish`
  id("com.diffplug.spotless") version "8.10.2"
}

group = "net.minecheck"

// The plugin ships with the mod release, so it reads the same single version source as the tree
// instead of carrying a second copy that would have to be bumped by hand every release.
val rootGradleProperties = file("../../gradle.properties")

version =
  providers.gradleProperty("minecheck.version").orNull
    ?: Regex("(?m)^minecheck\\.version\\s*=\\s*(\\S+)\\s*$")
      .find(rootGradleProperties.readText())
      ?.groupValues
      ?.get(1)
    ?: "0.1.0"

java { toolchain { languageVersion.set(JavaLanguageVersion.of(17)) } }

repositories {
  // Mirrors before Central, same reason as the root settings: cold CI runners hit HTTP 429s on
  // Maven Central while resolving the formatter and test dependencies.
  maven("https://maven.aliyun.com/repository/public")
  maven("https://repo.huaweicloud.com/repository/maven")
  mavenCentral()
}

dependencies {
  api("com.google.code.gson:gson:2.11.0")
  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  // Gradle 9 no longer loads the JUnit Platform launcher implicitly, so the executor cannot start
  // without it even though the engine itself is present.
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

gradlePlugin {
  plugins {
    create("minecheckTest") {
      id = "net.minecheck"
      implementationClass = "net.minecheck.gradle.MinecheckLifecyclePlugin"
      displayName = "Minecheck lifecycle test"
      description =
        "Runs the headless Minecraft lifecycle test (creating/joining worlds and servers via Lua scripts) as part of the Gradle build"
    }
  }
}

spotless {
  java {
    googleJavaFormat("1.28.0")
    removeUnusedImports()
    importOrder()
    formatAnnotations()
    replaceRegex(
      "collapseEmptyCatch",
      "(catch\\s*\\([^)]*\\)[ \\t]*)\\{[ \\t]*\\r?\\n[ \\t]*\\}",
      "$1{ }",
    )
    trimTrailingWhitespace()
    endWithNewline()
  }
  kotlinGradle { ktfmt("0.54").googleStyle() }
}

tasks.named<Test>("test") { useJUnitPlatform() }

publishing {
  publications {
    withType<MavenPublication>().configureEach {
      pom {
        name.set("Minecheck Gradle Plugin")
        description.set("Runs the Minecheck lifecycle tests and screenshot baselines from Gradle")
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
