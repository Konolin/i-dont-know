plugins {
    id("idontknow.compose")
    id("idontknow.room")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.addons.boweltracker"
    }

    sourceSets {
        commonMain.dependencies {
            // `api`: the addon's public class shows types of these.
            api(projects.core.addonApi)
            implementation(projects.core.storage)
            implementation(projects.core.ui)
            implementation(libs.datetime)
            implementation(libs.koin.composeViewmodel)
            implementation(libs.lifecycle.runtimeCompose)
            implementation(libs.navigationevent.compose)
            implementation(libs.serialization.json)
        }
        jvmTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.addons.boweltracker.resources"
    // So the tests of the whole app, in composeApp, can look up an addon's buttons.
    publicResClass = true
}

// TEMPORARY: to read why a test fails only on GitHub. Taken out again before review.
tasks.withType<Test>().configureEach {
    testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
}
