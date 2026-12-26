plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.mt5smartoverlay"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.mt5smartoverlay"
        minSdk = 26
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }
}
