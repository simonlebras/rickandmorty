package app.rickandmorty.gradle.project

import androidx.baselineprofile.gradle.consumer.BaselineProfileConsumerExtension
import app.rickandmorty.gradle.util.configure
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AppBaselineProfileReaction : Reaction<AppBaselineProfile, Project> {
  override fun on(data: AppBaselineProfile, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("androidx.baselineprofile")

      configure<BaselineProfileConsumerExtension> {
        baselineProfileRulesRewrite = true
        dexLayoutOptimization = true
      }

      val producer = data.producer().get()
      require(producer.startsWith(":")) {
        "Baseline profile producer '$producer' must start with ':'."
      }
      dependencies.add("baselineProfile", dependencies.project(mapOf("path" to producer)))
    }
  }
}
