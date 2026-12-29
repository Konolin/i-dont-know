plugins {
    id("idontknow.core")
    id("idontknow.room")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.storage"
    }

    sourceSets {
        commonMain.dependencies {
            // Addons write their database, DAOs and Koin module against these.
            api(projects.core.addonApi)
            api(libs.coroutines.core)
            api(libs.room.runtime)
            api(libs.okio)
            api(projects.core.logging)
            implementation(libs.datastore.okio)
            implementation(libs.serialization.json)
            implementation(libs.sqlite.bundled)
        }
        jvmTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.turbine)
        }
    }
}
