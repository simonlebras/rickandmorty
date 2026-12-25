package app.rickandmorty.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
public fun GlassCard(
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  content: @Composable ColumnScope.() -> Unit,
) {
  val (containerColor, border) = rememberGlassCardStyle(accentColor = accentColor)
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    color = containerColor,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = border,
  ) {
    Column(content = content)
  }
}

@Composable
public fun GlassCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  content: @Composable ColumnScope.() -> Unit,
) {
  val (containerColor, border) = rememberGlassCardStyle(accentColor = accentColor)
  Surface(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = MaterialTheme.shapes.large,
    color = containerColor,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = border,
  ) {
    Column(content = content)
  }
}

@Composable
public fun GlassCard(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  content: @Composable ColumnScope.() -> Unit,
) {
  val (containerColor, border) = rememberGlassCardStyle(accentColor = accentColor)
  Surface(
    selected = selected,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = MaterialTheme.shapes.large,
    color = containerColor,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = border,
  ) {
    Column(content = content)
  }
}

private data class GlassCardStyle(
  val containerColor: Color,
  val border: BorderStroke,
)

@Composable
private fun rememberGlassCardStyle(accentColor: Color): GlassCardStyle {
  val colorScheme = MaterialTheme.colorScheme
  val isDark = colorScheme.background.luminance() < 0.5f

  val containerColor =
    if (isDark) {
      colorScheme.surfaceContainerHigh.copy(alpha = 0.64f)
    } else {
      colorScheme.surfaceContainerLowest.copy(alpha = 0.78f)
    }

  val outlineVariant = colorScheme.outlineVariant
  val border =
    remember(accentColor, outlineVariant, isDark) {
      val borderBrush =
        Brush.linearGradient(
          colors =
            listOf(
              accentColor.copy(alpha = if (isDark) 0.28f else 0.22f),
              outlineVariant.copy(alpha = if (isDark) 0.22f else 0.35f),
            ),
        )
      BorderStroke(width = 1.dp, brush = borderBrush)
    }

  return GlassCardStyle(containerColor = containerColor, border = border)
}
