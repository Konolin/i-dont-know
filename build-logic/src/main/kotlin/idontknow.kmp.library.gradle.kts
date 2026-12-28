import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// A shared module: Android and iOS, plus a JVM target that exists only so tests run fast on Linux (ADR-0022).
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("idontknow.quality")
}

kotlin {
    jvmToolchain(catalogVersion("java").toInt())

    android {
        compileSdk {
            version = release(catalogVersion("android-compileSdk").toInt()) {
                minorApiLevel = catalogVersion("android-compileSdkMinor").toInt()
            }
        }
        minSdk = catalogVersion("android-minSdk").toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()

    sourceSets {
        commonTest.dependencies {
            implementation(catalogLibrary("kotlin-test"))
            implementation(catalogLibrary("coroutines-test"))
        }
    }
}

// On a multiplatform module `detekt` itself has no sources, so `check` would pass without looking at any code.
tasks.named("check") {
    dependsOn(
        tasks.withType<Detekt>().matching { it.name.endsWith("SourceSet") || it.name.endsWith("Jvm") },
    )
}

registerMutationTest()
