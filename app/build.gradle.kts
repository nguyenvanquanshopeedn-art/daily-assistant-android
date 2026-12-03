plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.dailyassistant.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dailyassistant.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(
        "com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.7.0"
    )
}
