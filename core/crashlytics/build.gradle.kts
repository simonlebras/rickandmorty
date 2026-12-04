plugins {
  alias(libs.plugins.rickandmorty.android.library)
  alias(libs.plugins.rickandmorty.codehealth)
  alias(libs.plugins.rickandmorty.metro)
}

android { namespace = "app.rickandmorty.core.crashlytics" }

dependencies {
  api(project(":core:startup"))

  implementation(libs.crashkios.crashlytics)
}
