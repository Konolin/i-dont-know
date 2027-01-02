// Fakes and shared suites for tests. Other modules may use it only in their test source sets, so it never ships.
plugins {
    id("idontknow.core")
    id("idontknow.compose")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.testing"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.addonApi)
            api(projects.core.location)
            api(projects.core.notifications)
            implementation(libs.koin.core)
            api(projects.core.security)
            api(libs.coroutines.test)
            api(libs.kotlin.test)
            implementation(libs.datetime)
        }
        // Outside a test source set nothing picks the test framework, so the shared suites name it.
        androidMain.dependencies { api(libs.kotlin.testJunit) }
        jvmMain.dependencies {
            api(libs.compose.uiTest)
            api(libs.kotlin.testJunit)
            api(projects.core.storage)
            implementation(libs.koin.composeViewmodel)
            implementation(libs.lifecycle.viewmodelCompose)
            implementation(libs.lifecycle.viewmodelNavigation3)
            implementation(libs.navigation3.ui)
            implementation(libs.navigationevent.compose)
            implementation(libs.sqlite.bundled)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.core.testing.resources"
}
