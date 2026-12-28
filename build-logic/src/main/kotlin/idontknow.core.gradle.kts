// A core/* module: the API that addons build on, so everything public is declared on purpose and documented.
plugins {
    id("idontknow.kmp.library")
}

kotlin {
    explicitApi()
}

detekt {
    config.from(rootProject.file("config/detekt/core.yml"))
}
