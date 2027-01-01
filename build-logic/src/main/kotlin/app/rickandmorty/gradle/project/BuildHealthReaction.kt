package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.autonomousapps.DependencyAnalysisSubExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class BuildHealthReaction : Reaction<BuildHealth, Project> {
  override fun on(data: BuildHealth, context: Project, scope: ReactionScope) {
    with(context) {
      val excludes = data.excludeUnused().orEmpty()
      if (excludes.isEmpty()) return

      val libs = libsCatalog()
      pluginManager.withPlugin("com.autonomousapps.dependency-analysis") {
        configure<DependencyAnalysisSubExtension> {
          issues {
            onUnusedDependencies {
              excludes.forEach { dependency: DependencyNotation ->
                when (dependency) {
                  is DependencyNotation.StringValue -> exclude(dependency.value())
                  is DependencyNotation.SymbolValue ->
                    exclude(libs.requireLibrary(dependency.value()))
                }
              }
            }
          }
        }
      }
    }
  }
}
