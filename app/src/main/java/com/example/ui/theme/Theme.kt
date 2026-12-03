package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GenesisColorScheme = darkColorScheme(
  primary = AccentCyan,
  onPrimary = SpaceBg,
  primaryContainer = SpaceBgGlow,
  onPrimaryContainer = TextPrimary,
  secondary = AccentViolet,
  onSecondary = SpaceBg,
  secondaryContainer = SpecTagBg,
  onSecondaryContainer = SpecTagText,
  tertiary = ArcMagenta,
  onTertiary = SpaceBg,
  background = SpaceBg,
  onBackground = TextPrimary,
  surface = CardSurface,
  onSurface = TextPrimary,
  surfaceVariant = InnerTileBg,
  onSurfaceVariant = TextMuted,
  outline = CardBorder,
  outlineVariant = CardBorder,
  error = StatusBad,
  onError = SpaceBg
)

private val GenesisShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
  extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun GenesisProtocolTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = GenesisColorScheme,
    typography = Typography,
    shapes = GenesisShapes,
    content = content
  )
}
