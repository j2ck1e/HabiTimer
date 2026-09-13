plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.serialization)
}

val releaseStoreFile = providers.gradleProperty("habitimer.release.storeFile")
    .orNull
    ?: error("Missing habitimer.release.storeFile in Gradle properties")
val releaseStorePassword = providers.gradleProperty("habitimer.release.storePassword")
    .orNull
    ?: error("Missing habitimer.release.storePassword in Gradle properties")
val releaseKeyAlias = providers.gradleProperty("habitimer.release.keyAlias")
    .orNull
    ?: error("Missing habitimer.release.keyAlias in Gradle properties")
val releaseKeyPassword = providers.gradleProperty("habitimer.release.keyPassword")
    .orNull
    ?: error("Missing habitimer.release.keyPassword in Gradle properties")

android {
    namespace = "ru.jcdesign.habitimer"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "ru.jcdesign.habitimer"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file(releaseStoreFile)
            storePassword = releaseStorePassword
            keyAlias = releaseKeyAlias
            keyPassword = releaseKeyPassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.compiler)

    implementation(libs.androidx.security)

    implementation(libs.navigation.compose)

    implementation(libs.kotlinx.json.serialization)

    implementation(project(":core:ui"))
    implementation(project(":features:habits-login"))
    implementation(project(":features:habits-dashboard"))
    implementation(project(":features:habits-form"))
    implementation(project(":data:habits"))
    implementation(project(":data:security"))
    implementation(project(":database"))
}
