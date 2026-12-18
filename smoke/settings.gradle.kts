pluginManagement {
    val binary = providers.gradleProperty("uihelper.smoke.binary").getOrElse("false").toBooleanStrict()
    if (!binary) includeBuild("../gradle/sfcompose-plugin")
    plugins {
        id("io.github.xiaotong6666.uihelper.glasmio-assets") version
            providers.gradleProperty("uihelper.glasmio.pluginVersion").getOrElse("0.1.0")
    }
    repositories {
        if (binary) mavenLocal()
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (providers.gradleProperty("uihelper.smoke.binary").getOrElse("false").toBooleanStrict()) mavenLocal()
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content {
                includeGroup("io.github.compose-fluent")
            }
        }
        maven("https://jitpack.io")
    }
}
rootProject.name = "uihelper-consumer-smoke"
include(":consumer")
if (!providers.gradleProperty("uihelper.smoke.binary").getOrElse("false").toBooleanStrict()) includeBuild("..")
