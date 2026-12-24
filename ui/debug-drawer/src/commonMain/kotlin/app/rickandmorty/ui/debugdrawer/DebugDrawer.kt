package app.rickandmorty.ui.debugdrawer

import androidx.compose.animation.ExperimentalLookaheadAnimationVisualDebugApi
import androidx.compose.animation.LookaheadAnimationVisualDebugging
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.rickandmorty.core.designsystem.component.Loader
import app.rickandmorty.core.designsystem.component.SettingsHeader
import app.rickandmorty.core.designsystem.component.SettingsItem
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.debug_build_information_title
import app.rickandmorty.core.l10n.resources.debug_clear_image_cache_tap_action
import app.rickandmorty.core.l10n.resources.debug_clear_image_cache_title
import app.rickandmorty.core.l10n.resources.debug_images_title
import app.rickandmorty.core.l10n.resources.debug_keyline_overlay_title
import app.rickandmorty.core.l10n.resources.debug_lookahead_debugging_title
import app.rickandmorty.core.l10n.resources.debug_package_title
import app.rickandmorty.core.l10n.resources.debug_title
import app.rickandmorty.core.l10n.resources.debug_ui_debugging_title
import app.rickandmorty.core.l10n.resources.debug_version_title
import app.rickandmorty.core.ui.GlassCard
import app.rickandmorty.data.debug.DebugSettings
import com.tunjid.mutator.compose.produceStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DebugDrawer(
  stateHolder: DebugDrawerStateHolder = metroViewModel<DebugDrawerViewModel>(),
  content: @Composable () -> Unit,
) {
  val uiState = stateHolder.produceStateWithLifecycle()

  DebugDrawer(
    uiState = uiState,
    actions = stateHolder.accept,
    content = content,
  )
}

@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
private fun DebugDrawer(
  uiState: DebugDrawerUiState,
  actions: (DebugDrawerAction) -> Unit,
  content: @Composable () -> Unit,
) {
  // The layout direction is inverted so that the drawer opens from the end edge, keeping the
  // start edge free for the app's own drag gestures.
  val originalLayoutDirection = LocalLayoutDirection.current
  val invertedLayoutDirection =
    when (originalLayoutDirection) {
      LayoutDirection.Ltr -> LayoutDirection.Rtl
      LayoutDirection.Rtl -> LayoutDirection.Ltr
    }

  CompositionLocalProvider(LocalLayoutDirection provides invertedLayoutDirection) {
    ModalNavigationDrawer(
      drawerContent = {
        CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDirection) {
          DebugDrawerSheet(
            uiState = uiState,
            onKeylineOverlayEnabledChange = { enabled ->
              actions(DebugDrawerAction.SetKeylineOverlayEnabled(enabled))
            },
            onLookaheadDebuggingEnabledChange = { enabled ->
              actions(DebugDrawerAction.SetLookaheadDebuggingEnabled(enabled))
            },
            onClearImageCache = { actions(DebugDrawerAction.ClearImageCache) },
          )
        }
      },
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDirection) {
        Box(modifier = Modifier.fillMaxSize()) {
          val settings = uiState.debugSettings

          @Suppress("DisallowLookaheadAnimationVisualDebug")
          LookaheadAnimationVisualDebugging(
            isEnabled = settings?.lookaheadDebuggingEnabled == true,
          ) {
            content()
          }

          if (settings?.keylineOverlayEnabled == true) {
            KeylineOverlay()
          }
        }
      }
    }
  }
}

@Composable
private fun DebugDrawerSheet(
  uiState: DebugDrawerUiState,
  onKeylineOverlayEnabledChange: (Boolean) -> Unit,
  onLookaheadDebuggingEnabledChange: (Boolean) -> Unit,
  onClearImageCache: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  ModalDrawerSheet(
    drawerContainerColor = colorScheme.surfaceContainerLow,
  ) {
    Text(
      text = stringResource(L10nRes.string.debug_title),
      style = MaterialTheme.typography.titleLarge,
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp).semantics { heading() },
    )

    when (val debugSettings = uiState.debugSettings) {
      null -> {
        Loader(modifier = Modifier.fillMaxSize().wrapContentSize())
      }

      else -> {
        Column(
          modifier =
            Modifier.verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          BuildInformationCard(
            versionName = uiState.versionName,
            versionCode = uiState.versionCode,
            packageName = uiState.packageName,
            accentColor = colorScheme.primary,
          )

          UiDebuggingCard(
            settings = debugSettings,
            accentColor = colorScheme.secondary,
            onKeylineOverlayEnabledChange = onKeylineOverlayEnabledChange,
            onLookaheadDebuggingEnabledChange = onLookaheadDebuggingEnabledChange,
          )

          ImagesCard(
            accentColor = colorScheme.tertiary,
            onClearImageCache = onClearImageCache,
          )
        }
      }
    }
  }
}

@Composable
private fun BuildInformationCard(
  versionName: String,
  versionCode: Long,
  packageName: String,
  accentColor: Color,
) {
  GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = accentColor) {
    SettingsHeader(text = stringResource(L10nRes.string.debug_build_information_title))

    SettingsItem(supportingContent = { Text(text = "$versionName ($versionCode)") }) {
      Text(text = stringResource(L10nRes.string.debug_version_title))
    }

    SettingsItem(supportingContent = { Text(text = packageName) }) {
      Text(text = stringResource(L10nRes.string.debug_package_title))
    }
  }
}

@Composable
private fun UiDebuggingCard(
  settings: DebugSettings,
  accentColor: Color,
  onKeylineOverlayEnabledChange: (Boolean) -> Unit,
  onLookaheadDebuggingEnabledChange: (Boolean) -> Unit,
) {
  GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = accentColor) {
    SettingsHeader(text = stringResource(L10nRes.string.debug_ui_debugging_title))

    SettingsItem(
      checked = settings.keylineOverlayEnabled,
      onCheckedChange = onKeylineOverlayEnabledChange,
      trailingContent = {
        Switch(checked = settings.keylineOverlayEnabled, onCheckedChange = null)
      },
    ) {
      Text(text = stringResource(L10nRes.string.debug_keyline_overlay_title))
    }

    SettingsItem(
      checked = settings.lookaheadDebuggingEnabled,
      onCheckedChange = onLookaheadDebuggingEnabledChange,
      trailingContent = {
        Switch(checked = settings.lookaheadDebuggingEnabled, onCheckedChange = null)
      },
    ) {
      Text(text = stringResource(L10nRes.string.debug_lookahead_debugging_title))
    }
  }
}

@Composable
private fun ImagesCard(
  accentColor: Color,
  onClearImageCache: () -> Unit,
) {
  GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = accentColor) {
    SettingsHeader(text = stringResource(L10nRes.string.debug_images_title))

    SettingsItem(
      onClick = onClearImageCache,
      onClickLabel = stringResource(L10nRes.string.debug_clear_image_cache_tap_action),
    ) {
      Text(text = stringResource(L10nRes.string.debug_clear_image_cache_title))
    }
  }
}
