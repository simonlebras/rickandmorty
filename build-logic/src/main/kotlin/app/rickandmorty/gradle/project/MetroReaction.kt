package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.autonomousapps.DependencyAnalysisSubExtension
import dev.zacsweers.metro.gradle.ExperimentalMetroGradleApi
import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class MetroReaction : Reaction<Metro, Project> {
  @OptIn(ExperimentalMetroGradleApi::class)
  override fun on(data: Metro, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("dev.zacsweers.metro")

      configure<MetroPluginExtension> {
        enableDerivedBindings.set(true)
        generateContributionProviders.set(true)
      }

      val metroRuntime = libsCatalog().requireLibrary("metro-runtime")

      pluginManager.withPlugin("com.autonomousapps.dependency-analysis") {
        configure<DependencyAnalysisSubExtension> {
          issues {
            onIncorrectConfiguration { exclude(metroRuntime) }
          }
        }
      }
    }
  }
}
