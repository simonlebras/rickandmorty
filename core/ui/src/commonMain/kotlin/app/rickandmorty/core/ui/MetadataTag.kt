package app.rickandmorty.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
public fun MetadataTag(
  text: String,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val shape = MaterialTheme.shapes.small
  Text(
    text = text,
    modifier =
      modifier
        .background(
          color = colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
          shape = shape,
        )
        .border(
          width = 0.5.dp,
          color = colorScheme.outlineVariant.copy(alpha = 0.4f),
          shape = shape,
        )
        .padding(horizontal = 10.dp, vertical = 4.dp),
    color = colorScheme.onSurfaceVariant,
    overflow = TextOverflow.Ellipsis,
    maxLines = 1,
    style = MaterialTheme.typography.labelMedium,
  )
}
