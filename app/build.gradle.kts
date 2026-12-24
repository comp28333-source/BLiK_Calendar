import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val vp = Properties().apply {
    file("../version.properties").inputStream().use { load(it) }
}
val vMajor = vp.getProperty("VERSION_MAJOR").toInt()
val vMinor = vp.getProperty("VERSION_MINOR").toInt()
val vPatch = vp.getProperty("VERSION_PATCH").toInt()
val ghRun = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0

android {
    namespace = "com.blik.calendar"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.blik.calendar"
        minSdk = 26
        targetSdk = 35
        versionCode = vMajor * 10000 + vMinor * 100 + vPatch + ghRun
        versionName = "$vMajor.$vMinor.$vPatch"
        base.archivesName.set("Dezhurstvo-v$versionName")
    }
    signingConfigs {
        create("release") {
            storeFile = file("signing.jks")
            storePassword = "appkey2026"
            keyAlias = "appkey"
            keyPassword = "appkey2026"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}
