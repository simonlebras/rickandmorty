package app.rickandmorty.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private const val STAR_COUNT = 56
private const val STAR_STRIDE = 4

private val StarData: FloatArray =
  Random(seed = 137).let { rng ->
    FloatArray(STAR_COUNT * STAR_STRIDE).apply {
      for (i in 0 until STAR_COUNT) {
        val base = i * STAR_STRIDE
        this[base] = rng.nextFloat()
        this[base + 1] = rng.nextFloat()
        this[base + 2] = 0.7f + rng.nextFloat() * 1.4f
        this[base + 3] = 0.18f + rng.nextFloat() * 0.55f
      }
    }
  }

@Composable
public fun SpaceBackground(
  modifier: Modifier = Modifier,
  baseColor: Color = MaterialTheme.colorScheme.background,
) {
  val colorScheme = MaterialTheme.colorScheme
  val isDark = colorScheme.background.luminance() < 0.5f
  val starBaseColor = if (isDark) Color.White else colorScheme.primary
  val portalStarColor = colorScheme.primary
  val starAlphaMultiplier = if (isDark) 1f else 0.25f
  val starsLayer = rememberGraphicsLayer()

  Box(modifier = modifier.background(baseColor)) {
    SpaceShaderOverlay(
      isDark = isDark,
      primaryColor = colorScheme.primary,
      secondaryColor = colorScheme.secondary,
      tertiaryColor = colorScheme.tertiary,
      modifier = Modifier.fillMaxSize(),
    )

    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          starsLayer.record {
            val width = size.width
            val height = size.height
            for (i in 0 until STAR_COUNT) {
              val base = i * STAR_STRIDE
              val baseColorForStar = if (i % 5 == 0) portalStarColor else starBaseColor
              drawCircle(
                color = baseColorForStar.copy(alpha = StarData[base + 3] * starAlphaMultiplier),
                radius = StarData[base + 2].dp.toPx(),
                center = Offset(x = StarData[base] * width, y = StarData[base + 1] * height),
              )
            }
          }
          onDrawBehind { drawLayer(starsLayer) }
        },
    )
  }
}
