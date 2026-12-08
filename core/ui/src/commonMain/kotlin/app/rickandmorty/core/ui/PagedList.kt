package app.rickandmorty.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import app.rickandmorty.core.designsystem.component.Loader
import app.rickandmorty.core.designsystem.component.PullToRefreshBox
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.list_load_error
import app.rickandmorty.core.l10n.resources.list_refresh_error
import app.rickandmorty.core.l10n.resources.retry
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

public val LazyPagingItems<*>.isReady: Boolean
  get() = itemCount > 0 || loadState.refresh !is LoadState.Loading

@Composable
public fun <T : Any> PagedList(
  items: LazyPagingItems<T>,
  itemKey: (T) -> Any,
  modifier: Modifier = Modifier,
  listState: LazyListState = rememberLazyListState(),
  snackbarHostState: SnackbarHostState? = null,
  contentPadding: PaddingValues = PaddingValues(),
  empty: @Composable () -> Unit = {},
  item: @Composable LazyItemScope.(T) -> Unit,
) {
  if (snackbarHostState != null) {
    RefreshErrorEffect(items = items, snackbarHostState = snackbarHostState)
  }

  val loadState = items.loadState
  val isEmpty = items.itemCount == 0
  val placeholderModifier = modifier.fillMaxSize().padding(contentPadding)
  when {
    loadState.refresh is LoadState.Loading && isEmpty ->
      Box(placeholderModifier, contentAlignment = Alignment.Center) { Loader() }

    loadState.refresh is LoadState.Error && isEmpty ->
      Box(placeholderModifier, contentAlignment = Alignment.Center) {
        Error(text = stringResource(L10nRes.string.list_load_error), onRetry = items::retry)
      }

    else ->
      PullToRefreshBox(
        isRefreshing = loadState.mediator?.refresh is LoadState.Loading,
        onRefresh = items::refresh,
        modifier = modifier,
        indicatorPadding = contentPadding,
      ) {
        if (loadState.isIdle && isEmpty) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            contentAlignment = Alignment.Center,
          ) {
            empty()
          }
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().consumeWindowInsets(contentPadding),
            contentPadding = contentPadding,
          ) {
            items(
              count = items.itemCount,
              key = items.itemKey(itemKey),
              contentType = items.itemContentType { "item" },
            ) { index ->
              items[index]?.let { item(it) }
            }

            appendLoadState(loadState = loadState.append, onRetry = items::retry)
          }
        }
      }
  }
}

@Composable
private fun RefreshErrorEffect(items: LazyPagingItems<*>, snackbarHostState: SnackbarHostState) {
  var shownErrorHash by rememberSaveable { mutableStateOf<Int?>(null) }
  val refreshError =
    (items.loadState.refresh as? LoadState.Error)?.error?.takeIf { items.itemCount > 0 }
  if (refreshError == null) {
    if (shownErrorHash != null) {
      SideEffect { shownErrorHash = null }
    }
    return
  }
  val errorHash = refreshError.hashCode()
  if (shownErrorHash != errorHash) {
    val currentItems by rememberUpdatedState(items)
    LaunchedEffect(refreshError, snackbarHostState) {
      val result =
        snackbarHostState.showSnackbar(
          message = getString(L10nRes.string.list_refresh_error),
          actionLabel = getString(L10nRes.string.retry),
        )
      shownErrorHash = errorHash
      if (result == SnackbarResult.ActionPerformed) currentItems.refresh()
    }
  }
}

private fun LazyListScope.appendLoadState(loadState: LoadState, onRetry: () -> Unit) {
  val itemModifier =
    Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).padding(16.dp)
  when (loadState) {
    LoadState.Loading -> item(key = "append", contentType = "loader") { Loader(itemModifier) }
    is LoadState.Error ->
      item(key = "append", contentType = "error") {
        Error(
          text = stringResource(L10nRes.string.list_load_error),
          onRetry = onRetry,
          modifier = itemModifier,
        )
      }
    is LoadState.NotLoading -> Unit
  }
}
