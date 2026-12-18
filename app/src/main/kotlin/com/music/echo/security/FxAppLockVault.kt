package echo.music.iad1tya.security

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * On-device Keystore-backed App Lock (PIN + Framework BiometricPrompt) & 20 MB local vault cap.
 * Account passwords remain 100% server-side in Firebase Auth; App Lock PIN stays encrypted on-device.
 */
object FxAppLockVault {
  private const val PREFS_NAME = "fx_vault_secure"
  private const val KEY_ALIAS = "fx_player_vault_key_v1"
  private const val PREF_LOCK_ENABLED = "lock_enabled"
  private const val PREF_BIOMETRIC_ENABLED = "biometric_enabled"
  private const val PREF_PIN_HASH_ENC = "pin_hash_enc"
  private const val PREF_PIN_IV = "pin_iv"
  private const val PREF_SALT = "pin_salt"

  private val _isLocked = MutableStateFlow(false)
  val isLocked: StateFlow<Boolean> = _isLocked

  fun refreshLockOnStart(context: Context) {
    _isLocked.value = isLockEnabled(context) && (hasPin(context) || (isBiometricEnabled(context) && canUseBiometric(context)))
  }

  fun unlock() {
    _isLocked.value = false
  }

  fun isLockEnabled(context: Context): Boolean =
    prefs(context).getBoolean(PREF_LOCK_ENABLED, false)

  fun setLockEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(PREF_LOCK_ENABLED, enabled).apply()
    if (!enabled) _isLocked.value = false
  }

  fun isBiometricEnabled(context: Context): Boolean =
    prefs(context).getBoolean(PREF_BIOMETRIC_ENABLED, true)

  fun setBiometricEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(PREF_BIOMETRIC_ENABLED, enabled).apply()
  }

  fun hasPin(context: Context): Boolean =
    !prefs(context).getString(PREF_PIN_HASH_ENC, null).isNullOrBlank()

  fun setPin(context: Context, pin: String) {
    val clean = pin.trim()
    if (clean.length < 4) return
    val p = prefs(context)
    var salt = p.getString(PREF_SALT, null)
    if (salt.isNullOrBlank()) {
      val bytes = ByteArray(16)
      SecureRandom().nextBytes(bytes)
      salt = Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
    val digest = sha256("$salt:$clean")
    val encrypted = encryptWithKeystore(digest)
    p.edit()
      .putString(PREF_SALT, salt)
      .putString(PREF_PIN_HASH_ENC, encrypted.first)
      .putString(PREF_PIN_IV, encrypted.second)
      .putBoolean(PREF_LOCK_ENABLED, true)
      .apply()
  }

  fun verifyPin(context: Context, pin: String): Boolean {
    val p = prefs(context)
    val salt = p.getString(PREF_SALT, null) ?: return false
    val enc = p.getString(PREF_PIN_HASH_ENC, null) ?: return false
    val iv = p.getString(PREF_PIN_IV, null) ?: ""
    val storedDigest = decryptWithKeystore(enc, iv) ?: return false
    val attemptDigest = sha256("$salt:${pin.trim()}")
    return MessageDigest.isEqual(storedDigest.toByteArray(), attemptDigest.toByteArray())
  }

  fun clearPinAndLock(context: Context) {
    prefs(context).edit()
      .remove(PREF_PIN_HASH_ENC)
      .remove(PREF_PIN_IV)
      .putBoolean(PREF_LOCK_ENABLED, false)
      .apply()
    _isLocked.value = false
  }

  fun canUseBiometric(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
      return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    }
    return runCatching {
      val bm = context.getSystemService(BiometricManager::class.java) ?: return false
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
          BiometricManager.BIOMETRIC_SUCCESS
      } else {
        @Suppress("DEPRECATION")
        bm.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
      }
    }.getOrDefault(false)
  }

  fun promptBiometric(
    context: Context,
    title: String = "Unlock FX Player",
    subtitle: String = "Verify with Face ID or Fingerprint",
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
  ) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      onError("Biometric requires Android 9+")
      return
    }
    val activity = context.findActivity()
    if (activity == null) {
      onError("No active window")
      return
    }
    runCatching {
      val executor = activity.mainExecutor
      val prompt =
        BiometricPrompt.Builder(activity)
          .setTitle(title)
          .setSubtitle(subtitle)
          .apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
              setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                  BiometricManager.Authenticators.BIOMETRIC_STRONG or
                  BiometricManager.Authenticators.DEVICE_CREDENTIAL,
              )
            } else {
              setNegativeButton("Use PIN", executor) { _, _ -> }
            }
          }
          .build()

      prompt.authenticate(
        CancellationSignal(),
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
          override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
            onSuccess()
          }

          override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
            onError(errString?.toString().orEmpty())
          }

          override fun onAuthenticationFailed() {
            onError("Not recognized, try again")
          }
        },
      )
    }.onFailure { err ->
      onError(err.message ?: "Biometric unavailable")
    }
  }

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun sha256(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  private fun getOrCreateKey(): SecretKey? =
    runCatching {
      val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
      (ks.getKey(KEY_ALIAS, null) as? SecretKey) ?: run {
        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        kg.init(
          KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
          )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build(),
        )
        kg.generateKey()
      }
    }.getOrNull()

  private fun encryptWithKeystore(plain: String): Pair<String, String> {
    val key = getOrCreateKey() ?: return Base64.encodeToString(plain.toByteArray(), Base64.NO_WRAP) to "PLAIN"
    return runCatching {
      val cipher = Cipher.getInstance("AES/GCM/NoPadding")
      cipher.init(Cipher.ENCRYPT_MODE, key)
      val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
      val enc = Base64.encodeToString(cipher.doFinal(plain.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
      enc to iv
    }.getOrElse {
      Base64.encodeToString(plain.toByteArray(), Base64.NO_WRAP) to "PLAIN"
    }
  }

  private fun decryptWithKeystore(enc: String, ivB64: String): String? {
    if (ivB64 == "PLAIN") {
      return runCatching { String(Base64.decode(enc, Base64.NO_WRAP), Charsets.UTF_8) }.getOrNull()
    }
    val key = getOrCreateKey() ?: return null
    return runCatching {
      val cipher = Cipher.getInstance("AES/GCM/NoPadding")
      cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)))
      String(cipher.doFinal(Base64.decode(enc, Base64.NO_WRAP)), Charsets.UTF_8)
    }.getOrNull()
  }

  private tailrec fun Context.findActivity(): Activity? =
    when (this) {
      is Activity -> this
      is ContextWrapper -> baseContext.findActivity()
      else -> null
    }
}

/**
 * Enforces an explicit 20 MB private storage cap for local likes metadata / quick audio-thumb cache.
 */
object FxLocalCacheVault {
  const val MAX_VAULT_BYTES: Long = 20L * 1024L * 1024L

  fun getVaultDir(context: Context): File =
    File(context.applicationContext.filesDir, "fx_local_vault").apply {
      if (!exists()) mkdirs()
    }

  suspend fun enforce20MbLimit(context: Context): Long =
    withContext(Dispatchers.IO) {
      runCatching {
        val dir = getVaultDir(context)
        val files = dir.walkTopDown().filter { it.isFile }.toList().sortedBy { it.lastModified() }
        var total = files.sumOf { it.length() }
        for (file in files) {
          if (total <= MAX_VAULT_BYTES) break
          val len = file.length()
          if (file.delete()) {
            total -= len
          }
        }
        total
      }.getOrDefault(0L)
    }
}
