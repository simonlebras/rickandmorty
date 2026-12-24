package app.rickandmorty.ui.settings.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.dismiss
import app.rickandmorty.core.l10n.resources.settings_theme_title
import app.rickandmorty.core.ui.ReportDrawnWhen
import app.rickandmorty.data.theme.NightMode
import app.rickandmorty.ui.settings.common.util.label
import com.tunjid.mutator.compose.produceStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ThemeSettingsDialog(
  onDismiss: () -> Unit,
  stateHolder: ThemeSettingsStateHolder = metroViewModel<ThemeSettingsViewModel>(),
) {
  val uiState = stateHolder.produceStateWithLifecycle()

  ReportDrawnWhen { !uiState.isLoading }

  ThemeSettingsDialog(
    uiState = uiState,
    onSetNightMode = { nightMode ->
      stateHolder.accept(ThemeSettingsAction.SelectNightMode(nightMode))
    },
    onDismiss = onDismiss,
  )
}

@Composable
private fun ThemeSettingsDialog(
  uiState: ThemeSettingsUiState,
  onSetNightMode: (NightMode) -> Unit,
  onDismiss: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  val primaryColor = colorScheme.primary
  val selectedBorder =
    remember(primaryColor) { BorderStroke(1.dp, primaryColor.copy(alpha = 0.6f)) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = MaterialTheme.shapes.extraLarge,
    containerColor = colorScheme.surfaceContainerHigh,
    title = { Text(text = stringResource(L10nRes.string.settings_theme_title)) },
    text = {
      Column(
        modifier = Modifier.selectableGroup().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        when (val theme = uiState.theme) {
          null -> {
            CircularProgressIndicator(modifier = Modifier.padding(vertical = 16.dp))
          }

          else -> {
            val currentNightMode = theme.nightMode
            uiState.availableNightModes.forEach { nightMode ->
              key(nightMode) {
                ThemeItem(
                  text = stringResource(nightMode.label),
                  selected = nightMode == currentNightMode,
                  selectedBorder = selectedBorder,
                  onClick = { onSetNightMode(nightMode) },
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(L10nRes.string.dismiss))
      }
    },
  )
}

@Composable
private fun ThemeItem(
  text: String,
  selected: Boolean,
  selectedBorder: BorderStroke,
  onClick: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  val shape = MaterialTheme.shapes.medium
  Surface(
    selected = selected,
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().semantics { role = Role.RadioButton },
    shape = shape,
    color =
      if (selected) {
        colorScheme.primaryContainer.copy(alpha = 0.55f)
      } else {
        colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
      },
    border = if (selected) selectedBorder else null,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RadioButton(selected = selected, onClick = null)

      Spacer(modifier = Modifier.width(8.dp))

      Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
  }
}
