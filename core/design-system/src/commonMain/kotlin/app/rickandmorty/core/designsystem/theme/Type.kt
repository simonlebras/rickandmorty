package app.rickandmorty.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.rickandmorty.core.designsystem.resources.Res
import app.rickandmorty.core.designsystem.resources.dm_sans_bold
import app.rickandmorty.core.designsystem.resources.dm_sans_medium
import app.rickandmorty.core.designsystem.resources.dm_sans_regular
import org.jetbrains.compose.resources.Font

private val DmSansFontFamily: FontFamily
  @Composable
  get() =
    FontFamily(
      Font(resource = Res.font.dm_sans_regular, weight = FontWeight.Normal),
      Font(resource = Res.font.dm_sans_medium, weight = FontWeight.Medium),
      Font(resource = Res.font.dm_sans_bold, weight = FontWeight.Bold),
    )

internal val RamTypography: Typography
  @Composable
  get() {
    val default = Typography()
    val dmSansFontFamily = DmSansFontFamily
    return Typography(
      displayLarge =
        default.displayLarge.copy(
          fontFamily = dmSansFontFamily,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.5).sp,
        ),
      displayMedium =
        default.displayMedium.copy(
          fontFamily = dmSansFontFamily,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.25).sp,
        ),
      displaySmall =
        default.displaySmall.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Bold),
      headlineLarge =
        default.headlineLarge.copy(
          fontFamily = dmSansFontFamily,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.25).sp,
        ),
      headlineMedium =
        default.headlineMedium.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Bold),
      headlineSmall =
        default.headlineSmall.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Bold),
      titleLarge =
        default.titleLarge.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Bold),
      titleMedium =
        default.titleMedium.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Bold),
      titleSmall =
        default.titleSmall.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Medium),
      bodyLarge = default.bodyLarge.copy(fontFamily = dmSansFontFamily),
      bodyMedium = default.bodyMedium.copy(fontFamily = dmSansFontFamily),
      bodySmall = default.bodySmall.copy(fontFamily = dmSansFontFamily),
      labelLarge =
        default.labelLarge.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Medium),
      labelMedium =
        default.labelMedium.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Medium),
      labelSmall =
        default.labelSmall.copy(fontFamily = dmSansFontFamily, fontWeight = FontWeight.Medium),
    )
  }
