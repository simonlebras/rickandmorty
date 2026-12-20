import app.rickandmorty.gradle.dsl.apolloSchema

plugins {
  alias(libs.plugins.rickandmorty.android.multiplatformlibrary)
  alias(libs.plugins.rickandmorty.apollo)
  alias(libs.plugins.rickandmorty.codehealth)
  alias(libs.plugins.rickandmorty.kotlin.multiplatform)
  alias(libs.plugins.rickandmorty.metro)
}

apolloSchema(packageName = "app.rickandmorty.data.graphql.schema") {
  isADependencyOf(project(":data:character-impl"))
  isADependencyOf(project(":data:episode-impl"))
  isADependencyOf(project(":data:location-impl"))

  introspection {
    endpointUrl.set("https://rickandmortyapi.com/graphql")
    schemaFile.set(file("src/commonMain/graphql/schema.graphqls"))
  }
}

kotlin {
  android { namespace = "app.rickandmorty.data.graphql" }

  dependencies {
    api(project(":core:coroutines"))
    api(project(":core:ktor"))

    api(libs.androidx.paging.common)

    api(libs.apollo.api)
    api(libs.apollo.normalized.cache)
    api(libs.apollo.runtime)

    api(libs.kotlinx.coroutines.core)

    implementation(libs.apollo.engine.ktor)
    implementation(libs.apollo.normalized.cache.sqlite)
  }

  sourceSets {
    androidMain {
      dependencies { api(project(":core:metro-common")) }
    }

    jvmMain {
      dependencies { implementation(libs.okio) }
    }
  }
}
