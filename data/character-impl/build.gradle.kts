import app.rickandmorty.gradle.dsl.apolloOperations

plugins {
  alias(libs.plugins.rickandmorty.apollo)
  alias(libs.plugins.rickandmorty.codehealth)
  alias(libs.plugins.rickandmorty.kotlin.multiplatform)
  alias(libs.plugins.rickandmorty.metro)
}

apolloOperations(
  packageName = "app.rickandmorty.data.character.graphql",
  schema = project(":data:graphql"),
)

kotlin {
  dependencies {
    api(project(":data:character-api"))

    implementation(project(":data:graphql"))
  }
}
