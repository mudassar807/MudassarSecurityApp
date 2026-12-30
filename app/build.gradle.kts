plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")\n    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mudassar.security"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mudassar.security"
        minSdk = 23
        targetSdk = 35
        versionCode = 61
        versionName = "6.1.0"
    }

    // Keep Java and Kotlin bytecode targets aligned for Android builds.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
\n\ndependencies {\n    implementation("androidx.activity:activity-compose:1.10.1")\n    implementation("androidx.compose.ui:ui:1.7.8")\n    implementation("androidx.compose.ui:ui-tooling-preview:1.7.8")\n    implementation("androidx.compose.material3:material3:1.3.1")\n    debugImplementation("androidx.compose.ui:ui-tooling:1.7.8")\n}\n