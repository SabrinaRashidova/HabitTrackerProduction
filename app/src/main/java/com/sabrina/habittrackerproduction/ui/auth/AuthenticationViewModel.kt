package com.sabrina.habittrackerproduction.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.sabrina.habittrackerproduction.domain.model.AuthUser
import com.sabrina.habittrackerproduction.domain.model.AuthenticationException
import com.sabrina.habittrackerproduction.domain.model.AuthenticationFailure
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
import com.sabrina.habittrackerproduction.domain.usecase.account.DeleteAccount
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthenticationUiState(
    val user: AuthUser? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isSignUp: Boolean = false,
    val message: AuthenticationMessage? = null,
    val messageIsError: Boolean = true
)

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val repository: AuthenticationRepository,
    private val deleteAccountUseCase: DeleteAccount
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthenticationUiState())
    val uiState: StateFlow<AuthenticationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.authState.collect { user ->
                _uiState.update { it.copy(user = user, isLoading = false) }
            }
        }
    }

    fun setSignUpMode(enabled: Boolean) {
        _uiState.update { it.copy(isSignUp = enabled, message = null, messageIsError = true) }
    }

    fun signIn(email: String, password: String) = authenticate {
        repository.signInWithEmail(email.trim(), password)
    }

    fun createAccount(email: String, password: String, confirmation: String) {
        when {
            password.length < 6 -> showMessage(AuthenticationMessage.PasswordTooShort)
            password != confirmation -> showMessage(AuthenticationMessage.PasswordsMismatch)
            else -> authenticate { repository.createAccount(email.trim(), password) }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            showMessage(AuthenticationMessage.EnterEmailFirst)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null) }
            runCatching { repository.sendPasswordReset(email.trim()) }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false, message = AuthenticationMessage.PasswordResetSent, messageIsError = false) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toUiMessage(), messageIsError = true) } }
        }
    }

    fun checkEmailVerification() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null) }
            runCatching { repository.refreshCurrentUser() }
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            user = user,
                            isSubmitting = false,
                            message = if (user?.emailVerified == true) null else AuthenticationMessage.EmailNotVerified,
                            messageIsError = user?.emailVerified != true
                        )
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toUiMessage(), messageIsError = true) } }
        }
    }

    fun resendEmailVerification() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null) }
            runCatching { repository.resendEmailVerification() }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false, message = AuthenticationMessage.EmailVerificationSent, messageIsError = false) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toUiMessage(), messageIsError = true) } }
        }
    }

    fun signInWithGoogleIdToken(idToken: String) = authenticate {
        repository.signInWithGoogleIdToken(idToken)
    }

    fun showMessage(message: AuthenticationMessage) {
        _uiState.update { it.copy(message = message, messageIsError = true) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, messageIsError = true) }
    }

    fun signOut() = repository.signOut()

    fun deleteAccountWithPassword(password: String) = deleteAccount(password = password)

    fun deleteAccountWithGoogleIdToken(idToken: String) = deleteAccount(googleIdToken = idToken)

    private fun deleteAccount(password: String? = null, googleIdToken: String? = null) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null, messageIsError = true) }
            runCatching { deleteAccountUseCase(userId, password, googleIdToken) }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false, user = null) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toUiMessage(), messageIsError = true) } }
        }
    }

    private fun authenticate(action: suspend () -> AuthUser) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null, messageIsError = true) }
            runCatching { action() }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toUiMessage(), messageIsError = true) } }
        }
    }

    private fun Throwable.toUiMessage(): AuthenticationMessage = when ((this as? AuthenticationException)?.failure) {
        AuthenticationFailure.INVALID_EMAIL -> AuthenticationMessage.InvalidEmail
        AuthenticationFailure.EMAIL_IN_USE -> AuthenticationMessage.EmailAlreadyInUse
        AuthenticationFailure.WEAK_PASSWORD -> AuthenticationMessage.WeakPassword
        AuthenticationFailure.INVALID_CREDENTIALS -> AuthenticationMessage.InvalidCredentials
        AuthenticationFailure.REQUIRES_RECENT_LOGIN -> AuthenticationMessage.ReauthenticateRequired
        AuthenticationFailure.NETWORK -> AuthenticationMessage.NetworkError
        AuthenticationFailure.RATE_LIMITED -> AuthenticationMessage.RateLimited
        AuthenticationFailure.UNKNOWN, null -> AuthenticationMessage.UnknownError
    }
}

enum class AuthenticationMessage {
    PasswordTooShort, PasswordsMismatch, EnterEmailFirst, PasswordResetSent,
    InvalidEmail, EmailAlreadyInUse, WeakPassword, InvalidCredentials, NetworkError,
    RateLimited, UnknownError, GoogleCredentialInvalid, GoogleNoAccount,
    GoogleServicesUnavailable, GoogleSignInFailed, EmailNotVerified, EmailVerificationSent,
    ReauthenticateRequired
}
