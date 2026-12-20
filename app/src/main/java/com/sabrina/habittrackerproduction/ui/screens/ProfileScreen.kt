package com.sabrina.habittrackerproduction.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance

@Composable
internal fun ProfileScreen(
    habits: List<Habit>,
    email: String?,
    onSignOut: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsLabel = stringResource(R.string.settings)
    Column(modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        StaggeredEntrance(0) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.your_space), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
                IconButton(onClick = onOpenSettings, modifier = Modifier.clip(RoundedCornerShape(15.dp)).background(HabitColors.paleGold)) {
                    Text(
                        "⚙",
                        modifier = Modifier.semantics { contentDescription = settingsLabel },
                        fontSize = 23.sp,
                        color = HabitColors.gold
                    )
                }
            }
        }
        StaggeredEntrance(1) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface).padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🌱", fontSize = 38.sp); Text(stringResource(R.string.growing_at_your_own_pace), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
                Text(email ?: stringResource(R.string.signed_in), fontSize = 13.sp, color = HabitColors.muted)
                Text(
                    pluralStringResource(R.plurals.habits_on_account, habits.size, habits.size),
                    fontSize = 13.sp,
                    color = HabitColors.muted
                )
            }
        }
        StaggeredEntrance(2) { Text(stringResource(R.string.profile_quote), fontSize = 16.sp, color = HabitColors.green, lineHeight = 24.sp) }
        StaggeredEntrance(3) { Button(onClick = onSignOut, colors = ButtonDefaults.buttonColors(containerColor = HabitColors.green)) {
            Text(stringResource(R.string.sign_out))
        } }
    }
}
