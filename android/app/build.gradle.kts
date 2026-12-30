plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.kurukshetra.game"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kurukshetra.game"
        minSdk = 24
        targetSdk = 35
        versionCode = 11
        versionName = "1.10.0"
        // Base URL for AI-generated scene images (see README). Bundled
        // drawables take priority; the procedural art is the final fallback.
        buildConfigField("String", "IMAGE_BASE_URL", "\"${System.getenv("KK_IMAGE_BASE_URL") ?: "https://raw.githubusercontent.com/cak6897/kurukshetra/main/images"}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.02")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.android.billingclient:billing-ktx:7.1.1")
    testImplementation("junit:junit:4.13.2")
}
