@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class GoogleRepositoryReaction : Reaction<GoogleRepository, Settings> {
  override fun on(data: GoogleRepository, context: Settings, scope: ReactionScope) {
    with(context) {
      val groups = data.includeGroupAndSubgroups().get()
      require(groups.isNotEmpty()) {
        "google { includeGroupAndSubgroups [...] } needs at least one group, or Google's Maven serves every group."
      }

      with(dependencyResolutionManagement.repositories) {
        val googleRepository = google { content { groups.forEach(::includeGroupAndSubgroups) } }
        remove(googleRepository)
        addFirst(googleRepository)
      }
    }
  }
}
