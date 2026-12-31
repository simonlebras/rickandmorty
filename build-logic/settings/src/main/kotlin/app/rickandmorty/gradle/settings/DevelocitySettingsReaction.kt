@file:Suppress("UnstableApiUsage")

package app.rickandmorty.gradle.settings

import com.gradle.develocity.agent.gradle.DevelocityConfiguration
import org.gradle.api.initialization.Settings
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class DevelocitySettingsReaction : Reaction<DevelocitySettings, Settings> {
  override fun on(data: DevelocitySettings, context: Settings, scope: ReactionScope) {
    val scan = data.buildScan()
    val shouldPublish = scan.publishing().get().shouldPublish(context.providers)

    context.configure<DevelocityConfiguration> {
      buildScan {
        termsOfUseUrl.set(scan.termsOfUseUrl())
        termsOfUseAgree.set(scan.termsOfUseAgree().map(TermsOfUseAgreement::value))
        publishing.onlyIf { shouldPublish }
      }
    }
  }
}

private fun BuildScanPublishing.shouldPublish(providers: ProviderFactory): Boolean =
  when (this) {
    BuildScanPublishing.always -> true
    BuildScanPublishing.never -> false
    BuildScanPublishing.onCi -> providers.environmentVariable("CI").orNull == "true"
  }
