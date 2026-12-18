plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.zyan.monkemodmanager"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zyan.monkemodmanager"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }
}
