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
fun SendIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.18f)
            lineTo(w * 0.88f, h * 0.50f)
            lineTo(w * 0.14f, h * 0.82f)
            lineTo(w * 0.28f, h * 0.50f)
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@Composable
fun AttachIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.28f)
            lineTo(w * 0.32f, h * 0.58f)
            cubicTo(w * 0.20f, h * 0.70f, w * 0.36f, h * 0.86f, w * 0.48f, h * 0.74f)
            lineTo(w * 0.76f, h * 0.46f)
            cubicTo(w * 0.90f, h * 0.32f, w * 0.70f, h * 0.12f, w * 0.56f, h * 0.26f)
            lineTo(w * 0.26f, h * 0.56f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun EmojiFaceIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        val stroke = size.minDimension * 0.08f
        drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = Stroke(width = stroke))
        drawCircle(color = tint, radius = r * 0.13f, center = Offset(cx - r * 0.32f, cy - r * 0.16f))
        drawCircle(color = tint, radius = r * 0.13f, center = Offset(cx + r * 0.32f, cy - r * 0.16f))
        drawArc(
            color = tint,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.46f, cy - r * 0.28f),
            size = Size(r * 0.92f, r * 0.82f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun InfoIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        val stroke = size.minDimension * 0.085f
        drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = Stroke(width = stroke))
        drawCircle(color = tint, radius = r * 0.12f, center = Offset(cx, cy - r * 0.40f))
        drawLine(
            color = tint,
            start = Offset(cx, cy - r * 0.08f),
            end = Offset(cx, cy + r * 0.46f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CheckSingleIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.54f)
            lineTo(size.width * 0.42f, size.height * 0.78f)
            lineTo(size.width * 0.84f, size.height * 0.24f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = size.minDimension * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun CheckDoubleIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.11f
        val p1 = Path().apply {
            moveTo(size.width * 0.06f, size.height * 0.54f)
            lineTo(size.width * 0.28f, size.height * 0.78f)
            lineTo(size.width * 0.66f, size.height * 0.26f)
        }
        val p2 = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.54f)
            lineTo(size.width * 0.56f, size.height * 0.78f)
            lineTo(size.width * 0.94f, size.height * 0.26f)
        }
        drawPath(p1, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(p2, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ReplyIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.09f
        val head = Path().apply {
            moveTo(w * 0.38f, h * 0.24f)
            lineTo(w * 0.16f, h * 0.44f)
            lineTo(w * 0.38f, h * 0.64f)
        }
        val tail = Path().apply {
            moveTo(w * 0.18f, h * 0.44f)
            lineTo(w * 0.56f, h * 0.44f)
            quadraticTo(w * 0.84f, h * 0.44f, w * 0.84f, h * 0.78f)
        }
        drawPath(head, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(tail, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CopyIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.28f),
            size = Size(w * 0.48f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = stroke),
        )
        val back = Path().apply {
            moveTo(w * 0.36f, h * 0.22f)
            lineTo(w * 0.36f, h * 0.16f)
            lineTo(w * 0.80f, h * 0.16f)
            lineTo(w * 0.80f, h * 0.68f)
            lineTo(w * 0.72f, h * 0.68f)
        }
        drawPath(back, tint.copy(alpha = 0.78f), style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun DeleteIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.38f, h * 0.18f), Offset(w * 0.62f, h * 0.18f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.26f, h * 0.32f),
            size = Size(w * 0.48f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
fun ArrowDownIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.36f)
            lineTo(size.width * 0.50f, size.height * 0.66f)
            lineTo(size.width * 0.78f, size.height * 0.36f)
        }
        drawPath(path, tint, style = Stroke(size.minDimension * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
