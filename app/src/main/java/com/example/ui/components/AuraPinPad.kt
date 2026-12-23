package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.LockScreenConfig
import com.example.data.model.LockShortcut
import com.example.data.model.SystemTelemetry
import com.example.data.model.TempUnit
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class AuraPinDialogMode {
  SET_PIN,
  CHANGE_PIN,
  DISABLE_PIN,
}

private enum class PinSetupStep {
  VERIFY_CURRENT,
  ENTER_NEW,
  CONFIRM_NEW,
}

@Composable
fun AuraPinPad(
  title: String,
  subtitle: String,
  pinLength: Int,
  enteredDigits: String,
  errorText: String?,
  shakeTrigger: Int,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onCancel: (() -> Unit)? = null,
  cancelLabel: String = "Cancel",
  biometricLabel: String? = null,
  showFingerprintIcon: Boolean = false,
  showFaceIcon: Boolean = false,
  onBiometricClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val haptics = LocalHapticFeedback.current
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(shakeTrigger) {
    if (shakeTrigger > 0) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      shakeOffset.snapTo(0f)
      shakeOffset.animateTo(
        targetValue = 0f,
        animationSpec = keyframes {
          durationMillis = 360
          -22f at 60
          20f at 120
          -14f at 180
          10f at 240
          -5f at 300
          0f at 360
        },
      )
    }
  }

  Column(
    modifier = modifier
      .widthIn(max = 360.dp)
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    Box(
      modifier = Modifier
        .size(48.dp)
        .clip(CircleShape)
        .background(auraColors.accent.copy(alpha = 0.16f))
        .border(1.dp, auraColors.accent.copy(alpha = 0.45f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Lock,
        contentDescription = null,
        tint = auraColors.accent,
        modifier = Modifier.size(22.dp),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = title,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = if (errorText != null) errorText else subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = if (errorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }

    // Animated PIN Dots
    Row(
      modifier = Modifier
        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        .padding(vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(pinLength) { index ->
        val filled = index < enteredDigits.length
        val dotColor by animateColorAsState(
          targetValue = when {
            errorText != null -> MaterialTheme.colorScheme.error
            filled -> auraColors.accent
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
          },
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
          label = "pinDotColor",
        )
        Box(
          modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(dotColor)
            .border(
              width = 1.dp,
              color = if (filled || errorText != null) Color.Transparent else auraColors.glassBorder,
              shape = CircleShape,
            ),
        )
      }
    }

    Spacer(Modifier.height(4.dp))

    // 3x4 Numeric Keypad
    val rows = listOf(
      listOf("1", "2", "3"),
      listOf("4", "5", "6"),
      listOf("7", "8", "9"),
    )
    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      rows.forEach { row ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(22.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          row.forEach { digit ->
            PinDigitKey(
              label = digit,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDigit(digit)
              },
            )
          }
        }
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (onCancel != null) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .clip(CircleShape)
              .clickable(onClick = onCancel)
              .testTag("pin_cancel_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = cancelLabel,
              style = MaterialTheme.typography.labelLarge,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          Spacer(Modifier.size(68.dp))
        }

        PinDigitKey(
          label = "0",
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDigit("0")
          },
        )

        Box(
          modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .clickable(
              enabled = enteredDigits.isNotEmpty(),
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBackspace()
              },
            )
            .testTag("pin_backspace_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = "Backspace",
            tint = if (enteredDigits.isNotEmpty()) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    if (onBiometricClick != null && biometricLabel != null) {
      OutlinedButton(
        onClick = onBiometricClick,
        shape = CircleShape,
        modifier = Modifier
          .padding(top = 2.dp)
          .height(48.dp)
          .testTag("pin_biometric_unlock_button"),
      ) {
        if (showFingerprintIcon) {
          Icon(
            imageVector = Icons.Rounded.Fingerprint,
            contentDescription = null,
            tint = auraColors.accent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
        }
        if (showFaceIcon) {
          Icon(
            imageVector = Icons.Rounded.Face,
            contentDescription = null,
            tint = auraColors.accentSecondary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
        }
        Text(
          text = biometricLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun PinDigitKey(
  label: String,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val scale = rememberPressScale(interactionSource, 0.9f)
  val auraColors = AuraThemeTokens.colors
  Box(
    modifier = Modifier
      .size(68.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(CircleShape)
      .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (auraColors.isDark) 0.08f else 0.06f))
      .border(1.dp, auraColors.glassBorder.copy(alpha = 0.55f), CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
      )
      .testTag("pin_key_$label"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 24.sp,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun AuraPinSetupDialog(
  mode: AuraPinDialogMode,
  pinLength: Int,
  currentPinLength: Int,
  onVerifyCurrent: suspend (String) -> Boolean,
  onPinConfirmed: (String) -> Unit,
  onDisableConfirmed: () -> Unit,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var step by remember(mode) {
    mutableStateOf(
      when (mode) {
        AuraPinDialogMode.SET_PIN -> PinSetupStep.ENTER_NEW
        AuraPinDialogMode.CHANGE_PIN, AuraPinDialogMode.DISABLE_PIN -> PinSetupStep.VERIFY_CURRENT
      }
    )
  }
  var digits by remember { mutableStateOf("") }
  var firstPin by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  var shakeTrigger by remember { mutableIntStateOf(0) }
  var isBusy by remember { mutableStateOf(false) }

  val activeLength = if (step == PinSetupStep.VERIFY_CURRENT) currentPinLength else pinLength
  val title = when (step) {
    PinSetupStep.VERIFY_CURRENT -> if (mode == AuraPinDialogMode.DISABLE_PIN) "Disable Aura Lock" else "Verify Current PIN"
    PinSetupStep.ENTER_NEW -> if (mode == AuraPinDialogMode.CHANGE_PIN) "Enter New PIN" else "Create Aura PIN"
    PinSetupStep.CONFIRM_NEW -> "Confirm Aura PIN"
  }
  val subtitle = when (step) {
    PinSetupStep.VERIFY_CURRENT -> "Enter your $currentPinLength-digit PIN to continue"
    PinSetupStep.ENTER_NEW -> "Choose a $pinLength-digit PIN for Aura"
    PinSetupStep.CONFIRM_NEW -> "Re-enter your $pinLength-digit PIN"
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .padding(horizontal = 18.dp)
        .widthIn(max = 420.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(30.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier
          .border(1.dp, AuraThemeTokens.colors.glassBorder.copy(alpha = 0.6f), RoundedCornerShape(30.dp))
          .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.End,
        ) {
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("pin_dialog_close")) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }
        AuraPinPad(
          title = title,
          subtitle = subtitle,
          pinLength = activeLength,
          enteredDigits = digits,
          errorText = errorText,
          shakeTrigger = shakeTrigger,
          onCancel = onDismiss,
          onBackspace = {
            if (!isBusy && digits.isNotEmpty()) {
              digits = digits.dropLast(1)
              errorText = null
            }
          },
          onDigit = { digit ->
            if (isBusy || digits.length >= activeLength) return@AuraPinPad
            errorText = null
            val next = digits + digit
            digits = next
            if (next.length == activeLength) {
              isBusy = true
              scope.launch {
                when (step) {
                  PinSetupStep.VERIFY_CURRENT -> {
                    val ok = onVerifyCurrent(next)
                    if (ok) {
                      digits = ""
                      if (mode == AuraPinDialogMode.DISABLE_PIN) {
                        onDisableConfirmed()
                      } else {
                        step = PinSetupStep.ENTER_NEW
                      }
                    } else {
                      errorText = "Incorrect PIN. Try again."
                      shakeTrigger++
                      delay(320)
                      digits = ""
                    }
                  }
                  PinSetupStep.ENTER_NEW -> {
                    firstPin = next
                    digits = ""
                    step = PinSetupStep.CONFIRM_NEW
                  }
                  PinSetupStep.CONFIRM_NEW -> {
                    if (next == firstPin) {
                      onPinConfirmed(next)
                    } else {
                      errorText = "PINs didn't match. Start over."
                      shakeTrigger++
                      delay(320)
                      firstPin = ""
                      digits = ""
                      step = PinSetupStep.ENTER_NEW
                    }
                  }
                }
                isBusy = false
              }
            }
          },
        )
      }
    }
  }
}

@Composable
fun AuraPinLockOverlay(
  visible: Boolean,
  config: LockScreenConfig,
  telemetry: SystemTelemetry,
  tempUnit: TempUnit,
  isTorchOn: Boolean,
  canUseBiometrics: Boolean,
  onVerifyPin: suspend (String) -> Boolean,
  onTriggerBiometrics: (onFallbackPin: () -> Unit, onError: (String) -> Unit) -> Unit,
  onShortcutAction: (LockShortcut) -> Unit,
  onUnlocked: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = visible) {
    // Intentionally block back button while Aura is locked.
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier,
  ) {
    val scope = rememberCoroutineScope()
    val biometricsEnabled = canUseBiometrics && (config.isFingerprintEnabled || config.isFaceEnabled)
    val biometricLabel = when {
      config.isFingerprintEnabled && config.isFaceEnabled -> "Unlock with Fingerprint / Face"
      config.isFaceEnabled -> "Unlock with Face"
      config.isFingerprintEnabled -> "Unlock with Fingerprint"
      else -> null
    }
    var showPad by remember(visible) { mutableStateOf(false) }
    var digits by remember(visible) { mutableStateOf("") }
    var errorText by remember(visible) { mutableStateOf<String?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var isVerifying by remember { mutableStateOf(false) }
    var autoPrompted by remember(visible) { mutableStateOf(false) }

    LaunchedEffect(visible, biometricsEnabled, config.autoPromptBiometrics) {
      if (visible && biometricsEnabled && config.autoPromptBiometrics && !autoPrompted) {
        autoPrompted = true
        delay(220)
        onTriggerBiometrics(
          { showPad = true },
          { err ->
            errorText = err
            showPad = true
          },
        )
      }
    }

    Box(modifier = Modifier.fillMaxSize()) {
      AuraLockSurface(
        config = config,
        telemetry = telemetry,
        tempUnit = tempUnit,
        isTorchOn = isTorchOn,
        isPreview = false,
        onShortcutAction = onShortcutAction,
        onUnlock = {
          if (biometricsEnabled) {
            onTriggerBiometrics(
              { showPad = true },
              { err ->
                errorText = err
                showPad = true
              },
            )
          } else if (config.hasPinSet) {
            showPad = true
          } else {
            onUnlocked()
          }
        },
      )

      AnimatedVisibility(
        visible = showPad,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 },
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  MaterialTheme.colorScheme.background.copy(alpha = 0.90f),
                  MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                )
              )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AuraPinPad(
              title = "Aura Locked",
              subtitle = "Enter your ${config.pinLength}-digit PIN to unlock",
              pinLength = config.pinLength,
              enteredDigits = digits,
              errorText = errorText,
              shakeTrigger = shakeTrigger,
              cancelLabel = "Glance",
              biometricLabel = if (biometricsEnabled) biometricLabel else null,
              showFingerprintIcon = config.isFingerprintEnabled,
              showFaceIcon = config.isFaceEnabled,
              onBiometricClick = if (biometricsEnabled) {
                {
                  errorText = null
                  onTriggerBiometrics(
                    {},
                    { err -> errorText = err },
                  )
                }
              } else null,
              onCancel = {
                digits = ""
                errorText = null
                showPad = false
              },
              onBackspace = {
                if (!isVerifying && digits.isNotEmpty()) {
                  digits = digits.dropLast(1)
                  errorText = null
                }
              },
              onDigit = { digit ->
                if (isVerifying || digits.length >= config.pinLength) return@AuraPinPad
                errorText = null
                val next = digits + digit
                digits = next
                if (next.length == config.pinLength) {
                  isVerifying = true
                  scope.launch {
                    val matched = onVerifyPin(next)
                    if (matched) {
                      digits = ""
                      showPad = false
                      onUnlocked()
                    } else {
                      errorText = "Incorrect PIN. Try again."
                      shakeTrigger++
                      delay(320)
                      digits = ""
                    }
                    isVerifying = false
                  }
                }
              },
            )
            TextButton(
              onClick = {
                digits = ""
                errorText = null
                showPad = false
              },
              modifier = Modifier.testTag("pin_lock_back_to_glance"),
            ) {
              Text(
                text = "Back to Lock Glance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
