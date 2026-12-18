package echo.music.iad1tya.auth

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

data class FxAuthUser(
  val uid: String,
  val displayName: String,
  val email: String,
  val photoUrl: String?,
)

interface FxGoogleAuthDelegate {
  val currentUser: StateFlow<FxAuthUser?>
  val isLoading: StateFlow<Boolean>
  val errorMessage: StateFlow<String?>
  val isSkipped: StateFlow<Boolean>

  fun initialize(context: Context)

  suspend fun signInWithGoogle(activityContext: Context)

  suspend fun signInWithEmail(email: String, password: String)

  suspend fun createAccountWithEmail(displayName: String, email: String, password: String)

  suspend fun signOut(context: Context)

  fun skipLogin()

  fun resumeLoginPrompt()

  fun clearError()
}

object FxGoogleAuth {
  private val delegate: FxGoogleAuthDelegate by lazy { FxGoogleAuthProvider.createDelegate() }

  val currentUser: StateFlow<FxAuthUser?>
    get() = delegate.currentUser

  val isLoading: StateFlow<Boolean>
    get() = delegate.isLoading

  val errorMessage: StateFlow<String?>
    get() = delegate.errorMessage

  val isSkipped: StateFlow<Boolean>
    get() = delegate.isSkipped

  fun initialize(context: Context) = delegate.initialize(context)

  suspend fun signInWithGoogle(activityContext: Context) =
    delegate.signInWithGoogle(activityContext)

  suspend fun signInWithEmail(email: String, password: String) =
    delegate.signInWithEmail(email, password)

  suspend fun createAccountWithEmail(displayName: String, email: String, password: String) =
    delegate.createAccountWithEmail(displayName, email, password)

  suspend fun signOut(context: Context) = delegate.signOut(context)

  fun skipLogin() = delegate.skipLogin()

  fun resumeLoginPrompt() = delegate.resumeLoginPrompt()

  fun clearError() = delegate.clearError()
}
