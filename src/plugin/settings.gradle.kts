pluginManagement {
  repositories {
    // The included build does not inherit the root settings' mirrors. Formatter resolution
    // otherwise goes through the Gradle Plugin Portal to Maven Central, where cold runners get
    // HTTP 429s while resolving Spotless and its dependencies.
    maven("https://maven.aliyun.com/repository/gradle-plugin")
    maven("https://maven.aliyun.com/repository/public")
    maven("https://repo.huaweicloud.com/repository/maven")
    mavenCentral()
    gradlePluginPortal { content { excludeGroup("org.apache.logging.log4j") } }
  }
}

rootProject.name = "minecheck-gradle-plugin"
