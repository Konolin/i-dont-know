// Compose Multiplatform UI in a shared module, with its string resources and UI tests.
plugins {
    id("idontknow.kmp.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    android {
        // Off by default in this Android plugin; without it Compose resources are missing from the app.
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(catalogLibrary("compose-runtime"))
            implementation(catalogLibrary("compose-foundation"))
            implementation(catalogLibrary("compose-material3"))
            implementation(catalogLibrary("compose-ui"))
            implementation(catalogLibrary("compose-resources"))
        }
        commonTest.dependencies {
            implementation(catalogLibrary("compose-uiTest"))
        }
    }
}
