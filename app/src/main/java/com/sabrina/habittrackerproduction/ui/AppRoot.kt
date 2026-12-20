package com.sabrina.habittrackerproduction.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.AppSettings
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationLoading
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationMessage
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationScreen
import com.sabrina.habittrackerproduction.ui.auth.AuthenticationViewModel
import com.sabrina.habittrackerproduction.ui.auth.EmailVerificationScreen
import com.sabrina.habittrackerproduction.ui.auth.WelcomeIntro
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import kotlinx.coroutines.launch

private enum class RootDestination { LOADING, WELCOME, AUTHENTICATION, EMAIL_VERIFICATION, HABITS_LOADING, TRACKER }

@Composable
internal fun HabitTrackerRoot(
    authenticationViewModel: AuthenticationViewModel,
    habitTrackerViewModel: HabitTrackerViewModel,
    settings: AppSettings,
    onLanguageSelected: (String) -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onWelcomeSeen: () -> Unit
) {
    val authState by authenticationViewModel.uiState.collectAsState()
    val habitState by habitTrackerViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val googleServerClientId = stringResource(R.string.default_web_client_id)
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val coroutineScope = rememberCoroutineScope()
    val user = authState.user

    val verifiedUserId = user?.takeIf { it.emailVerified }?.id
    LaunchedEffect(verifiedUserId) {
        habitTrackerViewModel.activateUser(verifiedUserId)
    }

    val destination = when {
        authState.isLoading -> RootDestination.LOADING
        user == null && !settings.hasSeenWelcome -> RootDestination.WELCOME
        user == null -> RootDestination.AUTHENTICATION
        !user.emailVerified -> RootDestination.EMAIL_VERIFICATION
        habitState.userId != user.id -> RootDestination.HABITS_LOADING
        else -> RootDestination.TRACKER
    }

    AnimatedContent(
        targetState = destination,
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        transitionSpec = {
            val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
            (fadeIn(tween(360)) +
                slideInVertically(tween(480)) { direction * it / 9 } +
                scaleIn(spring(dampingRatio = .82f, stiffness = 260f), initialScale = .97f)) togetherWith
                (fadeOut(tween(210)) + slideOutVertically(tween(360)) { -direction * it / 12 })
        },
        label = "app-flow-transition"
    ) { screen ->
        when (screen) {
            RootDestination.LOADING, RootDestination.HABITS_LOADING -> AuthenticationLoading()
            RootDestination.WELCOME -> WelcomeIntro(onComplete = onWelcomeSeen)
            RootDestination.AUTHENTICATION -> AuthenticationScreen(
                state = authState,
                onEmailSignIn = authenticationViewModel::signIn,
                onCreateAccount = authenticationViewModel::createAccount,
                onPasswordReset = authenticationViewModel::sendPasswordReset,
                onToggleMode = authenticationViewModel::setSignUpMode,
                languageTag = settings.languageTag,
                onLanguageSelected = onLanguageSelected,
                onGoogleSignIn = {
                    coroutineScope.launch {
                        try {
                            val googleOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(googleServerClientId)
                                .build()
                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleOption)
                                .build()
                            val response = credentialManager.getCredential(context.findActivity() ?: context, request)
                            val credential = response.credential
                            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                val googleToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                                authenticationViewModel.signInWithGoogleIdToken(googleToken)
                            } else {
                                authenticationViewModel.showMessage(AuthenticationMessage.GoogleCredentialInvalid)
                            }
                        } catch (_: GetCredentialCancellationException) {
                            // A dismissed account picker is not an authentication failure.
                        } catch (error: GetCredentialException) {
                            Log.e("HabitTrackerAuth", "Credential Manager failed: ${error.javaClass.simpleName}", error)
                            val message = when (error) {
                                is NoCredentialException -> AuthenticationMessage.GoogleNoAccount
                                else -> AuthenticationMessage.GoogleServicesUnavailable
                            }
                            authenticationViewModel.showMessage(message)
                        } catch (error: Exception) {
                            Log.e("HabitTrackerAuth", "Google sign-in request failed", error)
                            authenticationViewModel.showMessage(AuthenticationMessage.GoogleSignInFailed)
                        }
                    }
                }
            )
            RootDestination.EMAIL_VERIFICATION -> EmailVerificationScreen(
                email = user?.email.orEmpty(),
                state = authState,
                onCheckVerification = authenticationViewModel::checkEmailVerification,
                onResendEmail = authenticationViewModel::resendEmailVerification,
                onSignOut = authenticationViewModel::signOut
            )
            RootDestination.TRACKER -> user?.let {
                HabitTrackerScreen(
                    viewModel = habitTrackerViewModel,
                    userEmail = it.email,
                    userProviderIds = it.providerIds,
                    accountIsSubmitting = authState.isSubmitting,
                    accountMessage = authState.message,
                    accountMessageIsError = authState.messageIsError,
                    onSignOut = authenticationViewModel::signOut,
                    onDeleteAccountWithPassword = authenticationViewModel::deleteAccountWithPassword,
                    onDeleteAccountWithGoogle = {
                        coroutineScope.launch {
                            try {
                                val googleOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(googleServerClientId)
                                    .build()
                                val request = GetCredentialRequest.Builder().addCredentialOption(googleOption).build()
                                val result = credentialManager.getCredential(context.findActivity() ?: context, request)
                                val credential = result.credential
                                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                    authenticationViewModel.deleteAccountWithGoogleIdToken(
                                        GoogleIdTokenCredential.createFrom(credential.data).idToken
                                    )
                                } else authenticationViewModel.showMessage(AuthenticationMessage.GoogleCredentialInvalid)
                            } catch (_: GetCredentialCancellationException) {
                                // The user cancelled; keep the confirmation dialog open.
                            } catch (error: Exception) {
                                Log.e("HabitTrackerAuth", "Google reauthentication for account deletion failed", error)
                                authenticationViewModel.showMessage(AuthenticationMessage.GoogleSignInFailed)
                            }
                        }
                    },
                    languageTag = settings.languageTag,
                    darkTheme = settings.darkTheme,
                    onLanguageSelected = onLanguageSelected,
                    onDarkThemeChanged = onDarkThemeChanged
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
