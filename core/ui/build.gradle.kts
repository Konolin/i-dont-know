// The look of the app (docs/design/direction.md): theme, font, icons and the parts that more than one screen uses.
plugins {
    id("idontknow.core")
    id("idontknow.compose")
}

kotlin {
    android {
        namespace = "com.konolin.idontknow.core.ui"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.addonApi)
        }
    }
}

compose.resources {
    packageOfResClass = "com.konolin.idontknow.core.ui.resources"
    // So the tests of the whole app can look up the back button and the font's licence.
    publicResClass = true
}
