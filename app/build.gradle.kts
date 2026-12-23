plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.temproot.nova"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.temproot.nova"
        minSdk = 23
        targetSdk = 35
        versionCode = 15
        versionName = "7.0.0"
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    dependencies {
        implementation("dev.rikka.shizuku:api:13.1.5")
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
