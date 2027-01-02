package app.rickandmorty.gradle.project

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

internal fun CommonExtension.configureAndroidCommon() {
  defaultConfig.apply { testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }

  lint.configureLint()

  testOptions.animationsDisabled = true
}

internal fun Project.addSecurityLints() {
  val securityLints = libsCatalog().requireLibrary("android-tools-security-lints")
  configurations
    .named { it == "lintChecks" }
    .configureEach {
      dependencies.addLater(securityLints)
    }
}

internal val Project.isAndroidTestEnabled: Boolean
  get() = providers.getBooleanProperty(name = "ram.enableAndroidTest", default = false)
