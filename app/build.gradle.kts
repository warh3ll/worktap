plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.warh3ll.workoutpad"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.warh3ll.workoutpad"
        minSdk = 26
        targetSdk = 35
        // CI sets these from the git tag / run number so every release is installable over the last.
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = System.getenv("VERSION_NAME") ?: "0.0.0-dev"
    }

    // Personal-use key, kept in the repo on purpose: Obtainium/Android only accept an update
    // if it is signed with the same key as the installed version, so it must never change.
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("release.keystore")
            storePassword = "workoutpad"
            keyAlias = "workoutpad"
            keyPassword = "workoutpad"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
    // Drag-to-reorder for the home grid (Apache 2.0). 3.1.0 builds against Compose 1.7 and Kotlin 2.0.21.
    implementation("sh.calvin.reorderable:reorderable:3.1.0")

    testImplementation("junit:junit:4.13.2")
}
