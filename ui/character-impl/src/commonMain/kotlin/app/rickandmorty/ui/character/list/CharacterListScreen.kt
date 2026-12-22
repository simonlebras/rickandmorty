package app.rickandmorty.ui.character.list

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import app.rickandmorty.core.designsystem.component.AsyncImage
import app.rickandmorty.core.designsystem.component.SettingsNavButton
import app.rickandmorty.core.designsystem.icon.RamIcons
import app.rickandmorty.core.designsystem.theme.RamTheme
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.character_list_empty
import app.rickandmorty.core.l10n.resources.character_list_title
import app.rickandmorty.core.ui.CharacterStatusIndicator
import app.rickandmorty.core.ui.Empty
import app.rickandmorty.core.ui.GlassItem
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.MetadataTag
import app.rickandmorty.core.ui.PagedGrid
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.core.ui.color
import app.rickandmorty.core.ui.isReady
import app.rickandmorty.core.ui.label
import app.rickandmorty.core.ui.tooling.preview.ProvideColorImagePreviewHandler
import app.rickandmorty.data.character.Character
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CharacterListScreen(
  onNavigateToSettings: () -> Unit,
  reselectEvents: Flow<Unit> = emptyFlow(),
  viewModel: CharacterListViewModel = metroViewModel(),
) {
  val characters = viewModel.characters.collectAsLazyPagingItems()

  ReportDrawnWhen { characters.isReady }

  CharacterListContent(
    characters = characters,
    onNavigateToSettings = onNavigateToSettings,
    reselectEvents = reselectEvents,
  )
}

@Composable
internal fun CharacterListContent(
  characters: LazyPagingItems<Character>,
  onNavigateToSettings: () -> Unit,
  modifier: Modifier = Modifier,
  reselectEvents: Flow<Unit> = emptyFlow(),
) {
  val gridState = rememberLazyGridState()
  val snackbarHostState = remember { SnackbarHostState() }
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  val pulseTransition = rememberInfiniteTransition(label = "status-pulse")

  LaunchedEffect(reselectEvents, gridState) {
    reselectEvents.collect { gridState.animateScrollToItem(0) }
  }

  HazeScaffold(
    modifier = modifier,
    topBar = {
      CharacterListScreenAppBar(
        onNavigateToSettings = onNavigateToSettings,
        scrollBehavior = scrollBehavior,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { contentPadding ->
    PagedGrid(
      items = characters,
      itemKey = Character::id,
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
      gridState = gridState,
      snackbarHostState = snackbarHostState,
      contentPadding = contentPadding,
      empty = {
        Empty(
          graphic = {
            Icon(
              painter = painterResource(RamIcons.Outlined.Face),
              contentDescription = null,
              modifier = Modifier.size(64.dp),
            )
          },
          title = { Text(text = stringResource(L10nRes.string.character_list_empty)) },
        )
      },
    ) { character ->
      CharacterItem(character = character, pulseTransition = pulseTransition)
    }
  }
}

@Composable
private fun CharacterItem(
  character: Character,
  pulseTransition: InfiniteTransition,
) {
  val statusColor = character.status.color
  val imageShape = MaterialTheme.shapes.small
  GlassItem(
    leadingContent = {
      AsyncImage(
        model = character.image,
        contentDescription = null,
        modifier =
          Modifier.size(80.dp)
            .clip(imageShape)
            .border(
              width = 2.dp,
              color = statusColor.copy(alpha = 0.7f),
              shape = imageShape,
            ),
        contentScale = ContentScale.Crop,
      )
    },
    modifier = Modifier.fillMaxWidth(),
    accentColor = statusColor,
  ) {
    Text(
      text = character.name,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      with(pulseTransition) { CharacterStatusIndicator(status = character.status) }

      val statusLabel = stringResource(character.status.label)
      val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
      Text(
        text =
          remember(statusLabel, statusColor, character.gender.name, secondaryColor) {
            buildAnnotatedString {
              withStyle(SpanStyle(color = statusColor)) { append(statusLabel) }
              withStyle(SpanStyle(color = secondaryColor)) {
                append(" • ")
                append(character.gender.name)
              }
            }
          },
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    MetadataTag(text = character.species.name)
  }
}

@Composable
private fun CharacterListScreenAppBar(
  onNavigateToSettings: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.character_list_title)) },
    actions = { SettingsNavButton(onClick = onNavigateToSettings) },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
      ),
    scrollBehavior = scrollBehavior,
  )
}

@Preview
@Composable
private fun CharacterItemPreview(
  @PreviewParameter(CharacterPreviewParameterProvider::class) character: Character,
) {
  RamTheme {
    ProvideColorImagePreviewHandler {
      CharacterItem(
        character = character,
        pulseTransition = rememberInfiniteTransition(label = "status-pulse"),
      )
    }
  }
}
