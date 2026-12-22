package app.rickandmorty.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import app.rickandmorty.data.character.Character.Status

@Composable
public fun InfiniteTransition.CharacterStatusIndicator(
  status: Status,
  modifier: Modifier = Modifier,
) {
  val color = status.color
  val isAlive = status == Status.Alive
  val pulseProgress =
    if (isAlive) {
      animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "status-pulse-progress",
      )
    } else {
      null
    }

  Spacer(
    modifier =
      modifier.size(16.dp).drawBehind {
        val baseOuterRadius = 7.dp.toPx()
        val innerRadius = 4.dp.toPx()
        if (pulseProgress != null) {
          val progress = pulseProgress.value
          drawCircle(
            color = color,
            radius = baseOuterRadius * (0.85f + 0.55f * progress),
            alpha = 0.45f * (1f - progress),
          )
        } else {
          drawCircle(color = color, radius = baseOuterRadius, alpha = 0.22f)
        }
        drawCircle(color = color, radius = innerRadius)
      },
  )
}
