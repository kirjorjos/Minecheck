plugins { java }

// 1.21 ships class files javac 17 cannot read, so the shared modules target 21. The toolchain
// picks the javac; the compatibility has to be set as well, or it follows the JVM running Gradle,
// and the published org.gradle.jvm.version with it: a daemon on JDK 25 made this module advertise
// 25 and no 1.21 node could resolve it.
java {
  toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

repositories { mavenCentral() }

dependencies {
  implementation(project(":platform-api"))
  implementation("com.google.code.gson:gson:2.11.0")
  implementation("org.luaj:luaj-jse:3.0.1")

  testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<Test>("test") {
  useJUnitPlatform()
  // Some tests run the suite's own Lua scripts (`tests/scripts`) rather than a copy of the logic,
  // so a change to what the suite asserts cannot leave a test asserting the old behaviour.
  systemProperty(
    "minecheck.scriptsDir",
    layout.projectDirectory.dir("../../tests/scripts").asFile.absolutePath,
  )
  // The script is read at run time, so without this the test task stays up-to-date after the very
  // change the guard exists to catch.
  inputs.file(layout.projectDirectory.file("../../tests/scripts/beacon-payment.lua"))
}
