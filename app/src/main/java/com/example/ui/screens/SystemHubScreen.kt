package com.example.ui.screens

import android.media.AudioManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioBoostPreset
import com.example.data.model.RingerModeState
import com.example.data.system.SystemSettingsController
import com.example.ui.AuraUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.LivePulseDot
import com.example.ui.components.ThermalArcGauge
import com.example.ui.components.ThermalSparkline
import com.example.ui.components.VitalMetricsWidget
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring
import com.example.ui.theme.thermalColorForCelsius
import java.util.Locale

@Composable
fun SystemHubScreen(
  state: AuraUiState,
  controller: SystemSettingsController,
  onRefreshTelemetry: () -> Unit,
  onToggleUnit: () -> Unit,
  onOpenCustomizer: () -> Unit,
  onToggleTorch: () -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onToggleRotate: () -> Unit,
  onVolumeChange: (Int, Int) -> Unit,
  onRingerMode: (RingerModeState) -> Unit,
  onAudioBoostEnabled: (Boolean) -> Unit,
  onBassBoostChange: (Int) -> Unit,
  onVolumeBoostChange: (Int) -> Unit,
  onAudioBoostPreset: (AudioBoostPreset) -> Unit,
  onRequestAuraHome: () -> Unit,
  onOpenModeSetup: () -> Unit,
  onOpenLockStudio: () -> Unit,
  topPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val telemetry = state.telemetry
  val controls = state.controls
  val tempUnit = state.preferences.tempUnit

  val batteryTemp = telemetry.battery.temperatureC
  val cpuTemp = telemetry.cpu.temperatureC
  val battColor = thermalColorForCelsius(batteryTemp, isBattery = true)
  val cpuColor = if (cpuTemp != null) {
    thermalColorForCelsius(cpuTemp, isBattery = false)
  } else {
    when (telemetry.cpu.thermalStatusCode) {
      0 -> auraColors.thermalNominal
      1 -> auraColors.thermalCool
      2 -> auraColors.thermalWarm
      else -> auraColors.thermalHot
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 620.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(
        top = topPadding.calculateTopPadding() + 22.dp,
        bottom = 112.dp,
        start = 18.dp,
        end = 18.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      item(key = "hub_header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "System Hub",
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 26.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = telemetry.deviceName.ifBlank { "Device Controls & Thermals" },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row {
            IconButton(
              onClick = onRefreshTelemetry,
              modifier = Modifier.testTag("hub_refresh_button"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = "Refresh telemetry", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(
              onClick = onOpenCustomizer,
              modifier = Modifier.testTag("hub_customizer_button"),
            ) {
              Icon(Icons.Rounded.Palette, contentDescription = "Aura Studio", tint = auraColors.accent)
            }
          }
        }
      }

      // Live System UI Integration Status & Switcher
      item(key = "system_ui_mode_card") {
        val statusColor = if (controls.isDefaultHome) auraColors.thermalNominal else auraColors.accent
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          accentBorder = statusColor.copy(alpha = 0.45f),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(statusColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = statusColor, modifier = Modifier.size(21.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (controls.isDefaultHome) "Aura Home Active" else "Original System UI Active",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = if (controls.isDefaultHome) {
                    "Aura is your default daily phone interface"
                  } else {
                    "Switch to Aura as your default Home launcher"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (!controls.isDefaultHome) {
                Button(
                  onClick = onRequestAuraHome,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("hub_set_aura_home_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                  Text("Use Aura Home", style = MaterialTheme.typography.labelLarge)
                }
              } else {
                OutlinedButton(
                  onClick = { controller.openDefaultHomePicker() },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("hub_restore_original_home_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                  Text("Original UI", style = MaterialTheme.typography.labelLarge)
                }
              }
              OutlinedButton(
                onClick = onOpenModeSetup,
                modifier = Modifier.testTag("hub_open_mode_setup_button"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
              ) {
                Text("Mode Setup", style = MaterialTheme.typography.labelLarge)
              }
            }
            OutlinedButton(
              onClick = onOpenLockStudio,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hub_open_lock_studio_button"),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text("Customize Lock Screen & Aura PIN", style = MaterialTheme.typography.labelLarge)
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Set Aura under Default Home App. If Samsung One UI still flashes briefly when pressing Home, switch Navigation Bar from Swipe Gestures to Buttons in Display settings (swipe-up-and-hold Recents remains owned by One UI).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              OutlinedButton(
                onClick = { controller.openDefaultHomePicker() },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("hub_default_apps_button"),
              ) {
                Text("Default Apps", style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
      }

      // Expanded Thermal Console
      item(key = "hub_thermals") {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(28.dp),
        ) {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                LivePulseDot(color = auraColors.thermalNominal)
                Text(
                  text = "LIVE THERMALS & SOC",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  letterSpacing = 1.4.sp,
                )
              }
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                  .clickable(onClick = onToggleUnit)
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text(
                  text = tempUnit.symbol,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = auraColors.accent,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              ThermalArcGauge(
                label = "BATTERY",
                valueText = tempUnit.format(batteryTemp),
                subLabel = "${telemetry.battery.levelPercent}% · ${telemetry.battery.statusLabel}",
                progress = batteryTemp?.let { ((it - 15f) / 38f).coerceIn(0.08f, 1f) } ?: 0f,
                color = battColor,
                gaugeSize = 126.dp,
                modifier = Modifier.weight(1f),
              )
              ThermalArcGauge(
                label = "CPU / SOC",
                valueText = if (cpuTemp != null) tempUnit.format(cpuTemp) else telemetry.cpu.thermalStatusLabel,
                subLabel = telemetry.cpu.sensorSource?.let { "zone: $it" }
                  ?: "Sysfs restricted by OS",
                progress = cpuTemp?.let { ((it - 25f) / 70f).coerceIn(0.08f, 1f) }
                  ?: ((telemetry.cpu.thermalStatusCode + 1) / 5f).coerceIn(0.2f, 1f),
                color = cpuColor,
                isCompactText = cpuTemp == null,
                gaugeSize = 126.dp,
                modifier = Modifier.weight(1f),
              )
            }

            if (telemetry.history.size >= 2) {
              ThermalSparkline(
                samples = telemetry.history,
                batteryColor = battColor,
                cpuColor = cpuColor,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(60.dp),
              )
            }

            // Hardware spec matrix
            val avgFreqMhz = telemetry.cpu.currentFreqMhz.takeIf { it.isNotEmpty() }
              ?.average()?.toInt()
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SpecMiniChip(
                label = "CORES",
                value = "${telemetry.cpu.coreCount}x",
                modifier = Modifier.weight(1f),
              )
              SpecMiniChip(
                label = "CLOCK",
                value = avgFreqMhz?.let { "${it} MHz" } ?: telemetry.cpu.maxFreqMhz?.let { "≤${it}" } ?: "Auto",
                modifier = Modifier.weight(1f),
              )
              SpecMiniChip(
                label = "VOLT",
                value = telemetry.battery.voltageMv?.let {
                  String.format(Locale.getDefault(), "%.2fV", it / 1000f)
                } ?: "--",
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SpecMiniChip(
                label = "HEALTH",
                value = telemetry.battery.health,
                modifier = Modifier.weight(1f),
              )
              SpecMiniChip(
                label = "HEADROOM",
                value = telemetry.cpu.thermalHeadroom?.let {
                  String.format(Locale.getDefault(), "%.2f", it)
                } ?: telemetry.cpu.thermalStatusLabel,
                modifier = Modifier.weight(1f),
              )
              SpecMiniChip(
                label = "OS",
                value = "API ${telemetry.apiLevel}",
                modifier = Modifier.weight(1f),
              )
            }
            if (telemetry.displayWidthPx > 0 && telemetry.displayHeightPx > 0) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SpecMiniChip(
                  label = "DISPLAY",
                  value = "${telemetry.displayWidthPx}×${telemetry.displayHeightPx}",
                  modifier = Modifier.weight(1.3f),
                )
                SpecMiniChip(
                  label = "REFRESH",
                  value = "${telemetry.displayRefreshHz} Hz",
                  modifier = Modifier.weight(0.85f),
                )
                SpecMiniChip(
                  label = "DENSITY",
                  value = if (telemetry.displayDpi > 0) "${telemetry.displayDpi} dpi" else "--",
                  modifier = Modifier.weight(0.85f),
                )
              }
            }
          }
        }
      }

      // Write Settings banner if not enabled
      if (!controls.canWriteSettings) {
        item(key = "write_settings_banner") {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            accentBorder = auraColors.accent.copy(alpha = 0.55f),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.Rounded.Tune, contentDescription = null, tint = auraColors.accent)
              Text(
                text = "Grant Write Settings for direct system brightness & rotation control.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Button(
                onClick = { controller.openWriteSettingsPermission() },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("grant_write_settings_button"),
              ) {
                Text("Enable", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }

      // Direct Brightness & Volume Sliders
      item(key = "sliders_card") {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(26.dp),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "DISPLAY & AUDIO",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              letterSpacing = 1.4.sp,
            )

            ControlSliderRow(
              icon = if (controls.systemBrightness > 0.45f) Icons.Rounded.BrightnessHigh else Icons.Rounded.BrightnessLow,
              label = if (controls.canWriteSettings) "Brightness" else "Brightness (Preview)",
              value = controls.systemBrightness,
              valueText = "${(controls.systemBrightness * 100).toInt()}%",
              accent = auraColors.thermalWarm,
              onChange = onBrightnessChange,
            )

            ControlSliderRow(
              icon = Icons.Rounded.VolumeUp,
              label = "Media Volume",
              value = controls.mediaVolume.toFloat() / controls.mediaVolumeMax,
              valueText = "${(controls.mediaVolume * 100) / controls.mediaVolumeMax}%",
              accent = auraColors.accent,
              onChange = { frac ->
                onVolumeChange(AudioManager.STREAM_MUSIC, (frac * controls.mediaVolumeMax).toInt())
              },
            )

            ControlSliderRow(
              icon = Icons.Rounded.RingVolume,
              label = "Ring Volume",
              value = controls.ringVolume.toFloat() / controls.ringVolumeMax,
              valueText = "${(controls.ringVolume * 100) / controls.ringVolumeMax}%",
              accent = auraColors.accentSecondary,
              onChange = { frac ->
                onVolumeChange(AudioManager.STREAM_RING, (frac * controls.ringVolumeMax).toInt())
              },
            )

            ControlSliderRow(
              icon = Icons.Rounded.Alarm,
              label = "Alarm Volume",
              value = controls.alarmVolume.toFloat() / controls.alarmVolumeMax,
              valueText = "${(controls.alarmVolume * 100) / controls.alarmVolumeMax}%",
              accent = auraColors.accent,
              onChange = { frac ->
                onVolumeChange(AudioManager.STREAM_ALARM, (frac * controls.alarmVolumeMax).toInt())
              },
            )

            // Ringer mode segmented selector
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              RingerModeState.entries.forEach { mode ->
                val active = controls.ringerMode == mode
                val icon = when (mode) {
                  RingerModeState.NORMAL -> Icons.Rounded.NotificationsActive
                  RingerModeState.VIBRATE -> Icons.Rounded.Vibration
                  RingerModeState.SILENT -> Icons.Rounded.NotificationsOff
                }
                Row(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                      if (active) auraColors.accent.copy(alpha = 0.22f)
                      else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    )
                    .border(
                      1.dp,
                      if (active) auraColors.accent else Color.Transparent,
                      RoundedCornerShape(14.dp),
                    )
                    .clickable { onRingerMode(mode) },
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = if (active) auraColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(5.dp))
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) auraColors.accent else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            // Bass & Volume Booster for Apps
            val boost = state.preferences.audioBoost
            val boostStatus = state.audioBoostStatus
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(1.dp)
                .background(auraColors.glassBorder.copy(alpha = 0.45f)),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      (if (boost.enabled) auraColors.accentSecondary else auraColors.accent)
                        .copy(alpha = if (boost.enabled) 0.22f else 0.12f)
                    ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (boost.enabled) auraColors.accentSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column {
                  Text(
                    text = "APP AUDIO BOOSTER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.1.sp,
                  )
                  Text(
                    text = boostStatus.statusLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (boostStatus.isEffectAttached) auraColors.thermalNominal else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = boost.enabled,
                onCheckedChange = onAudioBoostEnabled,
                modifier = Modifier.testTag("audio_boost_toggle"),
              )
            }

            ControlSliderRow(
              icon = Icons.Rounded.Speaker,
              label = "Bass Boost",
              value = boost.bassPercent / 100f,
              valueText = "${boost.bassPercent}%",
              accent = auraColors.accentSecondary,
              onChange = { frac -> onBassBoostChange((frac * 100f).toInt()) },
            )

            ControlSliderRow(
              icon = Icons.Rounded.GraphicEq,
              label = "Volume Boost",
              value = boost.volumeBoostPercent / 100f,
              valueText = boost.gainDbLabel,
              accent = if (boost.volumeBoostPercent > 75) auraColors.thermalWarm else auraColors.accent,
              onChange = { frac -> onVolumeBoostChange((frac * 100f).toInt()) },
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AudioBoostPreset.entries.forEach { preset ->
                val selected = boost.preset == preset && (preset != AudioBoostPreset.OFF || !boost.enabled)
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                      if (selected) auraColors.accentSecondary.copy(alpha = 0.22f)
                      else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    )
                    .border(
                      1.dp,
                      if (selected) auraColors.accentSecondary else Color.Transparent,
                      RoundedCornerShape(12.dp),
                    )
                    .clickable { onAudioBoostPreset(preset) }
                    .testTag("audio_boost_preset_${preset.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = if (selected) auraColors.accentSecondary else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            Text(
              text = "Applies Bass & Loudness gain to global audio output across apps where supported by your phone. Keep volume moderate to protect speakers and hearing.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // 2-Column System Control Tiles
      item(key = "tiles_header") {
        Text(
          text = "QUICK SETTINGS",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          letterSpacing = 1.6.sp,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      val tiles = listOf(
        ControlTileData(
          title = "Flashlight",
          subtitle = if (controls.isTorchOn) "Active" else if (controls.isTorchAvailable) "Off" else "Unavailable",
          icon = if (controls.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
          active = controls.isTorchOn,
          color = auraColors.thermalWarm,
          onClick = onToggleTorch,
        ),
        ControlTileData(
          title = "Internet",
          subtitle = controls.networkLabel,
          icon = if (controls.isNetworkConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
          active = controls.isNetworkConnected,
          color = auraColors.accent,
          onClick = { controller.openInternetPanel() },
        ),
        ControlTileData(
          title = "Bluetooth",
          subtitle = "Device settings",
          icon = Icons.Rounded.Bluetooth,
          active = false,
          color = auraColors.accent,
          onClick = { controller.openBluetoothSettings() },
        ),
        ControlTileData(
          title = "Auto-Rotate",
          subtitle = if (controls.isAutoRotateEnabled) "Enabled" else "Locked",
          icon = if (controls.isAutoRotateEnabled) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
          active = controls.isAutoRotateEnabled,
          color = auraColors.accentSecondary,
          onClick = onToggleRotate,
        ),
        ControlTileData(
          title = "Airplane",
          subtitle = "Wireless mode",
          icon = Icons.Rounded.AirplanemodeActive,
          active = false,
          color = auraColors.thermalWarm,
          onClick = { controller.openAirplaneSettings() },
        ),
        ControlTileData(
          title = "Battery Saver",
          subtitle = if (controls.isPowerSaveMode) "Active" else "Normal",
          icon = Icons.Rounded.BatterySaver,
          active = controls.isPowerSaveMode,
          color = auraColors.thermalNominal,
          onClick = { controller.openBatterySaverSettings() },
        ),
        ControlTileData(
          title = "Hotspot",
          subtitle = "Tethering",
          icon = Icons.Rounded.WifiTethering,
          active = false,
          color = auraColors.accent,
          onClick = { controller.openHotspotSettings() },
        ),
        ControlTileData(
          title = "NFC",
          subtitle = "Tap & pay",
          icon = Icons.Rounded.Nfc,
          active = false,
          color = auraColors.accentSecondary,
          onClick = { controller.openNfcSettings() },
        ),
        ControlTileData(
          title = "Display",
          subtitle = "Dark mode & timeout",
          icon = Icons.Rounded.DisplaySettings,
          active = false,
          color = auraColors.accent,
          onClick = { controller.openDisplaySettings() },
        ),
        ControlTileData(
          title = "Location",
          subtitle = "GPS services",
          icon = Icons.Rounded.LocationOn,
          active = false,
          color = auraColors.thermalHot,
          onClick = { controller.openLocationSettings() },
        ),
        ControlTileData(
          title = "Alarms",
          subtitle = "Clock & timers",
          icon = Icons.Rounded.Alarm,
          active = false,
          color = auraColors.thermalWarm,
          onClick = { controller.openAlarms() },
        ),
        ControlTileData(
          title = "Settings",
          subtitle = "All Android options",
          icon = Icons.Rounded.Settings,
          active = false,
          color = auraColors.accent,
          onClick = { controller.openSystemSettings() },
        ),
      )

      val tileRows = tiles.chunked(2)
      items(tileRows.size, key = { idx -> "tile_row_$idx" }) { rowIdx ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          tileRows[rowIdx].forEach { tile ->
            SystemControlTile(tile = tile, modifier = Modifier.weight(1f))
          }
          if (tileRows[rowIdx].size == 1) Spacer(Modifier.weight(1f))
        }
      }

      // Memory & Storage
      item(key = "hub_vitals") {
        VitalMetricsWidget(
          telemetry = telemetry,
          onClick = onRefreshTelemetry,
        )
      }
    }
  }
}

private data class ControlTileData(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val active: Boolean,
  val color: Color,
  val onClick: () -> Unit,
)

@Composable
private fun SystemControlTile(tile: ControlTileData, modifier: Modifier = Modifier) {
  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.95f)
  val haptics = LocalHapticFeedback.current
  val motion = AuraThemeTokens.motion
  val bg by animateColorAsState(
    targetValue = if (tile.active) tile.color.copy(alpha = 0.20f) else AuraThemeTokens.colors.glassSurface,
    animationSpec = auraSpring(motion),
    label = "tileBg",
  )
  val border by animateColorAsState(
    targetValue = if (tile.active) tile.color.copy(alpha = 0.55f) else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.55f),
    animationSpec = auraSpring(motion),
    label = "tileBorder",
  )

  Row(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .heightIn(min = 68.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(22.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          tile.onClick()
        },
      )
      .padding(horizontal = 14.dp, vertical = 12.dp)
      .testTag("control_tile_${tile.title.lowercase().replace(" ", "_")}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(tile.color.copy(alpha = if (tile.active) 0.26f else 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = tile.icon,
        contentDescription = tile.title,
        tint = if (tile.active) tile.color else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = tile.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = tile.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = if (tile.active) tile.color else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ControlSliderRow(
  icon: ImageVector,
  label: String,
  value: Float,
  valueText: String,
  accent: Color,
  onChange: (Float) -> Unit,
) {
  val animVal by animateFloatAsState(
    targetValue = value.coerceIn(0f, 1f),
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "sliderVal",
  )
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      }
      Text(valueText, style = MaterialTheme.typography.labelMedium, color = accent)
    }
    Slider(
      value = animVal,
      onValueChange = onChange,
      colors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent,
        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
      ),
    )
  }
}

@Composable
private fun SpecMiniChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
      .padding(horizontal = 10.dp, vertical = 9.dp),
    horizontalAlignment = Alignment.Start,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
