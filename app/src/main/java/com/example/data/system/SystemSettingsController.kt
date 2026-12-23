package com.example.data.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.Settings
import com.example.data.model.RingerModeState
import com.example.data.model.SystemControlState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SystemSettingsController(private val context: Context) {
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val cameraManager = context.getSystemService(CameraManager::class.java)
  private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
  private val powerManager = context.getSystemService(PowerManager::class.java)

  private val torchCameraId: String? = runCatching {
    cameraManager?.cameraIdList?.firstOrNull { id ->
      val chars = cameraManager.getCameraCharacteristics(id)
      chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }
  }.getOrNull()

  private val _state = MutableStateFlow(SystemControlState(isTorchAvailable = torchCameraId != null))
  val state: StateFlow<SystemControlState> = _state.asStateFlow()

  private var torchCallbackRegistered = false
  private val torchCallback = object : CameraManager.TorchCallback() {
    override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
      if (cameraId == torchCameraId) {
        _state.update { it.copy(isTorchOn = enabled) }
      }
    }
  }

  fun startCallbacks() {
    if (!torchCallbackRegistered && torchCameraId != null) {
      runCatching {
        cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        torchCallbackRegistered = true
      }
    }
    refreshState()
  }

  fun stopCallbacks() {
    if (torchCallbackRegistered) {
      runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
      torchCallbackRegistered = false
    }
  }

  fun isDefaultHomeLauncher(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      }
    }
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.packageManager.resolveActivity(
        intent,
        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
      )
    } else {
      @Suppress("DEPRECATION")
      context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    }
    return resolveInfo?.activityInfo?.packageName == context.packageName
  }

  /**
   * Returns Android's official RoleManager HOME prompt intent on API 29+,
   * falling back to Home Settings so the user can choose Aura or restore their original UI.
   */
  fun createDefaultHomeRoleIntent(): Intent? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null &&
        roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
        !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      ) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
      }
    }
    return null
  }

  fun refreshState() {
    val activeNetwork = connectivityManager?.activeNetwork
    val caps = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
    val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val isEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    val connected = isWifi || isCellular || isEthernet
    val netLabel = when {
      isWifi -> "Wi-Fi"
      isCellular -> "Mobile Data"
      isEthernet -> "Ethernet"
      else -> "Offline"
    }

    val canWrite = Settings.System.canWrite(context)
    val isHome = isDefaultHomeLauncher()
    val autoRotate = runCatching {
      Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    }.getOrDefault(false)

    val rawBrightness = runCatching {
      Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 160)
    }.getOrDefault(160)

    val mediaVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
    val mediaMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
    val ringVol = audioManager?.getStreamVolume(AudioManager.STREAM_RING) ?: 0
    val ringMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_RING)?.coerceAtLeast(1) ?: 7
    val alarmVol = audioManager?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 0
    val alarmMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_ALARM)?.coerceAtLeast(1) ?: 7

    val ringer = when (audioManager?.ringerMode) {
      AudioManager.RINGER_MODE_VIBRATE -> RingerModeState.VIBRATE
      AudioManager.RINGER_MODE_SILENT -> RingerModeState.SILENT
      else -> RingerModeState.NORMAL
    }

    _state.update { prev ->
      prev.copy(
        isTorchAvailable = torchCameraId != null,
        isNetworkConnected = connected,
        networkLabel = netLabel,
        isWifiConnected = isWifi,
        isPowerSaveMode = powerManager?.isPowerSaveMode == true,
        isAutoRotateEnabled = autoRotate,
        canWriteSettings = canWrite,
        isDefaultHome = isHome,
        systemBrightness = (rawBrightness / 255f).coerceIn(0.05f, 1f),
        mediaVolume = mediaVol,
        mediaVolumeMax = mediaMax,
        ringVolume = ringVol,
        ringVolumeMax = ringMax,
        alarmVolume = alarmVol,
        alarmVolumeMax = alarmMax,
        ringerMode = ringer,
      )
    }
  }

  fun toggleTorch(): Boolean {
    val id = torchCameraId ?: return false
    val next = !_state.value.isTorchOn
    return runCatching {
      cameraManager?.setTorchMode(id, next)
      _state.update { it.copy(isTorchOn = next) }
      true
    }.getOrDefault(false)
  }

  fun setBrightness(fraction: Float): Boolean {
    val clamped = fraction.coerceIn(0.05f, 1f)
    _state.update { it.copy(systemBrightness = clamped) }
    if (!Settings.System.canWrite(context)) return false
    val intVal = (clamped * 255f).toInt().coerceIn(10, 255)
    return runCatching {
      Settings.System.putInt(
        context.contentResolver,
        Settings.System.SCREEN_BRIGHTNESS_MODE,
        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
      )
      Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, intVal)
      true
    }.getOrDefault(false)
  }

  fun toggleAutoRotate(): Boolean {
    if (!Settings.System.canWrite(context)) {
      openDisplaySettings()
      return false
    }
    val next = !_state.value.isAutoRotateEnabled
    return runCatching {
      Settings.System.putInt(
        context.contentResolver,
        Settings.System.ACCELEROMETER_ROTATION,
        if (next) 1 else 0,
      )
      _state.update { it.copy(isAutoRotateEnabled = next) }
      true
    }.getOrDefault(false)
  }

  fun setStreamVolume(streamType: Int, value: Int) {
    runCatching {
      val max = audioManager?.getStreamMaxVolume(streamType) ?: return
      val clamped = value.coerceIn(0, max)
      audioManager.setStreamVolume(streamType, clamped, 0)
    }
    refreshState()
  }

  fun setRingerMode(mode: RingerModeState): Boolean {
    val target = when (mode) {
      RingerModeState.NORMAL -> AudioManager.RINGER_MODE_NORMAL
      RingerModeState.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
      RingerModeState.SILENT -> AudioManager.RINGER_MODE_SILENT
    }
    val applied = runCatching {
      audioManager?.ringerMode = target
      true
    }.getOrDefault(false)
    refreshState()
    return applied
  }

  fun cycleRingerMode() {
    val next = when (_state.value.ringerMode) {
      RingerModeState.NORMAL -> RingerModeState.VIBRATE
      RingerModeState.VIBRATE -> RingerModeState.SILENT
      RingerModeState.SILENT -> RingerModeState.NORMAL
    }
    val ok = setRingerMode(next)
    if (!ok) openSoundSettings()
  }

  private fun safeLaunch(intent: Intent, fallback: Intent? = null) {
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val launched = runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
    if (!launched && fallback != null) {
      fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      runCatching { context.startActivity(fallback) }
    }
  }

  fun openInternetPanel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      safeLaunch(
        Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY),
        Intent(Settings.ACTION_WIFI_SETTINGS),
      )
    } else {
      safeLaunch(Intent(Settings.ACTION_WIFI_SETTINGS))
    }
  }

  fun openVolumePanel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      safeLaunch(
        Intent(Settings.Panel.ACTION_VOLUME),
        Intent(Settings.ACTION_SOUND_SETTINGS),
      )
    } else {
      safeLaunch(Intent(Settings.ACTION_SOUND_SETTINGS))
    }
  }

  fun openBluetoothSettings() = safeLaunch(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
  fun openAirplaneSettings() = safeLaunch(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
  fun openDisplaySettings() = safeLaunch(Intent(Settings.ACTION_DISPLAY_SETTINGS))
  fun openSoundSettings() = safeLaunch(Intent(Settings.ACTION_SOUND_SETTINGS))
  fun openBatterySaverSettings() = safeLaunch(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
  fun openLocationSettings() = safeLaunch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
  fun openNfcSettings() = safeLaunch(
    Intent(Settings.ACTION_NFC_SETTINGS),
    Intent(Settings.ACTION_WIRELESS_SETTINGS),
  )
  fun openHotspotSettings() = safeLaunch(
    Intent().setClassName("com.android.settings", "com.android.settings.TetherSettings"),
    Intent(Settings.ACTION_WIRELESS_SETTINGS),
  )
  fun openSystemSettings() = safeLaunch(Intent(Settings.ACTION_SETTINGS))
  fun openAlarms() = safeLaunch(
    Intent(AlarmClock.ACTION_SHOW_ALARMS),
    Intent(Settings.ACTION_DATE_SETTINGS),
  )
  fun openWriteSettingsPermission() = safeLaunch(
    Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
      data = Uri.parse("package:${context.packageName}")
    },
    Intent(Settings.ACTION_SETTINGS),
  )
  fun openDefaultHomePicker() {
    val primary = Intent(Settings.ACTION_HOME_SETTINGS)
    val fallback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
    } else {
      Intent(Settings.ACTION_SETTINGS)
    }
    safeLaunch(primary, fallback)
  }

  fun openSecuritySettings() = safeLaunch(
    Intent(Settings.ACTION_SECURITY_SETTINGS),
    Intent(Settings.ACTION_SETTINGS),
  )

  fun openBiometricEnrollSettings() {
    val primary = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
        putExtra(
          Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
          android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG or
            android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK,
        )
      }
    } else {
      Intent(Settings.ACTION_SECURITY_SETTINGS)
    }
    safeLaunch(primary, Intent(Settings.ACTION_SECURITY_SETTINGS))
  }

  fun openLockNotificationsSettings() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Intent(Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS)
    } else {
      Intent(Settings.ACTION_SOUND_SETTINGS)
    }
    safeLaunch(intent, Intent(Settings.ACTION_SETTINGS))
  }

  fun openCamera() = safeLaunch(
    Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
    Intent(Settings.ACTION_SETTINGS),
  )

  fun openDialer() = safeLaunch(
    Intent(Intent.ACTION_DIAL),
    Intent(Settings.ACTION_SETTINGS),
  )

  fun applyLockWallpaper(drawableResId: Int, alsoSetHome: Boolean): Boolean = runCatching {
    val wm = android.app.WallpaperManager.getInstance(context)
    val options = android.graphics.BitmapFactory.Options().apply {
      inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
    }
    val bitmap = android.graphics.BitmapFactory.decodeResource(context.resources, drawableResId, options)
      ?: return@runCatching false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      val flags = if (alsoSetHome) {
        android.app.WallpaperManager.FLAG_LOCK or android.app.WallpaperManager.FLAG_SYSTEM
      } else {
        android.app.WallpaperManager.FLAG_LOCK
      }
      wm.setBitmap(bitmap, null, true, flags)
    } else {
      wm.setBitmap(bitmap)
    }
    true
  }.getOrDefault(false)
}
