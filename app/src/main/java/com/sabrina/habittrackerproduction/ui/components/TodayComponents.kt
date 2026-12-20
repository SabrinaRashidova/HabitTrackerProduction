package com.sabrina.habittrackerproduction.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.starterHabitSuggestions
import com.sabrina.habittrackerproduction.ui.format.localizedDisplayName
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import com.sabrina.habittrackerproduction.ui.animation.StaggeredEntrance

@Composable
internal fun TopBar(onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(HabitColors.green), contentAlignment = Alignment.Center) { Text("✦", color = HabitColors.gold, fontSize = 20.sp) }
            Text(stringResource(R.string.app_name), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink, letterSpacing = (-0.3).sp)
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(HabitColors.paleGreen).clickable(onClick = onProfile), contentAlignment = Alignment.Center) {
            Text("🌱", fontSize = 21.sp)
        }
    }
}

@Composable
internal fun GreetingBlock(date: LocalDate, progress: Float, completed: Int, total: Int, modifier: Modifier = Modifier) {
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val animated by animateFloatAsState(progress, label = "daily-progress")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        val dateFormatter = remember(appLocale) {
            java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d", appLocale)
        }
        AnimatedContent(
            targetState = date.format(dateFormatter).uppercase(appLocale),
            transitionSpec = {
                (fadeIn(tween(220)) + androidx.compose.animation.slideInVertically(tween(260)) { it / 2 }) togetherWith
                    fadeOut(tween(130))
            },
            label = "selected-date-heading"
        ) { dateLabel ->
            Text(dateLabel, color = HabitColors.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        }
        AnimatedContent(
            targetState = date == LocalDate.now(),
            transitionSpec = {
                (fadeIn(tween(260)) + androidx.compose.animation.slideInVertically(tween(300)) { it / 3 }) togetherWith
                    fadeOut(tween(130))
            },
            label = "daily-greeting"
        ) { isToday ->
            Text(stringResource(if (isToday) R.string.make_today_count else R.string.show_up_for_yourself), color = HabitColors.ink, fontSize = 35.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(animated).fillMaxHeight().clip(CircleShape).background(HabitColors.gold))
            }
            AnimatedContent(
                targetState = if (total == 0) "—" else "$completed/$total",
                transitionSpec = {
                    (fadeIn(tween(160)) + scaleIn(initialScale = .8f, animationSpec = spring())) togetherWith
                        fadeOut(tween(100))
                },
                label = "daily-completion-count"
            ) { count ->
                Text(text = count, color = HabitColors.green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun WeekPicker(
    start: LocalDate,
    selected: LocalDate,
    canMoveForward: Boolean,
    onSelect: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenCalendar: () -> Unit,
    onGoToToday: () -> Unit
) {
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val dateFormatter = remember(appLocale) { java.time.format.DateTimeFormatter.ofPattern("MMM d", appLocale) }
    val previousWeekDescription = stringResource(R.string.previous_week)
    val nextWeekDescription = stringResource(R.string.next_week)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.week_range, start.format(dateFormatter), start.plusDays(6).format(dateFormatter)),
                modifier = Modifier.weight(1f),
                color = HabitColors.muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onPreviousWeek) {
                Text("‹", Modifier.semantics { contentDescription = previousWeekDescription }, color = HabitColors.green, fontSize = 25.sp)
            }
            IconButton(onClick = onNextWeek, enabled = canMoveForward) {
                Text("›", Modifier.semantics { contentDescription = nextWeekDescription }, color = if (canMoveForward) HabitColors.green else HabitColors.muted, fontSize = 25.sp)
            }
            TextButton(onClick = onOpenCalendar, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(stringResource(R.string.calendar), color = HabitColors.green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            if (selected != LocalDate.now()) {
                TextButton(onClick = onGoToToday, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(stringResource(R.string.today), color = HabitColors.green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        val selectedIndex = (selected.dayOfWeek.value - 1).coerceIn(0, 6)
        BoxWithConstraints(Modifier.fillMaxWidth().height(78.dp)) {
            val cellWidth = maxWidth / 7
            val indicatorX by animateDpAsState(
                targetValue = cellWidth * selectedIndex,
                animationSpec = spring(dampingRatio = .72f, stiffness = 240f),
                label = "liquid-week-indicator-position"
            )
            val liquidX = remember { Animatable(1f) }
            val liquidY = remember { Animatable(1f) }
            var previousDate by remember { mutableStateOf<LocalDate?>(null) }
            LaunchedEffect(selected) {
                if (previousDate != null) {
                    launch {
                        liquidX.snapTo(.72f)
                        liquidX.animateTo(1.18f, spring(dampingRatio = .42f, stiffness = 360f))
                        liquidX.animateTo(1f, spring(dampingRatio = .58f, stiffness = 430f))
                    }
                    launch {
                        liquidY.snapTo(1.08f)
                        liquidY.animateTo(.91f, spring(dampingRatio = .45f, stiffness = 360f))
                        liquidY.animateTo(1f, spring(dampingRatio = .58f, stiffness = 430f))
                    }
                }
                previousDate = selected
            }
            Box(
                Modifier.offset { IntOffset(indicatorX.roundToPx(), 0) }.width(cellWidth).fillMaxHeight()
                    .graphicsLayer { scaleX = liquidX.value; scaleY = liquidY.value }
                    .clip(RoundedCornerShape(22.dp))
                    .background(HabitColors.green)
            )
            Row(Modifier.fillMaxSize()) {
                (0..6).forEach { offset ->
                    val date = start.plusDays(offset.toLong())
                    val active = date == selected
                    val dayColor by animateColorAsState(
                        targetValue = if (active) Color.White else HabitColors.ink,
                        animationSpec = tween(240),
                        label = "week-day-ink-$date"
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(20.dp))
                            .clickable { onSelect(date) }.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, appLocale), fontSize = 11.sp, color = if (active) Color.White.copy(alpha = .75f) else HabitColors.muted, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(date.dayOfMonth.toString(), fontSize = 14.sp, color = dayColor, fontWeight = FontWeight.Bold)
                        Box(Modifier.size(4.dp).clip(CircleShape).background(if (date == LocalDate.now() && !active) HabitColors.gold else if (active) Color.White.copy(alpha = .8f) else Color.Transparent))
                    }
                }
            }
        }
    }
}

@Composable
internal fun FocusCard() {
    val ambient = rememberInfiniteTransition(label = "focus-card-ambient")
    val sunTilt by ambient.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400), repeatMode = RepeatMode.Reverse),
        label = "focus-sun-tilt"
    )
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(HabitColors.paleGold).padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = .8f)), contentAlignment = Alignment.Center) { Text("☀", modifier = Modifier.graphicsLayer { rotationZ = sunTilt }, fontSize = 19.sp, color = HabitColors.gold) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(R.string.gentle_reminder), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
            Text(stringResource(R.string.consistency_reminder), fontSize = 12.sp, color = HabitColors.muted)
        }
    }
}

@Composable
internal fun EmptyState(onAdd: () -> Unit, onAddSuggestion: (Habit) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("🌿", fontSize = 34.sp)
        Text(stringResource(R.string.make_room_for_ritual), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HabitColors.ink)
        Text(stringResource(R.string.future_self_thanks), fontSize = 13.sp, color = HabitColors.muted)
        Spacer(Modifier.height(3.dp))
        Text(stringResource(R.string.starter_habit_suggestions), modifier = Modifier.fillMaxWidth(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HabitColors.muted)
        starterHabitSuggestions.forEachIndexed { index, suggestion ->
            StaggeredEntrance(index) {
                HabitSuggestionRow(suggestion, onAdd = { onAddSuggestion(suggestion.copy(startDate = LocalDate.now(), completions = emptySet())) })
            }
        }
        TextButton(onClick = onAdd) { Text(stringResource(R.string.create_habit), color = HabitColors.green, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun HabitSuggestionRow(habit: Habit, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(HabitColors.canvas)
            .clickable(role = Role.Button, onClick = onAdd)
            .padding(start = 12.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(habit.emoji, fontSize = 20.sp)
        Text(
            habit.localizedDisplayName(),
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = HabitColors.ink,
            maxLines = 1
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = HabitColors.green,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 2.dp
        ) {
            Text(
                stringResource(R.string.add),
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

