package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.TestExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AndroidTestReaction : Reaction<AndroidTest, Project> {
  override fun on(data: AndroidTest, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.android.test")

      configureKotlin()
      addSecurityLints()

      configure<TestExtension> {
        configureAndroidCommon()
        namespace = data.namespace().get()
        targetProjectPath = data.targetProjectPath().get()

        buildTypes {
          debug { matchingFallbacks += "release" }
        }

        testOptions { configureGradleManagedDevices() }
      }

      data.dependencies().orNull?.addTo()
    }
  }
}
