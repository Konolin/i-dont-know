plugins {
    id("idontknow.core")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.addonapi"
    }

    sourceSets {
        commonMain.dependencies {
            // Part of the contract's own types, so addons get them with it. Nothing else without amending ADR-0020.
            api(libs.compose.resources)
            api(libs.compose.runtime)
            api(libs.koin.core)
            api(libs.navigation3.runtime)
        }
    }
}
