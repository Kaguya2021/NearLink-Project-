package com.local.messenger.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun PaletteIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = Stroke(size.minDimension * 0.085f))
        drawCircle(color = tint, radius = r * 0.14f, center = Offset(cx - r * 0.36f, cy - r * 0.18f))
        drawCircle(color = tint, radius = r * 0.14f, center = Offset(cx + r * 0.04f, cy - r * 0.42f))
        drawCircle(color = tint, radius = r * 0.14f, center = Offset(cx + r * 0.42f, cy - r * 0.10f))
        drawCircle(color = tint, radius = r * 0.18f, center = Offset(cx - r * 0.14f, cy + r * 0.34f))
    }
}

@Composable
fun StorageIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(stroke),
        )
        drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke * 0.9f)
        drawCircle(tint, radius = size.minDimension * 0.06f, center = Offset(w * 0.70f, h * 0.36f))
        drawCircle(tint, radius = size.minDimension * 0.06f, center = Offset(w * 0.70f, h * 0.64f))
    }
}

@Composable
fun BellIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        val bell = Path().apply {
            moveTo(w * 0.22f, h * 0.70f)
            lineTo(w * 0.78f, h * 0.70f)
            lineTo(w * 0.72f, h * 0.44f)
            quadraticTo(w * 0.72f, h * 0.20f, w * 0.50f, h * 0.20f)
            quadraticTo(w * 0.28f, h * 0.20f, w * 0.28f, h * 0.44f)
            close()
        }
        drawPath(bell, tint, style = Stroke(stroke, join = StrokeJoin.Round))
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.68f),
            size = Size(w * 0.20f, h * 0.16f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun WifiNodeIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.74f
        val stroke = size.minDimension * 0.09f
        drawCircle(tint, radius = size.minDimension * 0.08f, center = Offset(cx, cy))
        val r1 = size.minDimension * 0.24f
        drawArc(tint, -135f, 90f, false, Offset(cx - r1, cy - r1), Size(r1 * 2, r1 * 2), style = Stroke(stroke, cap = StrokeCap.Round))
        val r2 = size.minDimension * 0.42f
        drawArc(tint.copy(alpha = 0.72f), -135f, 90f, false, Offset(cx - r2, cy - r2), Size(r2 * 2, r2 * 2), style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

@Composable
fun ResetIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        val inset = size.minDimension * 0.18f
        drawArc(
            color = tint,
            startAngle = 45f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        val arrow = Path().apply {
            moveTo(size.width * 0.68f, size.height * 0.12f)
            lineTo(size.width * 0.84f, size.height * 0.28f)
            lineTo(size.width * 0.64f, size.height * 0.34f)
        }
        drawPath(arrow, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
