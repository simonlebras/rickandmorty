package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal class AndroidLibraryReaction : Reaction<AndroidLibrary, Project> {
  override fun on(data: AndroidLibrary, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.android.library")

      configure<KotlinAndroidProjectExtension> { explicitApi() }
      configureKotlin()
      addSecurityLints()

      configure<LibraryExtension> {
        configureAndroidCommon()
        namespace = data.namespace().get()
        androidResources.enable = data.androidResources().get()

        buildTypes {
          release { isDefault = true }
        }
        testBuildType = "release"
      }

      configure<LibraryAndroidComponentsExtension> {
        beforeVariants { builder ->
          if (builder.buildType == "debug") {
            builder.enable = false
          }

          builder.androidTest.enable = isAndroidTestEnabled
        }
      }

      data.dependencies().orNull?.addTo()
    }
  }
}
