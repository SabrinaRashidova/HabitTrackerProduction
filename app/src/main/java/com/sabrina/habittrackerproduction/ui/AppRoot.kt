package com.sabrina.habittrackerproduction.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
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
import com.sabrina.habittrackerproduction.ui.auth.WelcomeIntro
import com.sabrina.habittrackerproduction.ui.viewmodel.HabitTrackerViewModel
import kotlinx.coroutines.launch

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

    LaunchedEffect(user?.id) {
        habitTrackerViewModel.activateUser(user?.id)
    }

    when {
        authState.isLoading -> AuthenticationLoading()
        user == null && !settings.hasSeenWelcome -> WelcomeIntro(onComplete = onWelcomeSeen)
        user == null -> AuthenticationScreen(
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
        habitState.userId != user.id -> AuthenticationLoading()
        else -> HabitTrackerScreen(
            viewModel = habitTrackerViewModel,
            userEmail = user.email,
            onSignOut = authenticationViewModel::signOut,
            languageTag = settings.languageTag,
            darkTheme = settings.darkTheme,
            onLanguageSelected = onLanguageSelected,
            onDarkThemeChanged = onDarkThemeChanged
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
