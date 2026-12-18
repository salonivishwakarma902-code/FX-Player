package echo.music.iad1tya.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume

object FxGoogleAuthProvider {
  fun createDelegate(): FxGoogleAuthDelegate = GmsFirebaseGoogleAuthDelegate()
}

private class GmsFirebaseGoogleAuthDelegate : FxGoogleAuthDelegate {
  companion object {
    private const val FALLBACK_WEB_CLIENT_ID =
      "373277252469-rciuhkim829ulvdg4j0uu9adpscjf0cb.apps.googleusercontent.com"
  }

  private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
  private val _currentUser = MutableStateFlow<FxAuthUser?>(null)
  private val _isLoading = MutableStateFlow(false)
  private val _errorMessage = MutableStateFlow<String?>(null)
  private val _isSkipped = MutableStateFlow(false)
  private var initialized = false

  override val currentUser: StateFlow<FxAuthUser?> = _currentUser.asStateFlow()
  override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
  override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
  override val isSkipped: StateFlow<Boolean> = _isSkipped.asStateFlow()

  private val authListener =
    FirebaseAuth.AuthStateListener { firebaseAuth ->
      _currentUser.value = firebaseAuth.currentUser?.toFxAuthUser()
    }

  override fun initialize(context: Context) {
    if (initialized) return
    initialized = true
    runCatching {
      _currentUser.value = auth.currentUser?.toFxAuthUser()
      auth.addAuthStateListener(authListener)
    }.onFailure { Timber.e(it, "Failed to initialize FirebaseAuth listener") }
  }

  override suspend fun signInWithGoogle(activityContext: Context) {
    _errorMessage.value = null
    _isLoading.value = true
    try {
      val uiContext = activityContext.findActivity() ?: activityContext
      val credentialManager = CredentialManager.create(uiContext)
      val serverClientId = resolveWebClientId(uiContext)

      val result =
        try {
          val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
          val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
          credentialManager.getCredential(uiContext, request)
        } catch (e: GetCredentialCancellationException) {
          throw e
        } catch (e: Exception) {
          Timber.w(e, "GetSignInWithGoogleOption failed, trying GetGoogleIdOption fallback")
          val googleIdOption =
            GetGoogleIdOption.Builder()
              .setFilterByAuthorizedAccounts(false)
              .setServerClientId(serverClientId)
              .setAutoSelectEnabled(false)
              .build()
          val fallbackRequest =
            GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
          credentialManager.getCredential(uiContext, fallbackRequest)
        }

      handleCredential(result.credential)
    } catch (_: GetCredentialCancellationException) {
      _errorMessage.value = "Sign-in was cancelled. Tap Continue with Google to proceed."
    } catch (_: NoCredentialException) {
      _errorMessage.value =
        "No Google account available on this device. Please add a Google account in Android Settings."
    } catch (e: Exception) {
      Timber.e(e, "Google Sign-In failed")
      _errorMessage.value = e.localizedMessage ?: "Google Sign-In failed. Please try again."
    } finally {
      _isLoading.value = false
    }
  }

  private suspend fun handleCredential(credential: Credential) {
    if (
      credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
      val firebaseCredential =
        GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
      val signInError =
        suspendCancellableCoroutine<Throwable?> { cont ->
          auth.signInWithCredential(firebaseCredential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
              _currentUser.value = auth.currentUser?.toFxAuthUser()
              cont.resume(null)
            } else {
              cont.resume(
                task.exception ?: IllegalStateException("Firebase authentication failed."),
              )
            }
          }
        }
      if (signInError != null) throw signInError
    } else {
      throw IllegalStateException("Unexpected credential type received.")
    }
  }

  override suspend fun signInWithEmail(email: String, password: String) {
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank() || password.length < 6) {
      _errorMessage.value = "Enter a valid email and a password of at least 6 characters."
      return
    }
    _errorMessage.value = null
    _isLoading.value = true
    try {
      val signInError =
        suspendCancellableCoroutine<Throwable?> { cont ->
          auth.signInWithEmailAndPassword(cleanEmail, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
              _currentUser.value = auth.currentUser?.toFxAuthUser()
              cont.resume(null)
            } else {
              cont.resume(task.exception ?: IllegalStateException("Email sign-in failed."))
            }
          }
        }
      if (signInError != null) throw signInError
    } catch (e: Exception) {
      Timber.e(e, "Email sign-in failed")
      val msg = e.localizedMessage.orEmpty()
      _errorMessage.value =
        if (msg.contains("CONFIGURATION_NOT_FOUND", true) || msg.contains("OPERATION_NOT_ALLOWED", true)) {
          "Email login is not enabled on Firebase Console yet. Use Continue with Google or tap Skip."
        } else {
          msg.ifBlank { "Sign-in failed. Check your email & password." }
        }
    } finally {
      _isLoading.value = false
    }
  }

  override suspend fun createAccountWithEmail(
    displayName: String,
    email: String,
    password: String,
  ) {
    val cleanName = displayName.trim().ifBlank { email.substringBefore('@').ifBlank { "FX Listener" } }
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
      _errorMessage.value = "Please enter a valid email address."
      return
    }
    if (password.length < 6) {
      _errorMessage.value = "Password must be at least 6 characters."
      return
    }
    _errorMessage.value = null
    _isLoading.value = true
    try {
      val createError =
        suspendCancellableCoroutine<Throwable?> { cont ->
          auth.createUserWithEmailAndPassword(cleanEmail, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
              val user = auth.currentUser
              if (user != null) {
                val profileUpdate =
                  UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                user.updateProfile(profileUpdate).addOnCompleteListener {
                  _currentUser.value = auth.currentUser?.toFxAuthUser() ?: FxAuthUser(
                    uid = user.uid,
                    displayName = cleanName,
                    email = cleanEmail,
                    photoUrl = null,
                  )
                  cont.resume(null)
                }
              } else {
                cont.resume(IllegalStateException("Account created but user session missing."))
              }
            } else {
              cont.resume(task.exception ?: IllegalStateException("Could not create account."))
            }
          }
        }
      if (createError != null) throw createError
    } catch (e: Exception) {
      Timber.e(e, "Email create-account failed")
      val msg = e.localizedMessage.orEmpty()
      _errorMessage.value =
        if (msg.contains("CONFIGURATION_NOT_FOUND", true) || msg.contains("OPERATION_NOT_ALLOWED", true)) {
          "Enable Email/Password in Firebase Console -> Authentication -> Sign-in method, or use Continue with Google / Skip."
        } else {
          msg.ifBlank { "Account creation failed. Please try again." }
        }
    } finally {
      _isLoading.value = false
    }
  }

  override suspend fun signOut(context: Context) {
    _errorMessage.value = null
    _isSkipped.value = false
    runCatching { auth.signOut() }
    runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
    _currentUser.value = null
  }

  override fun skipLogin() {
    _errorMessage.value = null
    _isSkipped.value = true
  }

  override fun resumeLoginPrompt() {
    _errorMessage.value = null
    _isSkipped.value = false
  }

  override fun clearError() {
    _errorMessage.value = null
  }

  private fun resolveWebClientId(context: Context): String {
    val resId =
      context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId != 0) {
      val value = context.getString(resId)
      if (value.isNotBlank()) return value
    }
    return FALLBACK_WEB_CLIENT_ID
  }

  private fun FirebaseUser.toFxAuthUser(): FxAuthUser =
    FxAuthUser(
      uid = uid,
      displayName = displayName?.takeIf { it.isNotBlank() } ?: email?.substringBefore('@') ?: "Listener",
      email = email.orEmpty(),
      photoUrl = photoUrl?.toString(),
    )

  private tailrec fun Context.findActivity(): Activity? =
    when (this) {
      is Activity -> this
      is ContextWrapper -> baseContext.findActivity()
      else -> null
    }
}
