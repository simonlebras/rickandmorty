package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

internal class ComposeReaction : Reaction<Compose, Project> {
  override fun on(data: Compose, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

      pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        pluginManager.apply("org.jetbrains.compose")
      }

      configure<ComposeCompilerGradlePluginExtension> {
        stabilityConfigurationFiles.add(layout.settingsDirectory.file("compose-stability.conf"))

        val enableComposeCompilerReports =
          providers.getBooleanProperty(name = "ram.enableComposeCompilerReports", default = false)
        if (enableComposeCompilerReports) {
          val composeReportsFolder =
            layout.buildDirectory.map { buildDir -> buildDir.dir("reports").dir("compose") }
          reportsDestination.set(composeReportsFolder)
          metricsDestination.set(composeReportsFolder)
        }
      }

      val composeLints = libsCatalog().requireLibrary("slack-compose-lints")
      configurations
        .named { it == "lintChecks" }
        .configureEach {
          dependencies.addLater(composeLints)
        }
    }
  }
}
