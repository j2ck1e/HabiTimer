// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.dagger.hilt.android) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.serialization) apply false
}

subprojects {
    apply(plugin = "dev.detekt")

    detekt {
        buildUponDefaultConfig = true
        allRules = false
        config.setFrom("$rootDir/config/detekt/detekt.yml")
        baseline = file("$rootDir/config/detekt/baseline-${project.name}.xml")
    }

    // Разрешаем запуск detekt сразу после detektBaseline (Gradle 9.3+ validation)
    tasks.matching { it.name == "detekt" }.configureEach {
        mustRunAfter(tasks.matching { it.name == "detektBaseline" })
    }
}
