package com.sabrina.habittrackerproduction.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance

@Composable
internal fun LanguageSelector(
    selectedTag: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLanguage = supportedLanguages.firstOrNull { it.tag == selectedTag } ?: supportedLanguages.first()

    Column(modifier = modifier) {
//        if (showLabel) {
//            Text(stringResource(R.string.app_language), color = HabitColors.muted, fontSize = 12.sp)

//        }
        Spacer(Modifier.height(16.dp))
        androidx.compose.foundation.layout.Box {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HabitColors.ink)
            ) {
                Text(selectedLanguage.nativeName, fontWeight = FontWeight.Medium)
                Text("  ▾", color = HabitColors.green)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                supportedLanguages.forEach { language ->
                    DropdownMenuItem(
                        text = { Text(language.nativeName) },
                        onClick = {
                            expanded = false
                            onSelected(language.tag)
                        }
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
internal fun SettingsSheet(
    languageTag: String,
    darkTheme: Boolean,
    onLanguageSelected: (String) -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            StaggeredEntrance(0) { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.settings), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
                Text(stringResource(R.string.settings_subtitle), fontSize = 14.sp, color = HabitColors.muted)
            } }
            StaggeredEntrance(1) { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.appearance), fontWeight = FontWeight.SemiBold, color = HabitColors.ink)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.dark_mode), color = HabitColors.ink)
                        Text(stringResource(R.string.dark_mode_description), fontSize = 12.sp, color = HabitColors.muted)
                    }
                    Switch(checked = darkTheme, onCheckedChange = onDarkThemeChanged)
                }
            } }
            StaggeredEntrance(2) { LanguageSelector(
                selectedTag = languageTag,
                onSelected = onLanguageSelected,
                modifier = Modifier.fillMaxWidth()
            ) }
            StaggeredEntrance(3) { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.about), fontWeight = FontWeight.SemiBold, color = HabitColors.ink)
                Text(stringResource(R.string.about_description), fontSize = 13.sp, color = HabitColors.muted)
            } }
        }
    }
}
