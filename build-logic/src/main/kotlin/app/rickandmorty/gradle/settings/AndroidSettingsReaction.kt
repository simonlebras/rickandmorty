@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.SettingsExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AndroidSettingsReaction : Reaction<AndroidSettings, Settings> {
  override fun on(data: AndroidSettings, context: Settings, scope: ReactionScope) {
    with(context) {
      configure<SettingsExtension> {
        compileSdk {
          version =
            release(data.compileSdk().release().get()) {
              data.compileSdk().minorApiLevel().orNull?.let { minorApiLevel = it }
            }
        }
        minSdk { version = release(data.minSdk().get()) }
        targetSdk { version = release(data.targetSdk().get()) }
      }
    }
  }
}
