package app.rickandmorty.gradle.project

import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class SerializationReaction : Reaction<Serialization, Project> {
  override fun on(data: Serialization, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
    }
  }
}
