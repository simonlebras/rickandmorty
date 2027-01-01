package app.rickandmorty.gradle.project

import androidx.baselineprofile.gradle.producer.BaselineProfileProducerExtension
import app.rickandmorty.gradle.util.configure
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class TestBaselineProfileReaction : Reaction<TestBaselineProfile, Project> {
  override fun on(data: TestBaselineProfile, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("androidx.baselineprofile")

      configure<BaselineProfileProducerExtension> {
        managedDevices += data.managedDevices().get()
        useConnectedDevices = false
      }
    }
  }
}
