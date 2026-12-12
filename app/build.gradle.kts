import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.serialization)
}

val releaseStoreFile = providers.gradleProperty("habitimer.release.storeFile").orNull
val releaseStorePassword = providers.gradleProperty("habitimer.release.storePassword").orNull
val releaseKeyAlias = providers.gradleProperty("habitimer.release.keyAlias").orNull
val releaseKeyPassword = providers.gradleProperty("habitimer.release.keyPassword").orNull
val hasReleaseSigning = !releaseStoreFile.isNullOrBlank() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "ru.jcdesign.habitimer"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "ru.jcdesign.habitimer"
        minSdk = 28
        targetSdk = 36
        versionCode = 3
        versionName = "2.0"
        val buildDate = providers.gradleProperty("habitimer.buildDate").orNull
            ?: DateTimeFormatter.ofPattern("MMM dd yyyy", Locale.ENGLISH)
                .withZone(ZoneOffset.UTC)
                .format(Instant.now())
        buildConfigField(
            "String",
            "BUILD_DATE",
            "\"$buildDate\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(requireNotNull(releaseStoreFile))
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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

val apkDateProvider = providers.gradleProperty("habitimer.apkDate")
    .orElse(providers.provider { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) })
val appVersionName = android.defaultConfig.versionName ?: "1.0"

base {
    archivesName.set(apkDateProvider.map { date -> "HabiTimer-v$appVersionName-$date" })
}

gradle.taskGraph.whenReady {
    val isReleasePackageTask = allTasks.any { task ->
        task.project == project &&
            (task.name.equals("assembleRelease", ignoreCase = true) ||
                task.name.equals("bundleRelease", ignoreCase = true))
    }
    if (isReleasePackageTask && !hasReleaseSigning) {
        error(
            "Missing release signing properties: set habitimer.release.storeFile, " +
                "habitimer.release.storePassword, habitimer.release.keyAlias, and " +
                "habitimer.release.keyPassword in Gradle properties."
        )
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

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.adaptive)
    implementation(libs.androidx.adaptive.layout)
    implementation(libs.androidx.adaptive.navigation3)

    implementation(libs.kotlinx.json.serialization)

    implementation(project(":core:ui"))
    implementation(project(":features:habits-login"))
    implementation(project(":features:habits-dashboard"))
    implementation(project(":features:habits-form"))
    implementation(project(":data:habits"))
    implementation(project(":data:security"))
    implementation(project(":database"))

    testImplementation(libs.junit)
}
