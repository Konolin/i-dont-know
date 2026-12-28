import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

// Convention plugins can't use the generated `libs.*` accessors, so they look entries up by name. A wrong name
// fails the build at configuration time.
private val Project.catalog: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun Project.catalogVersion(alias: String): String = catalog.findVersion(alias).get().requiredVersion

internal fun Project.catalogLibrary(alias: String): Provider<MinimalExternalModuleDependency> =
    catalog.findLibrary(alias).get()

internal fun Project.catalogBundle(alias: String): List<MinimalExternalModuleDependency> =
    catalog.findBundle(alias).get().get()
