package com.sabrina.habittrackerproduction.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.settings.LanguageSelector
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R

@Composable
internal fun AuthenticationScreen(
    state: AuthenticationUiState,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onPasswordReset: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onToggleMode: (Boolean) -> Unit,
    languageTag: String,
    languageChosen: Boolean,
    onLanguageSelected: (String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(HabitColors.canvas).verticalScroll(rememberScrollState()).padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LanguageSelector(
            selectedTag = languageTag,
            onSelected = onLanguageSelected,
            modifier = androidx.compose.ui.Modifier.align(Alignment.End)
        )
        if (!languageChosen) {
            Text(stringResource(R.string.choose_language_to_continue), color = HabitColors.muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier.size(58.dp).background(HabitColors.green, RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center
        ) { Text("✦", color = HabitColors.gold, fontSize = 29.sp) }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(if (state.isSignUp) R.string.auth_title_signup else R.string.auth_title_signin), fontSize = 31.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text(
            stringResource(if (state.isSignUp) R.string.auth_subtitle_signup else R.string.auth_subtitle_signin),
            fontSize = 14.sp, color = HabitColors.muted
        )
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.email_address)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(stringResource(if (passwordVisible) R.string.hide else R.string.show), color = HabitColors.green)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (state.isSignUp) ImeAction.Next else ImeAction.Done)
        )

        if (state.isSignUp) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.confirm_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
            )
        } else {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = { onPasswordReset(email) }, enabled = !state.isSubmitting && languageChosen) {
                    Text(stringResource(R.string.forgot_password), color = HabitColors.green)
                }
            }
        }

        state.message?.let { message ->
            Text(
                stringResource(message.toStringResource()),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                color = if (state.messageIsError) MaterialTheme.colorScheme.error else HabitColors.green,
                fontSize = 13.sp
            )
        }

        Button(
            onClick = {
                if (state.isSignUp) onCreateAccount(email, password, confirmPassword)
                else onEmailSignIn(email, password)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !state.isSubmitting && languageChosen,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)
        ) {
            if (state.isSubmitting) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(stringResource(if (state.isSignUp) R.string.create_account else R.string.sign_in), fontWeight = FontWeight.SemiBold)
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.weight(1f).height(1.dp), color = MaterialTheme.colorScheme.outlineVariant) {}
            Text(stringResource(R.string.or_continue_with), fontSize = 12.sp, color = HabitColors.muted)
            Surface(Modifier.weight(1f).height(1.dp), color = MaterialTheme.colorScheme.outlineVariant) {}
        }

        Button(
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !state.isSubmitting && languageChosen,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = HabitColors.ink)
        ) {
            Text("G", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
            Text(stringResource(R.string.continue_with_google), fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { onToggleMode(!state.isSignUp) }, enabled = !state.isSubmitting) {
            Text(
                stringResource(if (state.isSignUp) R.string.already_have_account else R.string.new_here_create_account),
                color = HabitColors.green
            )
        }
    }
}

@androidx.annotation.StringRes
private fun AuthenticationMessage.toStringResource(): Int = when (this) {
    AuthenticationMessage.PasswordTooShort -> R.string.password_too_short
    AuthenticationMessage.PasswordsMismatch -> R.string.passwords_mismatch
    AuthenticationMessage.EnterEmailFirst -> R.string.enter_email_first
    AuthenticationMessage.PasswordResetSent -> R.string.password_reset_sent
    AuthenticationMessage.InvalidEmail -> R.string.invalid_email
    AuthenticationMessage.EmailAlreadyInUse -> R.string.email_already_in_use
    AuthenticationMessage.WeakPassword -> R.string.weak_password
    AuthenticationMessage.InvalidCredentials -> R.string.invalid_credentials
    AuthenticationMessage.NetworkError -> R.string.network_error
    AuthenticationMessage.RateLimited -> R.string.rate_limited
    AuthenticationMessage.UnknownError -> R.string.unknown_auth_error
    AuthenticationMessage.GoogleCredentialInvalid -> R.string.google_credential_invalid
    AuthenticationMessage.GoogleNoAccount -> R.string.google_no_account
    AuthenticationMessage.GoogleServicesUnavailable -> R.string.google_services_unavailable
    AuthenticationMessage.GoogleSignInFailed -> R.string.google_sign_in_failed
}

@Composable
internal fun AuthenticationLoading() {
    Box(Modifier.fillMaxSize().background(HabitColors.canvas), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = HabitColors.green)
    }
}
