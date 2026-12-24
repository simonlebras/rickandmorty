package app.rickandmorty.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role

/**
 * A settings list item with a transparent container so that it blends into any background, whether
 * a screen or a drawer sheet.
 */
@Composable
public fun SettingsItem(
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.medium,
  supportingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  ListItem(
    modifier = modifier.clip(shape),
    supportingContent = supportingContent,
    trailingContent = trailingContent,
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  ) {
    content()
  }
}

@Composable
public fun SettingsItem(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onClickLabel: String? = null,
  shape: Shape = MaterialTheme.shapes.medium,
  supportingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  ListItem(
    modifier =
      modifier
        .clip(shape)
        .clickable(enabled = enabled, onClickLabel = onClickLabel, onClick = onClick),
    supportingContent = supportingContent,
    trailingContent = trailingContent,
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  ) {
    content()
  }
}

@Composable
public fun SettingsItem(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.medium,
  supportingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  ListItem(
    selected = selected,
    onClick = onClick,
    modifier = modifier.clip(shape),
    supportingContent = supportingContent,
    trailingContent = trailingContent,
    colors =
      ListItemDefaults.colors(
        containerColor = Color.Transparent,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
      ),
  ) {
    content()
  }
}

@Composable
public fun SettingsItem(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  role: Role = Role.Switch,
  shape: Shape = MaterialTheme.shapes.medium,
  supportingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  ListItem(
    modifier =
      modifier
        .clip(shape)
        .toggleable(
          value = checked,
          enabled = enabled,
          role = role,
          onValueChange = onCheckedChange,
        ),
    supportingContent = supportingContent,
    trailingContent = trailingContent,
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  ) {
    content()
  }
}
