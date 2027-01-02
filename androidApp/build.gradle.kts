plugins {
    id("idontknow.android.application")
}

android {
    namespace = "com.konolin.idontknow"

    defaultConfig {
        applicationId = "com.konolin.idontknow"
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(projects.core.location)
    implementation(projects.core.notifications)
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.kotlin.testJunit)
}
