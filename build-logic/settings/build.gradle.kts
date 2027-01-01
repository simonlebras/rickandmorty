import com.gradleup.tapmoc.configureJavaCompatibility

plugins {
  `java-gradle-plugin`
  id("xdl-gradle-plugin")
  alias(libs.plugins.android.lint)
  alias(libs.plugins.kotlin.jvm)
  alias(libs.plugins.kotlin.sam)
  alias(libs.plugins.tapmoc)
}

kotlin {
  compilerOptions {
    allWarningsAsErrors = true
  }

  explicitApi()
}

configureJavaCompatibility(21)

samWithReceiver { annotation(HasImplicitReceiver::class.qualifiedName!!) }

lint {
  warningsAsErrors = true
  disable += setOf("InternalGradleApiUsage", "NewerVersionAvailable")
}

tasks {
  validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
  }
}

dependencies {
  implementation(plugin(libs.plugins.android.settings))
  implementation(plugin(libs.plugins.gradle.commoncustomuserdata))
  implementation(plugin(libs.plugins.gradle.develocity))

  lintChecks(libs.androidx.gradle.lints)
}

private fun plugin(plugin: Provider<PluginDependency>) = plugin.map {
  "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version.requiredVersion}"
}
