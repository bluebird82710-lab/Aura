package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class MotionProfile(val label: String, val damping: Float, val stiffness: Float) {
  FLUID("Fluid", 0.80f, 480f),
  SNAPPY("Snappy", Spring.DampingRatioNoBouncy, 620f),
  CALM("Calm", Spring.DampingRatioNoBouncy, 300f),
}

val LocalAuraColors = staticCompositionLocalOf {
  AuraExtendedColors(
    isDark = true,
    glassSurface = AuraColors.ObsidianCard.copy(alpha = 0.80f),
    glassSurfaceElevated = AuraColors.ObsidianCardElevated.copy(alpha = 0.90f),
    glassBorder = AuraColors.ObsidianBorder.copy(alpha = 0.65f),
    accent = AccentPalette.CYAN.primary,
    accentSecondary = AccentPalette.CYAN.secondary,
    accentGlow = AccentPalette.CYAN.glow,
    textMuted = AuraColors.ObsidianTextTertiary,
    scrim = Color.Black.copy(alpha = 0.62f),
  )
}

val LocalAuraMotion = staticCompositionLocalOf { MotionProfile.FLUID }

fun <T> auraSpring(profile: MotionProfile, visibilityThreshold: T? = null) =
  spring<T>(
    dampingRatio = profile.damping,
    stiffness = profile.stiffness,
    visibilityThreshold = visibilityThreshold,
  )

val AuraShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AuraTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  accentPalette: AccentPalette = AccentPalette.CYAN,
  motionProfile: MotionProfile = MotionProfile.FLUID,
  content: @Composable () -> Unit,
) {
  val colorScheme = when (themeMode) {
    ThemeMode.DARK -> darkColorScheme(
      primary = accentPalette.primary,
      onPrimary = Color(0xFF04131D),
      primaryContainer = accentPalette.primary.copy(alpha = 0.16f),
      onPrimaryContainer = accentPalette.primary,
      secondary = accentPalette.secondary,
      onSecondary = Color(0xFF052018),
      secondaryContainer = accentPalette.secondary.copy(alpha = 0.15f),
      onSecondaryContainer = accentPalette.secondary,
      tertiary = AuraColors.ThermalWarm,
      background = AuraColors.ObsidianBg,
      onBackground = AuraColors.ObsidianTextPrimary,
      surface = AuraColors.ObsidianSurface,
      onSurface = AuraColors.ObsidianTextPrimary,
      surfaceVariant = AuraColors.ObsidianCard,
      onSurfaceVariant = AuraColors.ObsidianTextSecondary,
      outline = AuraColors.ObsidianBorder,
      outlineVariant = AuraColors.ObsidianBorder.copy(alpha = 0.55f),
      error = AuraColors.ThermalHot,
      onError = Color(0xFF28050C),
    )

    ThemeMode.AMOLED -> darkColorScheme(
      primary = accentPalette.primary,
      onPrimary = Color(0xFF04131D),
      primaryContainer = accentPalette.primary.copy(alpha = 0.18f),
      onPrimaryContainer = accentPalette.primary,
      secondary = accentPalette.secondary,
      onSecondary = Color(0xFF052018),
      secondaryContainer = accentPalette.secondary.copy(alpha = 0.16f),
      onSecondaryContainer = accentPalette.secondary,
      tertiary = AuraColors.ThermalWarm,
      background = AuraColors.AmoledBg,
      onBackground = AuraColors.ObsidianTextPrimary,
      surface = AuraColors.AmoledSurface,
      onSurface = AuraColors.ObsidianTextPrimary,
      surfaceVariant = AuraColors.AmoledCard,
      onSurfaceVariant = AuraColors.ObsidianTextSecondary,
      outline = AuraColors.AmoledBorder,
      outlineVariant = AuraColors.AmoledBorder.copy(alpha = 0.55f),
      error = AuraColors.ThermalHot,
      onError = Color(0xFF28050C),
    )

    ThemeMode.LIGHT -> lightColorScheme(
      primary = accentPalette.glow,
      onPrimary = Color.White,
      primaryContainer = accentPalette.primary.copy(alpha = 0.16f),
      onPrimaryContainer = Color(0xFF0C2233),
      secondary = Color(0xFF059669),
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFD1FAE5),
      onSecondaryContainer = Color(0xFF064E3B),
      tertiary = Color(0xFFD97706),
      background = AuraColors.DaylightBg,
      onBackground = AuraColors.DaylightTextPrimary,
      surface = AuraColors.DaylightSurface,
      onSurface = AuraColors.DaylightTextPrimary,
      surfaceVariant = AuraColors.DaylightCard,
      onSurfaceVariant = AuraColors.DaylightTextSecondary,
      outline = AuraColors.DaylightBorder,
      outlineVariant = AuraColors.DaylightBorder.copy(alpha = 0.7f),
      error = Color(0xFFE11D48),
      onError = Color.White,
    )
  }

  val extendedColors = when (themeMode) {
    ThemeMode.DARK -> AuraExtendedColors(
      isDark = true,
      glassSurface = AuraColors.ObsidianCard.copy(alpha = 0.76f),
      glassSurfaceElevated = AuraColors.ObsidianCardElevated.copy(alpha = 0.90f),
      glassBorder = AuraColors.ObsidianBorder.copy(alpha = 0.65f),
      accent = accentPalette.primary,
      accentSecondary = accentPalette.secondary,
      accentGlow = accentPalette.glow,
      textMuted = AuraColors.ObsidianTextTertiary,
      scrim = Color.Black.copy(alpha = 0.65f),
    )

    ThemeMode.AMOLED -> AuraExtendedColors(
      isDark = true,
      glassSurface = AuraColors.AmoledCard.copy(alpha = 0.88f),
      glassSurfaceElevated = AuraColors.AmoledCardElevated.copy(alpha = 0.96f),
      glassBorder = AuraColors.AmoledBorder.copy(alpha = 0.80f),
      accent = accentPalette.primary,
      accentSecondary = accentPalette.secondary,
      accentGlow = accentPalette.glow,
      textMuted = AuraColors.ObsidianTextTertiary,
      scrim = Color.Black.copy(alpha = 0.78f),
    )

    ThemeMode.LIGHT -> AuraExtendedColors(
      isDark = false,
      glassSurface = AuraColors.DaylightSurface.copy(alpha = 0.84f),
      glassSurfaceElevated = AuraColors.DaylightSurface.copy(alpha = 0.96f),
      glassBorder = AuraColors.DaylightBorder.copy(alpha = 0.90f),
      accent = accentPalette.glow,
      accentSecondary = Color(0xFF059669),
      accentGlow = accentPalette.primary,
      textMuted = AuraColors.DaylightTextTertiary,
      scrim = Color(0xFF0F172A).copy(alpha = 0.42f),
    )
  }

  CompositionLocalProvider(
    LocalAuraColors provides extendedColors,
    LocalAuraMotion provides motionProfile,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AuraTypography,
      shapes = AuraShapes,
      content = content,
    )
  }
}

object AuraThemeTokens {
  val colors: AuraExtendedColors
    @Composable get() = LocalAuraColors.current

  val motion: MotionProfile
    @Composable get() = LocalAuraMotion.current
}
