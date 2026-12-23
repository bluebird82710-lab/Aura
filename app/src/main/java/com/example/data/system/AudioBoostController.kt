package com.example.data.system

import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import com.example.data.model.AudioBoostConfig
import com.example.data.model.AudioBoostStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Applies app-wide Bass Boost and Loudness/Volume Boost to Android's global audio output mix
 * (audio session 0) when supported by the device HAL, with safe caps (+12 dB max gain) and
 * honest status reporting if the OEM restricts global session 0 audio effects.
 */
class AudioBoostController {
  private var bassBoost: BassBoost? = null
  private var loudnessEnhancer: LoudnessEnhancer? = null
  private var currentConfig: AudioBoostConfig = AudioBoostConfig()

  private val _status = MutableStateFlow(AudioBoostStatus())
  val status: StateFlow<AudioBoostStatus> = _status.asStateFlow()

  fun applyConfig(config: AudioBoostConfig) {
    currentConfig = config
    if (!config.enabled || (config.bassPercent <= 0 && config.volumeBoostPercent <= 0)) {
      disableEffects()
      _status.value = AudioBoostStatus(
        isGlobalBassActive = false,
        isGlobalLoudnessActive = false,
        statusLabel = if (config.enabled) "Ready · Raise sliders" else "Off",
      )
      return
    }

    var bassOk = false
    if (config.bassPercent > 0) {
      bassOk = runCatching {
        val effect = bassBoost ?: BassBoost(0, 0).also { bassBoost = it }
        if (effect.strengthSupported) {
          effect.setStrength((config.bassPercent.coerceIn(0, 100) * 10).toShort())
        }
        effect.enabled = true
        effect.enabled
      }.getOrDefault(false)
    } else {
      runCatching { bassBoost?.enabled = false }
    }

    var loudnessOk = false
    if (config.volumeBoostPercent > 0) {
      loudnessOk = runCatching {
        val effect = loudnessEnhancer ?: LoudnessEnhancer(0).also { loudnessEnhancer = it }
        effect.setTargetGain(config.loudnessGainMb.coerceIn(0, 1200))
        effect.enabled = true
        effect.enabled
      }.getOrDefault(false)
    } else {
      runCatching { loudnessEnhancer?.enabled = false }
    }

    val label = when {
      bassOk && loudnessOk -> "Global Mix Active · ${config.gainDbLabel}"
      bassOk -> "Bass Boost Active (${config.bassPercent}%)"
      loudnessOk -> "Volume Boost Active · ${config.gainDbLabel}"
      else -> "Limited by device audio HAL"
    }

    _status.value = AudioBoostStatus(
      isGlobalBassActive = bassOk,
      isGlobalLoudnessActive = loudnessOk,
      statusLabel = label,
    )
  }

  private fun disableEffects() {
    runCatching {
      bassBoost?.setStrength(0)
      bassBoost?.enabled = false
    }
    runCatching {
      loudnessEnhancer?.setTargetGain(0)
      loudnessEnhancer?.enabled = false
    }
  }

  fun release() {
    runCatching { bassBoost?.release() }
    runCatching { loudnessEnhancer?.release() }
    bassBoost = null
    loudnessEnhancer = null
    _status.value = AudioBoostStatus()
  }
}
