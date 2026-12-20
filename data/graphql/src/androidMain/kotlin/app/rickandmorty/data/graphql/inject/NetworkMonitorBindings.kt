package app.rickandmorty.data.graphql.inject

import android.content.Context
import app.rickandmorty.core.metro.AppContext
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.network.NetworkMonitor
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
public object NetworkMonitorBindings {
  @Provides
  @SingleIn(AppScope::class)
  @OptIn(ApolloExperimental::class)
  public fun provideNetworkMonitor(@AppContext context: Context): NetworkMonitor =
    NetworkMonitor(context)
}
