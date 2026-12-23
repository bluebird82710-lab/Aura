package com.example.data.system

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.Display
import com.example.data.model.BatteryTelemetry
import com.example.data.model.CpuTelemetry
import com.example.data.model.MemoryTelemetry
import com.example.data.model.SystemTelemetry
import com.example.data.model.ThermalSample
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File

class TelemetryMonitor(private val context: Context) {
  private val activityManager = context.getSystemService(ActivityManager::class.java)
  private val powerManager = context.getSystemService(PowerManager::class.java)

  private val _telemetry = MutableStateFlow(
    SystemTelemetry(
      androidVersion = Build.VERSION.RELEASE ?: "",
      apiLevel = Build.VERSION.SDK_INT,
      deviceName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
    )
  )
  val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

  private var batteryReceiverRegistered = false
  private val maxHistoryPoints = 28

  private val batteryReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
        updateBatteryFromIntent(intent)
      }
    }
  }

  fun startBatteryListening() {
    if (batteryReceiverRegistered) return
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val sticky = context.registerReceiver(batteryReceiver, filter)
    batteryReceiverRegistered = true
    sticky?.let { updateBatteryFromIntent(it) }
  }

  fun stopBatteryListening() {
    if (!batteryReceiverRegistered) return
    runCatching { context.unregisterReceiver(batteryReceiver) }
    batteryReceiverRegistered = false
  }

  private fun updateBatteryFromIntent(intent: Intent) {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0

    val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
    val tempC = if (rawTemp != Int.MIN_VALUE && rawTemp > -200 && rawTemp < 1500) {
      rawTemp / 10f
    } else null

    val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1).takeIf { it > 0 }
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
      status == BatteryManager.BATTERY_STATUS_FULL

    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val powerSource = when (plugged) {
      BatteryManager.BATTERY_PLUGGED_AC -> "AC Power"
      BatteryManager.BATTERY_PLUGGED_USB -> "USB"
      BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
      BatteryManager.BATTERY_PLUGGED_DOCK -> "Dock"
      else -> "Battery"
    }

    val statusLabel = when (status) {
      BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
      BatteryManager.BATTERY_STATUS_FULL -> "Full"
      BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Idle"
      BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
      else -> "Unknown"
    }

    val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)) {
      BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
      BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
      BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
      BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Volt"
      BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
      else -> "Nominal"
    }

    val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "Li-ion" } ?: "Li-ion"

    val battery = BatteryTelemetry(
      levelPercent = pct,
      temperatureC = tempC,
      voltageMv = voltage,
      isCharging = isCharging,
      powerSource = powerSource,
      health = health,
      technology = tech,
      statusLabel = statusLabel,
    )
    _telemetry.update { it.copy(battery = battery) }
  }

  suspend fun sampleHardwareTelemetry() = withContext(Dispatchers.IO) {
    val cpuReading = readCpuTemperature()
    val thermalStatusCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      runCatching { powerManager?.currentThermalStatus ?: PowerManager.THERMAL_STATUS_NONE }
        .getOrDefault(PowerManager.THERMAL_STATUS_NONE)
    } else 0

    val thermalStatusLabel = thermalStatusLabelFor(thermalStatusCode)

    val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      runCatching {
        powerManager?.getThermalHeadroom(10)?.takeIf { !it.isNaN() && it > 0f && it < 5f }
      }.getOrNull()
    } else null

    val freqs = readCpuFrequenciesMhz()
    val maxFreq = readCpuMaxFreqMhz()
    val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: Build.HARDWARE
    } else {
      Build.HARDWARE
    }

    val cpu = CpuTelemetry(
      temperatureC = cpuReading?.first,
      sensorSource = cpuReading?.second,
      thermalStatusLabel = thermalStatusLabel,
      thermalStatusCode = thermalStatusCode,
      thermalHeadroom = headroom,
      coreCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
      currentFreqMhz = freqs,
      maxFreqMhz = maxFreq,
      socModel = socModel,
    )

    val memory = readMemoryTelemetry()
    val display = context.getSystemService(DisplayManager::class.java)
      ?.getDisplay(Display.DEFAULT_DISPLAY)
    val metrics = DisplayMetrics()
    @Suppress("DEPRECATION")
    display?.getRealMetrics(metrics)
    val mode = display?.mode
    val dispW = mode?.physicalWidth ?: metrics.widthPixels
    val dispH = mode?.physicalHeight ?: metrics.heightPixels
    val dispHz = (mode?.refreshRate ?: display?.refreshRate ?: 60f).toInt().coerceAtLeast(30)
    val dispDpi = metrics.densityDpi
    val now = System.currentTimeMillis()

    _telemetry.update { prev ->
      val sample = ThermalSample(
        timestampMs = now,
        batteryTempC = prev.battery.temperatureC,
        cpuTempC = cpu.temperatureC,
      )
      val nextHistory = (prev.history + sample).takeLast(maxHistoryPoints)
      prev.copy(
        cpu = cpu,
        memory = memory,
        history = nextHistory,
        displayWidthPx = dispW,
        displayHeightPx = dispH,
        displayRefreshHz = dispHz,
        displayDpi = dispDpi,
        lastUpdatedMs = now,
      )
    }
  }

  private fun thermalStatusLabelFor(code: Int): String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    when (code) {
      PowerManager.THERMAL_STATUS_NONE -> "Nominal"
      PowerManager.THERMAL_STATUS_LIGHT -> "Light"
      PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
      PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
      PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
      PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
      PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
      else -> "Nominal"
    }
  } else "Nominal"

  /**
   * Attempts to read genuine Linux thermal zone sysfs nodes for CPU/SoC temperature.
   * Returns null honestly when SELinux restricts access on newer Android builds.
   */
  private fun readCpuTemperature(): Pair<Float, String>? {
    val thermalDir = File("/sys/class/thermal")
    val zones = runCatching {
      thermalDir.listFiles { f -> f.isDirectory && f.name.startsWith("thermal_zone") }
    }.getOrNull()?.sortedBy { it.name } ?: emptyList()

    val preferredTypes = listOf("cpu", "soc", "tsens", "ap", "cluster", "big", "little", "mtktscpu", "x86_pkg")
    var fallback: Pair<Float, String>? = null

    for (zone in zones) {
      val typeText = runCatching { File(zone, "type").readText().trim().lowercase() }.getOrNull()
        ?: continue
      val rawTemp = runCatching { File(zone, "temp").readText().trim().toFloatOrNull() }.getOrNull()
        ?: continue
      val tempC = normalizeThermalValue(rawTemp) ?: continue

      if (preferredTypes.any { typeText.contains(it) }) {
        return tempC to typeText
      }
      if (fallback == null && !typeText.contains("batt") && !typeText.contains("skin")) {
        fallback = tempC to typeText
      }
    }

    // Secondary legacy hwmon path check
    val hwmonCandidates = listOf(
      "/sys/devices/virtual/thermal/thermal_zone0/temp",
      "/sys/class/hwmon/hwmon0/temp1_input",
      "/sys/class/hwmon/hwmon1/temp1_input",
    )
    for (path in hwmonCandidates) {
      val raw = runCatching { File(path).readText().trim().toFloatOrNull() }.getOrNull() ?: continue
      val tempC = normalizeThermalValue(raw) ?: continue
      return tempC to File(path).parentFile?.name.orEmpty()
    }

    return fallback
  }

  private fun normalizeThermalValue(raw: Float): Float? {
    val normalized = when {
      raw > 1000f -> raw / 1000f // millidegrees C
      raw > 120f -> raw / 10f    // decidegrees C
      else -> raw
    }
    return normalized.takeIf { it in 5f..120f }
  }

  private fun readCpuFrequenciesMhz(): List<Int> {
    val cores = Runtime.getRuntime().availableProcessors().coerceIn(1, 16)
    return (0 until cores).mapNotNull { idx ->
      val khz = runCatching {
        File("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq").readText().trim().toLongOrNull()
      }.getOrNull()
      khz?.takeIf { it > 0L }?.let { (it / 1000L).toInt() }
    }
  }

  private fun readCpuMaxFreqMhz(): Int? {
    val cores = Runtime.getRuntime().availableProcessors().coerceIn(1, 16)
    var maxMhz: Int? = null
    for (idx in 0 until cores) {
      val khz = runCatching {
        File("/sys/devices/system/cpu/cpu$idx/cpufreq/cpuinfo_max_freq").readText().trim().toLongOrNull()
      }.getOrNull() ?: continue
      val mhz = (khz / 1000L).toInt()
      if (mhz > 0 && (maxMhz == null || mhz > maxMhz)) {
        maxMhz = mhz
      }
    }
    return maxMhz
  }

  private fun readMemoryTelemetry(): MemoryTelemetry {
    val memInfo = ActivityManager.MemoryInfo()
    runCatching { activityManager?.getMemoryInfo(memInfo) }
    val ramTotal = memInfo.totalMem.coerceAtLeast(0L)
    val ramUsed = (ramTotal - memInfo.availMem).coerceAtLeast(0L)

    val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
    val storageTotal = stat?.totalBytes ?: 0L
    val storageAvailable = stat?.availableBytes ?: 0L
    val storageUsed = (storageTotal - storageAvailable).coerceAtLeast(0L)

    return MemoryTelemetry(
      ramUsedBytes = ramUsed,
      ramTotalBytes = ramTotal,
      isLowMemory = memInfo.lowMemory,
      storageUsedBytes = storageUsed,
      storageTotalBytes = storageTotal,
    )
  }
}
