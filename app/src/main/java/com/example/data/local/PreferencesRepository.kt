package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppsViewMode
import com.example.data.model.AudioBoostConfig
import com.example.data.model.AudioBoostPreset
import com.example.data.model.AuraPreferences
import com.example.data.model.LockClockStyle
import com.example.data.model.LockScreenConfig
import com.example.data.model.LockShortcut
import com.example.data.model.TempUnit
import com.example.data.model.UiModeChoice
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.MotionProfile
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraDataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_prefs")

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
    val MOTION_PROFILE = stringPreferencesKey("motion_profile")
    val TEMP_UNIT = stringPreferencesKey("temp_unit")
    val WALLPAPER_INTENSITY = floatPreferencesKey("wallpaper_intensity")
    val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
    val APPS_VIEW_MODE = stringPreferencesKey("apps_view_mode")
    val HAS_COMPLETED_SETUP = booleanPreferencesKey("has_completed_setup")
    val UI_MODE_CHOICE = stringPreferencesKey("ui_mode_choice")
    // Lock Screen Studio keys
    val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
    val LOCK_TAGLINE = stringPreferencesKey("lock_tagline")
    val LOCK_SHOW_DATE = booleanPreferencesKey("lock_show_date")
    val LOCK_SHOW_BATTERY = booleanPreferencesKey("lock_show_battery")
    val LOCK_SHOW_THERMALS = booleanPreferencesKey("lock_show_thermals")
    val LOCK_LEFT_SHORTCUT = stringPreferencesKey("lock_left_shortcut")
    val LOCK_RIGHT_SHORTCUT = stringPreferencesKey("lock_right_shortcut")
    val LOCK_DIM_AMOUNT = floatPreferencesKey("lock_dim_amount")
    val LOCK_AMOLED_BLACK = booleanPreferencesKey("lock_amoled_black")
    val LOCK_APP_ENABLED = booleanPreferencesKey("lock_app_enabled")
    val LOCK_PIN_HASH = stringPreferencesKey("lock_pin_hash")
    val LOCK_PIN_SALT = stringPreferencesKey("lock_pin_salt")
    val LOCK_PIN_LENGTH = androidx.datastore.preferences.core.intPreferencesKey("lock_pin_length")
    val LOCK_ON_SCREEN_OFF = booleanPreferencesKey("lock_on_screen_off")
    val LOCK_ON_RESUME = booleanPreferencesKey("lock_on_resume_v2")
    val LOCK_FINGERPRINT_ENABLED = booleanPreferencesKey("lock_fingerprint_enabled")
    val LOCK_FACE_ENABLED = booleanPreferencesKey("lock_face_enabled")
    val LOCK_AUTO_PROMPT_BIOMETRICS = booleanPreferencesKey("lock_auto_prompt_biometrics")
    // Audio Booster keys
    val AUDIO_BOOST_ENABLED = booleanPreferencesKey("audio_boost_enabled")
    val AUDIO_BOOST_BASS = androidx.datastore.preferences.core.intPreferencesKey("audio_boost_bass")
    val AUDIO_BOOST_VOLUME = androidx.datastore.preferences.core.intPreferencesKey("audio_boost_volume")
    val AUDIO_BOOST_PRESET = stringPreferencesKey("audio_boost_preset")
  }

  val preferences: Flow<AuraPreferences> = context.auraDataStore.data.map { prefs ->
    AuraPreferences(
      themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
        ?: ThemeMode.DARK,
      accentPalette = AccentPalette.fromKey(prefs[Keys.ACCENT_PALETTE]),
      motionProfile = prefs[Keys.MOTION_PROFILE]
        ?.let { runCatching { MotionProfile.valueOf(it) }.getOrNull() } ?: MotionProfile.FLUID,
      tempUnit = prefs[Keys.TEMP_UNIT]?.let { runCatching { TempUnit.valueOf(it) }.getOrNull() }
        ?: TempUnit.CELSIUS,
      wallpaperIntensity = prefs[Keys.WALLPAPER_INTENSITY] ?: 0.65f,
      showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
      appsViewMode = prefs[Keys.APPS_VIEW_MODE]
        ?.let { runCatching { AppsViewMode.valueOf(it) }.getOrNull() } ?: AppsViewMode.GRID,
      hasCompletedSetup = prefs[Keys.HAS_COMPLETED_SETUP] ?: false,
      uiModeChoice = prefs[Keys.UI_MODE_CHOICE]
        ?.let { runCatching { UiModeChoice.valueOf(it) }.getOrNull() } ?: UiModeChoice.UNSET,
      lockScreen = LockScreenConfig(
        clockStyle = prefs[Keys.LOCK_CLOCK_STYLE]
          ?.let { runCatching { LockClockStyle.valueOf(it) }.getOrNull() } ?: LockClockStyle.STACKED,
        tagline = prefs[Keys.LOCK_TAGLINE] ?: "Aura · Precision OS",
        showDate = prefs[Keys.LOCK_SHOW_DATE] ?: true,
        showBattery = prefs[Keys.LOCK_SHOW_BATTERY] ?: true,
        showThermals = prefs[Keys.LOCK_SHOW_THERMALS] ?: true,
        leftShortcut = prefs[Keys.LOCK_LEFT_SHORTCUT]
          ?.let { runCatching { LockShortcut.valueOf(it) }.getOrNull() } ?: LockShortcut.TORCH,
        rightShortcut = prefs[Keys.LOCK_RIGHT_SHORTCUT]
          ?.let { runCatching { LockShortcut.valueOf(it) }.getOrNull() } ?: LockShortcut.CAMERA,
        dimAmount = prefs[Keys.LOCK_DIM_AMOUNT] ?: 0.45f,
        amoledBlack = prefs[Keys.LOCK_AMOLED_BLACK] ?: false,
        isAppLockEnabled = prefs[Keys.LOCK_APP_ENABLED] ?: false,
        hasPinSet = !prefs[Keys.LOCK_PIN_HASH].isNullOrBlank() && !prefs[Keys.LOCK_PIN_SALT].isNullOrBlank(),
        pinLength = (prefs[Keys.LOCK_PIN_LENGTH] ?: 4).let { if (it == 6) 6 else 4 },
        lockOnScreenOff = prefs[Keys.LOCK_ON_SCREEN_OFF] ?: true,
        lockOnResume = prefs[Keys.LOCK_ON_RESUME] ?: false,
        isFingerprintEnabled = prefs[Keys.LOCK_FINGERPRINT_ENABLED] ?: false,
        isFaceEnabled = prefs[Keys.LOCK_FACE_ENABLED] ?: false,
        autoPromptBiometrics = prefs[Keys.LOCK_AUTO_PROMPT_BIOMETRICS] ?: true,
      ),
      audioBoost = AudioBoostConfig(
        enabled = prefs[Keys.AUDIO_BOOST_ENABLED] ?: false,
        bassPercent = (prefs[Keys.AUDIO_BOOST_BASS] ?: 0).coerceIn(0, 100),
        volumeBoostPercent = (prefs[Keys.AUDIO_BOOST_VOLUME] ?: 0).coerceIn(0, 100),
        preset = prefs[Keys.AUDIO_BOOST_PRESET]
          ?.let { runCatching { AudioBoostPreset.valueOf(it) }.getOrNull() }
          ?: AudioBoostPreset.OFF,
      ),
    )
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.auraDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setAccentPalette(palette: AccentPalette) {
    context.auraDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
  }

  suspend fun setMotionProfile(profile: MotionProfile) {
    context.auraDataStore.edit { it[Keys.MOTION_PROFILE] = profile.name }
  }

  suspend fun setTempUnit(unit: TempUnit) {
    context.auraDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
  }

  suspend fun setWallpaperIntensity(value: Float) {
    context.auraDataStore.edit { it[Keys.WALLPAPER_INTENSITY] = value.coerceIn(0f, 1f) }
  }

  suspend fun setShowSeconds(show: Boolean) {
    context.auraDataStore.edit { it[Keys.SHOW_SECONDS] = show }
  }

  suspend fun setAppsViewMode(mode: AppsViewMode) {
    context.auraDataStore.edit { it[Keys.APPS_VIEW_MODE] = mode.name }
  }

  suspend fun setUiModeSetup(choice: UiModeChoice) {
    context.auraDataStore.edit {
      it[Keys.UI_MODE_CHOICE] = choice.name
      it[Keys.HAS_COMPLETED_SETUP] = true
    }
  }

  suspend fun saveLockScreenConfig(config: LockScreenConfig) {
    context.auraDataStore.edit {
      it[Keys.LOCK_CLOCK_STYLE] = config.clockStyle.name
      it[Keys.LOCK_TAGLINE] = config.tagline
      it[Keys.LOCK_SHOW_DATE] = config.showDate
      it[Keys.LOCK_SHOW_BATTERY] = config.showBattery
      it[Keys.LOCK_SHOW_THERMALS] = config.showThermals
      it[Keys.LOCK_LEFT_SHORTCUT] = config.leftShortcut.name
      it[Keys.LOCK_RIGHT_SHORTCUT] = config.rightShortcut.name
      it[Keys.LOCK_DIM_AMOUNT] = config.dimAmount.coerceIn(0f, 0.9f)
      it[Keys.LOCK_AMOLED_BLACK] = config.amoledBlack
      it[Keys.LOCK_ON_SCREEN_OFF] = config.lockOnScreenOff
      it[Keys.LOCK_ON_RESUME] = config.lockOnResume
      it[Keys.LOCK_PIN_LENGTH] = if (config.pinLength == 6) 6 else 4
      it[Keys.LOCK_FINGERPRINT_ENABLED] = config.isFingerprintEnabled
      it[Keys.LOCK_FACE_ENABLED] = config.isFaceEnabled
      it[Keys.LOCK_AUTO_PROMPT_BIOMETRICS] = config.autoPromptBiometrics
    }
  }

  suspend fun saveAuraPin(pin: String) {
    val salt = PinSecurity.generateSaltBase64()
    val hash = PinSecurity.hashPin(pin, salt)
    context.auraDataStore.edit {
      it[Keys.LOCK_PIN_SALT] = salt
      it[Keys.LOCK_PIN_HASH] = hash
      it[Keys.LOCK_PIN_LENGTH] = pin.length.coerceIn(4, 6)
      it[Keys.LOCK_APP_ENABLED] = true
    }
  }

  suspend fun setAuraLockEnabled(enabled: Boolean) {
    context.auraDataStore.edit {
      it[Keys.LOCK_APP_ENABLED] = enabled
    }
  }

  suspend fun clearAuraPin() {
    context.auraDataStore.edit {
      it.remove(Keys.LOCK_PIN_SALT)
      it.remove(Keys.LOCK_PIN_HASH)
      it[Keys.LOCK_APP_ENABLED] = false
      it[Keys.LOCK_FINGERPRINT_ENABLED] = false
      it[Keys.LOCK_FACE_ENABLED] = false
    }
  }

  suspend fun verifyAuraPin(pin: String): Boolean {
    var matched = false
    context.auraDataStore.edit { prefs ->
      matched = PinSecurity.verifyPin(pin, prefs[Keys.LOCK_PIN_SALT], prefs[Keys.LOCK_PIN_HASH])
    }
    return matched
  }

  suspend fun saveAudioBoostConfig(config: AudioBoostConfig) {
    context.auraDataStore.edit {
      it[Keys.AUDIO_BOOST_ENABLED] = config.enabled
      it[Keys.AUDIO_BOOST_BASS] = config.bassPercent.coerceIn(0, 100)
      it[Keys.AUDIO_BOOST_VOLUME] = config.volumeBoostPercent.coerceIn(0, 100)
      it[Keys.AUDIO_BOOST_PRESET] = config.preset.name
    }
  }
}
