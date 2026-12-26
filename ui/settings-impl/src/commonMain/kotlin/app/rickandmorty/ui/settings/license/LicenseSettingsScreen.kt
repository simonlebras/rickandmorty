package app.rickandmorty.ui.settings.license

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.rickandmorty.core.designsystem.component.BackNavButton
import app.rickandmorty.core.designsystem.component.Loader
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.settings_license_item_tap_action
import app.rickandmorty.core.l10n.resources.settings_license_title
import app.rickandmorty.core.ui.GlassCard
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.MetadataTag
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.data.license.License
import app.rickandmorty.ui.settings.common.SettingsContentType
import com.tunjid.mutator.compose.produceStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LicenseSettingsScreen(
  onNavigateUp: () -> Unit,
  showBackButton: Boolean = true,
  stateHolder: LicenseSettingsStateHolder = metroViewModel<LicenseSettingsViewModel>(),
) {
  val uiState = stateHolder.produceStateWithLifecycle()

  ReportDrawnWhen { !uiState.isLoading }

  val uriHandler = LocalUriHandler.current
  val lifecycleOwner = LocalLifecycleOwner.current

  LicenseSettingsScreen(
    uiState = uiState,
    showBackButton = showBackButton,
    onNavigateUp = onNavigateUp,
    onLicenseClick = { license ->
      if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        license.url?.let(uriHandler::openUri)
      }
    },
  )
}

@Composable
private fun LicenseSettingsScreen(
  uiState: LicenseSettingsUiState,
  showBackButton: Boolean,
  onNavigateUp: () -> Unit,
  onLicenseClick: (License) -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  val accentColor = MaterialTheme.colorScheme.secondary
  val itemTapActionLabel = stringResource(L10nRes.string.settings_license_item_tap_action)

  HazeScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      LicenseSettingsAppBar(
        showBackButton = showBackButton,
        onNavigateUp = onNavigateUp,
        scrollBehavior = scrollBehavior,
      )
    },
  ) { contentPadding ->
    when (val licenses = uiState.licenses) {
      null -> {
        Loader(modifier = Modifier.fillMaxSize().wrapContentSize().padding(contentPadding))
      }

      else -> {
        val listPadding =
          contentPadding + PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp)
        LazyColumn(
          modifier = Modifier.fillMaxSize().consumeWindowInsets(contentPadding),
          contentPadding = listPadding,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(
            items = licenses,
            key = License::uniqueId,
            contentType = { SettingsContentType.ListItem },
          ) { license ->
            LicenseItem(
              license = license,
              accentColor = accentColor,
              tapActionLabel = itemTapActionLabel,
              onClick = { onLicenseClick(license) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LicenseItem(
  license: License,
  accentColor: Color,
  tapActionLabel: String,
  onClick: () -> Unit,
) {
  GlassCard(
    onClick = onClick,
    modifier =
      Modifier.fillMaxWidth().semantics {
        if (license.url != null) {
          onClick(label = tapActionLabel, action = null)
        }
      },
    enabled = license.url != null,
    accentColor = accentColor,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = license.name,
          modifier = Modifier.weight(1f),
          overflow = TextOverflow.Ellipsis,
          maxLines = 2,
          style = MaterialTheme.typography.titleMedium,
        )

        MetadataTag(text = license.version, modifier = Modifier.widthIn(max = 120.dp))
      }

      license.author?.let { author ->
        Text(
          text = author,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          overflow = TextOverflow.Ellipsis,
          maxLines = 1,
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      if (license.spdxIds.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          license.spdxIds.forEach { spdxId -> MetadataTag(text = spdxId) }
        }
      }
    }
  }
}

@Composable
private fun LicenseSettingsAppBar(
  showBackButton: Boolean,
  onNavigateUp: () -> Unit,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.settings_license_title)) },
    navigationIcon = {
      if (showBackButton) {
        BackNavButton(onClick = onNavigateUp)
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
      ),
    scrollBehavior = scrollBehavior,
  )
}
