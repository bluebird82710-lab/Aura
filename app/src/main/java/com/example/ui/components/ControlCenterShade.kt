package com.example.ui.components

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RingerModeState
import com.example.data.system.SystemSettingsController
import com.example.ui.AuraUiState
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring
import com.example.ui.theme.thermalColorForCelsius
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Top pull-down grabber strip anchored beneath the status bar.
 * Supports both dragging down smoothly and tapping to reveal the Control Center shade.
 */
@Composable
fun TopControlPullHandle(
  onDragStart: () -> Unit,
  onDragDelta: (Float) -> Unit,
  onDragEnd: (Boolean) -> Unit,
  onClickOpen: () -> Unit,
  topPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val thresholdPx = with(density) { 96.dp.toPx() }
  var dragAccum by remember { mutableFloatStateOf(0f) }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = topPadding.calculateTopPadding())
      .height(34.dp)
      .pointerInput(Unit) {
        detectVerticalDragGestures(
          onDragStart = {
            dragAccum = 0f
            onDragStart()
          },
          onVerticalDrag = { change, dragAmount ->
            if (dragAmount != 0f) change.consume()
            dragAccum = (dragAccum + dragAmount).coerceAtLeast(0f)
            onDragDelta(dragAccum)
          },
          onDragEnd = {
            onDragEnd(dragAccum > thresholdPx)
            dragAccum = 0f
          },
          onDragCancel = {
            onDragEnd(false)
            dragAccum = 0f
          },
        )
      }
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClickOpen,
      )
      .testTag("control_center_pull_handle"),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .width(46.dp)
        .height(4.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = if (AuraThemeTokens.colors.isDark) 0.34f else 0.45f)),
    )
  }
}

/**
 * Full pull-down Control Center shade anchored to the top of the screen.
 * Tracks [expansionFraction] in [0f..1f] for fluid drag-following and spring snap transitions.
 */
@Composable
fun ControlCenterShade(
  isOpen: Boolean,
  dragOffsetPx: Float,
  isDragging: Boolean,
  state: AuraUiState,
  controller: SystemSettingsController,
  onDismiss: () -> Unit,
  onDragUpdate: (Float) -> Unit,
  onDragRelease: (Boolean) -> Unit,
  onOpenAllApps: () -> Unit,
  onOpenRecents: () -> Unit,
  onOpenUiSwitcher: () -> Unit,
  onOpenThermalsHub: () -> Unit,
  onToggleTorch: () -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onToggleRotate: () -> Unit,
  onVolumeChange: (Int, Int) -> Unit,
  onRingerMode: (RingerModeState) -> Unit,
  onAudioBoostEnabled: (Boolean) -> Unit,
  onBassBoostChange: (Int) -> Unit,
  onVolumeBoostChange: (Int) -> Unit,
  onLockNow: () -> Unit,
  topPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = isOpen) { onDismiss() }

  val density = LocalDensity.current
  val maxTravelPx = with(density) { 560.dp.toPx() }
  val rawTarget = when {
    isDragging && !isOpen -> (dragOffsetPx / maxTravelPx).coerceIn(0f, 1f)
    isDragging && isOpen -> (1f + (dragOffsetPx / maxTravelPx)).coerceIn(0f, 1f)
    isOpen -> 1f
    else -> 0f
  }

  val animatedProgress by animateFloatAsState(
    targetValue = rawTarget,
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "shadeProgress",
  )

  val progress = if (isDragging) rawTarget else animatedProgress
  if (progress <= 0.004f && !isOpen && !isDragging) return

  val auraColors = AuraThemeTokens.colors
  val telemetry = state.telemetry
  val controls = state.controls
  val tempUnit = state.preferences.tempUnit
  val timeText = remember(System.currentTimeMillis() / 30_000L) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
  }
  val dateText = remember(System.currentTimeMillis() / 300_000L) {
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
  }

  var swipeUpAccum by remember { mutableFloatStateOf(0f) }

  Box(modifier = modifier.fillMaxSize()) {
    // Scrimmed translucent backdrop
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer { alpha = progress }
        .background(auraColors.scrim)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    )

    // Sliding obsidian shade panel
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .graphicsLayer {
          translationY = -(1f - progress) * size.height.coerceAtLeast(1f)
        },
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 560.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
          .background(
            Brush.verticalGradient(
              colors = listOf(
                MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
              )
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
              listOf(
                Color.Transparent,
                auraColors.accent.copy(alpha = 0.25f),
              )
            ),
            shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp),
          )
          .pointerInput(isOpen) {
            detectVerticalDragGestures(
              onDragStart = { swipeUpAccum = 0f },
              onVerticalDrag = { change, amount ->
                if (amount < 0f || swipeUpAccum < 0f) {
                  change.consume()
                  swipeUpAccum = (swipeUpAccum + amount).coerceAtMost(0f)
                  onDragUpdate(swipeUpAccum)
                }
              },
              onDragEnd = {
                val shouldClose = swipeUpAccum < -with(density) { 80.dp.toPx() }
                onDragRelease(!shouldClose)
                swipeUpAccum = 0f
              },
              onDragCancel = {
                onDragRelease(true)
                swipeUpAccum = 0f
              },
            )
          }
          .padding(
            top = topPadding.calculateTopPadding() + 14.dp,
            start = 18.dp,
            end = 18.dp,
            bottom = 14.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header: Time, Date, Battery & Quick Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Row(
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = timeText,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = dateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier
                .clip(CircleShape)
                .background(
                  if (telemetry.battery.isCharging) auraColors.thermalNominal.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (telemetry.battery.isCharging) Icons.Rounded.BatteryChargingFull
                else Icons.Rounded.BatteryStd,
                contentDescription = "Battery",
                tint = if (telemetry.battery.isCharging) auraColors.thermalNominal
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${telemetry.battery.levelPercent}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(
              onClick = {
                onDismiss()
                onLockNow()
              },
              modifier = Modifier.testTag("shade_lock_now_button"),
            ) {
              Icon(
                Icons.Rounded.Lock,
                contentDescription = "Lock Aura",
                tint = auraColors.accent,
              )
            }
            IconButton(
              onClick = {
                onDismiss()
                controller.openSystemSettings()
              },
              modifier = Modifier.testTag("shade_settings_button"),
            ) {
              Icon(
                Icons.Rounded.Settings,
                contentDescription = "System Settings",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Compact Live Thermal & All Apps Quick Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ShadeMiniChip(
              icon = Icons.Rounded.Thermostat,
              text = "Batt ${tempUnit.format(telemetry.battery.temperatureC)}",
              accent = thermalColorForCelsius(telemetry.battery.temperatureC, isBattery = true),
              onClick = {
                onDismiss()
                onOpenThermalsHub()
              },
              modifier = Modifier.weight(1f),
            )
            ShadeMiniChip(
              icon = Icons.Rounded.Thermostat,
              text = if (telemetry.cpu.temperatureC != null) {
                "CPU ${tempUnit.format(telemetry.cpu.temperatureC)}"
              } else {
                "CPU ${telemetry.cpu.thermalStatusLabel}"
              },
              accent = thermalColorForCelsius(telemetry.cpu.temperatureC, isBattery = false),
              onClick = {
                onDismiss()
                onOpenThermalsHub()
              },
              modifier = Modifier.weight(1f),
            )
            ShadeMiniChip(
              icon = Icons.Rounded.Apps,
              text = "All (${state.visibleApps.size})",
              accent = auraColors.accent,
              onClick = {
                onDismiss()
                onOpenAllApps()
              },
              modifier = Modifier
                .weight(0.9f)
                .testTag("shade_all_apps_button"),
            )
          }

          // Quick Recents & UI Mode Switcher Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ShadeMiniChip(
              icon = Icons.Rounded.History,
              text = "Recents (${state.recentApps.size})",
              accent = auraColors.accentSecondary,
              onClick = {
                onDismiss()
                onOpenRecents()
              },
              modifier = Modifier
                .weight(1f)
                .testTag("shade_recents_button"),
            )
            ShadeMiniChip(
              icon = Icons.Rounded.SwapHoriz,
              text = if (controls.isDefaultHome) "Switch UI · Aura" else "Switch UI · System",
              accent = auraColors.accent,
              onClick = {
                onDismiss()
                onOpenUiSwitcher()
              },
              modifier = Modifier
                .weight(1.15f)
                .testTag("shade_switch_ui_button"),
            )
          }

          // Hero Wireless & Hardware Quick Tiles (2 columns x 4 rows)
          val shadeTiles = listOf(
            ShadeTile(
              title = "Wi-Fi / Net",
              subtitle = controls.networkLabel,
              icon = if (controls.isNetworkConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
              active = controls.isNetworkConnected,
              color = auraColors.accent,
              onClick = { controller.openInternetPanel() },
            ),
            ShadeTile(
              title = "Bluetooth",
              subtitle = "Connections",
              icon = Icons.Rounded.Bluetooth,
              active = false,
              color = auraColors.accent,
              onClick = {
                onDismiss()
                controller.openBluetoothSettings()
              },
            ),
            ShadeTile(
              title = "Flashlight",
              subtitle = if (controls.isTorchOn) "On" else "Off",
              icon = if (controls.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
              active = controls.isTorchOn,
              color = auraColors.thermalWarm,
              onClick = onToggleTorch,
            ),
            ShadeTile(
              title = "Auto-Rotate",
              subtitle = if (controls.isAutoRotateEnabled) "On" else "Locked",
              icon = if (controls.isAutoRotateEnabled) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
              active = controls.isAutoRotateEnabled,
              color = auraColors.accentSecondary,
              onClick = onToggleRotate,
            ),
            ShadeTile(
              title = "Airplane",
              subtitle = "Wireless",
              icon = Icons.Rounded.AirplanemodeActive,
              active = false,
              color = auraColors.thermalWarm,
              onClick = {
                onDismiss()
                controller.openAirplaneSettings()
              },
            ),
            ShadeTile(
              title = "Battery Saver",
              subtitle = if (controls.isPowerSaveMode) "Active" else "Normal",
              icon = Icons.Rounded.BatterySaver,
              active = controls.isPowerSaveMode,
              color = auraColors.thermalNominal,
              onClick = {
                onDismiss()
                controller.openBatterySaverSettings()
              },
            ),
            ShadeTile(
              title = "Hotspot",
              subtitle = "Tethering",
              icon = Icons.Rounded.WifiTethering,
              active = false,
              color = auraColors.accent,
              onClick = {
                onDismiss()
                controller.openHotspotSettings()
              },
            ),
            ShadeTile(
              title = "Location",
              subtitle = "GPS",
              icon = Icons.Rounded.LocationOn,
              active = false,
              color = auraColors.thermalHot,
              onClick = {
                onDismiss()
                controller.openLocationSettings()
              },
            ),
            ShadeTile(
              title = "NFC",
              subtitle = "Tap & pay",
              icon = Icons.Rounded.Nfc,
              active = false,
              color = auraColors.accentSecondary,
              onClick = {
                onDismiss()
                controller.openNfcSettings()
              },
            ),
            ShadeTile(
              title = "Display",
              subtitle = "Theme & size",
              icon = Icons.Rounded.DisplaySettings,
              active = false,
              color = auraColors.accent,
              onClick = {
                onDismiss()
                controller.openDisplaySettings()
              },
            ),
          )

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shadeTiles.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                pair.forEach { tile ->
                  ShadeTileButton(tile = tile, modifier = Modifier.weight(1f))
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
              }
            }
          }

          // Compact Brightness & Media Volume Sliders
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              ShadeSliderRow(
                icon = if (controls.systemBrightness > 0.45f) Icons.Rounded.BrightnessHigh else Icons.Rounded.BrightnessLow,
                label = "Brightness",
                value = controls.systemBrightness,
                accent = auraColors.thermalWarm,
                onChange = onBrightnessChange,
              )
              ShadeSliderRow(
                icon = Icons.Rounded.VolumeUp,
                label = "Media",
                value = controls.mediaVolume.toFloat() / controls.mediaVolumeMax,
                accent = auraColors.accent,
                onChange = { frac ->
                  onVolumeChange(AudioManager.STREAM_MUSIC, (frac * controls.mediaVolumeMax).toInt())
                },
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 4.dp),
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
                      .heightIn(min = 44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(
                        if (active) auraColors.accent.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                      )
                      .clickable { onRingerMode(mode) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = icon,
                      contentDescription = mode.label,
                      tint = if (active) auraColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = mode.label,
                      style = MaterialTheme.typography.labelLarge,
                      fontSize = 11.sp,
                      color = if (active) auraColors.accent else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              // Compact Bass & Volume Boost for Apps
              val boost = state.preferences.audioBoost
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Bass & Volume Boost (${boost.gainDbLabel})",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (boost.enabled) auraColors.accentSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Switch(
                  checked = boost.enabled,
                  onCheckedChange = onAudioBoostEnabled,
                  modifier = Modifier.testTag("shade_audio_boost_toggle"),
                )
              }
              if (boost.enabled) {
                ShadeSliderRow(
                  icon = Icons.Rounded.Speaker,
                  label = "Bass",
                  value = boost.bassPercent / 100f,
                  accent = auraColors.accentSecondary,
                  onChange = { frac -> onBassBoostChange((frac * 100f).toInt()) },
                )
                ShadeSliderRow(
                  icon = Icons.Rounded.GraphicEq,
                  label = "Boost",
                  value = boost.volumeBoostPercent / 100f,
                  accent = if (boost.volumeBoostPercent > 75) auraColors.thermalWarm else auraColors.accent,
                  onChange = { frac -> onVolumeBoostChange((frac * 100f).toInt()) },
                )
              }
            }
          }
        }

        // Bottom Grabber Pill to swipe back up / tap to close
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onDismiss,
            )
            .padding(vertical = 4.dp)
            .testTag("control_center_close_handle"),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .width(52.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)),
            )
            Spacer(Modifier.height(2.dp))
            Icon(
              Icons.Rounded.KeyboardArrowDown,
              contentDescription = "Swipe up to close Control Center",
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier
                .size(16.dp)
                .graphicsLayer { rotationZ = 180f },
            )
          }
        }
      }
    }
  }
}

private data class ShadeTile(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val active: Boolean,
  val color: Color,
  val onClick: () -> Unit,
)

@Composable
private fun ShadeTileButton(tile: ShadeTile, modifier: Modifier = Modifier) {
  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.94f)
  val haptics = LocalHapticFeedback.current
  val motion = AuraThemeTokens.motion
  val bg by animateColorAsState(
    targetValue = if (tile.active) tile.color.copy(alpha = 0.24f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
    animationSpec = auraSpring(motion),
    label = "shadeTileBg",
  )
  val border by animateColorAsState(
    targetValue = if (tile.active) tile.color.copy(alpha = 0.6f) else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.45f),
    animationSpec = auraSpring(motion),
    label = "shadeTileBorder",
  )

  Row(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          tile.onClick()
        },
      )
      .padding(horizontal = 11.dp, vertical = 9.dp)
      .testTag("shade_tile_${tile.title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(9.dp),
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(tile.color.copy(alpha = if (tile.active) 0.30f else 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = tile.icon,
        contentDescription = tile.title,
        tint = if (tile.active) tile.color else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(18.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = tile.title,
        style = MaterialTheme.typography.labelLarge,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = tile.subtitle,
        style = MaterialTheme.typography.bodySmall,
        fontSize = 10.sp,
        color = if (tile.active) tile.color else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ShadeMiniChip(
  icon: ImageVector,
  text: String,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .heightIn(min = 38.dp)
      .clip(CircleShape)
      .background(accent.copy(alpha = 0.14f))
      .border(1.dp, accent.copy(alpha = 0.35f), CircleShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
    Spacer(Modifier.width(4.dp))
    Text(
      text = text,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ShadeSliderRow(
  icon: ImageVector,
  label: String,
  value: Float,
  accent: Color,
  onChange: (Float) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
    Slider(
      value = value.coerceIn(0f, 1f),
      onValueChange = onChange,
      modifier = Modifier.weight(1f),
      colors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent,
        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
      ),
    )
    Text(
      text = "${(value.coerceIn(0f, 1f) * 100).toInt()}%",
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(34.dp),
    )
  }
}
