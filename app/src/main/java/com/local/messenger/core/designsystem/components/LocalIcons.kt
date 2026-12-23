package com.local.messenger.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun BroadcastIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = size.minDimension * 0.085f

        drawCircle(
            color = tint,
            radius = size.minDimension * 0.11f,
            center = Offset(cx, cy),
        )

        val inner = size.minDimension * 0.26f
        drawArc(
            color = tint.copy(alpha = 0.9f),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - inner, cy - inner),
            size = Size(inner * 2, inner * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = tint.copy(alpha = 0.9f),
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - inner, cy - inner),
            size = Size(inner * 2, inner * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        val outer = size.minDimension * 0.42f
        drawArc(
            color = tint.copy(alpha = 0.55f),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - outer, cy - outer),
            size = Size(outer * 2, outer * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = tint.copy(alpha = 0.55f),
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - outer, cy - outer),
            size = Size(outer * 2, outer * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun PeersIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f

        val topNode = Offset(w * 0.5f, h * 0.24f)
        val leftNode = Offset(w * 0.22f, h * 0.72f)
        val rightNode = Offset(w * 0.78f, h * 0.72f)

        drawLine(
            color = tint.copy(alpha = 0.52f),
            start = topNode,
            end = leftNode,
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint.copy(alpha = 0.52f),
            start = topNode,
            end = rightNode,
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint.copy(alpha = 0.42f),
            start = leftNode,
            end = rightNode,
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round,
        )

        drawCircle(color = tint, radius = size.minDimension * 0.13f, center = topNode)
        drawCircle(color = tint.copy(alpha = 0.85f), radius = size.minDimension * 0.11f, center = leftNode)
        drawCircle(color = tint.copy(alpha = 0.85f), radius = size.minDimension * 0.11f, center = rightNode)
    }
}

@Composable
fun ChevronRightIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.20f)
            lineTo(size.width * 0.68f, size.height * 0.50f)
            lineTo(size.width * 0.34f, size.height * 0.80f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = size.minDimension * 0.11f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
fun ArrowBackIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        val path = Path().apply {
            moveTo(size.width * 0.56f, size.height * 0.22f)
            lineTo(size.width * 0.26f, size.height * 0.50f)
            lineTo(size.width * 0.56f, size.height * 0.78f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.28f, size.height * 0.50f),
            end = Offset(size.width * 0.80f, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
