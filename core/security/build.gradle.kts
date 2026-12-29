// The encryption of export files (ADR-0019). The only module that may use a cryptography library.
plugins {
    id("idontknow.core")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.security"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.addonApi)
            api(projects.core.logging)
            implementation(libs.coroutines.core)
            implementation(libs.cryptography.core)
            implementation(libs.serialization.json)
        }
        androidMain.dependencies { implementation(libs.cryptography.providerJdk) }
        jvmMain.dependencies { implementation(libs.cryptography.providerJdk) }
    }
}
