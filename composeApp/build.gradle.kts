plugins {
    id("idontknow.compose")
    id("idontknow.room")
}

kotlin {
    android {
        // The app module owns "com.konolin.idontknow"; two modules can't share a namespace.
        namespace = "com.konolin.idontknow.shell"
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            // `api`: the platform entry points start the shell and pass addons and Koin types through.
            api(projects.core.addonApi)
            implementation(projects.core.logging)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        jvmTest.dependencies {
            // Only proves that Room 3 compiles and runs; moves to core/storage with 000 T3.
            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.resources"
}
