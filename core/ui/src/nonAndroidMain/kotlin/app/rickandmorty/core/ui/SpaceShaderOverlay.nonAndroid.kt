package app.rickandmorty.core.ui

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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

@Composable
internal actual fun SpaceShaderOverlay(
  isDark: Boolean,
  primaryColor: Color,
  secondaryColor: Color,
  tertiaryColor: Color,
  modifier: Modifier,
) {
  val builder = remember {
    RuntimeShaderBuilder(RuntimeEffect.makeForShader(SPACE_SHADER_SOURCE))
  }
  val skiaPaint = remember { Paint() }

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
        val rect = Rect.makeWH(size.width, size.height)
        builder.uniform("uResolution", size.width, size.height)
        builder.uniform(
          "uPrimary",
          primaryColor.red,
          primaryColor.green,
          primaryColor.blue,
          primaryColor.alpha,
        )
        builder.uniform(
          "uSecondary",
          secondaryColor.red,
          secondaryColor.green,
          secondaryColor.blue,
          secondaryColor.alpha,
        )
        builder.uniform(
          "uTertiary",
          tertiaryColor.red,
          tertiaryColor.green,
          tertiaryColor.blue,
          tertiaryColor.alpha,
        )
        builder.uniform("uIntensity", intensity)

        onDrawBehind {
          builder.uniform("uTime", timeState.value)
          skiaPaint.shader = builder.makeShader()
          drawIntoCanvas { canvas -> canvas.skiaCanvas.drawRect(rect, skiaPaint) }
        }
      },
  )
}
