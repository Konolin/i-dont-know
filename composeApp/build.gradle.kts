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
            api(projects.core.location)
            api(projects.core.notifications)
            implementation(projects.addons.bowelTracker)
            implementation(projects.addons.leavingHome)
            implementation(projects.core.security)
            implementation(projects.core.ui)
            implementation(libs.datetime)
            implementation(libs.koin.composeViewmodel)
            implementation(libs.lifecycle.runtimeCompose)
            implementation(libs.lifecycle.viewmodelNavigation3)
            implementation(libs.navigation3.ui)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        jvmTest.dependencies {
            // A real addon for the shell's tests. The app itself doesn't have it.
            implementation(projects.addons.addonTemplate)
            implementation(libs.koin.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.resources"
}
