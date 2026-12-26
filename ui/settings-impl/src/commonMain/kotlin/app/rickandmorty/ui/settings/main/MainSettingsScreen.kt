package app.rickandmorty.ui.settings.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rickandmorty.core.designsystem.component.BackNavButton
import app.rickandmorty.core.designsystem.component.Loader
import app.rickandmorty.core.designsystem.component.SettingsHeader
import app.rickandmorty.core.designsystem.component.SettingsItem
import app.rickandmorty.core.designsystem.icon.RamIcons
import app.rickandmorty.core.designsystem.theme.isDynamicColorAvailable
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.settings_about_title
import app.rickandmorty.core.l10n.resources.settings_app_version_copy_tap_action
import app.rickandmorty.core.l10n.resources.settings_app_version_title
import app.rickandmorty.core.l10n.resources.settings_dynamic_color_title
import app.rickandmorty.core.l10n.resources.settings_general_title
import app.rickandmorty.core.l10n.resources.settings_language_tap_action
import app.rickandmorty.core.l10n.resources.settings_language_title
import app.rickandmorty.core.l10n.resources.settings_license_summary
import app.rickandmorty.core.l10n.resources.settings_license_tap_action
import app.rickandmorty.core.l10n.resources.settings_license_title
import app.rickandmorty.core.l10n.resources.settings_theme_tap_action
import app.rickandmorty.core.l10n.resources.settings_theme_title
import app.rickandmorty.core.l10n.resources.settings_title
import app.rickandmorty.core.ui.GlassCard
import app.rickandmorty.core.ui.HazeScaffold
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.data.locale.AppLocale
import app.rickandmorty.data.theme.Theme
import app.rickandmorty.ui.settings.common.util.label
import app.rickandmorty.ui.settings.common.util.setPlainText
import app.rickandmorty.ui.settings.theme.ThemeSettingsDialog
import com.tunjid.mutator.compose.produceStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainSettingsScreen(
  selectedItem: MainSettingsItem?,
  onNavigateUp: () -> Unit,
  onNavigateToLanguageSettings: () -> Unit,
  onNavigateToLicenseSettings: () -> Unit,
  stateHolder: MainSettingsStateHolder = metroViewModel<MainSettingsViewModel>(),
) {
  val uiState = stateHolder.produceStateWithLifecycle()
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()
  val appVersionTitle = stringResource(L10nRes.string.settings_app_version_title)

  var showThemeSettingsDialog by rememberSaveable { mutableStateOf(false) }

  ReportDrawnWhen { !uiState.isLoading }

  MainSettingsScreen(
    uiState = uiState,
    selectedItem = selectedItem,
    onNavigateUp = onNavigateUp,
    actions = stateHolder.accept,
    onNavigateToThemeSettings = { showThemeSettingsDialog = true },
    onNavigateToLanguageSettings = onNavigateToLanguageSettings,
    onNavigateToLicenseSettings = onNavigateToLicenseSettings,
    onCopyVersion = {
      scope.launch { clipboard.setPlainText(label = appVersionTitle, text = uiState.versionName) }
    },
  )

  if (showThemeSettingsDialog) {
    ThemeSettingsDialog(onDismiss = { showThemeSettingsDialog = false })
  }
}

@Composable
private fun MainSettingsScreen(
  uiState: MainSettingsUiState,
  selectedItem: MainSettingsItem?,
  onNavigateUp: () -> Unit,
  actions: (MainSettingsAction) -> Unit,
  onNavigateToThemeSettings: () -> Unit,
  onNavigateToLanguageSettings: () -> Unit,
  onNavigateToLicenseSettings: () -> Unit,
  onCopyVersion: () -> Unit,
  isDynamicColorAvailable: Boolean = isDynamicColorAvailable(),
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  val secondaryAccent = MaterialTheme.colorScheme.secondary

  HazeScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = { MainSettingsAppBar(onNavigateUp = onNavigateUp, scrollBehavior = scrollBehavior) },
  ) { contentPadding ->
    val theme = uiState.theme
    val appLocale = uiState.appLocale
    when {
      theme == null || appLocale == null -> {
        Loader(modifier = Modifier.fillMaxSize().wrapContentSize().padding(contentPadding))
      }

      else -> {
        val listPadding =
          contentPadding + PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp)
        Column(
          modifier =
            Modifier.fillMaxSize()
              .verticalScroll(rememberScrollState())
              .consumeWindowInsets(contentPadding)
              .padding(listPadding),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GeneralSettingsCard(
            selectedItem = selectedItem,
            currentTheme = theme,
            currentAppLocale = appLocale,
            isDynamicColorAvailable = isDynamicColorAvailable,
            onUpdateUseDynamicColor = { useDynamicColor ->
              actions(MainSettingsAction.SetUseDynamicColor(useDynamicColor))
            },
            onNavigateToThemeSettings = onNavigateToThemeSettings,
            onNavigateToLanguageSettings = onNavigateToLanguageSettings,
          )

          AboutSettingsCard(
            selectedItem = selectedItem,
            versionName = uiState.versionName,
            accentColor = secondaryAccent,
            onNavigateToLicenseSettings = onNavigateToLicenseSettings,
            onCopyVersion = onCopyVersion,
          )
        }
      }
    }
  }
}

@Composable
private fun MainSettingsAppBar(onNavigateUp: () -> Unit, scrollBehavior: TopAppBarScrollBehavior) {
  CenterAlignedTopAppBar(
    title = { Text(text = stringResource(L10nRes.string.settings_title)) },
    navigationIcon = { BackNavButton(onClick = onNavigateUp) },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
      ),
    scrollBehavior = scrollBehavior,
  )
}

@Composable
private fun GeneralSettingsCard(
  selectedItem: MainSettingsItem?,
  currentTheme: Theme,
  currentAppLocale: AppLocale,
  isDynamicColorAvailable: Boolean,
  onUpdateUseDynamicColor: (Boolean) -> Unit,
  onNavigateToThemeSettings: () -> Unit,
  onNavigateToLanguageSettings: () -> Unit,
) {
  GlassCard(modifier = Modifier.fillMaxWidth()) {
    SettingsHeader(
      text = stringResource(L10nRes.string.settings_general_title),
      modifier = Modifier.fillMaxWidth(),
    )

    SettingsItem(
      onClick = onNavigateToThemeSettings,
      onClickLabel = stringResource(L10nRes.string.settings_theme_tap_action),
      supportingContent = { Text(text = stringResource(currentTheme.nightMode.label)) },
    ) {
      Text(text = stringResource(L10nRes.string.settings_theme_title))
    }

    if (isDynamicColorAvailable) {
      SettingsItem(
        checked = currentTheme.useDynamicColor,
        onCheckedChange = onUpdateUseDynamicColor,
        trailingContent = {
          Switch(checked = currentTheme.useDynamicColor, onCheckedChange = null)
        },
      ) {
        Text(text = stringResource(L10nRes.string.settings_dynamic_color_title))
      }
    }

    val clickLabel = stringResource(L10nRes.string.settings_language_tap_action)
    SettingsItem(
      selected = selectedItem == MainSettingsItem.Language,
      onClick = onNavigateToLanguageSettings,
      modifier =
        Modifier.semantics {
          onClick(label = clickLabel) {
            onNavigateToLanguageSettings()
            true
          }
        },
      supportingContent = { Text(text = currentAppLocale.label()) },
    ) {
      Text(text = stringResource(L10nRes.string.settings_language_title))
    }
  }
}

@Composable
private fun AboutSettingsCard(
  selectedItem: MainSettingsItem?,
  versionName: String,
  accentColor: Color,
  onNavigateToLicenseSettings: () -> Unit,
  onCopyVersion: () -> Unit,
) {
  GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = accentColor) {
    SettingsHeader(
      text = stringResource(L10nRes.string.settings_about_title),
      modifier = Modifier.fillMaxWidth(),
    )

    val clickLabel = stringResource(L10nRes.string.settings_license_tap_action)
    SettingsItem(
      selected = selectedItem == MainSettingsItem.Licenses,
      onClick = onNavigateToLicenseSettings,
      modifier =
        Modifier.semantics {
          onClick(label = clickLabel) {
            onNavigateToLicenseSettings()
            true
          }
        },
      supportingContent = { Text(text = stringResource(L10nRes.string.settings_license_summary)) },
    ) {
      Text(text = stringResource(L10nRes.string.settings_license_title))
    }

    SettingsItem(
      onClick = onCopyVersion,
      onClickLabel = stringResource(L10nRes.string.settings_app_version_copy_tap_action),
      supportingContent = { Text(text = versionName) },
      trailingContent = {
        Icon(
          painter = painterResource(RamIcons.Outlined.ContentCopy),
          contentDescription = null,
        )
      },
    ) {
      Text(text = stringResource(L10nRes.string.settings_app_version_title))
    }
  }
}
