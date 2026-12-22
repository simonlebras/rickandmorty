package app.rickandmorty.ui.location.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import app.rickandmorty.core.designsystem.component.SettingsNavButton
import app.rickandmorty.core.designsystem.icon.RamIcons
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.location_list_empty
import app.rickandmorty.core.l10n.resources.location_list_title
import app.rickandmorty.core.ui.Empty
import app.rickandmorty.core.ui.GlassItem
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.MetadataTag
import app.rickandmorty.core.ui.PagedGrid
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.core.ui.isReady
import app.rickandmorty.data.location.Location
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LocationListScreen(
  onNavigateToSettings: () -> Unit,
  reselectEvents: Flow<Unit> = emptyFlow(),
  viewModel: LocationListViewModel = metroViewModel(),
) {
  val locations = viewModel.locations.collectAsLazyPagingItems()

  ReportDrawnWhen { locations.isReady }

  LocationListContent(
    locations = locations,
    onNavigateToSettings = onNavigateToSettings,
    reselectEvents = reselectEvents,
  )
}

@Composable
internal fun LocationListContent(
  locations: LazyPagingItems<Location>,
  onNavigateToSettings: () -> Unit,
  modifier: Modifier = Modifier,
  reselectEvents: Flow<Unit> = emptyFlow(),
) {
  val gridState = rememberLazyGridState()
  val snackbarHostState = remember { SnackbarHostState() }
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  LaunchedEffect(reselectEvents, gridState) {
    reselectEvents.collect { gridState.animateScrollToItem(0) }
  }

  HazeScaffold(
    modifier = modifier,
    topBar = {
      LocationListScreenAppBar(
        onNavigateToSettings = onNavigateToSettings,
        scrollBehavior = scrollBehavior,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { contentPadding ->
    PagedGrid(
      items = locations,
      itemKey = Location::id,
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
      gridState = gridState,
      snackbarHostState = snackbarHostState,
      contentPadding = contentPadding,
      empty = {
        Empty(
          graphic = {
            Icon(
              painter = painterResource(RamIcons.Outlined.Map),
              contentDescription = null,
              modifier = Modifier.size(64.dp),
            )
          },
          title = { Text(text = stringResource(L10nRes.string.location_list_empty)) },
        )
      },
    ) { location ->
      LocationItem(location)
    }
  }
}

@Composable
private fun LocationItem(location: Location) {
  GlassItem(
    leadingContent = {
      val badgeShape = MaterialTheme.shapes.medium
      Icon(
        painter = painterResource(RamIcons.Filled.Map),
        contentDescription = null,
        modifier =
          Modifier.size(56.dp)
            .background(
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
              shape = badgeShape,
            )
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
              shape = badgeShape,
            )
            .padding(15.dp),
        tint = MaterialTheme.colorScheme.onTertiaryContainer,
      )
    },
    modifier = Modifier.fillMaxWidth(),
    accentColor = MaterialTheme.colorScheme.tertiary,
  ) {
    Text(
      text = location.name,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    if (location.type.isNotBlank()) {
      MetadataTag(text = location.type)
    }

    if (location.dimension.isNotBlank()) {
      Text(
        text = location.dimension,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun LocationListScreenAppBar(
  onNavigateToSettings: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.location_list_title)) },
    actions = { SettingsNavButton(onClick = onNavigateToSettings) },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
      ),
    scrollBehavior = scrollBehavior,
  )
}
