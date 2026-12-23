package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.local.PreferencesRepository
import com.example.data.model.AuraPreferences
import com.example.data.model.LockShortcut
import com.example.data.system.BiometricCapabilities
import com.example.data.system.BiometricLockController
import com.example.data.system.SystemSettingsController
import com.example.data.system.TelemetryMonitor
import com.example.ui.components.AuraLockSurface
import com.example.ui.components.AuraPinPad
import com.example.ui.theme.AuraTheme
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Ambient Lock Glance Activity that renders securely over the system lock screen via
 * showWhenLocked / turnScreenOn without bypassing Android's keyguard PIN or biometrics.
 */
class AuraLockActivity : FragmentActivity() {
  private lateinit var telemetryMonitor: TelemetryMonitor
  private lateinit var settingsController: SystemSettingsController
  private lateinit var prefsRepo: PreferencesRepository
  private lateinit var biometricController: BiometricLockController
  private val biometricCapabilities = MutableStateFlow(BiometricCapabilities())

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    applyMaxRefreshRate()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
      )
    }

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    telemetryMonitor = TelemetryMonitor(this)
    settingsController = SystemSettingsController(this)
    prefsRepo = PreferencesRepository(this)
    biometricController = BiometricLockController(this)
    biometricCapabilities.value = biometricController.queryCapabilities()

    lifecycleScope.launch {
      while (isActive) {
        telemetryMonitor.sampleHardwareTelemetry()
        delay(3_000L)
      }
    }

    setContent {
      val prefs by prefsRepo.preferences.collectAsStateWithLifecycle(initialValue = AuraPreferences())
      val telemetry by telemetryMonitor.telemetry.collectAsStateWithLifecycle()
      val controls by settingsController.state.collectAsStateWithLifecycle()
      val bioCaps by biometricCapabilities.collectAsStateWithLifecycle()
      val scope = rememberCoroutineScope()
      var showPinPad by remember { mutableStateOf(false) }
      var digits by remember { mutableStateOf("") }
      var errorText by remember { mutableStateOf<String?>(null) }
      var shakeTrigger by remember { mutableIntStateOf(0) }
      var isVerifying by remember { mutableStateOf(false) }
      var autoPrompted by remember { mutableStateOf(false) }

      val requiresPin = prefs.lockScreen.isAppLockEnabled && prefs.lockScreen.hasPinSet
      val biometricsEnabled = requiresPin && bioCaps.canAuthenticateAny &&
        (prefs.lockScreen.isFingerprintEnabled || prefs.lockScreen.isFaceEnabled)
      val biometricLabel = when {
        prefs.lockScreen.isFingerprintEnabled && prefs.lockScreen.isFaceEnabled -> "Unlock with Fingerprint / Face"
        prefs.lockScreen.isFaceEnabled -> "Unlock with Face"
        prefs.lockScreen.isFingerprintEnabled -> "Unlock with Fingerprint"
        else -> null
      }

      val promptBiometrics: () -> Unit = {
        biometricController.authenticate(
          activity = this@AuraLockActivity,
          title = "Unlock Aura",
          subtitle = if (prefs.lockScreen.isFaceEnabled) "Verify with Fingerprint or Face" else "Verify with Fingerprint",
          negativeButtonText = "Use Aura PIN",
          allowWeakFace = prefs.lockScreen.isFaceEnabled,
          onSuccess = { finish() },
          onFallbackPin = { showPinPad = true },
          onError = { err ->
            errorText = err
            showPinPad = true
          },
        )
      }

      LaunchedEffect(biometricsEnabled, prefs.lockScreen.autoPromptBiometrics) {
        if (biometricsEnabled && prefs.lockScreen.autoPromptBiometrics && !autoPrompted) {
          autoPrompted = true
          delay(220)
          promptBiometrics()
        }
      }

      AuraTheme(
        themeMode = prefs.themeMode,
        accentPalette = prefs.accentPalette,
        motionProfile = prefs.motionProfile,
      ) {
        BackHandler(enabled = showPinPad) {
          digits = ""
          errorText = null
          showPinPad = false
        }
        Box(modifier = Modifier.fillMaxSize()) {
          AuraLockSurface(
            config = prefs.lockScreen,
            telemetry = telemetry,
            tempUnit = prefs.tempUnit,
            isTorchOn = controls.isTorchOn,
            isPreview = false,
            onShortcutAction = { shortcut ->
              when (shortcut) {
                LockShortcut.TORCH -> settingsController.toggleTorch()
                LockShortcut.CAMERA -> {
                  settingsController.openCamera()
                  finish()
                }
                LockShortcut.PHONE -> {
                  settingsController.openDialer()
                  finish()
                }
                LockShortcut.ALARMS -> {
                  settingsController.openAlarms()
                  finish()
                }
                LockShortcut.NONE -> Unit
              }
            },
            onUnlock = {
              if (biometricsEnabled) {
                promptBiometrics()
              } else if (requiresPin) {
                showPinPad = true
              } else {
                finish()
              }
            },
          )

          AnimatedVisibility(
            visible = showPinPad && requiresPin,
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                AuraPinPad(
                  title = "Aura Locked",
                  subtitle = "Enter your ${prefs.lockScreen.pinLength}-digit PIN to unlock",
                  pinLength = prefs.lockScreen.pinLength,
                  enteredDigits = digits,
                  errorText = errorText,
                  shakeTrigger = shakeTrigger,
                  cancelLabel = "Glance",
                  biometricLabel = if (biometricsEnabled) biometricLabel else null,
                  showFingerprintIcon = prefs.lockScreen.isFingerprintEnabled,
                  showFaceIcon = prefs.lockScreen.isFaceEnabled,
                  onBiometricClick = if (biometricsEnabled) {
                    {
                      errorText = null
                      promptBiometrics()
                    }
                  } else null,
                  onCancel = {
                    digits = ""
                    errorText = null
                    showPinPad = false
                  },
                  onBackspace = {
                    if (!isVerifying && digits.isNotEmpty()) {
                      digits = digits.dropLast(1)
                      errorText = null
                    }
                  },
                  onDigit = { digit ->
                    val maxLen = prefs.lockScreen.pinLength
                    if (isVerifying || digits.length >= maxLen) return@AuraPinPad
                    errorText = null
                    val next = digits + digit
                    digits = next
                    if (next.length == maxLen) {
                      isVerifying = true
                      scope.launch {
                        val matched = prefsRepo.verifyAuraPin(next)
                        if (matched) {
                          finish()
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
                    showPinPad = false
                  },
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
  }

  override fun onResume() {
    super.onResume()
    applyMaxRefreshRate()
    biometricCapabilities.value = biometricController.queryCapabilities()
    telemetryMonitor.startBatteryListening()
    settingsController.startCallbacks()
  }

  private fun applyMaxRefreshRate(targetHz: Float = 144f) {
    runCatching {
      val dm = getSystemService(android.hardware.display.DisplayManager::class.java)
      val activeDisplay = dm?.getDisplay(android.view.Display.DEFAULT_DISPLAY) ?: return
      val currentMode = activeDisplay.mode ?: return
      val modes = activeDisplay.supportedModes ?: return
      val sameRes = modes.filter {
        it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight
      }.ifEmpty { modes.toList() }
      val bestMode = sameRes
        .filter { it.refreshRate <= targetHz + 1f }
        .maxByOrNull { it.refreshRate }
        ?: sameRes.maxByOrNull { it.refreshRate }
        ?: return
      val lp = window.attributes
      if (lp.preferredDisplayModeId != bestMode.modeId || lp.preferredRefreshRate != bestMode.refreshRate) {
        lp.preferredDisplayModeId = bestMode.modeId
        lp.preferredRefreshRate = bestMode.refreshRate
        window.attributes = lp
      }
    }
  }

  override fun onPause() {
    super.onPause()
    telemetryMonitor.stopBatteryListening()
    settingsController.stopCallbacks()
  }
}
