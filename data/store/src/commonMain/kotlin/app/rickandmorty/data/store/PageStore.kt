package app.rickandmorty.data.store

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import org.mobilenativefoundation.store6.core.ExperimentalStoreApi
import org.mobilenativefoundation.store6.core.Store
import org.mobilenativefoundation.store6.core.StoreKey
import org.mobilenativefoundation.store6.core.StoreNamespace
import org.mobilenativefoundation.store6.core.store
import org.mobilenativefoundation.store6.paging.StoreRemoteMediator
import org.mobilenativefoundation.store6.paging.pagingSourceFactory

private const val FIRST_PAGE_KEY = 1
private val DEFAULT_PAGING_CONFIG =
  PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false)

public data class StoredPage<out E>(val entities: List<E>, val nextPage: Int?)

public abstract class PageStore<E : Any>(name: String, persistence: StorePersistence) {
  private val namespace = StoreNamespace(name)

  @OptIn(ExperimentalStoreApi::class)
  private val store: Store<PageKey, StoredPage<E>> = store {
    fetcher { key -> fetch(key.page) }
    persistence(
      persistence.sourceOfTruth(
        reader = { key -> read(key.page) },
        writer = { key, stored -> write(key.page, stored) },
        deleter = { key -> deletePage(key.page) },
        namespaceDeleter = { deleteAll() },
        allDeleter = { deleteAll() },
      ),
    )
    bookkeeper(persistence.bookkeeper)
  }

  protected abstract suspend fun fetch(page: Int): StoredPage<E>

  protected abstract fun read(page: Int): Flow<StoredPage<E>?>

  protected abstract suspend fun write(page: Int, stored: StoredPage<E>)

  protected abstract suspend fun deletePage(page: Int)

  protected abstract suspend fun deleteAll()

  @OptIn(ExperimentalStoreApi::class, ExperimentalPagingApi::class)
  public fun paged(config: PagingConfig = DEFAULT_PAGING_CONFIG): Flow<PagingData<E>> = flow {
    val factory = store.pagingSourceFactory {
      items { stored -> stored.entities }
      pageKey { paginationKey, _ -> PageKey(namespace, paginationKey ?: FIRST_PAGE_KEY) }
      prevKey { key, _ -> (key.page - 1).takeIf { it >= FIRST_PAGE_KEY } }
      nextKey { _, stored -> stored.nextPage }
      refreshKey { null }
    }
    try {
      emitAll(
        Pager(
            config = config,
            remoteMediator = PageRemoteMediator(),
            pagingSourceFactory = factory::invoke,
          )
          .flow,
      )
    } finally {
      factory.invalidate()
    }
  }

  @OptIn(ExperimentalStoreApi::class, ExperimentalPagingApi::class)
  private inner class PageRemoteMediator :
    StoreRemoteMediator<PageKey, StoredPage<E>, Int, E>(store) {
    override suspend fun initialize(): InitializeAction = InitializeAction.SKIP_INITIAL_REFRESH

    override fun pageKey(paginationKey: Int?, loadSize: Int): PageKey =
      PageKey(namespace, paginationKey ?: FIRST_PAGE_KEY)

    override fun nextKey(key: PageKey, value: StoredPage<E>): Int? = value.nextPage

    override fun prevKey(key: PageKey, value: StoredPage<E>): Int? =
      (key.page - 1).takeIf { it >= FIRST_PAGE_KEY }
  }

  private data class PageKey(override val namespace: StoreNamespace, val page: Int) : StoreKey {
    override fun canonicalId(): String = page.toString()
  }
}
