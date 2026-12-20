package app.rickandmorty.data.graphql.inject

import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@BindingContainer
@ContributesTo(AppScope::class)
public object SqlNormalizedCacheBindings {
  @Provides
  @SqlNormalizedCache
  public fun provideSqlNormalizedCacheFactory(): NormalizedCacheFactory =
    SqlNormalizedCacheFactory(
      name = APOLLO_CACHE_DB_NAME,
      baseDir = getCacheDirectoryPath(),
    )

  @OptIn(ExperimentalForeignApi::class)
  private fun getCacheDirectoryPath(): String? =
    NSFileManager.defaultManager
      .URLForDirectory(
        directory = NSCachesDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
      )
      ?.path
}
