rootProject.name = "idontknow"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Repositories are declared here only, so a module can't quietly add another source of code.
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

// The smallest complete addon, which /new-addon copies. Only tests use it; the app never has it. Under a name of its
// own, because Gradle's `projects.…` can't start with an underscore.
include(":addons:addon-template")
project(":addons:addon-template").projectDir = file("addons/_template")

include(":androidApp")
include(":composeApp")
include(":core:addon-api")
include(":core:location")
include(":core:logging")
include(":core:notifications")
include(":core:security")
include(":core:storage")
include(":core:testing")
include(":core:ui")
include(":addons:bowel-tracker")
include(":addons:leaving-home")
