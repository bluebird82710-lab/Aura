package com.example.data.system

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

data class BiometricCapabilities(
  val hasFingerprintHardware: Boolean = false,
  val hasFaceHardware: Boolean = false,
  val isStrongEnrolled: Boolean = false,
  val isWeakEnrolled: Boolean = false,
  val isNoneEnrolled: Boolean = false,
  val statusMessage: String = "Checking biometrics…",
) {
  val canAuthenticateAny: Boolean
    get() = isStrongEnrolled || isWeakEnrolled

  val hasAnyHardware: Boolean
    get() = hasFingerprintHardware || hasFaceHardware || canAuthenticateAny
}

class BiometricLockController(private val context: Context) {

  fun queryCapabilities(): BiometricCapabilities {
    val pm = context.packageManager
    val hasFingerprintHw = pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    val hasFaceHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      pm.hasSystemFeature(PackageManager.FEATURE_FACE)
    } else {
      pm.hasSystemFeature("android.hardware.biometrics.face")
    }

    val biometricManager = BiometricManager.from(context)
    val strongStatus = biometricManager.canAuthenticate(BIOMETRIC_STRONG)
    val weakStatus = biometricManager.canAuthenticate(BIOMETRIC_WEAK)

    val strongEnrolled = strongStatus == BiometricManager.BIOMETRIC_SUCCESS
    val weakEnrolled = weakStatus == BiometricManager.BIOMETRIC_SUCCESS
    val noneEnrolled = strongStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ||
      weakStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED

    val statusMsg = when {
      strongEnrolled && weakEnrolled -> "Biometrics ready (Fingerprint / Face enrolled)"
      strongEnrolled -> "Strong biometric enrolled (Fingerprint)"
      weakEnrolled -> "Biometric enrolled (Face / Class 2)"
      noneEnrolled -> "No fingerprint or face enrolled yet in Android"
      strongStatus == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE &&
        weakStatus == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "No biometric sensor detected on this device"
      else -> "Biometric sensor temporarily unavailable"
    }

    return BiometricCapabilities(
      hasFingerprintHardware = hasFingerprintHw,
      hasFaceHardware = hasFaceHw,
      isStrongEnrolled = strongEnrolled,
      isWeakEnrolled = weakEnrolled,
      isNoneEnrolled = noneEnrolled,
      statusMessage = statusMsg,
    )
  }

  /**
   * Launches the system BiometricPrompt supporting Fingerprint and Face unlock.
   * When [allowWeakFace] is true, BIOMETRIC_WEAK is included so Class 2 camera-based
   * face recognition (e.g. Samsung Face Recognition) works alongside Fingerprint.
   */
  fun authenticate(
    activity: FragmentActivity,
    title: String,
    subtitle: String,
    negativeButtonText: String = "Use Aura PIN",
    allowWeakFace: Boolean = true,
    onSuccess: () -> Unit,
    onFallbackPin: () -> Unit = {},
    onError: (String) -> Unit = {},
  ) {
    val allowedAuthenticators = if (allowWeakFace) {
      BIOMETRIC_WEAK or BIOMETRIC_STRONG
    } else {
      BIOMETRIC_STRONG
    }

    val biometricManager = BiometricManager.from(activity)
    val canAuth = biometricManager.canAuthenticate(allowedAuthenticators)
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
      val msg = when (canAuth) {
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "Enroll a fingerprint or face in Android Settings first"
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "This device does not support biometric unlock"
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "Biometric sensor unavailable right now"
        else -> "Biometric unlock unavailable"
      }
      onError(msg)
      return
    }

    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
      activity,
      executor,
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          super.onAuthenticationSucceeded(result)
          onSuccess()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          super.onAuthenticationError(errorCode, errString)
          when (errorCode) {
            BiometricPrompt.ERROR_NEGATIVE_BUTTON -> onFallbackPin()
            BiometricPrompt.ERROR_USER_CANCELED,
            BiometricPrompt.ERROR_CANCELED,
            -> Unit
            else -> onError(errString.toString().ifBlank { "Biometric authentication failed" })
          }
        }
      },
    )

    val info = BiometricPrompt.PromptInfo.Builder()
      .setTitle(title)
      .setSubtitle(subtitle)
      .setAllowedAuthenticators(allowedAuthenticators)
      .setConfirmationRequired(false)
      .setNegativeButtonText(negativeButtonText)
      .build()

    runCatching { prompt.authenticate(info) }
      .onFailure { onError("Unable to open biometric prompt") }
  }
}
