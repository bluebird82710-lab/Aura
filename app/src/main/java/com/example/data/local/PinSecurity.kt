package com.example.data.local

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Cryptographic helper for Aura's local PIN lock.
 * Stores only a Base64-encoded random salt and SHA-256 digest — never the plaintext PIN.
 */
object PinSecurity {
  private const val SALT_BYTES = 16

  fun generateSaltBase64(): String {
    val bytes = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun hashPin(pin: String, saltBase64: String): String {
    val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
    val digest = MessageDigest.getInstance("SHA-256")
    digest.update(salt)
    digest.update(pin.toByteArray(Charsets.UTF_8))
    return Base64.encodeToString(digest.digest(), Base64.NO_WRAP)
  }

  fun verifyPin(pin: String, saltBase64: String?, expectedHashBase64: String?): Boolean {
    if (saltBase64.isNullOrBlank() || expectedHashBase64.isNullOrBlank()) return false
    val candidate = runCatching { hashPin(pin, saltBase64) }.getOrNull() ?: return false
    val a = candidate.toByteArray(Charsets.UTF_8)
    val b = expectedHashBase64.toByteArray(Charsets.UTF_8)
    return MessageDigest.isEqual(a, b)
  }
}
