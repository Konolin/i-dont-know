plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.gradle.android)
    implementation(libs.gradle.compose)
    implementation(libs.gradle.composeCompiler)
    implementation(libs.gradle.detekt)
    implementation(libs.gradle.kotlin)
    implementation(libs.gradle.kover)
    implementation(libs.gradle.ksp)
    implementation(libs.gradle.ktlint)
    implementation(libs.gradle.room)

    // Every module's plugin classpath gets these too, because it comes from this project.
    constraints {
        libs.bundles.patchedBuildTools.get().forEach { implementation(it) }
    }
}
