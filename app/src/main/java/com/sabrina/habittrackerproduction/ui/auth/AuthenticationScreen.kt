package com.sabrina.habittrackerproduction.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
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
import com.sabrina.habittrackerproduction.ui.animation.ShimmerPlaceholder
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance
import kotlinx.coroutines.launch

@Composable
internal fun AuthenticationScreen(
    state: AuthenticationUiState,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onPasswordReset: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onToggleMode: (Boolean) -> Unit,
    languageTag: String,
    onLanguageSelected: (String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var hasEntered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasEntered = true }
    val entranceAlpha by animateFloatAsState(
        targetValue = if (hasEntered) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "welcome-entrance-alpha"
    )
    val entranceOffset by animateFloatAsState(
        targetValue = if (hasEntered) 0f else 24f,
        animationSpec = tween(durationMillis = 650),
        label = "welcome-entrance-offset"
    )

    Column(
        modifier = Modifier.fillMaxSize().graphicsLayer {
            alpha = entranceAlpha
            translationY = entranceOffset
        }.background(HabitColors.canvas).verticalScroll(rememberScrollState()).padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(Modifier.height(24.dp))
        LanguageSelector(
            selectedTag = languageTag,
            onSelected = onLanguageSelected,
            modifier = androidx.compose.ui.Modifier.align(Alignment.End)
        )
        Spacer(Modifier.height(14.dp))
        AnimatedVisibility(visible = hasEntered, enter = scaleIn(spring(dampingRatio = 0.42f, stiffness = 260f)) + fadeIn(tween(450))) {
            WelcomeMark()
        }
        Spacer(Modifier.height(20.dp))
        AnimatedContent(
            targetState = state.isSignUp,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 4 }) togetherWith
                    (fadeOut(tween(120)) + slideOutVertically(tween(160)) { -it / 5 })
            },
            label = "auth-welcome-copy"
        ) { signingUp ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(if (signingUp) R.string.auth_title_signup else R.string.auth_title_signin), fontSize = 31.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
                Text(
                    stringResource(if (signingUp) R.string.auth_subtitle_signup else R.string.auth_subtitle_signin),
                    fontSize = 14.sp, color = HabitColors.muted
                )
            }
        }
        Spacer(Modifier.height(28.dp))

        StaggeredEntrance(0) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.email_address)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        }
        Spacer(Modifier.height(12.dp))
        StaggeredEntrance(1) {
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    stringResource(
                        when {
                            state.isSignUp -> R.string.create_app_password
                            else -> R.string.password
                        }
                    )
                )
            },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(stringResource(if (passwordVisible) R.string.hide else R.string.show), color = HabitColors.green)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (state.isSignUp) ImeAction.Next else ImeAction.Done)
        )
        }

        AnimatedVisibility(visible = state.isSignUp, enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 3 }, exit = fadeOut(tween(100)) + slideOutVertically(tween(140)) { -it / 5 }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.confirm_app_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
                )
                Spacer(Modifier.height(16.dp))
            }
        }
        AnimatedVisibility(visible = !state.isSignUp, enter = fadeIn(tween(180)), exit = fadeOut(tween(100))) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = { onPasswordReset(email) }, enabled = !state.isSubmitting) {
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

        StaggeredEntrance(2, modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = {
                if (state.isSignUp) onCreateAccount(email, password, confirmPassword)
                else onEmailSignIn(email, password)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !state.isSubmitting,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)
        ) {
            if (state.isSubmitting) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(stringResource(if (state.isSignUp) R.string.create_account else R.string.sign_in), fontWeight = FontWeight.SemiBold)
        }
        }

        StaggeredEntrance(3, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.weight(1f).height(1.dp), color = MaterialTheme.colorScheme.outlineVariant) {}
            Text(stringResource(R.string.or_continue_with), fontSize = 12.sp, color = HabitColors.muted)
            Surface(Modifier.weight(1f).height(1.dp), color = MaterialTheme.colorScheme.outlineVariant) {}
        }
        }

        StaggeredEntrance(4, modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !state.isSubmitting,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = HabitColors.ink)
        ) {
            Text("G", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
            Text(stringResource(R.string.continue_with_google), fontWeight = FontWeight.SemiBold)
        }
        }

        Spacer(Modifier.height(12.dp))
        StaggeredEntrance(5) {
        TextButton(onClick = { onToggleMode(!state.isSignUp) }, enabled = !state.isSubmitting) {
            Text(
                stringResource(if (state.isSignUp) R.string.already_have_account else R.string.new_here_create_account),
                color = HabitColors.green
            )
        }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomeMark() {
    val green = HabitColors.green
    val gold = HabitColors.gold
    val orbitRotation = remember { Animatable(-72f) }
    val starRotation = remember { Animatable(-95f) }
    LaunchedEffect(Unit) {
        launch { orbitRotation.animateTo(285f, tween(1250, easing = FastOutSlowInEasing)) }
        starRotation.animateTo(0f, spring(dampingRatio = .42f, stiffness = 260f))
    }
    Box(Modifier.size(94.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * .44f
            drawCircle(
                color = green.copy(alpha = .24f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
            val orbitRadians = Math.toRadians(orbitRotation.value.toDouble()).toFloat()
            drawCircle(
                color = gold,
                radius = 4.5.dp.toPx(),
                center = Offset(
                    center.x + kotlin.math.cos(orbitRadians) * radius,
                    center.y + kotlin.math.sin(orbitRadians) * radius
                )
            )
            drawCircle(
                color = green.copy(alpha = .65f),
                radius = 2.5.dp.toPx(),
                center = Offset(center.x, center.y - radius)
            )
        }
        Box(
            Modifier.size(62.dp).background(green, RoundedCornerShape(21.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "✦",
                modifier = Modifier.graphicsLayer { rotationZ = starRotation.value },
                color = gold,
                fontSize = 32.sp
            )
        }
    }
}

@androidx.annotation.StringRes
internal fun AuthenticationMessage.toStringResource(): Int = when (this) {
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
    AuthenticationMessage.EmailNotVerified -> R.string.email_not_verified
    AuthenticationMessage.EmailVerificationSent -> R.string.email_verification_sent
    AuthenticationMessage.ReauthenticateRequired -> R.string.reauthenticate_required
}

@Composable
internal fun AuthenticationLoading() {
    Column(
        Modifier.fillMaxSize().background(HabitColors.canvas).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(72.dp).background(HabitColors.green, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Text("✦", color = HabitColors.gold, fontSize = 38.sp)
        }
        Spacer(Modifier.height(30.dp))
        ShimmerPlaceholder(Modifier.fillMaxWidth(.62f).height(20.dp))
        Spacer(Modifier.height(12.dp))
        ShimmerPlaceholder(Modifier.fillMaxWidth(.86f).height(14.dp))
        Spacer(Modifier.height(34.dp))
        repeat(3) { index ->
            ShimmerPlaceholder(Modifier.fillMaxWidth().height(64.dp), RoundedCornerShape(18.dp))
            if (index < 2) Spacer(Modifier.height(14.dp))
        }
    }
}
