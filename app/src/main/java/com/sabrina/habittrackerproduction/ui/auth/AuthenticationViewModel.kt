package com.sabrina.habittrackerproduction.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.google.firebase.auth.FirebaseAuthException
import com.sabrina.habittrackerproduction.domain.model.AuthUser
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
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
    val message: String? = null,
    val messageIsError: Boolean = true
)

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val repository: AuthenticationRepository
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
            password.length < 6 -> showMessage("Use a password with at least 6 characters.")
            password != confirmation -> showMessage("The passwords do not match.")
            else -> authenticate { repository.createAccount(email.trim(), password) }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            showMessage("Enter your email address first.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null) }
            runCatching { repository.sendPasswordReset(email.trim()) }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false, message = "Password reset email sent.", messageIsError = false) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toFriendlyMessage(), messageIsError = true) } }
        }
    }

    fun signInWithGoogleIdToken(idToken: String) = authenticate {
        repository.signInWithGoogleIdToken(idToken)
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(message = message, messageIsError = true) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, messageIsError = true) }
    }

    fun signOut() = repository.signOut()

    private fun authenticate(action: suspend () -> AuthUser) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null, messageIsError = true) }
            runCatching { action() }
                .onSuccess { _uiState.update { it.copy(isSubmitting = false) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, message = error.toFriendlyMessage(), messageIsError = true) } }
        }
    }

    private fun Throwable.toFriendlyMessage(): String = when ((this as? FirebaseAuthException)?.errorCode) {
        "ERROR_INVALID_EMAIL" -> "Enter a valid email address."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "An account already exists for this email. Try signing in."
        "ERROR_WEAK_PASSWORD" -> "Choose a stronger password."
        "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" -> "Email or password is incorrect."
        "ERROR_NETWORK_REQUEST_FAILED" -> "Check your internet connection and try again."
        "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Wait a little and try again."
        else -> message?.takeIf { it.isNotBlank() } ?: "We couldn’t complete sign-in. Please try again."
    }
}
