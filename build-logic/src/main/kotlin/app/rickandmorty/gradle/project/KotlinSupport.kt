package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.withType
import com.android.build.api.dsl.Lint
import com.gradleup.tapmoc.configureJavaCompatibility
import org.gradle.api.Project
import org.gradle.api.provider.ProviderFactory
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinNativeCompilerOptions
import org.jetbrains.kotlin.gradle.plugin.KotlinBasePlugin
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

internal fun Project.configureKotlin(extraOptIns: List<String> = emptyList()) {
  configureJavaCompatibility(17)

  plugins.withType<KotlinBasePlugin>().configureEach {
    tasks.withType<KotlinCompilationTask<*>>().configureEach {
      compilerOptions {
        progressiveMode.set(true)
        allWarningsAsErrors.convention(true)
        freeCompilerArgs.addAll(
          "-Xcollection-literals",
          "-Xcompanion-blocks-and-extensions",
          "-Xcontext-sensitive-resolution",
          "-Xname-based-destructuring=complete",
        )
        optIn.addAll(extraOptIns)

        when (this) {
          is KotlinJvmCompilerOptions -> freeCompilerArgs.add("-jvm-default=no-compatibility")
          is KotlinNativeCompilerOptions -> allWarningsAsErrors.convention(false)
        }
      }
    }
  }

  pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
    tasks.withType<KotlinCompilationTask<*>>().configureEach {
      compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")
    }
  }
}

internal fun Lint.configureLint() {
  checkDependencies = false
  checkReleaseBuilds = false
  warningsAsErrors = true
  disable.addAll(
    [
      "AndroidGradlePluginVersion",
      "GradleDependency",
      "GradleVersion",
      "Instantiatable",
      "ObsoleteLintCustomCheck",
      "OldTargetApi",
    ],
  )
}

internal fun ProviderFactory.getBooleanProperty(name: String, default: Boolean): Boolean =
  gradleProperty(name).orNull?.toBooleanStrict() ?: default
