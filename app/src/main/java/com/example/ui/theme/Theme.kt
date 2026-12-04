package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SoapLabColors(
  val headerGradientStart: Color,
  val headerGradientEnd: Color,
  val headerContent: Color,
  val headerSubtle: Color,
  val cardBorder: Color,
  val inputBackground: Color,
  val waterRowBg: Color,
  val waterRowText: Color,
  val highlightRowBg: Color,
  val highlightRowText: Color,
  val totalRowBg: Color,
  val subtleRowBg: Color,
  val goldBadgeBg: Color,
  val goldBadgeText: Color,
  val goldBorder: Color,
  val alertBg: Color,
  val alertBorder: Color,
  val alertText: Color,
)

private val LightSoapLabColors = SoapLabColors(
  headerGradientStart = ApothecaryTeal,
  headerGradientEnd = BotanicalSage,
  headerContent = Color.White,
  headerSubtle = Color(0xFFD6E2DF),
  cardBorder = BorderMist,
  inputBackground = InputBgLight,
  waterRowBg = MintSoft,
  waterRowText = ApothecaryTeal,
  highlightRowBg = WarmGoldSoft,
  highlightRowText = AmberText,
  totalRowBg = TotalRowMint,
  subtleRowBg = SubtleRowBg,
  goldBadgeBg = WarmGoldSoft,
  goldBadgeText = WarmGold,
  goldBorder = Color(0x4DB8860B),
  alertBg = WarmGoldSoft,
  alertBorder = WarmGold,
  alertText = AmberText,
)

private val DarkSoapLabColors = SoapLabColors(
  headerGradientStart = Color(0xFF102424),
  headerGradientEnd = Color(0xFF1C3A3A),
  headerContent = DarkTextMain,
  headerSubtle = DarkTextMuted,
  cardBorder = DarkBorder,
  inputBackground = DarkInputBg,
  waterRowBg = DarkWaterSoft,
  waterRowText = DarkMintPrimary,
  highlightRowBg = DarkGoldSoft,
  highlightRowText = DarkGoldAccent,
  totalRowBg = DarkSurfaceElevated,
  subtleRowBg = Color(0xFF132222),
  goldBadgeBg = DarkGoldSoft,
  goldBadgeText = DarkGoldAccent,
  goldBorder = Color(0x66F0C654),
  alertBg = DarkGoldSoft,
  alertBorder = DarkGoldAccent,
  alertText = Color(0xFFF6DE96),
)

val LocalSoapLabColors = staticCompositionLocalOf { LightSoapLabColors }

private val LightColorScheme = lightColorScheme(
  primary = ApothecaryTeal,
  onPrimary = Color.White,
  primaryContainer = MintSoft,
  onPrimaryContainer = ApothecaryTeal,
  secondary = BotanicalSage,
  onSecondary = Color.White,
  secondaryContainer = SubtleRowBg,
  onSecondaryContainer = InkPrimary,
  tertiary = WarmGold,
  onTertiary = Color.White,
  tertiaryContainer = WarmGoldSoft,
  onTertiaryContainer = AmberText,
  background = AlabasterBg,
  onBackground = InkPrimary,
  surface = CardWhite,
  onSurface = InkPrimary,
  surfaceVariant = MintSoft,
  onSurfaceVariant = InkMuted,
  outline = BorderMist,
  error = CrimsonError,
  onError = Color.White,
  errorContainer = CrimsonSoft,
  onErrorContainer = CrimsonError,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkMintPrimary,
  onPrimary = DarkOnPrimary,
  primaryContainer = DarkWaterSoft,
  onPrimaryContainer = DarkMintPrimary,
  secondary = DarkSageSecondary,
  onSecondary = DarkOnPrimary,
  secondaryContainer = DarkSurfaceElevated,
  onSecondaryContainer = DarkTextMain,
  tertiary = DarkGoldAccent,
  onTertiary = DarkOnPrimary,
  tertiaryContainer = DarkGoldSoft,
  onTertiaryContainer = DarkGoldAccent,
  background = DarkObsidianBg,
  onBackground = DarkTextMain,
  surface = DarkSurfaceCard,
  onSurface = DarkTextMain,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = DarkTextMuted,
  outline = DarkBorder,
  error = DarkError,
  onError = DarkOnPrimary,
  errorContainer = DarkErrorContainer,
  onErrorContainer = DarkError,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AlMohtarefTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val labColors = if (darkTheme) DarkSoapLabColors else LightSoapLabColors

  CompositionLocalProvider(LocalSoapLabColors provides labColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
