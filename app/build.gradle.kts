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
        targetSdk = 28
        versionCode = 10
        versionName = "4.3.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
