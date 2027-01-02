package app.rickandmorty.gradle.project

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.google.common.truth.Truth.assertWithMessage
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.process.ExecOperations

@CacheableTask
private abstract class GenerateBadgingTask : DefaultTask() {
  @get:OutputFile abstract val badging: RegularFileProperty

  @get:PathSensitive(PathSensitivity.NONE) @get:InputFile abstract val apk: RegularFileProperty

  @get:PathSensitive(PathSensitivity.NONE)
  @get:InputFile
  abstract val aapt2Executable: RegularFileProperty

  @get:Inject abstract val execOperations: ExecOperations

  @TaskAction
  fun taskAction() {
    badging.asFile.get().outputStream().use { output ->
      execOperations.exec {
        commandLine(
          aapt2Executable.get().asFile.absolutePath,
          "dump",
          "badging",
          apk.get().asFile.absolutePath,
        )
        standardOutput = output
      }
    }
  }
}

@CacheableTask
private abstract class CheckBadgingTask : DefaultTask() {
  @get:OutputDirectory abstract val output: DirectoryProperty

  @get:PathSensitive(PathSensitivity.NONE)
  @get:InputFile
  abstract val goldenBadging: RegularFileProperty

  @get:PathSensitive(PathSensitivity.NONE)
  @get:InputFile
  abstract val generatedBadging: RegularFileProperty

  @get:Input abstract val updateBadgingTaskName: Property<String>

  override fun getGroup(): String = LifecycleBasePlugin.VERIFICATION_GROUP

  @TaskAction
  fun taskAction() {
    assertWithMessage(
        "Generated badging is different from golden badging! " +
          "If this change is intended, run ./gradlew ${updateBadgingTaskName.get()}",
      )
      .that(generatedBadging.get().asFile.readText())
      .isEqualTo(goldenBadging.get().asFile.readText())
  }
}

@Suppress("UnstableApiUsage")
context(project: Project)
internal fun ApplicationAndroidComponentsExtension.configureBadgingTasks() {
  onVariants { variant ->
    val capitalizedVariantName = variant.name.replaceFirstChar(Char::uppercase)

    val generateBadgingTaskName = "generate${capitalizedVariantName}Badging"
    val generateBadging =
      project.tasks.register(generateBadgingTaskName, GenerateBadgingTask::class.java) {
        apk.set(variant.artifacts.get(SingleArtifact.APK_FROM_BUNDLE))
        aapt2Executable.set(sdkComponents.aapt2.flatMap { it.executable })
        badging.set(
          project.layout.buildDirectory.file(
            "outputs/apk_from_bundle/${variant.name}/${variant.name}-badging.txt",
          ),
        )
      }

    val updateBadgingTaskName = "update${capitalizedVariantName}Badging"
    project.tasks.register(updateBadgingTaskName, Copy::class.java) {
      from(generateBadging.map { it.badging })
      into(project.layout.projectDirectory)
    }

    val checkBadgingTaskName = "check${capitalizedVariantName}Badging"
    project.tasks.register(checkBadgingTaskName, CheckBadgingTask::class.java) {
      goldenBadging.set(project.layout.projectDirectory.file("${variant.name}-badging.txt"))
      generatedBadging.set(generateBadging.flatMap { it.badging })
      this.updateBadgingTaskName.set(updateBadgingTaskName)
      output.set(project.layout.buildDirectory.dir("intermediates/$checkBadgingTaskName"))
    }
  }
}
