// The phone's position, once, when the user asks for it (ADR-0018).
plugins {
    id("idontknow.core")
    id("idontknow.compose")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.location"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.coroutines.core)
            api(libs.koin.core)
            api(projects.core.logging)
            implementation(libs.compose.material3)
        }
        // The system's own location button, which Google Play asks for (ADR-0018).
        androidMain.dependencies { implementation(libs.androidx.locationbutton.compose) }
        jvmTest.dependencies { implementation(projects.core.testing) }
    }
}
