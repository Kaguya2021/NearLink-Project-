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
fun SearchIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        val radius = size.minDimension * 0.30f
        val center = Offset(size.width * 0.44f, size.height * 0.44f)
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = tint,
            start = Offset(center.x + radius * 0.72f, center.y + radius * 0.72f),
            end = Offset(size.width * 0.84f, size.height * 0.84f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CloseIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        drawLine(
            color = tint,
            start = Offset(size.width * 0.24f, size.height * 0.24f),
            end = Offset(size.width * 0.76f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.76f, size.height * 0.24f),
            end = Offset(size.width * 0.24f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun MoreVerticalIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.085f
        val cx = size.width / 2f
        drawCircle(color = tint, radius = r, center = Offset(cx, size.height * 0.22f))
        drawCircle(color = tint, radius = r, center = Offset(cx, size.height * 0.50f))
        drawCircle(color = tint, radius = r, center = Offset(cx, size.height * 0.78f))
    }
}

@Composable
fun ChatTabIcon(
    tint: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f
        val bubblePath = Path().apply {
            moveTo(w * 0.24f, h * 0.18f)
            lineTo(w * 0.76f, h * 0.18f)
            quadraticTo(w * 0.88f, h * 0.18f, w * 0.88f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.60f)
            quadraticTo(w * 0.88f, h * 0.72f, w * 0.76f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.72f)
            lineTo(w * 0.22f, h * 0.86f)
            lineTo(w * 0.25f, h * 0.72f)
            lineTo(w * 0.24f, h * 0.72f)
            quadraticTo(w * 0.12f, h * 0.72f, w * 0.12f, h * 0.60f)
            lineTo(w * 0.12f, h * 0.30f)
            quadraticTo(w * 0.12f, h * 0.18f, w * 0.24f, h * 0.18f)
            close()
        }
        if (filled) {
            drawPath(path = bubblePath, color = tint)
        } else {
            drawPath(
                path = bubblePath,
                color = tint,
                style = Stroke(width = stroke, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
fun PeopleTabIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.085f

        // Основной силуэт
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.15f,
            center = Offset(w * 0.40f, h * 0.33f),
            style = Stroke(width = stroke),
        )
        val arcPath = Path().apply {
            moveTo(w * 0.14f, h * 0.80f)
            quadraticTo(w * 0.16f, h * 0.56f, w * 0.40f, h * 0.56f)
            quadraticTo(w * 0.64f, h * 0.56f, w * 0.66f, h * 0.80f)
        }
        drawPath(arcPath, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round))

        // Второй силуэт справа
        drawCircle(
            color = tint.copy(alpha = 0.78f),
            radius = size.minDimension * 0.11f,
            center = Offset(w * 0.71f, h * 0.38f),
            style = Stroke(width = stroke * 0.88f),
        )
        val arc2 = Path().apply {
            moveTo(w * 0.68f, h * 0.59f)
            quadraticTo(w * 0.84f, h * 0.60f, w * 0.87f, h * 0.78f)
        }
        drawPath(arc2, color = tint.copy(alpha = 0.78f), style = Stroke(width = stroke * 0.88f, cap = StrokeCap.Round))
    }
}

@Composable
fun TransferTabIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.09f

        // Верхняя стрелка вправо
        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.36f),
            end = Offset(w * 0.80f, h * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        val topHead = Path().apply {
            moveTo(w * 0.63f, h * 0.20f)
            lineTo(w * 0.82f, h * 0.36f)
            lineTo(w * 0.63f, h * 0.52f)
        }
        drawPath(topHead, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Нижняя стрелка влево
        drawLine(
            color = tint.copy(alpha = 0.85f),
            start = Offset(w * 0.82f, h * 0.66f),
            end = Offset(w * 0.20f, h * 0.66f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        val bottomHead = Path().apply {
            moveTo(w * 0.37f, h * 0.50f)
            lineTo(w * 0.18f, h * 0.66f)
            lineTo(w * 0.37f, h * 0.82f)
        }
        drawPath(bottomHead, color = tint.copy(alpha = 0.85f), style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SettingsTabIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = size.minDimension * 0.085f
        // Три горизонтальных ползунка — минималистичная современная иконка настроек
        val rows = listOf(0.28f to 0.38f, 0.50f to 0.68f, 0.72f to 0.44f)
        rows.forEach { (yFrac, knobXFrac) ->
            val y = size.height * yFrac
            val knobX = size.width * knobXFrac
            val r = size.minDimension * 0.095f
            drawLine(
                color = tint.copy(alpha = 0.8f),
                start = Offset(size.width * 0.16f, y),
                end = Offset(knobX - r, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint.copy(alpha = 0.8f),
                start = Offset(knobX + r, y),
                end = Offset(size.width * 0.84f, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = tint,
                radius = r,
                center = Offset(knobX, y),
                style = Stroke(width = stroke),
            )
        }
    }
}

@Composable
fun PlusIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.105f
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawLine(
            color = tint,
            start = Offset(cx, size.height * 0.20f),
            end = Offset(cx, size.height * 0.80f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.20f, cy),
            end = Offset(size.width * 0.80f, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun GroupBadgeIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = tint, radius = size.minDimension * 0.16f, center = Offset(w * 0.36f, h * 0.36f))
        drawCircle(color = tint.copy(alpha = 0.8f), radius = size.minDimension * 0.13f, center = Offset(w * 0.70f, h * 0.40f))
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.58f),
            size = Size(w * 0.44f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.78f),
            topLeft = Offset(w * 0.52f, h * 0.60f),
            size = Size(w * 0.36f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        )
    }
}

@Composable
fun CheckIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.20f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.74f)
            lineTo(size.width * 0.82f, size.height * 0.28f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = size.minDimension * 0.13f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}
