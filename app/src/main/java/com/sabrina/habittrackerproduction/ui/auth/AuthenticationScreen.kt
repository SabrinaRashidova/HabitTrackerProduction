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

@Composable
internal fun AuthenticationScreen(
    state: AuthenticationUiState,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onPasswordReset: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onToggleMode: (Boolean) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(HabitColors.canvas).padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(58.dp).background(HabitColors.green, RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center
        ) { Text("✦", color = Color.White, fontSize = 29.sp) }
        Spacer(Modifier.height(20.dp))
        Text(if (state.isSignUp) "Start growing." else "Welcome back.", fontSize = 31.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text(
            if (state.isSignUp) "Create an account and build better days." else "Sign in to keep your progress going.",
            fontSize = 14.sp, color = HabitColors.muted
        )
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(if (passwordVisible) "Hide" else "Show", color = HabitColors.green)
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
                label = { Text("Confirm password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
            )
        } else {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = { onPasswordReset(email) }, enabled = !state.isSubmitting) {
                    Text("Forgot password?", color = HabitColors.green)
                }
            }
        }

        state.message?.let { message ->
            Text(
                message,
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
            enabled = !state.isSubmitting,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)
        ) {
            if (state.isSubmitting) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(if (state.isSignUp) "Create account" else "Sign in", fontWeight = FontWeight.SemiBold)
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.weight(1f).height(1.dp), color = Color(0xFFE1E4DC)) {}
            Text("  or continue with  ", fontSize = 12.sp, color = HabitColors.muted)
            Surface(Modifier.weight(1f).height(1.dp), color = Color(0xFFE1E4DC)) {}
        }

        Button(
            onClick = onGoogleSignIn,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !state.isSubmitting,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = HabitColors.ink)
        ) {
            Text("G", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
            Text("  Continue with Google", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { onToggleMode(!state.isSignUp) }, enabled = !state.isSubmitting) {
            Text(
                if (state.isSignUp) "Already have an account? Sign in" else "New here? Create an account",
                color = HabitColors.green
            )
        }
    }
}

@Composable
internal fun AuthenticationLoading() {
    Box(Modifier.fillMaxSize().background(HabitColors.canvas), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = HabitColors.green)
    }
}
