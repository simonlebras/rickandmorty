package app.rickandmorty.data.graphql.inject

import app.rickandmorty.core.ktor.inject.BaseHttpClient
import app.rickandmorty.data.graphql.GraphQLConfig
import app.rickandmorty.data.graphql.RamRetryStrategy
import app.rickandmorty.data.graphql.schema.cache.Cache.cache
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.interceptor.RetryOnErrorInterceptor
import com.apollographql.apollo.network.NetworkMonitor
import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.ktor.ktorClient
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import kotlin.time.Duration.Companion.seconds

private const val MEMORY_CACHE_MAX_SIZE_BYTES = 10 * 1024 * 1024
private val HTTP_TIMEOUT = 30.seconds

@BindingContainer
@ContributesTo(AppScope::class)
public object ApolloClientBindings {
  @Provides
  @SingleIn(AppScope::class)
  public fun provideApolloClient(
    config: GraphQLConfig,
    @BaseHttpClient httpClient: HttpClient,
    @SqlNormalizedCache sqlNormalizedCacheFactory: NormalizedCacheFactory,
    networkMonitor: NetworkMonitor? = null,
  ): ApolloClient {
    val cacheFactory =
      MemoryCacheFactory(maxSizeBytes = MEMORY_CACHE_MAX_SIZE_BYTES)
        .chain(sqlNormalizedCacheFactory)
    return ApolloClient.Builder()
      .serverUrl(config.serverUrl)
      .ktorClient(
        httpClient.config {
          install(HttpTimeout) {
            requestTimeoutMillis = HTTP_TIMEOUT.inWholeMilliseconds
            socketTimeoutMillis = HTTP_TIMEOUT.inWholeMilliseconds
          }
        },
      )
      .cache(cacheFactory)
      .retryOnErrorInterceptor(
        RetryOnErrorInterceptor(
          networkMonitor = networkMonitor,
          retryStrategy = RamRetryStrategy(),
        ),
      )
      .retryOnError(true)
      .failFastIfOffline(true)
      .build()
  }
}
