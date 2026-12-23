package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LockClockStyle
import com.example.data.model.LockScreenConfig
import com.example.data.model.LockShortcut
import com.example.data.model.SystemTelemetry
import com.example.data.model.TempUnit
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring
import com.example.ui.theme.thermalColorForCelsius
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuraLockSurface(
  config: LockScreenConfig,
  telemetry: SystemTelemetry,
  tempUnit: TempUnit,
  isTorchOn: Boolean,
  isPreview: Boolean = false,
  onShortcutAction: (LockShortcut) -> Unit = {},
  onUnlock: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L - (nowMillis % 1000L).coerceAtMost(950L))
    }
  }

  val date = remember(nowMillis / 1000L) { Date(nowMillis) }
  val hourText = remember(nowMillis / 60_000L) { SimpleDateFormat("HH", Locale.getDefault()).format(date) }
  val minText = remember(nowMillis / 60_000L) { SimpleDateFormat("mm", Locale.getDefault()).format(date) }
  val secText = remember(nowMillis / 1_000L) { SimpleDateFormat("ss", Locale.getDefault()).format(date) }
  val dateText = remember(nowMillis / 60_000L) {
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(date)
  }

  val accent = AuraThemeTokens.colors.accent
  val accentSecondary = AuraThemeTokens.colors.accentSecondary
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current
  val unlockThresholdPx = with(density) { 120.dp.toPx() }
  var dragY by remember { mutableFloatStateOf(0f) }
  val animDragY by animateFloatAsState(
    targetValue = dragY,
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "lockDragY",
  )

  val infinite = rememberInfiniteTransition(label = "lockGlow")
  val pulse by infinite.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "lockPulse",
  )

  val scaleFactor = if (isPreview) 0.56f else 1f
  val contentModifier = if (isPreview) {
    modifier
  } else {
    modifier
      .pointerInput(Unit) {
        detectVerticalDragGestures(
          onVerticalDrag = { change, dragAmount ->
            if (dragAmount < 0f || dragY < 0f) {
              change.consume()
              dragY = (dragY + dragAmount).coerceAtMost(0f)
            }
          },
          onDragEnd = {
            if (dragY < -unlockThresholdPx) {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onUnlock()
            }
            dragY = 0f
          },
          onDragCancel = { dragY = 0f },
        )
      }
  }

  Box(
    modifier = contentModifier
      .fillMaxSize()
      .background(Color.Black),
  ) {
    // 1080p Obsidian Wallpaper Layer
    if (!config.amoledBlack) {
      Image(
        painter = painterResource(id = R.drawable.img_obsidian_wallpaper_1797933857974),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer { alpha = (1f - config.dimAmount).coerceIn(0.10f, 1f) },
      )
    }

    // Subtle atmospheric radial tint
    Canvas(modifier = Modifier.fillMaxSize()) {
      val glowAlpha = if (config.amoledBlack) 0.14f else 0.24f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(accent.copy(alpha = glowAlpha * pulse), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.28f),
          radius = size.maxDimension * 0.52f,
        ),
        radius = size.maxDimension * 0.52f,
        center = Offset(size.width * 0.5f, size.height * 0.28f),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          translationY = animDragY * 0.45f
          alpha = (1f + (animDragY / (unlockThresholdPx * 2.5f))).coerceIn(0.3f, 1f)
        }
        .then(
          if (isPreview) Modifier.padding(horizontal = 14.dp, vertical = 18.dp)
          else Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 22.dp)
        ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Date + Signature + Status Chips
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
        modifier = Modifier.padding(top = (28 * scaleFactor).dp),
      ) {
        if (config.showDate) {
          Text(
            text = dateText.uppercase(),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = (12 * scaleFactor).coerceAtLeast(8f).sp,
            letterSpacing = (2.0 * scaleFactor).sp,
            color = Color.White.copy(alpha = 0.78f),
          )
        }

        // Clock Styles
        when (config.clockStyle) {
          LockClockStyle.MINIMAL -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "$hourText:$minText",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (78 * scaleFactor).sp,
                letterSpacing = (-3 * scaleFactor).sp,
                color = Color.White,
              )
            }
          }

          LockClockStyle.STACKED -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = hourText,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (88 * scaleFactor).sp,
                lineHeight = (80 * scaleFactor).sp,
                letterSpacing = (-4 * scaleFactor).sp,
                color = Color.White,
              )
              Text(
                text = minText,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (88 * scaleFactor).sp,
                lineHeight = (80 * scaleFactor).sp,
                letterSpacing = (-4 * scaleFactor).sp,
                color = accent,
              )
            }
          }

          LockClockStyle.HALO -> {
            Box(
              modifier = Modifier.size((196 * scaleFactor).dp),
              contentAlignment = Alignment.Center,
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = (4 * scaleFactor).coerceAtLeast(2f).dp.toPx()
                drawArc(
                  brush = Brush.sweepGradient(listOf(accent, accentSecondary, accent)),
                  startAngle = 0f,
                  sweepAngle = 360f,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "$hourText:$minText",
                  fontFamily = SpaceGroteskFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = (46 * scaleFactor).sp,
                  color = Color.White,
                )
                Text(
                  text = secText,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = (13 * scaleFactor).coerceAtLeast(7f).sp,
                  color = accent,
                )
              }
            }
          }

          LockClockStyle.MONO -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "$hourText:$minText:$secText",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (44 * scaleFactor).sp,
                letterSpacing = (1 * scaleFactor).sp,
                color = accent,
              )
              Box(
                modifier = Modifier
                  .padding(top = (6 * scaleFactor).dp)
                  .size(width = (88 * scaleFactor).dp, height = 2.dp)
                  .background(accent.copy(alpha = 0.55f)),
              )
            }
          }
        }

        if (config.tagline.isNotBlank()) {
          Text(
            text = config.tagline,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = (13 * scaleFactor).coerceAtLeast(8f).sp,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }

        // Glance Widgets Row (Battery + Thermals)
        if (config.showBattery || config.showThermals) {
          Spacer(Modifier.height((4 * scaleFactor).dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (config.showBattery) {
              val battColor = if (telemetry.battery.isCharging) AuraThemeTokens.colors.thermalNominal else Color.White
              Row(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.10f))
                  .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                  .padding(
                    horizontal = (11 * scaleFactor).coerceAtLeast(6f).dp,
                    vertical = (6 * scaleFactor).coerceAtLeast(3f).dp,
                  ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = if (telemetry.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                  contentDescription = null,
                  tint = battColor,
                  modifier = Modifier.size((14 * scaleFactor).coerceAtLeast(9f).dp),
                )
                Text(
                  text = "${telemetry.battery.levelPercent}%",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = (11 * scaleFactor).coerceAtLeast(7f).sp,
                  color = Color.White,
                )
              }
            }
            if (config.showThermals) {
              val battTempColor = thermalColorForCelsius(telemetry.battery.temperatureC, isBattery = true)
              Row(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(battTempColor.copy(alpha = 0.16f))
                  .border(1.dp, battTempColor.copy(alpha = 0.35f), CircleShape)
                  .padding(
                    horizontal = (11 * scaleFactor).coerceAtLeast(6f).dp,
                    vertical = (6 * scaleFactor).coerceAtLeast(3f).dp,
                  ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Thermostat,
                  contentDescription = null,
                  tint = battTempColor,
                  modifier = Modifier.size((14 * scaleFactor).coerceAtLeast(9f).dp),
                )
                Text(
                  text = tempUnit.format(telemetry.battery.temperatureC),
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = (11 * scaleFactor).coerceAtLeast(7f).sp,
                  color = Color.White,
                )
              }
            }
          }
        }
      }

      // Bottom Quick Corner Shortcuts + Swipe Up to Unlock Indicator
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = (8 * scaleFactor).dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LockCornerButton(
          shortcut = config.leftShortcut,
          isTorchOn = isTorchOn,
          scaleFactor = scaleFactor,
          enabled = !isPreview,
          onClick = { onShortcutAction(config.leftShortcut) },
          tag = "lock_shortcut_left",
        )

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = if (!isPreview) {
            Modifier.clickable(onClick = onUnlock).padding(horizontal = 8.dp, vertical = 4.dp)
          } else Modifier,
        ) {
          Icon(
            imageVector = if (dragY < -unlockThresholdPx * 0.7f) Icons.Rounded.LockOpen else Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Swipe up to unlock",
            tint = Color.White.copy(alpha = 0.72f * pulse + 0.2f),
            modifier = Modifier.size((22 * scaleFactor).coerceAtLeast(14f).dp),
          )
          Text(
            text = if (isPreview) "GLANCE" else "SWIPE UP",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = (10 * scaleFactor).coerceAtLeast(6f).sp,
            letterSpacing = 1.4.sp,
            color = Color.White.copy(alpha = 0.65f),
          )
        }

        LockCornerButton(
          shortcut = config.rightShortcut,
          isTorchOn = isTorchOn,
          scaleFactor = scaleFactor,
          enabled = !isPreview,
          onClick = { onShortcutAction(config.rightShortcut) },
          tag = "lock_shortcut_right",
        )
      }
    }
  }
}

@Composable
private fun LockCornerButton(
  shortcut: LockShortcut,
  isTorchOn: Boolean,
  scaleFactor: Float,
  enabled: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  val sizeDp = (52 * scaleFactor).coerceAtLeast(30f).dp
  if (shortcut == LockShortcut.NONE) {
    Spacer(modifier = Modifier.size(sizeDp))
    return
  }
  val active = shortcut == LockShortcut.TORCH && isTorchOn
  val icon = when (shortcut) {
    LockShortcut.TORCH -> if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
    LockShortcut.CAMERA -> Icons.Rounded.CameraAlt
    LockShortcut.PHONE -> Icons.Rounded.Phone
    LockShortcut.ALARMS -> Icons.Rounded.Alarm
    LockShortcut.NONE -> Icons.Rounded.CameraAlt
  }

  Box(
    modifier = Modifier
      .size(sizeDp)
      .clip(CircleShape)
      .background(if (active) Color(0xFFFBBF24).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f))
      .border(1.dp, Color.White.copy(alpha = if (active) 0.7f else 0.22f), CircleShape)
      .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
      .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = shortcut.label,
      tint = if (active) Color(0xFFFBBF24) else Color.White,
      modifier = Modifier.size((22 * scaleFactor).coerceAtLeast(13f).dp),
    )
  }
}
