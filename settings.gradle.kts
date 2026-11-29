pluginManagement {
  repositories {
    maven("https://maven.kikugie.dev/releases")
    maven("https://maven.wagyourtail.xyz/releases")
    maven("https://maven.wagyourtail.xyz/snapshots")
    mavenCentral()
    gradlePluginPortal { content { excludeGroup("org.apache.logging.log4j") } }
  }
}

// Stonecutter and unimined both pull kotlinx-serialization, at versions far enough apart that
// only one of them can run. Stonecutter needs the 1.8 GeneratedSerializer SPI, unimined needs the
// 1.6+ JsonBuilder API, so resolve the classpath to a release that satisfies both.
buildscript {
  repositories { mavenCentral() }
  configurations.classpath { resolutionStrategy.force("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1") }
}

plugins {
  id("dev.kikugie.stonecutter") version "0.9.8"
  id("xyz.wagyourtail.unimined") version "1.4.1" apply false
  id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "Minecheck"

stonecutter { create(rootProject, file("versions.json")) }

include(":common")

project(":common").projectDir = file("src/common")

include(":platform-api")

project(":platform-api").projectDir = file("src/platform-api")

include(":fabric-mod")

project(":fabric-mod").projectDir = file("src/fabric/mod")

include(":quilt-mod")

project(":quilt-mod").projectDir = file("src/quilt/mod")

include(":forge-mod")

project(":forge-mod").projectDir = file("src/forge/mod")

include(":neoforge-mod")

project(":neoforge-mod").projectDir = file("src/neoforge/mod")

includeBuild("src/plugin")
