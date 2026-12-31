@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import com.android.build.api.dsl.SettingsExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AndroidSettingsReaction : Reaction<AndroidSettings, Settings> {
  override fun on(data: AndroidSettings, context: Settings, scope: ReactionScope) {
    val compileSdkRelease = data.compileSdk().release().get()
    val compileSdkMinorApiLevel = data.compileSdk().minorApiLevel().orNull
    val minSdkRelease = data.minSdk().get()
    val targetSdkRelease = data.targetSdk().get()

    context.configure<SettingsExtension> {
      compileSdk {
        version =
          release(compileSdkRelease) {
            compileSdkMinorApiLevel?.let { minorApiLevel = it }
          }
      }
      minSdk { version = release(minSdkRelease) }
      targetSdk { version = release(targetSdkRelease) }
    }
  }
}
