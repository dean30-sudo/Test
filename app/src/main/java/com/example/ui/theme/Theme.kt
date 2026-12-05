package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = HeritageCrimson,
  onPrimary = Color.White,
  primaryContainer = HeritageCrimsonContainer,
  onPrimaryContainer = OnHeritageCrimsonContainer,
  secondary = BurnishedGold,
  onSecondary = Color.White,
  secondaryContainer = BurnishedGoldContainer,
  onSecondaryContainer = OnBurnishedGoldContainer,
  tertiary = PastureSage,
  onTertiary = Color.White,
  tertiaryContainer = PastureSageContainer,
  onTertiaryContainer = OnPastureSageContainer,
  background = WarmParchment,
  onBackground = CharcoalInk,
  surface = CardCream,
  onSurface = CharcoalInk,
  surfaceVariant = SoftLinen,
  onSurfaceVariant = MutedUmber,
  outline = WarmBorder,
  outlineVariant = SoftLinen,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkHeritageCrimson,
  onPrimary = Color(0xFF420A0A),
  primaryContainer = DarkCrimsonContainer,
  onPrimaryContainer = Color(0xFFFFDAD6),
  secondary = DarkBurnishedGold,
  onSecondary = Color(0xFF3E2600),
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = Color(0xFFFFDEA8),
  tertiary = DarkPastureSage,
  onTertiary = Color(0xFF0A341C),
  tertiaryContainer = DarkSageContainer,
  onTertiaryContainer = Color(0xFFC8EED4),
  background = DeepEspresso,
  onBackground = WarmIvoryText,
  surface = WarmUmberSurface,
  onSurface = WarmIvoryText,
  surfaceVariant = ElevatedUmberSurface,
  onSurfaceVariant = WarmTaupeText,
  outline = DarkOutline,
  outlineVariant = ElevatedUmberSurface,
)

val FowlShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun FowlFarmTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = FowlTypography,
    shapes = FowlShapes,
    content = content,
  )
}
