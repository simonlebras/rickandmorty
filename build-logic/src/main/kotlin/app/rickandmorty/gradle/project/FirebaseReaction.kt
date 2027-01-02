package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.ApplicationExtension
import com.google.firebase.perf.plugin.FirebasePerfExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class FirebaseReaction : Reaction<Firebase, Project> {
  override fun on(data: Firebase, context: Project, scope: ReactionScope) {
    with(context) {
      if (!isFirebaseEnabled) return

      pluginManager.withPlugin("com.android.application") {
        val libs = libsCatalog()
        pluginManager.apply("com.google.gms.google-services")
        pluginManager.apply("com.google.firebase.crashlytics")
        pluginManager.apply("com.google.firebase.firebase-perf")

        configure<ApplicationExtension> {
          buildTypes {
            debug {
              configure<FirebasePerfExtension> { setInstrumentationEnabled(false) }
            }
          }
        }

        dependencies.add(
          "implementation",
          dependencies.platform(libs.requireLibrary("firebase-bom")),
        )
        dependencies.add("implementation", libs.requireLibrary("firebase-crashlytics"))
        dependencies.add("implementation", libs.requireLibrary("firebase-perf"))
      }
    }
  }
}

private val Project.isFirebaseEnabled: Boolean
  get() = layout.projectDirectory.file("google-services.json").asFile.exists()
