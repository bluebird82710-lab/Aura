package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppFolder
import com.example.data.model.BatteryTelemetry
import com.example.data.model.InstalledApp
import com.example.data.model.RingerModeState
import com.example.data.model.SystemControlState
import com.example.data.model.SystemTelemetry
import com.example.data.model.TempUnit
import com.example.data.model.ThermalSample
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TelemetryValueMedium
import com.example.ui.theme.auraSpring
import com.example.ui.theme.folderColorForKey
import com.example.ui.theme.thermalColorForCelsius
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FluidClockHeroWidget(
  battery: BatteryTelemetry,
  showSeconds: Boolean,
  onClickClock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(showSeconds) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      val wait = if (showSeconds) 1_000L - (nowMillis % 1_000L) else 15_000L
      delay(wait.coerceAtLeast(250L))
    }
  }

  val infinite = rememberInfiniteTransition(label = "clockHalo")
  val haloPulse by infinite.animateFloat(
    initialValue = 0.25f,
    targetValue = 0.55f,
    animationSpec = infiniteRepeatable(
      animation = tween(3200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "haloPulse",
  )

  val date = remember(nowMillis / 1000L) { Date(nowMillis) }
  val hourText = remember(nowMillis / 60_000L) { SimpleDateFormat("HH", Locale.getDefault()).format(date) }
  val minText = remember(nowMillis / 60_000L) { SimpleDateFormat("mm", Locale.getDefault()).format(date) }
  val secText = remember(nowMillis / 1_000L) { SimpleDateFormat("ss", Locale.getDefault()).format(date) }
  val dayDateText = remember(nowMillis / 60_000L) {
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date).uppercase()
  }
  val greeting = remember(nowMillis / 600_000L) {
    when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
      in 5..11 -> "Good morning"
      in 12..16 -> "Good afternoon"
      in 17..21 -> "Good evening"
      else -> "Quiet hours"
    }
  }

  val colonAlpha by animateFloatAsState(
    targetValue = if ((nowMillis / 1000L) % 2L == 0L) 1f else 0.35f,
    animationSpec = tween(420),
    label = "colonPulse",
  )

  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.985f)
  val auraColors = AuraThemeTokens.colors

  Box(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(28.dp))
      .clickable(interactionSource = interactionSource, indication = null, onClick = onClickClock)
      .testTag("hero_clock_widget"),
  ) {
    GlassCard(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
    ) {
      Box(modifier = Modifier.fillMaxWidth()) {
        // Subtle animated radial aura glow inside clock card
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                auraColors.accent.copy(alpha = haloPulse * if (auraColors.isDark) 0.30f else 0.16f),
                Color.Transparent,
              ),
              center = Offset(size.width * 0.18f, size.height * 0.45f),
              radius = size.maxDimension * 0.65f,
            ),
            radius = size.maxDimension * 0.65f,
            center = Offset(size.width * 0.18f, size.height * 0.45f),
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                auraColors.accentSecondary.copy(alpha = haloPulse * if (auraColors.isDark) 0.22f else 0.12f),
                Color.Transparent,
              ),
              center = Offset(size.width * 0.9f, size.height * 0.2f),
              radius = size.maxDimension * 0.45f,
            ),
            radius = size.maxDimension * 0.45f,
            center = Offset(size.width * 0.9f, size.height * 0.2f),
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = greeting,
              style = MaterialTheme.typography.titleSmall,
              color = auraColors.accent,
              fontWeight = FontWeight.SemiBold,
            )

            // Live battery pill
            Row(
              modifier = Modifier
                .clip(CircleShape)
                .background(
                  if (battery.isCharging) auraColors.thermalNominal.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull
                else Icons.Rounded.BatteryStd,
                contentDescription = "Battery level",
                tint = if (battery.isCharging) auraColors.thermalNominal
                else if (battery.levelPercent <= 20) auraColors.thermalHot
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${battery.levelPercent}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Start,
          ) {
            Text(
              text = hourText,
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 62.sp,
              lineHeight = 64.sp,
              letterSpacing = (-2.5).sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = ":",
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 58.sp,
              lineHeight = 64.sp,
              color = auraColors.accent.copy(alpha = colonAlpha),
              modifier = Modifier.padding(horizontal = 2.dp),
            )
            Text(
              text = minText,
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 62.sp,
              lineHeight = 64.sp,
              letterSpacing = (-2.5).sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (showSeconds) {
              Text(
                text = secText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, bottom = 11.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = dayDateText,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              letterSpacing = 1.2.sp,
            )
            Text(
              text = if (battery.isCharging) "CHARGING · ${battery.powerSource.uppercase()}" else "TAP FOR ALARMS",
              style = MaterialTheme.typography.labelSmall,
              color = if (battery.isCharging) auraColors.thermalNominal else auraColors.textMuted,
            )
          }
        }
      }
    }
  }
}

@Composable
fun DualThermalGaugeWidget(
  telemetry: SystemTelemetry,
  tempUnit: TempUnit,
  onToggleUnit: () -> Unit,
  onClickOpenHub: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val haptics = LocalHapticFeedback.current
  val batteryTemp = telemetry.battery.temperatureC
  val cpuTemp = telemetry.cpu.temperatureC

  val battFraction = batteryTemp?.let { ((it - 15f) / 38f).coerceIn(0.08f, 1f) } ?: 0f
  val cpuFraction = cpuTemp?.let { ((it - 25f) / 70f).coerceIn(0.08f, 1f) }
    ?: ((telemetry.cpu.thermalStatusCode + 1) / 5f).coerceIn(0.18f, 1f)

  val battColor by animateColorAsState(
    targetValue = thermalColorForCelsius(batteryTemp, isBattery = true),
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "battThermalColor",
  )
  val cpuColor by animateColorAsState(
    targetValue = if (cpuTemp != null) {
      thermalColorForCelsius(cpuTemp, isBattery = false)
    } else {
      when (telemetry.cpu.thermalStatusCode) {
        0 -> auraColors.thermalNominal
        1 -> auraColors.thermalCool
        2 -> auraColors.thermalWarm
        else -> auraColors.thermalHot
      }
    },
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "cpuThermalColor",
  )

  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(26.dp))
      .clickable(onClick = onClickOpenHub)
      .testTag("thermal_telemetry_widget"),
    shape = RoundedCornerShape(26.dp),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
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
            text = "THERMALS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.4.sp,
          )
        }

        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onToggleUnit()
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("temp_unit_toggle"),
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

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ThermalArcGauge(
          label = "BATTERY",
          valueText = tempUnit.format(batteryTemp),
          subLabel = if (batteryTemp != null) "${telemetry.battery.health} · ${telemetry.battery.levelPercent}%" else "No sensor",
          progress = battFraction,
          color = battColor,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(84.dp)
            .background(auraColors.glassBorder.copy(alpha = 0.45f)),
        )
        ThermalArcGauge(
          label = "CPU",
          valueText = if (cpuTemp != null) tempUnit.format(cpuTemp) else telemetry.cpu.thermalStatusLabel,
          subLabel = if (cpuTemp != null) {
            telemetry.cpu.thermalStatusLabel
          } else {
            "OS thermal state"
          },
          progress = cpuFraction,
          color = cpuColor,
          isCompactText = cpuTemp == null,
          modifier = Modifier.weight(1f),
        )
      }

      if (telemetry.history.size >= 2) {
        Spacer(modifier = Modifier.height(12.dp))
        ThermalSparkline(
          samples = telemetry.history,
          batteryColor = battColor,
          cpuColor = cpuColor,
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        )
      }
    }
  }
}

@Composable
fun ThermalArcGauge(
  label: String,
  valueText: String,
  subLabel: String,
  progress: Float,
  color: Color,
  modifier: Modifier = Modifier,
  isCompactText: Boolean = false,
  gaugeSize: androidx.compose.ui.unit.Dp = 104.dp,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "thermalArc",
  )
  val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier.size(gaugeSize),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 8.dp.toPx()
        val inset = strokeWidth / 2f + 2.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawArc(
          color = trackColor,
          startAngle = 140f,
          sweepAngle = 260f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        if (animatedProgress > 0.01f) {
          // Soft ambient glow behind active arc
          drawArc(
            color = color.copy(alpha = 0.25f),
            startAngle = 140f,
            sweepAngle = 260f * animatedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth + 6.dp.toPx(), cap = StrokeCap.Round),
          )
          drawArc(
            brush = Brush.sweepGradient(
              colors = listOf(color.copy(alpha = 0.72f), color, color),
            ),
            startAngle = 140f,
            sweepAngle = 260f * animatedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = valueText,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (isCompactText) 13.sp else 18.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = color,
          letterSpacing = 0.8.sp,
        )
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = subLabel,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun ThermalSparkline(
  samples: List<ThermalSample>,
  batteryColor: Color,
  cpuColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
      .padding(horizontal = 8.dp, vertical = 6.dp),
  ) {
    fun drawSeries(values: List<Float>, color: Color, fillArea: Boolean) {
      if (values.size < 2) return
      val minV = (values.minOrNull() ?: 0f) - 1.5f
      val maxV = (values.maxOrNull() ?: 1f) + 1.5f
      val span = (maxV - minV).coerceAtLeast(1f)
      val stepX = size.width / (values.size - 1).coerceAtLeast(1)

      val path = Path()
      values.forEachIndexed { idx, v ->
        val x = idx * stepX
        val y = size.height - ((v - minV) / span) * size.height
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
      }
      if (fillArea) {
        val fill = Path().apply {
          addPath(path)
          lineTo(size.width, size.height)
          lineTo(0f, size.height)
          close()
        }
        drawPath(
          path = fill,
          brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.24f), Color.Transparent),
          ),
        )
      }
      drawPath(
        path = path,
        color = color,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )
    }

    val battVals = samples.mapNotNull { it.batteryTempC }
    val cpuVals = samples.mapNotNull { it.cpuTempC }
    drawSeries(battVals, batteryColor, fillArea = true)
    drawSeries(cpuVals, cpuColor, fillArea = false)
  }
}

@Composable
fun LivePulseDot(color: Color, modifier: Modifier = Modifier) {
  val infinite = rememberInfiniteTransition(label = "liveDot")
  val pulse by infinite.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
    label = "pulseAlpha",
  )
  Box(
    modifier = modifier
      .size(8.dp)
      .clip(CircleShape)
      .background(color.copy(alpha = pulse)),
  )
}

@Composable
fun QuickControlsRibbon(
  controls: SystemControlState,
  onToggleTorch: () -> Unit,
  onOpenInternet: () -> Unit,
  onCycleRinger: () -> Unit,
  onToggleRotate: () -> Unit,
  onOpenBatterySaver: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    QuickPillButton(
      icon = if (controls.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
      label = "Torch",
      active = controls.isTorchOn,
      activeColor = auraColors.thermalWarm,
      onClick = onToggleTorch,
      tag = "quick_torch",
      modifier = Modifier.weight(1f),
    )
    QuickPillButton(
      icon = if (controls.isNetworkConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
      label = if (controls.isWifiConnected) "Wi-Fi" else if (controls.isNetworkConnected) "Data" else "Net",
      active = controls.isNetworkConnected,
      activeColor = auraColors.accent,
      onClick = onOpenInternet,
      tag = "quick_wifi",
      modifier = Modifier.weight(1f),
    )
    QuickPillButton(
      icon = when (controls.ringerMode) {
        RingerModeState.NORMAL -> Icons.Rounded.NotificationsActive
        RingerModeState.VIBRATE -> Icons.Rounded.Vibration
        RingerModeState.SILENT -> Icons.Rounded.NotificationsOff
      },
      label = controls.ringerMode.label,
      active = controls.ringerMode == RingerModeState.NORMAL,
      activeColor = auraColors.accentSecondary,
      onClick = onCycleRinger,
      tag = "quick_ringer",
      modifier = Modifier.weight(1f),
    )
    QuickPillButton(
      icon = if (controls.isAutoRotateEnabled) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
      label = "Rotate",
      active = controls.isAutoRotateEnabled,
      activeColor = auraColors.accent,
      onClick = onToggleRotate,
      tag = "quick_rotate",
      modifier = Modifier.weight(1f),
    )
    QuickPillButton(
      icon = if (controls.isPowerSaveMode) Icons.Rounded.PowerSettingsNew else Icons.Rounded.Settings,
      label = if (controls.isPowerSaveMode) "Saver" else "Sys",
      active = controls.isPowerSaveMode,
      activeColor = auraColors.thermalWarm,
      onClick = if (controls.isPowerSaveMode) onOpenBatterySaver else onOpenSettings,
      tag = "quick_system",
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun QuickPillButton(
  icon: ImageVector,
  label: String,
  active: Boolean,
  activeColor: Color,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.92f)
  val haptics = LocalHapticFeedback.current
  val motion = AuraThemeTokens.motion
  val bgColor by animateColorAsState(
    targetValue = if (active) activeColor.copy(alpha = 0.22f) else AuraThemeTokens.colors.glassSurface,
    animationSpec = auraSpring(motion),
    label = "quickBg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (active) activeColor.copy(alpha = 0.55f) else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.5f),
    animationSpec = auraSpring(motion),
    label = "quickBorder",
  )
  val tint by animateColorAsState(
    targetValue = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = auraSpring(motion),
    label = "quickTint",
  )

  Column(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(20.dp))
      .background(bgColor)
      .border(1.dp, borderColor, RoundedCornerShape(20.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        },
      )
      .padding(vertical = 12.dp)
      .testTag(tag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun VitalMetricsWidget(
  telemetry: SystemTelemetry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val ramUsedGb = telemetry.memory.ramUsedBytes / (1024f * 1024f * 1024f)
  val ramTotalGb = telemetry.memory.ramTotalBytes / (1024f * 1024f * 1024f)
  val stUsedGb = telemetry.memory.storageUsedBytes / (1024f * 1024f * 1024f)
  val stTotalGb = telemetry.memory.storageTotalBytes / (1024f * 1024f * 1024f)

  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .clickable(onClick = onClick)
      .testTag("vitals_widget"),
    shape = RoundedCornerShape(24.dp),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      VitalBarRow(
        icon = Icons.Rounded.Memory,
        title = "RAM",
        detail = if (ramTotalGb > 0f) String.format(Locale.getDefault(), "%.1f / %.1f GB", ramUsedGb, ramTotalGb) else "--",
        fraction = telemetry.memory.ramFraction,
        color = auraColors.accent,
      )
      VitalBarRow(
        icon = Icons.Rounded.Storage,
        title = "Storage",
        detail = if (stTotalGb > 0f) String.format(Locale.getDefault(), "%.0f / %.0f GB", stUsedGb, stTotalGb) else "--",
        fraction = telemetry.memory.storageFraction,
        color = auraColors.accentSecondary,
      )
    }
  }
}

@Composable
private fun VitalBarRow(
  icon: ImageVector,
  title: String,
  detail: String,
  fraction: Float,
  color: Color,
) {
  val animFrac by animateFloatAsState(
    targetValue = fraction.coerceIn(0f, 1f),
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "vitalBar",
  )
  val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(16.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = detail,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp),
    ) {
      val radius = CornerRadius(size.height / 2f, size.height / 2f)
      drawRoundRect(color = trackColor, cornerRadius = radius)
      if (animFrac > 0.005f) {
        drawRoundRect(
          brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0.72f), color)),
          size = Size(size.width * animFrac, size.height),
          cornerRadius = radius,
        )
      }
    }
  }
}

@Composable
fun FolderPreviewCard(
  folder: AppFolder,
  apps: List<InstalledApp>,
  loadIcon: suspend (String) -> ImageBitmap?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val folderColor = folderColorForKey(folder.colorKey)
  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.94f)
  val haptics = LocalHapticFeedback.current

  GlassCard(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(24.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        },
      )
      .testTag("folder_card_${folder.id}"),
    shape = RoundedCornerShape(24.dp),
    accentBorder = folderColor.copy(alpha = 0.45f),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1.18f)
          .clip(RoundedCornerShape(16.dp))
          .background(folderColor.copy(alpha = if (AuraThemeTokens.colors.isDark) 0.10f else 0.09f))
          .padding(10.dp),
      ) {
        val preview = apps.take(4)
        if (preview.isEmpty()) {
          Icon(
            imageVector = folderIconVector(folder.iconKey),
            contentDescription = folder.name,
            tint = folderColor.copy(alpha = 0.75f),
            modifier = Modifier
              .size(34.dp)
              .align(Alignment.Center),
          )
        } else {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              preview.getOrNull(0)?.let { app ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                  AppIconView(app.packageName, app.label, loadIcon, size = 38.dp, cornerRadius = 11.dp)
                }
              } ?: Spacer(Modifier.weight(1f))
              preview.getOrNull(1)?.let { app ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                  AppIconView(app.packageName, app.label, loadIcon, size = 38.dp, cornerRadius = 11.dp)
                }
              } ?: Spacer(Modifier.weight(1f))
            }
            Row(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              preview.getOrNull(2)?.let { app ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                  AppIconView(app.packageName, app.label, loadIcon, size = 38.dp, cornerRadius = 11.dp)
                }
              } ?: Spacer(Modifier.weight(1f))
              preview.getOrNull(3)?.let { app ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                  AppIconView(app.packageName, app.label, loadIcon, size = 38.dp, cornerRadius = 11.dp)
                }
              } ?: Spacer(Modifier.weight(1f))
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = folderIconVector(folder.iconKey),
            contentDescription = null,
            tint = folderColor,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = folder.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = apps.size.toString(),
          style = TelemetryValueMedium.copy(fontSize = 12.sp),
          color = folderColor,
        )
      }
    }
  }
}
