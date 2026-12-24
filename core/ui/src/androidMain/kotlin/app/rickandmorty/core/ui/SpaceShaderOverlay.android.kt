package app.rickandmorty.core.ui

import android.graphics.RuntimeShader
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush

@Composable
internal actual fun SpaceShaderOverlay(
  isDark: Boolean,
  primaryColor: Color,
  secondaryColor: Color,
  tertiaryColor: Color,
  modifier: Modifier,
) {
  val shader = remember { RuntimeShader(SPACE_SHADER_SOURCE) }
  val brush = remember(shader) { ShaderBrush(shader) }

  val infiniteTransition = rememberInfiniteTransition(label = "space-shader")
  val timeState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 62.83185f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 60_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "space-shader-time",
    )

  val intensity = if (isDark) 0.22f else 0.12f

  Spacer(
    modifier =
      modifier.drawWithCache {
        shader.setFloatUniform("uResolution", size.width, size.height)
        shader.setFloatUniform(
          "uPrimary",
          primaryColor.red,
          primaryColor.green,
          primaryColor.blue,
          primaryColor.alpha,
        )
        shader.setFloatUniform(
          "uSecondary",
          secondaryColor.red,
          secondaryColor.green,
          secondaryColor.blue,
          secondaryColor.alpha,
        )
        shader.setFloatUniform(
          "uTertiary",
          tertiaryColor.red,
          tertiaryColor.green,
          tertiaryColor.blue,
          tertiaryColor.alpha,
        )
        shader.setFloatUniform("uIntensity", intensity)

        onDrawBehind {
          shader.setFloatUniform("uTime", timeState.value)
          drawRect(brush = brush)
        }
      },
  )
}
