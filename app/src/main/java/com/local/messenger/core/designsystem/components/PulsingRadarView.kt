package com.local.messenger.core.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.local.messenger.core.designsystem.theme.LocalColors

/**
 * Радарная анимация для экранов HOST (ожидание) и PEOPLE (поиск комнат).
 */
@Composable
fun PulsingRadarView(
    isActive: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "radar_transition")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radar_pulse",
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radar_sweep",
    )
    val idleBreath by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "radar_idle_breath",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.46f

        // Базовые кольца
        listOf(0.35f, 0.65f, 0.95f).forEach { factor ->
            drawCircle(
                color = primaryColor.copy(alpha = if (isActive) 0.22f else 0.12f),
                radius = maxR * factor,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        if (isActive) {
            // Активные расходящиеся импульсы
            repeat(3) { i ->
                val p = (pulse + i / 3f) % 1f
                val r = maxR * (0.18f + p * 0.80f)
                val alpha = (1f - p) * 0.55f
                drawCircle(
                    color = if (i % 2 == 0) primaryColor.copy(alpha = alpha) else secondaryColor.copy(alpha = alpha),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx()),
                )
            }

            // Вращающаяся дуга сканирования
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        primaryColor.copy(alpha = 0.72f),
                        secondaryColor.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = center,
                ),
                startAngle = sweep,
                sweepAngle = 95f,
                useCenter = false,
                topLeft = Offset(center.x - maxR * 0.80f, center.y - maxR * 0.80f),
                size = Size(maxR * 1.60f, maxR * 1.60f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        // Центральный маяк
        val haloRadius = maxR * 0.28f * (if (isActive) 1.15f else idleBreath)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = if (isActive) 0.48f else 0.25f),
                    Color.Transparent,
                ),
                center = center,
                radius = haloRadius,
            ),
            radius = haloRadius,
            center = center,
        )

        drawCircle(
            color = LocalColors.SurfaceElevated,
            radius = maxR * 0.16f,
            center = center,
        )
        drawCircle(
            color = primaryColor.copy(alpha = if (isActive) 0.95f else 0.55f),
            radius = maxR * 0.16f,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
            color = if (isActive) secondaryColor else LocalColors.TextMuted,
            radius = maxR * 0.06f,
            center = center,
        )
    }
}
