plugins {
    id("idontknow.compose")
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
            api(projects.core.storage)
            api(projects.core.logging)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.resources"
}
