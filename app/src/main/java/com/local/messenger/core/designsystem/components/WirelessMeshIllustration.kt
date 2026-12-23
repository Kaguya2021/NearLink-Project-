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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.local.messenger.core.designsystem.theme.LocalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Оригинальная абстрактная иллюстрация локальной беспроводной сети (mesh).
 */
@Composable
fun WirelessMeshIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "mesh_transition")

    val waveProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_progress",
    )

    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath_scale",
    )

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit_angle",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension * 0.46f

        // Фоновое радиальное свечение ядра
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LocalColors.BlueAccent.copy(alpha = 0.28f),
                    LocalColors.CyanAccent.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                center = center,
                radius = maxRadius * 1.15f * breathScale,
            ),
            radius = maxRadius * 1.15f * breathScale,
            center = center,
        )

        // Расходящиеся волны сигнала
        repeat(3) { index ->
            val p = (waveProgress + index / 3f) % 1f
            val r = maxRadius * (0.28f + p * 0.72f)
            val alpha = (1f - p) * 0.42f
            drawCircle(
                color = if (index % 2 == 0) {
                    LocalColors.CyanAccent.copy(alpha = alpha)
                } else {
                    LocalColors.BlueSoft.copy(alpha = alpha)
                },
                radius = r,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
            )
        }

        // Тонкие статические орбиты
        drawCircle(
            color = LocalColors.HairlineBorder,
            radius = maxRadius * 0.88f,
            center = center,
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 14f), orbitAngle * 0.4f),
            ),
        )
        drawCircle(
            color = LocalColors.BlueSoft.copy(alpha = 0.18f),
            radius = maxRadius * 0.58f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        // Дуги беспроводной передачи
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    LocalColors.CyanAccent.copy(alpha = 0.65f),
                    LocalColors.BlueAccent.copy(alpha = 0.25f),
                    Color.Transparent,
                ),
                center = center,
            ),
            startAngle = orbitAngle,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(center.x - maxRadius * 0.72f, center.y - maxRadius * 0.72f),
            size = Size(maxRadius * 1.44f, maxRadius * 1.44f),
            style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
        )

        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    LocalColors.BlueSoft.copy(alpha = 0.55f),
                    Color.Transparent,
                ),
                center = center,
            ),
            startAngle = -orbitAngle * 0.7f + 160f,
            sweepAngle = 85f,
            useCenter = false,
            topLeft = Offset(center.x - maxRadius * 0.44f, center.y - maxRadius * 0.44f),
            size = Size(maxRadius * 0.88f, maxRadius * 0.88f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )

        // Узлы локальной сети (peers)
        val nodeAngles = listOf(38f, 146f, 224f, 308f)
        val nodeRadii = listOf(0.86f, 0.74f, 0.84f, 0.60f)
        val nodePositions = nodeAngles.mapIndexed { idx, deg ->
            val rad = (deg + orbitAngle * (if (idx % 2 == 0) 0.14f else -0.10f)) * PI / 180.0
            val r = maxRadius * nodeRadii[idx]
            Offset(
                x = center.x + (cos(rad) * r).toFloat(),
                y = center.y + (sin(rad) * r).toFloat(),
            )
        }

        // Связующие линии между узлами и центром
        nodePositions.forEachIndexed { idx, pos ->
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        LocalColors.CyanAccent.copy(alpha = 0.48f),
                        LocalColors.BlueSoft.copy(alpha = 0.16f),
                    ),
                    start = center,
                    end = pos,
                ),
                start = center,
                end = pos,
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
            )
            if (idx < nodePositions.lastIndex) {
                drawLine(
                    color = LocalColors.BlueSoft.copy(alpha = 0.14f),
                    start = pos,
                    end = nodePositions[idx + 1],
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        // Отрисовка узлов
        nodePositions.forEachIndexed { idx, pos ->
            val nodeColor = if (idx % 2 == 0) LocalColors.CyanAccent else LocalColors.BlueSoft
            drawCircle(
                color = nodeColor.copy(alpha = 0.22f),
                radius = 12.dp.toPx(),
                center = pos,
            )
            drawCircle(
                color = LocalColors.SurfaceElevated,
                radius = 6.dp.toPx(),
                center = pos,
            )
            drawCircle(
                color = nodeColor,
                radius = 3.5.dp.toPx(),
                center = pos,
            )
        }

        // Центральный узел (ядро LOCAL)
        val coreOuter = maxRadius * 0.21f * breathScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LocalColors.BlueAccent.copy(alpha = 0.65f),
                    LocalColors.CyanAccent.copy(alpha = 0.18f),
                    Color.Transparent,
                ),
                center = center,
                radius = coreOuter * 1.35f,
            ),
            radius = coreOuter * 1.35f,
            center = center,
        )
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(LocalColors.BlueDeep, LocalColors.CyanDeep),
                start = Offset(center.x - coreOuter, center.y - coreOuter),
                end = Offset(center.x + coreOuter, center.y + coreOuter),
            ),
            radius = maxRadius * 0.17f,
            center = center,
        )
        drawCircle(
            color = LocalColors.CyanSoft.copy(alpha = 0.72f),
            radius = maxRadius * 0.17f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = LocalColors.TextPrimary,
            radius = maxRadius * 0.055f,
            center = center,
        )
    }
}
