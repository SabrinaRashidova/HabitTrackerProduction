package com.sabrina.habittrackerproduction.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.habittrackerproduction.R
import com.sabrina.habittrackerproduction.ui.theme.HabitColors
import kotlinx.coroutines.delay

@Composable
internal fun WelcomeIntro(onComplete: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val green = HabitColors.green
    val gold = HabitColors.gold
    val ink = HabitColors.ink
    val muted = HabitColors.muted

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 1450, easing = FastOutSlowInEasing))
        delay(350)
        onComplete()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(HabitColors.canvas),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(250.dp)) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val sweep = 320f * progress.value
            drawCircle(green.copy(alpha = .08f), size.minDimension * .47f, center)
            drawCircle(green.copy(alpha = .20f), size.minDimension * .40f, center, style = Stroke(width = 1.4.dp.toPx()))
            drawArc(
                color = gold,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(center.x - size.minDimension * .43f, center.y - size.minDimension * .43f),
                size = androidx.compose.ui.geometry.Size(size.minDimension * .86f, size.minDimension * .86f),
                style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            val radians = Math.toRadians((sweep - 90f).toDouble()).toFloat()
            val orbitRadius = size.minDimension * .43f
            drawCircle(
                gold,
                radius = 5.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(
                    center.x + kotlin.math.cos(radians) * orbitRadius,
                    center.y + kotlin.math.sin(radians) * orbitRadius
                )
            )
            repeat(7) { index ->
                val angle = (index * 51f - 95f) * (Math.PI.toFloat() / 180f)
                val radius = size.minDimension * (.29f + (index % 3) * .025f)
                drawCircle(
                    color = if (index % 2 == 0) gold.copy(alpha = .72f) else green.copy(alpha = .55f),
                    radius = (2.5f + (index % 2) * 1.5f).dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(angle) * radius, center.y + kotlin.math.sin(angle) * radius)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(
                Modifier.size(112.dp)
                    .scale(.72f + progress.value * .28f)
                    .graphicsLayer { rotationZ = (1f - progress.value) * -22f }
                    .clip(RoundedCornerShape(34.dp))
                    .background(green),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", color = gold, fontSize = 62.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.height(28.dp))
            Text(
                stringResource(R.string.app_name),
                modifier = Modifier.alpha(((progress.value - .2f) * 1.5f).coerceIn(0f, 1f)),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.1).sp,
                color = ink
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.make_today_count).replace("\n", " "),
                modifier = Modifier.alpha(((progress.value - .45f) * 1.8f).coerceIn(0f, 1f)),
                fontSize = 15.sp,
                color = muted
            )
            Spacer(Modifier.height(26.dp))
            Box(Modifier.size(width = 132.dp, height = 5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(progress.value).height(5.dp).clip(CircleShape).background(gold))
            }
        }
    }
}
