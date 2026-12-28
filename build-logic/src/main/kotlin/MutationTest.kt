import org.gradle.api.Project
import org.gradle.api.tasks.JavaExec
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import java.io.File

/**
 * Adds `mutationTest`: PIT breaks the module's domain code in small ways and lists the breaks no test noticed
 * (ADR-0026). A report, not a gate, so survivors never fail the build; a failing test does. It runs PIT's command line, because PIT's Gradle
 * plugin supports only plain Java modules. Screens and storage are left out by default: every break would start a UI
 * test, which takes minutes. `-Pmutate=com.konolin.idontknow.core.security.*` picks other classes.
 */
internal fun Project.registerMutationTest() {
    val pitest = configurations.create("pitest") { isCanBeConsumed = false }
    dependencies { add(pitest.name, catalogLibrary("pitest")) }

    val jvm = extensions.getByType<KotlinMultiplatformExtension>().jvm()
    val main = jvm.compilations.getByName("main")
    val test = jvm.compilations.getByName("test")
    val reports = layout.buildDirectory.dir("reports/mutation")

    tasks.register<JavaExec>("mutationTest") {
        group = "verification"
        description = "Breaks domain code on purpose and lists the breaks that no test noticed."
        dependsOn(test.compileAllTaskName)
        classpath = pitest + files(test.output.allOutputs, main.output.allOutputs, test.runtimeDependencyFiles)
        mainClass.set("org.pitest.mutationtest.commandline.MutationCoverageReport")

        val reportDirectory = reports.get().asFile
        val classes = providers.gradleProperty("mutate").getOrElse("com.konolin.idontknow.*.domain.*")
        args(
            "--reportDir", reportDirectory.path,
            "--targetClasses", classes,
            // Without this PIT also breaks the tests, which live in the same packages.
            "--mutableCodePaths", main.output.classesDirs.joinToString(",") { it.path },
            "--targetTests", "com.konolin.idontknow.*",
            "--excludedTestClasses", "*FlowTest",
            "--sourceDirs", "src/commonMain/kotlin",
            "--outputFormats", "HTML,CSV",
            "--timestampedReports=false",
            "--failWhenNoMutations=false",
            "--threads", "2",
            "--verbosity", "QUIET",
        )
        doFirst { reportDirectory.deleteRecursively() }
        doLast { reportSurvivors(reportDirectory, classes) }
    }
}

/** Prints each break that a test ran but didn't notice, or that no test reached, and writes the same to `survivors.txt`. */
private fun reportSurvivors(
    directory: File,
    classes: String,
) {
    val mutations = File(directory, "mutations.csv").takeIf { it.exists() }?.readLines().orEmpty().map { it.split(",") }
    // Columns: source file, class, mutator, method, line, result, killing test.
    val unnoticed = mutations.filter { it[5] == "SURVIVED" || it[5] == "NO_COVERAGE" }
    val summary =
        if (mutations.isEmpty()) {
            "Nothing to break: no code matches $classes."
        } else {
            "${mutations.size - unnoticed.size} of ${mutations.size} breaks noticed by a test. Not noticed:"
        }
    val lines =
        unnoticed
            .map { "${it[0]}:${it[4]} ${it[3]}: ${it[2].substringAfterLast('.').removeSuffix("Mutator")} (${it[5]})" }
            .distinct()
            .sorted()
    val report = (listOf(summary) + lines).joinToString("\n")
    directory.mkdirs()
    File(directory, "survivors.txt").writeText("$report\n")
    println(report)
}
