plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.clma.plugin.qrkit"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.clma.plugin.qrkit"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { compileOnly(project(":plugin-api-stub"))
    implementation("com.google.zxing:core:3.4.1") }
