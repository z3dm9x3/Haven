plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.zedmyx.havenapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zedmyx.havenapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.1"
    }
}
