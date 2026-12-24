package app.rickandmorty.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
public fun GlassCard(
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier,
    shape = GlassCardDefaults.shape,
    color = GlassCardDefaults.containerColor(),
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = GlassCardDefaults.border(accentColor = accentColor),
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
  Surface(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = GlassCardDefaults.shape,
    color = GlassCardDefaults.containerColor(),
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = GlassCardDefaults.border(accentColor = accentColor),
  ) {
    Column(content = content)
  }
}

public object GlassCardDefaults {
  public val shape: Shape
    @Composable @ReadOnlyComposable get() = MaterialTheme.shapes.large

  @Composable
  @ReadOnlyComposable
  public fun containerColor(): Color {
    val colorScheme = MaterialTheme.colorScheme
    return if (colorScheme.isDark) {
      colorScheme.surfaceContainerHigh.copy(alpha = 0.64f)
    } else {
      colorScheme.surfaceContainerLowest.copy(alpha = 0.78f)
    }
  }

  @Composable
  public fun border(accentColor: Color = MaterialTheme.colorScheme.primary): BorderStroke {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.isDark
    val outlineVariant = colorScheme.outlineVariant
    return remember(accentColor, outlineVariant, isDark) {
      BorderStroke(
        width = 1.dp,
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                accentColor.copy(alpha = if (isDark) 0.28f else 0.22f),
                outlineVariant.copy(alpha = if (isDark) 0.22f else 0.35f),
              ),
          ),
      )
    }
  }
}

private val ColorScheme.isDark: Boolean
  get() = background.luminance() < 0.5f
