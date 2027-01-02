// Alarms and notifications, for what an addon does while the app isn't open (ADR-0029, ADR-0031).
plugins {
    id("idontknow.core")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.notifications"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.addonApi)
            api(libs.coroutines.core)
            api(libs.koin.core)
        }
    }
}
