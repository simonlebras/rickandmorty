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

    freeCompilerArgs.addAll("-Xcollection-literals")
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
  implementation(libs.truth)

  implementation(plugin(libs.plugins.aboutlibraries))
  implementation(plugin(libs.plugins.android.application))
  implementation(plugin(libs.plugins.android.library))
  implementation(plugin(libs.plugins.android.lint))
  implementation(plugin(libs.plugins.android.multiplatformlibrary))
  implementation(plugin(libs.plugins.android.settings))
  implementation(plugin(libs.plugins.android.test))
  implementation(plugin(libs.plugins.androidx.baselineprofile))
  implementation(plugin(libs.plugins.androidx.room))
  implementation(plugin(libs.plugins.buildhealth))
  implementation(plugin(libs.plugins.compose.compiler))
  implementation(plugin(libs.plugins.compose.multiplatform))
  implementation(plugin(libs.plugins.firebase.crashlytics))
  implementation(plugin(libs.plugins.firebase.perf))
  implementation(plugin(libs.plugins.googleservices))
  implementation(plugin(libs.plugins.gradle.commoncustomuserdata))
  implementation(plugin(libs.plugins.gradle.develocity))
  implementation(plugin(libs.plugins.kotlin.multiplatform))
  implementation(plugin(libs.plugins.kotlin.serialization))
  implementation(plugin(libs.plugins.ksp))
  implementation(plugin(libs.plugins.metro))
  implementation(plugin(libs.plugins.snapshottable))
  implementation(plugin(libs.plugins.tapmoc))

  lintChecks(libs.androidx.gradle.lints)
}

private fun plugin(plugin: Provider<PluginDependency>) = plugin.map {
  "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version.requiredVersion}"
}
