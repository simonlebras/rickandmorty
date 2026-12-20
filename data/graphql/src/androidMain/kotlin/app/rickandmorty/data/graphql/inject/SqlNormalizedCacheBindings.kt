package app.rickandmorty.data.graphql.inject

import android.content.Context
import app.rickandmorty.core.metro.AppContext
import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
public object SqlNormalizedCacheBindings {
  @Provides
  @SqlNormalizedCache
  public fun provideSqlNormalizedCacheFactory(
    @AppContext context: Context,
  ): NormalizedCacheFactory =
    SqlNormalizedCacheFactory(
      context = context,
      name = APOLLO_CACHE_DB_NAME,
      configure = { db -> db.enableWriteAheadLogging() },
    )
}
