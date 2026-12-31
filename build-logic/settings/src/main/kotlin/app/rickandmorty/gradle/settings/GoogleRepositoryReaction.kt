@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.ArtifactRepository
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class GoogleRepositoryReaction : Reaction<GoogleRepository, Settings> {
  override fun on(data: GoogleRepository, context: Settings, scope: ReactionScope) {
    val groups = data.includeGroupAndSubgroups().get()
    require(groups.isNotEmpty()) {
      "google { includeGroupAndSubgroups [...] } needs at least one group, or Google's Maven serves every group."
    }

    with(context.dependencyResolutionManagement.repositories) {
      moveToFront(google { content { groups.forEach(::includeGroupAndSubgroups) } })
    }
  }
}

private fun RepositoryHandler.moveToFront(repository: ArtifactRepository) {
  remove(repository)
  addFirst(repository)
}
