package app.rickandmorty.gradle.dsl

import com.apollographql.apollo.gradle.api.ApolloExtension
import com.apollographql.apollo.gradle.api.Service
import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project

// Must be identical in every module for dependsOn/isADependencyOf to link.
private const val SERVICE_NAME = "rickandmorty"

public fun Project.apolloSchema(
  packageName: String,
  configuration: Service.() -> Unit = {},
): Unit =
  apolloService(packageName) {
    generateApolloMetadata.set(true)
    configuration()
  }

public fun Project.apolloOperations(packageName: String, schema: Project): Unit =
  apolloService(packageName) {
    generateAsInternal.set(true)
    dependsOn(schema)
  }

private fun Project.apolloService(packageName: String, configuration: Service.() -> Unit) {
  val libs = the<LibrariesForLibs>()

  configure<ApolloExtension> {
    service(SERVICE_NAME) {
      this.packageName.set(packageName)

      plugin(libs.apollo.normalized.cache.compiler.plugin)
      pluginArgument("com.apollographql.cache.packageName", packageName)

      configuration()
    }
  }
}
