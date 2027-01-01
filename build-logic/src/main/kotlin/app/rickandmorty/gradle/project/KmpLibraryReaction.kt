package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.Lint
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class KmpLibraryReaction : Reaction<KmpLibrary, Project> {
  override fun on(data: KmpLibrary, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.android.lint")
      pluginManager.apply("org.jetbrains.kotlin.multiplatform")

      configureKotlin(data.optIn().orEmpty())
      configure<Lint> { configureLint() }

      configure<KotlinMultiplatformExtension> {
        applyDefaultHierarchyTemplate()

        iosArm64()
        iosSimulatorArm64()
        jvm()

        explicitApi()

        data.dependencies().orNull?.let { commonDependencies ->
          sourceSets.named("commonMain") {
            commonDependencies.addTo(apiConfigurationName, implementationConfigurationName)
          }
        }

        data.sourceSets().orEmpty().forEach { (sourceSetName, sourceSet) ->
          sourceSet.dependencies().orNull?.let { sourceSetDependencies ->
            sourceSets.named(sourceSetName.value()) {
              sourceSetDependencies.addTo(apiConfigurationName, implementationConfigurationName)
            }
          }
        }
      }
    }
  }
}
