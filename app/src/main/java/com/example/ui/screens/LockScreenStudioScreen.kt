package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LockClockStyle
import com.example.data.model.LockScreenConfig
import com.example.data.model.LockShortcut
import com.example.data.model.SystemTelemetry
import com.example.data.model.TempUnit
import com.example.data.system.BiometricCapabilities
import com.example.ui.components.AuraLockSurface
import com.example.ui.components.AuraPinDialogMode
import com.example.ui.components.AuraPinSetupDialog
import com.example.ui.components.GlassCard
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun LockScreenStudioScreen(
  config: LockScreenConfig,
  telemetry: SystemTelemetry,
  tempUnit: TempUnit,
  isTorchOn: Boolean,
  biometricCapabilities: BiometricCapabilities,
  topPadding: PaddingValues,
  onConfigChange: (LockScreenConfig) -> Unit,
  onLaunchLiveGlance: () -> Unit,
  onApplyLockWallpaper: (alsoSetHome: Boolean) -> Unit,
  onOpenSecuritySettings: () -> Unit,
  onOpenBiometricEnroll: () -> Unit,
  onOpenLockNotifications: () -> Unit,
  onSavePin: (String) -> Unit,
  onClearPin: () -> Unit,
  onVerifyPin: suspend (String) -> Boolean,
  onTestBiometrics: () -> Unit,
  onBiometricMessage: (String) -> Unit,
  onLockNow: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }
  val auraColors = AuraThemeTokens.colors
  var pinDialogMode by remember { mutableStateOf<AuraPinDialogMode?>(null) }
  var chosenPinLength by remember(config.pinLength) { mutableIntStateOf(if (config.pinLength == 6) 6 else 4) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(
          top = topPadding.calculateTopPadding() + 8.dp,
          start = 18.dp,
          end = 18.dp,
          bottom = 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("lock_studio_back")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Lock Screen Studio",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Customize Aura Lock Glance & OS lock wallpaper",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Live Phone Preview Frame
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 42.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(30.dp))
            .border(2.dp, auraColors.accent.copy(alpha = 0.55f), RoundedCornerShape(30.dp)),
        ) {
          AuraLockSurface(
            config = config,
            telemetry = telemetry,
            tempUnit = tempUnit,
            isTorchOn = isTorchOn,
            isPreview = true,
          )
        }
      }

      // Primary Live Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onLaunchLiveGlance,
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("launch_lock_glance_button"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Launch Glance")
        }
        OutlinedButton(
          onClick = { onApplyLockWallpaper(false) },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("apply_lock_wallpaper_button"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Set Wallpaper")
        }
      }

      // Aura PIN Lock Card
      val lockActive = config.isAppLockEnabled && config.hasPinSet
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        accentBorder = if (lockActive) auraColors.thermalNominal.copy(alpha = 0.5f) else auraColors.accent.copy(alpha = 0.3f),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    (if (lockActive) auraColors.thermalNominal else auraColors.accent).copy(alpha = 0.16f)
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (lockActive) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                  contentDescription = null,
                  tint = if (lockActive) auraColors.thermalNominal else auraColors.accent,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column {
                Text(
                  text = "AURA PIN LOCK",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  letterSpacing = 1.2.sp,
                )
                Text(
                  text = if (lockActive) "Protects Aura on wake & resume" else "Add a private PIN inside Aura",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(
                  (if (lockActive) auraColors.thermalNominal else MaterialTheme.colorScheme.onSurfaceVariant)
                    .copy(alpha = 0.16f)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = if (lockActive) "ACTIVE · ${config.pinLength}-DIGIT" else "OFF",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (lockActive) auraColors.thermalNominal else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          // 4-digit / 6-digit selector
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("PIN length", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(4, 6).forEach { len ->
                val selected = chosenPinLength == len
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(
                      if (selected) auraColors.accent.copy(alpha = 0.22f)
                      else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    )
                    .border(
                      1.dp,
                      if (selected) auraColors.accent else Color.Transparent,
                      CircleShape,
                    )
                    .clickable {
                      chosenPinLength = len
                      if (!config.hasPinSet) {
                        onConfigChange(config.copy(pinLength = len))
                      }
                    }
                    .padding(horizontal = 16.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "$len-digit",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) auraColors.accent else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }

          if (!config.hasPinSet) {
            Button(
              onClick = { pinDialogMode = AuraPinDialogMode.SET_PIN },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("enable_aura_pin_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Enable & Set $chosenPinLength-Digit PIN")
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = onLockNow,
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("lock_now_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Lock Now")
              }
              OutlinedButton(
                onClick = { pinDialogMode = AuraPinDialogMode.CHANGE_PIN },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("change_aura_pin_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Text("Change PIN")
              }
            }
            OutlinedButton(
              onClick = { pinDialogMode = AuraPinDialogMode.DISABLE_PIN },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("disable_aura_pin_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Text("Disable Aura PIN Lock")
            }
          }

          LockToggleRow("Lock on Screen Off / Wake", config.lockOnScreenOff) {
            onConfigChange(config.copy(lockOnScreenOff = it))
          }
          LockToggleRow("Lock when returning from apps", config.lockOnResume) {
            onConfigChange(config.copy(lockOnResume = it))
          }
          Text(
            text = "Keep \"Lock when returning from apps\" off so pressing Back out of an app returns straight to Aura Home while screen-off lock stays active.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          // Biometrics: Fingerprint & Face Lock
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(auraColors.glassBorder.copy(alpha = 0.45f)),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "FINGERPRINT & FACE LOCK",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              letterSpacing = 1.2.sp,
            )
            Text(
              text = if (biometricCapabilities.canAuthenticateAny) "READY" else "SETUP NEEDED",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (biometricCapabilities.canAuthenticateAny) auraColors.thermalNominal else auraColors.thermalWarm,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            BiometricStatusChip(
              icon = Icons.Rounded.Fingerprint,
              label = "Fingerprint",
              status = when {
                biometricCapabilities.isStrongEnrolled -> "Enrolled"
                biometricCapabilities.hasFingerprintHardware -> "Hardware"
                else -> "Unavailable"
              },
              accent = auraColors.accent,
              isReady = biometricCapabilities.isStrongEnrolled || biometricCapabilities.hasFingerprintHardware,
              modifier = Modifier.weight(1f),
            )
            BiometricStatusChip(
              icon = Icons.Rounded.Face,
              label = "Face Lock",
              status = when {
                biometricCapabilities.isWeakEnrolled -> "Ready"
                biometricCapabilities.hasFaceHardware -> "Hardware"
                else -> "OS Prompt"
              },
              accent = auraColors.accentSecondary,
              isReady = biometricCapabilities.isWeakEnrolled || biometricCapabilities.hasFaceHardware,
              modifier = Modifier.weight(1f),
            )
          }

          LockToggleRowWithIcon(
            icon = Icons.Rounded.Fingerprint,
            label = "Fingerprint Unlock",
            subtitle = "Use device fingerprint sensor to unlock Aura",
            accent = auraColors.accent,
            checked = config.isFingerprintEnabled,
            testTag = "toggle_fingerprint_lock",
            onChange = { enable ->
              if (enable && !config.hasPinSet) {
                onBiometricMessage("Set an Aura PIN first as your backup unlock")
              } else if (enable && !biometricCapabilities.canAuthenticateAny) {
                onBiometricMessage("Enroll a fingerprint in Android Settings first")
                onOpenBiometricEnroll()
              } else {
                onConfigChange(config.copy(isFingerprintEnabled = enable))
              }
            },
          )

          LockToggleRowWithIcon(
            icon = Icons.Rounded.Face,
            label = "Face Unlock",
            subtitle = "Allows camera Face Recognition (Class 2) & Fingerprint",
            accent = auraColors.accentSecondary,
            checked = config.isFaceEnabled,
            testTag = "toggle_face_lock",
            onChange = { enable ->
              if (enable && !config.hasPinSet) {
                onBiometricMessage("Set an Aura PIN first as your backup unlock")
              } else if (enable && !biometricCapabilities.canAuthenticateAny) {
                onBiometricMessage("Enroll Face Recognition in Android Settings first")
                onOpenBiometricEnroll()
              } else {
                onConfigChange(config.copy(isFaceEnabled = enable))
              }
            },
          )

          if (config.isFingerprintEnabled || config.isFaceEnabled) {
            LockToggleRow("Auto-prompt biometrics on lock", config.autoPromptBiometrics) {
              onConfigChange(config.copy(autoPromptBiometrics = it))
            }
          }

          if (biometricCapabilities.canAuthenticateAny) {
            OutlinedButton(
              onClick = onTestBiometrics,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("test_biometrics_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Test Fingerprint / Face Prompt")
            }
          } else {
            OutlinedButton(
              onClick = onOpenBiometricEnroll,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("enroll_biometrics_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.Face, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Set Up Fingerprint / Face in Android")
            }
          }

          SystemLockRow(
            icon = Icons.Rounded.Security,
            title = "Manage / Disable Phone Screen Lock",
            subtitle = "Opens Android Security Settings to adjust your OS lock",
            accent = auraColors.accentSecondary,
            onClick = onOpenSecuritySettings,
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
              .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = auraColors.textMuted, modifier = Modifier.size(16.dp))
            Text(
              text = "${biometricCapabilities.statusMessage}. Android's BiometricPrompt handles enrolled Fingerprint and Face unlock together; enabling Face allows Class 2 camera face unlock alongside Fingerprint. If you disable your OS lock, Android's keyguard no longer protects the shade, recents, or power menu.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Clock Style Selector
      GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("CLOCK STYLE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LockClockStyle.entries.forEach { style ->
              val selected = config.clockStyle == style
              Box(
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(
                    if (selected) auraColors.accent.copy(alpha = 0.22f)
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                  )
                  .border(
                    1.dp,
                    if (selected) auraColors.accent else Color.Transparent,
                    RoundedCornerShape(14.dp),
                  )
                  .clickable { onConfigChange(config.copy(clockStyle = style)) }
                  .testTag("lock_clock_${style.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = style.label,
                  style = MaterialTheme.typography.labelLarge,
                  fontSize = 12.sp,
                  color = if (selected) auraColors.accent else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          OutlinedTextField(
            value = config.tagline,
            onValueChange = { if (it.length <= 32) onConfigChange(config.copy(tagline = it)) },
            label = { Text("Signature / tagline") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      // Widgets & Dim Controls
      GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("LOCK WIDGETS & DISPLAY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          LockToggleRow("Show Date", config.showDate) { onConfigChange(config.copy(showDate = it)) }
          LockToggleRow("Show Battery %", config.showBattery) { onConfigChange(config.copy(showBattery = it)) }
          LockToggleRow("Show Temperature Pill", config.showThermals) { onConfigChange(config.copy(showThermals = it)) }
          LockToggleRow("AMOLED Pure Black Mode", config.amoledBlack) { onConfigChange(config.copy(amoledBlack = it)) }

          if (!config.amoledBlack) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Wallpaper Dim", style = MaterialTheme.typography.bodyMedium)
              Text("${(config.dimAmount * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = auraColors.accent)
            }
            Slider(
              value = config.dimAmount,
              onValueChange = { onConfigChange(config.copy(dimAmount = it.coerceIn(0f, 0.85f))) },
              valueRange = 0f..0.85f,
              colors = SliderDefaults.colors(thumbColor = auraColors.accent, activeTrackColor = auraColors.accent),
            )
          }
        }
      }

      // Corner Shortcuts
      GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("CORNER SHORTCUTS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          ShortcutPickerRow("Left corner", config.leftShortcut, auraColors.accent) {
            onConfigChange(config.copy(leftShortcut = it))
          }
          ShortcutPickerRow("Right corner", config.rightShortcut, auraColors.accentSecondary) {
            onConfigChange(config.copy(rightShortcut = it))
          }
        }
      }

      // Android System Lock Screen Controls
      GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("SYSTEM LOCK CONTROLS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          SystemLockRow(
            icon = Icons.Rounded.Wallpaper,
            title = "Apply 1080p Wallpaper to Both",
            subtitle = "Set Aura's artwork for Lock + Home screens",
            accent = auraColors.accent,
            onClick = { onApplyLockWallpaper(true) },
          )
          SystemLockRow(
            icon = Icons.Rounded.Security,
            title = "Screen Lock & Biometrics",
            subtitle = "Configure PIN, pattern, or fingerprint in Android",
            accent = auraColors.accentSecondary,
            onClick = onOpenSecuritySettings,
          )
          SystemLockRow(
            icon = Icons.Rounded.Notifications,
            title = "Lock Screen Notifications",
            subtitle = "Manage sensitive alerts & app notifications",
            accent = auraColors.thermalWarm,
            onClick = onOpenLockNotifications,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
              .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = auraColors.textMuted, modifier = Modifier.size(16.dp))
            Text(
              text = "Android keeps PIN/biometric security locked to the OS keyguard. Aura Glance displays safely over your lock screen with your custom layout and shortcuts.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    pinDialogMode?.let { mode ->
      AuraPinSetupDialog(
        mode = mode,
        pinLength = chosenPinLength,
        currentPinLength = config.pinLength,
        onVerifyCurrent = onVerifyPin,
        onPinConfirmed = { newPin ->
          onSavePin(newPin)
          pinDialogMode = null
        },
        onDisableConfirmed = {
          onClearPin()
          pinDialogMode = null
        },
        onDismiss = { pinDialogMode = null },
      )
    }
  }
}

@Composable
private fun LockToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    Switch(checked = checked, onCheckedChange = onChange)
  }
}

@Composable
private fun ShortcutPickerRow(
  title: String,
  selected: LockShortcut,
  accent: Color,
  onSelect: (LockShortcut) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      LockShortcut.entries.forEach { opt ->
        val active = opt == selected
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(if (active) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .border(1.dp, if (active) accent else Color.Transparent, CircleShape)
            .clickable { onSelect(opt) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = opt.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) accent else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun BiometricStatusChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  status: String,
  accent: Color,
  isReady: Boolean,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
      .border(
        1.dp,
        if (isReady) accent.copy(alpha = 0.35f) else Color.Transparent,
        RoundedCornerShape(14.dp),
      )
      .padding(horizontal = 10.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (isReady) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = status,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        color = if (isReady) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LockToggleRowWithIcon(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  subtitle: String,
  accent: Color,
  checked: Boolean,
  testTag: String,
  onChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(accent.copy(alpha = if (checked) 0.22f else 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(
      checked = checked,
      onCheckedChange = onChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun SystemLockRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
