@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import org.gradle.api.initialization.Settings
import org.gradle.api.initialization.resolve.RepositoriesMode
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class RepositoriesPolicyReaction : Reaction<RepositoriesPolicy, Settings> {
  override fun on(data: RepositoriesPolicy, context: Settings, scope: ReactionScope) {
    with(context) {
      dependencyResolutionManagement.repositoriesMode.set(
        data.mode().map(RepositoriesModeOption::toRepositoriesMode),
      )
    }
  }
}

private fun RepositoriesModeOption.toRepositoriesMode(): RepositoriesMode =
  when (this) {
    RepositoriesModeOption.preferProject -> RepositoriesMode.PREFER_PROJECT
    RepositoriesModeOption.preferSettings -> RepositoriesMode.PREFER_SETTINGS
    RepositoriesModeOption.failOnProjectRepos -> RepositoriesMode.FAIL_ON_PROJECT_REPOS
  }
