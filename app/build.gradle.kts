plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.lastwitness.game"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.lastwitness.sequel"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "2.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../keystore/lastwitness.jks")
            storePassword = "lastwitness"
            keyAlias = "lastwitness"
            keyPassword = "lastwitness"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    // Shared assets (fonts) live in /assets and are used by both Android and Windows builds.
    sourceSets["main"].assets.srcDir("../assets")

    lint { abortOnError = false }
}

dependencies {
    implementation(project(":core"))
}
