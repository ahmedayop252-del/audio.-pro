package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.AppLanguage
import com.example.model.ThemeMode

private val AudioProDarkColorScheme = darkColorScheme(
  primary = EmeraldBright,
  onPrimary = ObsidianBg,
  primaryContainer = EmeraldMuted,
  onPrimaryContainer = EmeraldTint,
  secondary = EmeraldPrimary,
  onSecondary = ObsidianBg,
  secondaryContainer = ObsidianCardHigh,
  onSecondaryContainer = TextOnDark,
  tertiary = EmeraldDeep,
  onTertiary = PureWhite,
  background = ObsidianBg,
  onBackground = TextOnDark,
  surface = ObsidianSurface,
  onSurface = TextOnDark,
  surfaceVariant = ObsidianCard,
  onSurfaceVariant = TextMutedOnDark,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianCard,
  surfaceContainerHigh = ObsidianCardHigh,
  outline = ObsidianBorder,
  outlineVariant = ObsidianBorder,
  error = ErrorRed,
  onError = PureWhite
)

private val AudioProLightColorScheme = lightColorScheme(
  primary = EmeraldDeep,
  onPrimary = PureWhite,
  primaryContainer = EmeraldTint,
  onPrimaryContainer = EmeraldMuted,
  secondary = EmeraldPrimary,
  onSecondary = PureWhite,
  secondaryContainer = MintSurface,
  onSecondaryContainer = TextOnLight,
  tertiary = EmeraldBright,
  onTertiary = ObsidianBg,
  background = AlabasterBg,
  onBackground = TextOnLight,
  surface = PureWhite,
  onSurface = TextOnLight,
  surfaceVariant = MintSurface,
  onSurfaceVariant = TextMutedOnLight,
  surfaceContainerLow = PureWhite,
  surfaceContainer = MintSurface,
  surfaceContainerHigh = MintCardHigh,
  outline = LightBorder,
  outlineVariant = LightBorder,
  error = ErrorRed,
  onError = PureWhite
)

private val AudioProShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AudioProTheme(
  themeMode: ThemeMode,
  language: AppLanguage,
  content: @Composable () -> Unit
) {
  val systemDark = isSystemInDarkTheme()
  val useDark = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> systemDark
  }

  val colorScheme = if (useDark) AudioProDarkColorScheme else AudioProLightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !useDark
        controller.isAppearanceLightNavigationBars = !useDark
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = buildAppTypography(isArabic = language == AppLanguage.ARABIC),
    shapes = AudioProShapes,
    content = content
  )
}
