plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "ir.ef3.ipinfo"
    compileSdk = 35
    defaultConfig {
        applicationId = "ir.ef3.ipinfo"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
}
dependencies {
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}