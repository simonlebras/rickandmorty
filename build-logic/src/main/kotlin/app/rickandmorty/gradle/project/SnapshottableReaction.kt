package app.rickandmorty.gradle.project

import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class SnapshottableReaction : Reaction<Snapshottable, Project> {
  override fun on(data: Snapshottable, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.tunjid.snapshottable")
    }
  }
}
