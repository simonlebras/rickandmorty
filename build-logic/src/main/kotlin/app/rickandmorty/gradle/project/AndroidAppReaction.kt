package app.rickandmorty.gradle.project

import app.rickandmorty.gradle.util.configure
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.HasUnitTestBuilder
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class AndroidAppReaction : Reaction<AndroidApp, Project> {
  override fun on(data: AndroidApp, context: Project, scope: ReactionScope) {
    with(context) {
      pluginManager.apply("com.android.application")

      configureKotlin()
      addSecurityLints()

      val settingsDirectory = layout.settingsDirectory
      val releaseKeystoreFile = settingsDirectory.file("keystore/release.jks").asFile
      val useReleaseKeystore = releaseKeystoreFile.exists()

      configure<ApplicationExtension> {
        configureAndroidCommon()
        namespace = data.namespace().get()

        defaultConfig {
          applicationId = data.applicationId().get()
          versionCode = data.versionCode().get()
          versionName = data.versionName().get()
        }

        androidResources { generateLocaleConfig = true }

        signingConfigs {
          getByName("debug") {
            storeFile = settingsDirectory.file("keystore/debug.jks").asFile
            storePassword = "rickandmorty"
            keyAlias = "debug"
            keyPassword = "rickandmorty"
          }

          create("release") {
            if (useReleaseKeystore) {
              storeFile = releaseKeystoreFile
              storePassword = providers.gradleProperty("RAM_RELEASE_KEYSTORE_PWD").getOrElse("")
              keyAlias = "release"
              keyPassword = providers.gradleProperty("RAM_RELEASE_KEY_PWD").getOrElse("")
            }
          }
        }

        packaging.resources.excludes +=
          setOf(
            "**/*.pro",
            "**/*.proto",
            "**/*.properties",
            "*.properties",
            "LICENSE_*",
            "/META-INF/{AL2.0,LGPL2.1}",
            "META-INF/CHANGES",
            "META-INF/LICENSE",
            "META-INF/LICENSE.txt",
            "META-INF/NOTICE",
            "META-INF/NOTICE.txt",
          )

        buildTypes {
          debug {
            matchingFallbacks += "release"
            isDefault = true
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isPseudoLocalesEnabled = true
          }

          release {
            signingConfig = signingConfigs.getByName(if (useReleaseKeystore) "release" else "debug")
            isShrinkResources = true
            isMinifyEnabled = true
            proguardFiles(
              getDefaultProguardFile("proguard-android-optimize.txt"),
              "proguard-rules.pro",
            )
          }
        }
      }

      configure<ApplicationAndroidComponentsExtension> {
        configureBadgingTasks()

        beforeVariants { builder ->
          if (builder.buildType == "release") {
            (builder as HasUnitTestBuilder).enableUnitTest = false
          }

          builder.androidTest.enable = isAndroidTestEnabled
        }

        onVariants(selector().withBuildType("release")) { variant ->
          variant.packaging.resources.excludes.addAll(
            "**/*.kotlin_metadata",
            "DebugProbesKt.bin",
            "kotlin/**",
            "META-INF/*.kotlin_module",
            "META-INF/*.version",
            "META-INF/androidx.*",
          )
        }
      }

      tasks.named("check") { dependsOn("checkReleaseBadging") }

      data.dependencies().orNull?.addTo()
    }
  }
}
