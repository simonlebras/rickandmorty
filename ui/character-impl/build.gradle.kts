plugins {
  alias(libs.plugins.rickandmorty.android.multiplatformlibrary)
  alias(libs.plugins.rickandmorty.codehealth)
  alias(libs.plugins.rickandmorty.compose)
  alias(libs.plugins.rickandmorty.kotlin.multiplatform)
  alias(libs.plugins.rickandmorty.metro)
}

kotlin {
  android { namespace = "app.rickandmorty.ui.character" }

  dependencies {
    api(project(":core:metro-common"))
    api(project(":core:navigation"))

    api(project(":data:character-api"))

    api(libs.androidx.lifecycle.viewmodel)

    implementation(project(":core:design-system"))
    implementation(project(":core:l10n"))
    implementation(project(":core:ui"))
    implementation(project(":core:ui-tooling-preview"))

    implementation(project(":ui:character-api"))
    implementation(project(":ui:settings-api"))

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.paging.common)
    implementation(libs.androidx.paging.compose)

    implementation(libs.jetbrains.compose.material3.adaptive.navigation3)

    implementation(libs.kotlinx.coroutines.core)

    implementation(libs.metrox.viewmodel.compose)
  }
}
