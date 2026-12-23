package com.example.data.model

import androidx.compose.runtime.Immutable
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.MotionProfile
import com.example.ui.theme.ThemeMode

enum class TempUnit(val symbol: String) {
  CELSIUS("°C"),
  FAHRENHEIT("°F");

  fun format(tempC: Float?): String {
    if (tempC == null) return "--"
    val value = if (this == CELSIUS) tempC else (tempC * 9f / 5f) + 32f
    return String.format("%.1f%s", value, symbol)
  }

  fun formatShort(tempC: Float?): String {
    if (tempC == null) return "--"
    val value = if (this == CELSIUS) tempC else (tempC * 9f / 5f) + 32f
    return String.format("%.0f%s", value, symbol)
  }
}

enum class AppsViewMode { GRID, LIST }

enum class UiModeChoice { UNSET, AURA_HOME, ORIGINAL_SYSTEM }

enum class LockClockStyle(val label: String) {
  MINIMAL("Minimal"),
  STACKED("Stacked"),
  HALO("Halo"),
  MONO("Mono"),
}

enum class LockShortcut(val label: String) {
  TORCH("Torch"),
  CAMERA("Camera"),
  PHONE("Phone"),
  ALARMS("Alarms"),
  NONE("None"),
}

@Immutable
data class LockScreenConfig(
  val clockStyle: LockClockStyle = LockClockStyle.STACKED,
  val tagline: String = "Aura · Precision OS",
  val showDate: Boolean = true,
  val showBattery: Boolean = true,
  val showThermals: Boolean = true,
  val leftShortcut: LockShortcut = LockShortcut.TORCH,
  val rightShortcut: LockShortcut = LockShortcut.CAMERA,
  val dimAmount: Float = 0.45f,
  val amoledBlack: Boolean = false,
  val isAppLockEnabled: Boolean = false,
  val hasPinSet: Boolean = false,
  val pinLength: Int = 4,
  val lockOnScreenOff: Boolean = true,
  val lockOnResume: Boolean = false,
  val isFingerprintEnabled: Boolean = false,
  val isFaceEnabled: Boolean = false,
  val autoPromptBiometrics: Boolean = true,
)

enum class AudioBoostPreset(
  val label: String,
  val enabled: Boolean,
  val bassPercent: Int,
  val volumeBoostPercent: Int,
) {
  OFF("Off", false, 0, 0),
  BASS("Bass", true, 75, 25),
  CLEAR("Clear", true, 25, 55),
  MAX("Max", true, 100, 85),
}

@Immutable
data class AudioBoostConfig(
  val enabled: Boolean = false,
  val bassPercent: Int = 0,
  val volumeBoostPercent: Int = 0,
  val preset: AudioBoostPreset = AudioBoostPreset.OFF,
) {
  val loudnessGainMb: Int
    get() = (volumeBoostPercent.coerceIn(0, 100) * 12) // 0..+1200 mB (+12 dB max)

  val gainDbLabel: String
    get() = String.format("+%.1f dB", loudnessGainMb / 100f)
}

@Immutable
data class AudioBoostStatus(
  val isGlobalBassActive: Boolean = false,
  val isGlobalLoudnessActive: Boolean = false,
  val statusLabel: String = "Off",
) {
  val isEffectAttached: Boolean
    get() = isGlobalBassActive || isGlobalLoudnessActive
}

@Immutable
data class AuraPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val accentPalette: AccentPalette = AccentPalette.CYAN,
  val motionProfile: MotionProfile = MotionProfile.FLUID,
  val tempUnit: TempUnit = TempUnit.CELSIUS,
  val wallpaperIntensity: Float = 0.65f,
  val showSeconds: Boolean = true,
  val appsViewMode: AppsViewMode = AppsViewMode.GRID,
  val hasCompletedSetup: Boolean = false,
  val uiModeChoice: UiModeChoice = UiModeChoice.UNSET,
  val lockScreen: LockScreenConfig = LockScreenConfig(),
  val audioBoost: AudioBoostConfig = AudioBoostConfig(),
)

@Immutable
data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val systemCategory: Int,
  val isSystemApp: Boolean,
  val categoryId: String? = null,
  val isFavorite: Boolean = false,
  val isPinnedDock: Boolean = false,
  val isHidden: Boolean = false,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
)

@Immutable
data class AppFolder(
  val id: String,
  val name: String,
  val iconKey: String,
  val colorKey: String,
  val sortOrder: Int,
  val isPinnedToHome: Boolean,
  val isDefault: Boolean = false,
)

@Immutable
data class ThermalSample(
  val timestampMs: Long,
  val batteryTempC: Float?,
  val cpuTempC: Float?,
)

@Immutable
data class BatteryTelemetry(
  val levelPercent: Int = 0,
  val temperatureC: Float? = null,
  val voltageMv: Int? = null,
  val isCharging: Boolean = false,
  val powerSource: String = "Battery",
  val health: String = "Good",
  val technology: String = "Li-ion",
  val statusLabel: String = "Discharging",
)

@Immutable
data class CpuTelemetry(
  val temperatureC: Float? = null,
  val sensorSource: String? = null,
  val thermalStatusLabel: String = "Nominal",
  val thermalStatusCode: Int = 0,
  val thermalHeadroom: Float? = null,
  val coreCount: Int = Runtime.getRuntime().availableProcessors(),
  val currentFreqMhz: List<Int> = emptyList(),
  val maxFreqMhz: Int? = null,
  val socModel: String = "",
)

@Immutable
data class MemoryTelemetry(
  val ramUsedBytes: Long = 0L,
  val ramTotalBytes: Long = 0L,
  val isLowMemory: Boolean = false,
  val storageUsedBytes: Long = 0L,
  val storageTotalBytes: Long = 0L,
) {
  val ramFraction: Float
    get() = if (ramTotalBytes > 0L) (ramUsedBytes.toFloat() / ramTotalBytes).coerceIn(0f, 1f) else 0f

  val storageFraction: Float
    get() = if (storageTotalBytes > 0L) {
      (storageUsedBytes.toFloat() / storageTotalBytes).coerceIn(0f, 1f)
    } else 0f
}

@Immutable
data class SystemTelemetry(
  val battery: BatteryTelemetry = BatteryTelemetry(),
  val cpu: CpuTelemetry = CpuTelemetry(),
  val memory: MemoryTelemetry = MemoryTelemetry(),
  val history: List<ThermalSample> = emptyList(),
  val androidVersion: String = "",
  val apiLevel: Int = 0,
  val deviceName: String = "",
  val displayWidthPx: Int = 0,
  val displayHeightPx: Int = 0,
  val displayRefreshHz: Int = 60,
  val displayDpi: Int = 0,
  val lastUpdatedMs: Long = 0L,
)

enum class RingerModeState(val label: String) {
  NORMAL("Sound"),
  VIBRATE("Vibrate"),
  SILENT("Silent"),
}

@Immutable
data class SystemControlState(
  val isTorchOn: Boolean = false,
  val isTorchAvailable: Boolean = false,
  val isNetworkConnected: Boolean = false,
  val networkLabel: String = "Offline",
  val isWifiConnected: Boolean = false,
  val isPowerSaveMode: Boolean = false,
  val isAutoRotateEnabled: Boolean = false,
  val canWriteSettings: Boolean = false,
  val isDefaultHome: Boolean = false,
  val systemBrightness: Float = 0.65f,
  val mediaVolume: Int = 0,
  val mediaVolumeMax: Int = 15,
  val ringVolume: Int = 0,
  val ringVolumeMax: Int = 7,
  val alarmVolume: Int = 0,
  val alarmVolumeMax: Int = 7,
  val ringerMode: RingerModeState = RingerModeState.NORMAL,
)

enum class FolderIconOption(val key: String, val label: String) {
  STAR("STAR", "Star"),
  APPS("APPS", "Grid"),
  MEDIA("MEDIA", "Media"),
  WORK("WORK", "Work"),
  CHAT("CHAT", "Social"),
  GAMES("GAMES", "Games"),
  TOOLS("TOOLS", "Tools"),
  MUSIC("MUSIC", "Audio"),
  CAMERA("CAMERA", "Photo"),
  EXPLORE("EXPLORE", "Travel"),
  FINANCE("FINANCE", "Wallet"),
  HEALTH("HEALTH", "Wellness"),
}
