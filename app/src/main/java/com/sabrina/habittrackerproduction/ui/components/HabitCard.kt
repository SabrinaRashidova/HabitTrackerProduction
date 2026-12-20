package com.sabrina.habittrackerproduction.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.format.localizedCategory
import com.sabrina.habittrackerproduction.ui.format.localizedDisplayName

@Composable
internal fun HabitCard(
    habit: Habit,
    checked: Boolean,
    canToggleCompletion: Boolean = true,
    onToggle: (() -> Unit)?,
    onDelete: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null
) {
    val interactionSource = remember(habit.id) { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        when {
            isPressed -> .965f
            checked -> 1.035f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
        label = "habit-check-scale"
    )
    val cardColor by animateColorAsState(
        if (checked) HabitColors.paleGreen else MaterialTheme.colorScheme.surface,
        animationSpec = tween(280),
        label = "habit-card-color"
    )
    val cardCorner by animateDpAsState(
        targetValue = if (checked) 30.dp else 22.dp,
        animationSpec = spring(dampingRatio = .52f, stiffness = 300f),
        label = "habit-card-liquid-corner"
    )
    var menuExpanded by remember(habit.id) { mutableStateOf(false) }
    var confirmDelete by remember(habit.id) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().scale(scale).animateContentSize().clip(RoundedCornerShape(cardCorner))
            .background(cardColor)
            .then(
                if (canToggleCompletion && onToggle != null) {
                    Modifier.clickable(interactionSource = interactionSource, onClick = { onToggle() })
                } else {
                    Modifier
                }
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        val emojiScale by animateFloatAsState(
            if (checked) 1.13f else 1f,
            animationSpec = spring(dampingRatio = 0.42f, stiffness = 500f),
            label = "habit-emoji-pop"
        )
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(habit.color).copy(alpha = .14f)),
            contentAlignment = Alignment.Center
        ) { Text(habit.emoji, modifier = Modifier.scale(emojiScale), fontSize = 23.sp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                habit.localizedDisplayName(),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) HabitColors.muted else HabitColors.ink,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    stringResource(habit.category.localizedCategory()),
                    fontSize = 9.sp,
                    letterSpacing = .8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(habit.color)
                )
                Text("·", fontSize = 12.sp, color = HabitColors.muted)
                Text(habit.reminder, fontSize = 11.sp, color = HabitColors.muted)
            }
        }
        if (onToggle != null) {
            Box(
                Modifier.size(29.dp).clip(CircleShape)
                    .background(if (checked) HabitColors.green else MaterialTheme.colorScheme.surface)
                    .then(if (!checked) Modifier.background(Color.Transparent) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    enabled = canToggleCompletion,
                    modifier = Modifier.size(29.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = HabitColors.green,
                        uncheckedColor = MaterialTheme.colorScheme.outlineVariant,
                        checkmarkColor = Color.White
                    )
                )
            }
        }
        if (onDelete != null || onEdit != null) {
            Box {
                TextButton(
                    onClick = { menuExpanded = true },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(30.dp)
                ) {
                    Text("⋮", fontSize = 20.sp, color = HabitColors.muted)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    if (onEdit != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_habit)) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                    }
                    if (onDelete != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_habit), color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            confirmDelete = true
                        }
                    )
                    }
                }
            }
        }
    }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_habit_confirmation_title)) },
            text = { Text(stringResource(R.string.delete_habit_confirmation_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    }
                ) {
                    Text(stringResource(R.string.delete_habit), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
