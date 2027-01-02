package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.mikepenz.aboutlibraries.plugin.AboutLibrariesExtension
import com.mikepenz.aboutlibraries.plugin.StrictMode
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AboutLibrariesReaction : Reaction<AboutLibraries, Project> {
  override fun on(data: AboutLibraries, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.mikepenz.aboutlibraries.plugin")

      configure<AboutLibrariesExtension> {
        export {
          // Everything the license settings screen does not show, to keep the asset small.
          excludeFields.set(
            setOf("License.content", "Library.description", "Library.funding", "Library.tag"),
          )
        }

        library { requireLicense.set(true) }

        license {
          allowedLicenses.set(setOf("ASDKL", "Apache-2.0", "BSD-3-Clause", "MIT"))
          strictMode.set(StrictMode.FAIL)
        }
      }
    }
  }
}
