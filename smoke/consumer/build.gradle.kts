plugins {
    id("com.android.application") version "9.5.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21"
    id("io.github.xiaotong6666.uihelper.glasmio-assets")
}

// Binary mode supplies a publication version. Composite substitution ignores this fallback.
val uihelperVersion = providers.gradleProperty("uihelper.version").orElse("0")

android {
    namespace = "test.consumer"
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "test.consumer"
        minSdk = 29
        targetSdk = 37
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    buildFeatures { compose = true }
    sourceSets.getByName("main").res.srcDir("extra-res")
    // Installable only for local smoke testing; never use this key for a production release.
    buildTypes.getByName("release").signingConfig = signingConfigs.getByName("debug")
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3:1.6.0-alpha01")
    implementation("io.github.xiaotong6666:uihelper:${uihelperVersion.get()}")
}
