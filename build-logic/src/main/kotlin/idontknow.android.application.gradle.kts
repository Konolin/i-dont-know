// The Android app itself. AGP 9 compiles Kotlin without a separate Kotlin plugin.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("idontknow.quality")
}

kotlin {
    jvmToolchain(catalogVersion("java").toInt())
}

android {
    compileSdk {
        version = release(catalogVersion("android-compileSdk").toInt()) {
            minorApiLevel = catalogVersion("android-compileSdkMinor").toInt()
        }
    }

    defaultConfig {
        minSdk = catalogVersion("android-minSdk").toInt()
        targetSdk = catalogVersion("android-targetSdk").toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        warningsAsErrors = true
        // Dependabot proposes new versions; a release elsewhere must not turn an unrelated build red.
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }
}
