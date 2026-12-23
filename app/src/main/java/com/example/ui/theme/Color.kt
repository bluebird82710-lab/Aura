package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class ThemeMode(val label: String) {
  DARK("Obsidian"),
  AMOLED("AMOLED"),
  LIGHT("Daylight"),
}

enum class AccentPalette(
  val label: String,
  val primary: Color,
  val secondary: Color,
  val glow: Color,
) {
  CYAN(
    label = "Cyan",
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFF34D399),
    glow = Color(0xFF0EA5E9),
  ),
  EMERALD(
    label = "Emerald",
    primary = Color(0xFF34D399),
    secondary = Color(0xFF2DD4BF),
    glow = Color(0xFF10B981),
  ),
  AMBER(
    label = "Amber",
    primary = Color(0xFFFBBF24),
    secondary = Color(0xFFFB923C),
    glow = Color(0xFFF59E0B),
  ),
  VIOLET(
    label = "Violet",
    primary = Color(0xFFA78BFA),
    secondary = Color(0xFF60A5FA),
    glow = Color(0xFF8B5CF6),
  ),
  ROSE(
    label = "Rose",
    primary = Color(0xFFFB7185),
    secondary = Color(0xFFF472B6),
    glow = Color(0xFFF43F5E),
  );

  companion object {
    fun fromKey(key: String?): AccentPalette =
      entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: CYAN
  }
}

object AuraColors {
  // Obsidian Dark surfaces
  val ObsidianBg = Color(0xFF080A0F)
  val ObsidianSurface = Color(0xFF10141D)
  val ObsidianCard = Color(0xFF141925)
  val ObsidianCardElevated = Color(0xFF1A2130)
  val ObsidianBorder = Color(0xFF263042)
  val ObsidianTextPrimary = Color(0xFFF1F5F9)
  val ObsidianTextSecondary = Color(0xFF94A3B8)
  val ObsidianTextTertiary = Color(0xFF64748B)

  // True AMOLED surfaces
  val AmoledBg = Color(0xFF000000)
  val AmoledSurface = Color(0xFF090B0F)
  val AmoledCard = Color(0xFF0F131A)
  val AmoledCardElevated = Color(0xFF161B24)
  val AmoledBorder = Color(0xFF202836)

  // Daylight clean surfaces
  val DaylightBg = Color(0xFFF1F4F9)
  val DaylightSurface = Color(0xFFFFFFFF)
  val DaylightCard = Color(0xFFF8FAFC)
  val DaylightCardElevated = Color(0xFFFFFFFF)
  val DaylightBorder = Color(0xFFDCE3EE)
  val DaylightTextPrimary = Color(0xFF0F172A)
  val DaylightTextSecondary = Color(0xFF475569)
  val DaylightTextTertiary = Color(0xFF64748B)

  // Thermal semantic spectrum
  val ThermalCool = Color(0xFF38BDF8)
  val ThermalNominal = Color(0xFF34D399)
  val ThermalWarm = Color(0xFFFBBF24)
  val ThermalHot = Color(0xFFFB7185)
  val ThermalCritical = Color(0xFFEF4444)

  // Folder color tokens
  val FolderPalette: Map<String, Color> = linkedMapOf(
    "CYAN" to Color(0xFF38BDF8),
    "EMERALD" to Color(0xFF34D399),
    "AMBER" to Color(0xFFFBBF24),
    "VIOLET" to Color(0xFFA78BFA),
    "ROSE" to Color(0xFFFB7185),
    "BLUE" to Color(0xFF60A5FA),
    "ORANGE" to Color(0xFFFB923C),
    "TEAL" to Color(0xFF2DD4BF),
  )
}

@Immutable
data class AuraExtendedColors(
  val isDark: Boolean,
  val glassSurface: Color,
  val glassSurfaceElevated: Color,
  val glassBorder: Color,
  val accent: Color,
  val accentSecondary: Color,
  val accentGlow: Color,
  val textMuted: Color,
  val scrim: Color,
  val thermalCool: Color = AuraColors.ThermalCool,
  val thermalNominal: Color = AuraColors.ThermalNominal,
  val thermalWarm: Color = AuraColors.ThermalWarm,
  val thermalHot: Color = AuraColors.ThermalHot,
)

/** Maps a temperature in Celsius into a smooth semantic thermal color. */
fun thermalColorForCelsius(tempC: Float?, isBattery: Boolean): Color {
  if (tempC == null) return AuraColors.ObsidianTextTertiary
  return if (isBattery) {
    when {
      tempC <= 26f -> AuraColors.ThermalCool
      tempC <= 34f -> lerp(AuraColors.ThermalCool, AuraColors.ThermalNominal, (tempC - 26f) / 8f)
      tempC <= 40f -> lerp(AuraColors.ThermalNominal, AuraColors.ThermalWarm, (tempC - 34f) / 6f)
      tempC <= 45f -> lerp(AuraColors.ThermalWarm, AuraColors.ThermalHot, (tempC - 40f) / 5f)
      else -> AuraColors.ThermalCritical
    }
  } else {
    when {
      tempC <= 38f -> AuraColors.ThermalCool
      tempC <= 52f -> lerp(AuraColors.ThermalCool, AuraColors.ThermalNominal, (tempC - 38f) / 14f)
      tempC <= 68f -> lerp(AuraColors.ThermalNominal, AuraColors.ThermalWarm, (tempC - 52f) / 16f)
      tempC <= 82f -> lerp(AuraColors.ThermalWarm, AuraColors.ThermalHot, (tempC - 68f) / 14f)
      else -> AuraColors.ThermalCritical
    }
  }
}

fun folderColorForKey(key: String?): Color =
  AuraColors.FolderPalette[key?.uppercase()] ?: AuraColors.ThermalCool
