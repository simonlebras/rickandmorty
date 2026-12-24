package app.rickandmorty.ui.settings.language

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rickandmorty.core.designsystem.component.BackNavButton
import app.rickandmorty.core.designsystem.component.Loader
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.settings_language_title
import app.rickandmorty.core.ui.GlassCard
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.data.locale.AppLocale
import app.rickandmorty.ui.settings.common.SettingsContentType
import app.rickandmorty.ui.settings.common.util.label
import com.tunjid.mutator.compose.produceStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LanguageSettingsScreen(
  onNavigateUp: () -> Unit,
  showBackButton: Boolean = true,
  stateHolder: LanguageSettingsStateHolder = metroViewModel<LanguageSettingsViewModel>(),
) {
  val uiState = stateHolder.produceStateWithLifecycle()

  ReportDrawnWhen { !uiState.isLoading }

  LanguageSettingsScreen(
    uiState = uiState,
    showBackButton = showBackButton,
    onNavigateUp = onNavigateUp,
    onSetAppLocale = { appLocale ->
      stateHolder.accept(LanguageSettingsAction.SelectLocale(appLocale))
      onNavigateUp()
    },
  )
}

@Composable
private fun LanguageSettingsScreen(
  uiState: LanguageSettingsUiState,
  showBackButton: Boolean,
  onNavigateUp: () -> Unit,
  onSetAppLocale: (AppLocale) -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  val colorScheme = MaterialTheme.colorScheme
  val selectedAccent = colorScheme.primary
  val unselectedAccent = colorScheme.outlineVariant

  HazeScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      LanguageSettingsAppBar(
        onNavigateUp = onNavigateUp,
        showBackButton = showBackButton,
        scrollBehavior = scrollBehavior,
      )
    },
  ) { contentPadding ->
    val appLocale = uiState.appLocale
    val availableAppLocales = uiState.availableAppLocales
    when {
      appLocale == null || availableAppLocales == null -> {
        Loader(modifier = Modifier.fillMaxSize().wrapContentSize().padding(contentPadding))
      }

      else -> {
        val listPadding =
          contentPadding + PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp)
        LazyColumn(
          modifier = Modifier.fillMaxSize().consumeWindowInsets(contentPadding).selectableGroup(),
          contentPadding = listPadding,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(
            items = availableAppLocales,
            key = AppLocale::key,
            contentType = { SettingsContentType.ListItem },
          ) { locale ->
            val selected = locale == appLocale
            LocaleItem(
              text = locale.label(),
              selected = selected,
              accentColor = if (selected) selectedAccent else unselectedAccent,
              onClick = { onSetAppLocale(locale) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LanguageSettingsAppBar(
  onNavigateUp: () -> Unit,
  showBackButton: Boolean,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.settings_language_title)) },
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

@Composable
private fun LocaleItem(
  text: String,
  selected: Boolean,
  accentColor: Color,
  onClick: () -> Unit,
) {
  GlassCard(
    onClick = onClick,
    modifier =
      Modifier.fillMaxWidth().semantics {
        role = Role.RadioButton
        this.selected = selected
      },
    accentColor = accentColor,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RadioButton(selected = selected, onClick = null)
      Spacer(modifier = Modifier.width(10.dp))
      Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
  }
}

private val AppLocale.key: String
  get() =
    when (this) {
      AppLocale.System -> "system"
      is AppLocale.Specific -> languageTag
    }
