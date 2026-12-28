import dev.detekt.gradle.Detekt

// detekt, ktlint and Kover for every module. Applied by the other convention plugins.
plugins {
    id("dev.detekt")
    id("org.jlleitschuh.gradle.ktlint")
    id("org.jetbrains.kotlinx.kover")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

// Generated code (Compose resources, Room) isn't ours to style. Both tools see it as part of the source sets.
tasks.withType<Detekt>().configureEach {
    exclude { it.file.invariantSeparatorsPath.contains("/build/") }
}

ktlint {
    version = catalogVersion("ktlint")
    filter {
        exclude { it.file.invariantSeparatorsPath.contains("/build/") }
    }
}

// Tools that run on their own classpath don't see build-logic's constraints. App configurations are left alone.
configurations
    .matching { it.name == "androidLintTool" || it.name == "detekt" || it.name.matches(Regex("ksp.*ProcessorClasspath")) }
    .configureEach {
        catalogBundle("patchedBuildTools").forEach { patched ->
            dependencyConstraints.add(project.dependencies.constraints.create(patched))
        }
    }
