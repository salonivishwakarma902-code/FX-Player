package echo.music.iad1tya.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FxGoogleAuthProvider {
  fun createDelegate(): FxGoogleAuthDelegate = FossAuthDelegate()
}

private class FossAuthDelegate : FxGoogleAuthDelegate {
  private val _currentUser = MutableStateFlow<FxAuthUser?>(null)
  private val _isLoading = MutableStateFlow(false)
  private val _errorMessage = MutableStateFlow<String?>(null)
  private val _isSkipped = MutableStateFlow(false)

  override val currentUser: StateFlow<FxAuthUser?> = _currentUser.asStateFlow()
  override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
  override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
  override val isSkipped: StateFlow<Boolean> = _isSkipped.asStateFlow()

  override fun initialize(context: Context) {
    if (_currentUser.value == null) {
      _currentUser.value =
        FxAuthUser(
          uid = "foss-local",
          displayName = "FX Listener",
          email = "Offline Mode",
          photoUrl = null,
        )
    }
  }

  override suspend fun signInWithGoogle(activityContext: Context) {
    initialize(activityContext)
  }

  override suspend fun signInWithEmail(email: String, password: String) {
    _currentUser.value =
      FxAuthUser(
        uid = "foss-local",
        displayName = email.substringBefore('@').ifBlank { "FX Listener" },
        email = email.ifBlank { "Offline Mode" },
        photoUrl = null,
      )
  }

  override suspend fun createAccountWithEmail(
    displayName: String,
    email: String,
    password: String,
  ) {
    _currentUser.value =
      FxAuthUser(
        uid = "foss-local",
        displayName = displayName.ifBlank { "FX Listener" },
        email = email.ifBlank { "Offline Mode" },
        photoUrl = null,
      )
  }

  override suspend fun signOut(context: Context) {
    _currentUser.value = null
    _isSkipped.value = false
  }

  override fun skipLogin() {
    _isSkipped.value = true
  }

  override fun resumeLoginPrompt() {
    _isSkipped.value = false
  }

  override fun clearError() {
    _errorMessage.value = null
  }
}
