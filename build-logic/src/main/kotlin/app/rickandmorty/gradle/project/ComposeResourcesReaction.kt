package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

internal class ComposeResourcesReaction : Reaction<ComposeResources, Project> {
  override fun on(data: ComposeResources, context: Project, scope: ReactionScope) {
    require(scope.ancestor(KmpLibrary::class.java).isPresent) {
      "compose { resources { ... } } is only supported in kmpLibrary."
    }

    with(context) {
      pluginManager.withPlugin("org.jetbrains.compose") {
        configure<ComposeExtension> {
          configure<ResourcesExtension> {
            packageOfResClass = data.packageOfResClass().get()
            publicResClass = data.publicResClass().get()
          }
        }
      }
    }
  }
}
