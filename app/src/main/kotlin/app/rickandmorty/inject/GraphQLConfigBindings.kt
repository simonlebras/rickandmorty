package app.rickandmorty.inject

import app.rickandmorty.data.graphql.GraphQLConfig
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
internal object GraphQLConfigBindings {
  @Provides
  fun provideGraphQLConfig(): GraphQLConfig =
    GraphQLConfig(serverUrl = "https://rickandmortyapi.com/graphql")
}
