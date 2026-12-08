plugins {
  alias(libs.plugins.rickandmorty.codehealth)
  alias(libs.plugins.rickandmorty.kotlin.multiplatform)
}

kotlin {
  dependencies {
    api(libs.androidx.paging.common)

    api(libs.kotlinx.coroutines.core)

    api(libs.store.core)

    implementation(libs.store.paging)
  }
}
