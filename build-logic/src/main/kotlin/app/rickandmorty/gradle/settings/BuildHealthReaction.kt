package app.rickandmorty.gradle.settings

import app.rickandmorty.gradle.util.configure
import com.autonomousapps.DependencyAnalysisExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class BuildHealthReaction : Reaction<BuildHealthSettings, Settings> {
  override fun on(data: BuildHealthSettings, context: Settings, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.autonomousapps.build-health")

      configure<DependencyAnalysisExtension> {
        issues {
          all {
            onAny { severity("fail") }
            onUsedTransitiveDependencies { severity("ignore") }
          }
        }

        abi {
          exclusions { ignoreGeneratedCode() }
        }
      }
    }
  }
}
