package app.rickandmorty.ui.episode.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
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
import app.rickandmorty.core.l10n.resources.episode_code_fallback
import app.rickandmorty.core.l10n.resources.episode_list_empty
import app.rickandmorty.core.l10n.resources.episode_list_title
import app.rickandmorty.core.ui.Empty
import app.rickandmorty.core.ui.GlassItem
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.MetadataTag
import app.rickandmorty.core.ui.PagedGrid
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.core.ui.isReady
import app.rickandmorty.data.episode.Episode
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EpisodeListScreen(
  onNavigateToSettings: () -> Unit,
  reselectEvents: Flow<Unit> = emptyFlow(),
  viewModel: EpisodeListViewModel = metroViewModel(),
) {
  val episodes = viewModel.episodes.collectAsLazyPagingItems()

  ReportDrawnWhen { episodes.isReady }

  EpisodeListContent(
    episodes = episodes,
    onNavigateToSettings = onNavigateToSettings,
    reselectEvents = reselectEvents,
  )
}

@Composable
internal fun EpisodeListContent(
  episodes: LazyPagingItems<Episode>,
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
      EpisodeListScreenAppBar(
        onNavigateToSettings = onNavigateToSettings,
        scrollBehavior = scrollBehavior,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { contentPadding ->
    PagedGrid(
      items = episodes,
      itemKey = Episode::id,
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
      gridState = gridState,
      snackbarHostState = snackbarHostState,
      contentPadding = contentPadding,
      empty = {
        Empty(
          graphic = {
            Icon(
              painter = painterResource(RamIcons.Outlined.Tv),
              contentDescription = null,
              modifier = Modifier.size(64.dp),
            )
          },
          title = { Text(text = stringResource(L10nRes.string.episode_list_empty)) },
        )
      },
    ) { episode ->
      EpisodeItem(episode)
    }
  }
}

@Composable
private fun EpisodeItem(episode: Episode) {
  GlassItem(
    leadingContent = {
      val badgeShape = MaterialTheme.shapes.medium
      val contentColor = MaterialTheme.colorScheme.onPrimaryContainer
      Column(
        modifier =
          Modifier.size(64.dp)
            .background(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
              shape = badgeShape,
            )
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
              shape = badgeShape,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = episode.seasonCode ?: stringResource(L10nRes.string.episode_code_fallback),
          style = MaterialTheme.typography.labelMedium,
          color = contentColor,
        )

        Text(
          text = episode.episodeCode,
          style = MaterialTheme.typography.titleMedium,
          color = contentColor,
        )
      }
    },
    modifier = Modifier.fillMaxWidth(),
    accentColor = MaterialTheme.colorScheme.secondary,
  ) {
    Text(
      text = episode.name,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )

    if (episode.airDate.isNotBlank()) {
      MetadataTag(text = episode.airDate)
    }
  }
}

@Composable
private fun EpisodeListScreenAppBar(
  onNavigateToSettings: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.episode_list_title)) },
    actions = { SettingsNavButton(onClick = onNavigateToSettings) },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
      ),
    scrollBehavior = scrollBehavior,
  )
}
