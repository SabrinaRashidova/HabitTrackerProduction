package com.sabrina.habittrackerproduction.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance
import com.sabrina.habittrackerproduction.ui.theme.HabitColors

@Composable
internal fun EmailVerificationScreen(
    email: String,
    state: AuthenticationUiState,
    onCheckVerification: () -> Unit,
    onResendEmail: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(HabitColors.canvas).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StaggeredEntrance(index = 0) {
            Surface(
                modifier = Modifier.size(88.dp),
                shape = RoundedCornerShape(28.dp),
                color = HabitColors.green
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("✉", fontSize = 40.sp, color = HabitColors.gold)
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        StaggeredEntrance(index = 1) {
            Text(
                stringResource(R.string.email_verification_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = HabitColors.ink,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(12.dp))
        StaggeredEntrance(index = 2) {
            Text(
                stringResource(R.string.email_verification_message, email),
                style = MaterialTheme.typography.bodyLarge,
                color = HabitColors.muted,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(26.dp))
        state.message?.let { message ->
            Text(
                stringResource(message.toStringResource()),
                color = if (state.messageIsError) MaterialTheme.colorScheme.error else HabitColors.green,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }
        StaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onCheckVerification,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                if (state.isSubmitting) CircularProgressIndicator(Modifier.size(21.dp), strokeWidth = 2.dp)
                else Text(stringResource(R.string.check_verification_status), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        StaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onResendEmail,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp)
            ) { Text(stringResource(R.string.resend_verification_email)) }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onSignOut, enabled = !state.isSubmitting) {
            Text(stringResource(R.string.use_another_account), color = HabitColors.green)
        }
    }
}
