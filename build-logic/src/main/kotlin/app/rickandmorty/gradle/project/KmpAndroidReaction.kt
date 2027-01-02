package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class KmpAndroidReaction : Reaction<KmpAndroid, Project> {
  override fun on(data: KmpAndroid, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.android.kotlin.multiplatform.library")
      addSecurityLints()

      pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        configure<KotlinMultiplatformExtension> {
          configure<KotlinMultiplatformAndroidLibraryTarget> {
            namespace = data.namespace().get()
            androidResources.enable = data.androidResources().get()
            localDependencySelection { selectBuildTypeFrom.set(["release"]) }
            val keepRules = data.consumerKeepRules().orEmpty()
            if (keepRules.isNotEmpty()) {
              @Suppress("UnstableApiUsage")
              optimization { consumerKeepRules.files(*keepRules.toTypedArray()) }
            }
          }

          data.dependencies().orNull?.let { androidDependencies ->
            sourceSets.named("androidMain") {
              androidDependencies.addTo(apiConfigurationName, implementationConfigurationName)
            }
          }
        }
      }
    }
  }
}
