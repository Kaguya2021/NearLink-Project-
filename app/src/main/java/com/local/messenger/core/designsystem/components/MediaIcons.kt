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
fun PhotoIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.18f),
            size = Size(w * 0.76f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.085f,
            center = Offset(w * 0.34f, h * 0.40f),
        )
        val mountain = Path().apply {
            moveTo(w * 0.18f, h * 0.74f)
            lineTo(w * 0.44f, h * 0.50f)
            lineTo(w * 0.60f, h * 0.64f)
            lineTo(w * 0.72f, h * 0.52f)
            lineTo(w * 0.84f, h * 0.74f)
        }
        drawPath(mountain, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun VideoIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = stroke),
        )
        val lens = Path().apply {
            moveTo(w * 0.66f, h * 0.40f)
            lineTo(w * 0.90f, h * 0.28f)
            lineTo(w * 0.90f, h * 0.72f)
            lineTo(w * 0.66f, h * 0.60f)
            close()
        }
        drawPath(lens, tint, style = Stroke(stroke, join = StrokeJoin.Round))
    }
}

@Composable
fun DocumentIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        val doc = Path().apply {
            moveTo(w * 0.22f, h * 0.12f)
            lineTo(w * 0.62f, h * 0.12f)
            lineTo(w * 0.80f, h * 0.30f)
            lineTo(w * 0.80f, h * 0.88f)
            lineTo(w * 0.22f, h * 0.88f)
            close()
        }
        drawPath(doc, tint, style = Stroke(stroke, join = StrokeJoin.Round))
        drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.34f, h * 0.50f), Offset(w * 0.68f, h * 0.50f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.34f, h * 0.66f), Offset(w * 0.62f, h * 0.66f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
    }
}

@Composable
fun PlayIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.18f)
            lineTo(size.width * 0.84f, size.height * 0.50f)
            lineTo(size.width * 0.28f, size.height * 0.82f)
            close()
        }
        drawPath(path, tint)
    }
}

@Composable
fun PauseIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barW = size.width * 0.22f
        val barH = size.height * 0.64f
        val top = size.height * 0.18f
        drawRoundRect(tint, Offset(size.width * 0.20f, top), Size(barW, barH), CornerRadius(4f, 4f))
        drawRoundRect(tint, Offset(size.width * 0.58f, top), Size(barW, barH), CornerRadius(4f, 4f))
    }
}

@Composable
fun DownloadIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.095f
        drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.64f), strokeWidth = stroke, cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.30f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.70f, h * 0.46f)
        }
        drawPath(arrow, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.80f, h * 0.82f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun RetryIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        val inset = size.minDimension * 0.18f
        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        val head = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.14f)
            lineTo(size.width * 0.78f, size.height * 0.26f)
            lineTo(size.width * 0.60f, size.height * 0.36f)
        }
        drawPath(head, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
