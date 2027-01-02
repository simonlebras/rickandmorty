package app.rickandmorty.gradle.project

import androidx.room3.gradle.RoomExtension
import app.rickandmorty.gradle.util.configure
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class RoomReaction : Reaction<Room, Project> {
  override fun on(data: Room, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("androidx.room3")
      pluginManager.apply("com.google.devtools.ksp")

      val compilerDependency = libsCatalog().requireLibrary("androidx-room-compiler")

      configure<RoomExtension> {
        schemaDirectory(layout.projectDirectory.dir("schemas"))
      }

      pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        configure<KotlinMultiplatformExtension> {
          targets.configureEach {
            if (targetName != "metadata") {
              val configurationName = "ksp${targetName.replaceFirstChar(Char::uppercase)}"
              dependencies.add(configurationName, compilerDependency)
            }
          }
        }
      }
    }
  }
}
