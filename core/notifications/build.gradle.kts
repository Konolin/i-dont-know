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

// Most of this module talks to Android and only runs on a phone, so the coverage alarm (DEC-0013) would count lines
// that no JVM test can run. The emulator sees them from 004 T13 on.
kover {
    reports {
        filters {
            excludes {
                classes(
                    "com.konolin.idontknow.core.notifications.Android*",
                    "com.konolin.idontknow.core.notifications.AlarmReceiver*",
                    "com.konolin.idontknow.core.notifications.SystemReceiver*",
                    "com.konolin.idontknow.core.notifications.ReceiversKt*",
                    "com.konolin.idontknow.core.notifications.PendingIntentsKt*",
                    "com.konolin.idontknow.core.notifications.NotificationOpenActivity*",
                )
            }
        }
    }
}
