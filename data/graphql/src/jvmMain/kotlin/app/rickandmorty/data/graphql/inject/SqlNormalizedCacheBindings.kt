package app.rickandmorty.data.graphql.inject

import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import okio.FileSystem

@BindingContainer
@ContributesTo(AppScope::class)
public object SqlNormalizedCacheBindings {
  @Provides
  @SqlNormalizedCache
  public fun provideSqlNormalizedCacheFactory(): NormalizedCacheFactory =
    SqlNormalizedCacheFactory(
      name = APOLLO_CACHE_DB_NAME,
      baseDir = FileSystem.SYSTEM_TEMPORARY_DIRECTORY.toString(),
    )
}
