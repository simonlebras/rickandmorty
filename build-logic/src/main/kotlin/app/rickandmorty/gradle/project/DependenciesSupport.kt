package app.rickandmorty.gradle.project

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider

internal fun Project.libsCatalog(): VersionCatalog =
  extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

internal fun VersionCatalog.requireLibrary(
  alias: String,
): Provider<MinimalExternalModuleDependency> =
  findLibrary(alias).orElseThrow {
    IllegalArgumentException("Library '$alias' was not found in gradle/libs.versions.toml.")
  }

internal fun <T> Provider<List<T>>.orEmpty(): List<T> = getOrElse(emptyList())

internal fun <K, V> Provider<Map<K, V>>.orEmpty(): Map<K, V> = getOrElse(emptyMap())

internal fun DependencyNotation.toNotation(project: Project, libs: VersionCatalog): Any =
  when (this) {
    is DependencyNotation.StringValue -> {
      val path = value()
      require(path.startsWith(":")) {
        "Project dependency '$path' must start with ':' (use :$path for a version-catalog library)."
      }
      project.dependencies.project(mapOf("path" to path))
    }
    is DependencyNotation.SymbolValue -> libs.requireLibrary(value())
  }

context(project: Project)
internal fun Dependencies.addTo(
  apiConfiguration: String = "api",
  implementationConfiguration: String = "implementation",
) {
  api().orEmpty().addTo(apiConfiguration)
  implementation().orEmpty().addTo(implementationConfiguration)
}

context(project: Project)
internal fun TestDependencies.addTo() {
  implementation().orEmpty().addTo("implementation")
}

context(project: Project)
internal fun AppDependencies.addTo() {
  implementation().orEmpty().addTo("implementation")
  debugImplementation().orEmpty().addTo("debugImplementation")
  releaseImplementation().orEmpty().addTo("releaseImplementation")
  compileOnly().orEmpty().addTo("compileOnly")
  runtimeOnly().orEmpty().addTo("runtimeOnly")
  debugRuntimeOnly().orEmpty().addTo("debugRuntimeOnly")
}

context(project: Project)
private fun List<DependencyNotation>.addTo(configuration: String) {
  if (isEmpty()) return
  val libs = project.libsCatalog()
  forEach { project.dependencies.add(configuration, it.toNotation(project, libs)) }
}
