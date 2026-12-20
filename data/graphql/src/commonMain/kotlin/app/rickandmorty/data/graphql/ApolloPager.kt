package app.rickandmorty.data.graphql

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import app.rickandmorty.core.coroutines.inject.IODispatcher
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.CompiledField
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.api.variables
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.DefaultRecordMerger
import com.apollographql.cache.normalized.api.Record
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.cacheInfo
import com.apollographql.cache.normalized.doNotStore
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.removeUnreachableRecords
import com.apollographql.cache.normalized.watch
import dev.zacsweers.metro.Inject
import kotlin.concurrent.Volatile
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val FIRST_PAGE_KEY = 1
private val DEFAULT_PAGING_CONFIG =
  PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false)

public data class ApolloPage<out T : Any>(
  val items: List<T>,
  val nextPage: Int?,
)

/** Queries built by `queryFactory` must select a single root field taking the page argument. */
@Inject
public class ApolloPager(
  private val apolloClient: ApolloClient,
  @IODispatcher private val ioDispatcher: CoroutineContext,
) {
  @OptIn(ExperimentalPagingApi::class)
  public fun <D : Query.Data, T : Any> pagedFlow(
    config: PagingConfig = DEFAULT_PAGING_CONFIG,
    queryFactory: (page: Int) -> Query<D>,
    pageMapper: (D) -> ApolloPage<T>,
  ): Flow<PagingData<T>> = flow {
    val tracker = PagingSourceTracker<D, T>()
    try {
      emitAll(
        Pager(
            config = config,
            remoteMediator =
              ApolloRemoteMediator(
                apolloClient = apolloClient,
                ioDispatcher = ioDispatcher,
                queryFactory = queryFactory,
                pageMapper = pageMapper,
                tracker = tracker,
              ),
            pagingSourceFactory = {
              ApolloCachePagingSource(
                  apolloClient = apolloClient,
                  ioDispatcher = ioDispatcher,
                  queryFactory = queryFactory,
                  pageMapper = pageMapper,
                )
                .also(tracker::track)
            },
          )
          .flow,
      )
    } finally {
      tracker.invalidateCurrent()
    }
  }
}

private class PagingSourceTracker<D : Query.Data, T : Any> {
  @Volatile private var current: ApolloCachePagingSource<D, T>? = null

  fun track(pagingSource: ApolloCachePagingSource<D, T>) {
    current = pagingSource
    pagingSource.registerInvalidatedCallback {
      if (current === pagingSource) {
        current = null
      }
    }
  }

  fun currentHasCacheMiss(): Boolean = current?.hasCacheMiss == true

  fun invalidateCurrent() {
    current?.invalidate()
  }

  fun invalidateForRefresh() {
    current?.invalidateForRefresh()
  }
}

@OptIn(ExperimentalPagingApi::class)
private class ApolloRemoteMediator<D : Query.Data, T : Any>(
  private val apolloClient: ApolloClient,
  private val ioDispatcher: CoroutineContext,
  private val queryFactory: (page: Int) -> Query<D>,
  private val pageMapper: (D) -> ApolloPage<T>,
  private val tracker: PagingSourceTracker<D, T>,
) : RemoteMediator<Int, T>() {
  override suspend fun initialize(): InitializeAction {
    val isFirstPageCached =
      withContext(ioDispatcher) {
        apolloClient
          .query(queryFactory(FIRST_PAGE_KEY))
          .fetchPolicy(FetchPolicy.CacheOnly)
          .execute()
          .cacheInfo
          ?.isCacheHit == true
      }
    return if (isFirstPageCached) {
      InitializeAction.SKIP_INITIAL_REFRESH
    } else {
      InitializeAction.LAUNCH_INITIAL_REFRESH
    }
  }

  override suspend fun load(loadType: LoadType, state: PagingState<Int, T>): MediatorResult {
    val pageToLoad =
      when (loadType) {
        LoadType.REFRESH -> FIRST_PAGE_KEY
        LoadType.PREPEND -> {
          val firstLoadedPage =
            state.pages.firstOrNull { it.data.isNotEmpty() }
              ?: return MediatorResult.Success(endOfPaginationReached = true)
          firstLoadedPage.prevKey ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
        LoadType.APPEND -> {
          val lastLoadedPage =
            state.pages.lastOrNull { it.data.isNotEmpty() }
              ?: return MediatorResult.Success(endOfPaginationReached = false)
          lastLoadedPage.nextKey ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
      }

    val query = queryFactory(pageToLoad)
    return try {
      val mappedPage =
        withContext(ioDispatcher) {
          if (loadType == LoadType.REFRESH) {
            val response =
              apolloClient
                .query(query)
                .fetchPolicy(FetchPolicy.NetworkOnly)
                .doNotStore(true)
                .execute()
            val data = response.requireData()
            val hadCacheMiss = tracker.currentHasCacheMiss()
            val prunedKeys = pruneSubsequentCachedPages()
            val writtenKeys =
              apolloClient.apolloStore.writeOperation(
                operation = query,
                data = data,
              )
            val changedKeys = prunedKeys + writtenKeys
            if (changedKeys.isNotEmpty()) {
              apolloClient.apolloStore.publish(changedKeys)
            }
            if (prunedKeys.isNotEmpty()) {
              apolloClient.apolloStore.removeUnreachableRecords()
            }
            if (changedKeys.isNotEmpty() || hadCacheMiss) {
              tracker.invalidateForRefresh()
            }
            pageMapper(data)
          } else {
            val response = apolloClient.query(query).fetchPolicy(FetchPolicy.NetworkOnly).execute()
            val mapped = pageMapper(response.requireData())
            tracker.invalidateCurrent()
            mapped
          }
        }
      MediatorResult.Success(endOfPaginationReached = mappedPage.nextPage == null)
    } catch (e: ApolloException) {
      MediatorResult.Error(e)
    }
  }

  private suspend fun pruneSubsequentCachedPages(): Set<String> {
    return apolloClient.apolloStore.accessCache { cache ->
      val rootRecord =
        cache.loadRecord(CacheKey.QUERY_ROOT, CacheHeaders.NONE) ?: return@accessCache emptySet()
      val staleFieldNames = buildSet {
        var page = FIRST_PAGE_KEY + 1
        while (true) {
          val fieldKey = rootFieldKeyForPage(page) ?: break
          if (!rootRecord.fields.containsKey(fieldKey)) break
          add(fieldKey)
          page++
        }
      }
      if (staleFieldNames.isEmpty()) {
        return@accessCache emptySet()
      }
      val trimmedRoot =
        Record(
          key = rootRecord.key,
          fields = rootRecord.fields - staleFieldNames,
          metadata = rootRecord.metadata - staleFieldNames,
        )
      cache.remove(CacheKey.QUERY_ROOT, cascade = false)
      if (trimmedRoot.fields.isNotEmpty()) {
        cache.merge(trimmedRoot, CacheHeaders.NONE, DefaultRecordMerger)
      }
      Record(
          key = CacheKey.QUERY_ROOT,
          fields = staleFieldNames.associateWith { null },
        )
        .fieldKeys()
    }
  }

  private fun rootFieldKeyForPage(page: Int): String? {
    val pageQuery = queryFactory(page)
    val rootSelection =
      pageQuery.rootField().selections.filterIsInstance<CompiledField>().singleOrNull()
        ?: return null
    return rootSelection.nameWithArguments(pageQuery.variables(apolloClient.customScalarAdapters))
  }
}

private class ApolloCachePagingSource<D : Query.Data, T : Any>(
  private val apolloClient: ApolloClient,
  private val ioDispatcher: CoroutineContext,
  private val queryFactory: (page: Int) -> Query<D>,
  private val pageMapper: (D) -> ApolloPage<T>,
) : PagingSource<Int, T>() {
  private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
  private val watchedPagesMutex = Mutex()
  private val watchedPages = mutableSetOf<Int>()

  @Volatile private var resetRefreshKey = false
  @Volatile
  var hasCacheMiss: Boolean = false
    private set

  init {
    registerInvalidatedCallback { scope.cancel() }
  }

  fun invalidateForRefresh() {
    resetRefreshKey = true
    invalidate()
  }

  override fun getRefreshKey(state: PagingState<Int, T>): Int? {
    if (resetRefreshKey) return null
    return state.anchorPosition?.let { anchorPosition ->
      val anchorPage = state.closestPageToPosition(anchorPosition)
      anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
    }
  }

  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
    val requestedPage = params.key ?: FIRST_PAGE_KEY
    val result = loadSinglePage(requestedPage)

    // A refresh anchored past page 1 can miss the cache after a pruning refresh: restart from page
    // 1.
    if (
      params is LoadParams.Refresh &&
        requestedPage != FIRST_PAGE_KEY &&
        result is LoadResult.Page &&
        result.data.isEmpty() &&
        result.nextKey == null
    ) {
      return loadSinglePage(FIRST_PAGE_KEY)
    }
    return result
  }

  private suspend fun loadSinglePage(page: Int): LoadResult<Int, T> =
    try {
      val response = readAndWatchPage(page, queryFactory(page))
      val exception = response.exception
      when {
        response.cacheInfo?.isCacheHit == true -> {
          val mapped = pageMapper(response.requireData())
          LoadResult.Page(
            data = mapped.items,
            prevKey = (page - 1).takeIf { it >= FIRST_PAGE_KEY },
            nextKey = mapped.nextPage,
          )
        }
        exception == null || exception is CacheMissException -> cacheMissPage()
        else -> LoadResult.Error(exception)
      }
    } catch (_: CacheMissException) {
      cacheMissPage()
    } catch (e: ApolloException) {
      LoadResult.Error(e)
    }

  // Ends the list in both directions so the RemoteMediator fetches the missing page.
  private fun cacheMissPage(): LoadResult.Page<Int, T> {
    hasCacheMiss = true
    return LoadResult.Page(data = emptyList(), prevKey = null, nextKey = null)
  }

  private suspend fun readAndWatchPage(page: Int, query: Query<D>): ApolloResponse<D> {
    val shouldStartWatcher = watchedPagesMutex.withLock { watchedPages.add(page) }
    if (!shouldStartWatcher) {
      return withContext(ioDispatcher) {
        apolloClient.query(query).fetchPolicy(FetchPolicy.CacheOnly).execute()
      }
    }

    val initialResponse = CompletableDeferred<ApolloResponse<D>>()
    val watchJob = scope.launch {
      var isFirstEmission = true
      try {
        apolloClient.query(query).fetchPolicy(FetchPolicy.CacheOnly).watch().collect { response ->
          if (isFirstEmission) {
            isFirstEmission = false
            initialResponse.complete(response)
          } else {
            invalidate()
          }
        }
      } catch (e: ApolloException) {
        if (!initialResponse.isCompleted) {
          initialResponse.completeExceptionally(e)
        }
      }
    }

    return try {
      initialResponse.await()
    } catch (e: CancellationException) {
      if (!initialResponse.isCompleted) {
        watchJob.cancel()
        watchedPagesMutex.withLock { watchedPages.remove(page) }
      }
      throw e
    }
  }
}

private fun <D : Operation.Data> ApolloResponse<D>.requireData(): D {
  exception?.let { throw it }
  return dataOrThrow()
}
