plugins {
    id("idontknow.core")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.logging"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kermit)
            api(libs.koin.core)
            api(libs.okio)
        }
    }
}
