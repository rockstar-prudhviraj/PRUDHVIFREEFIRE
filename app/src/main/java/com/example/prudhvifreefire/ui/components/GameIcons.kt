package com.example.prudhvifreefire.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DionCrestIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.9f, h * 0.3f)
            lineTo(w * 0.8f, h * 0.78f)
            lineTo(w * 0.5f, h * 0.95f)
            lineTo(w * 0.2f, h * 0.78f)
            lineTo(w * 0.1f, h * 0.3f)
            close()
        }
        drawPath(path, color = color.copy(alpha = 0.25f))
        drawPath(path, color = color, style = Stroke(width = w * 0.1f))
        val inner = Path().apply {
            moveTo(w * 0.5f, h * 0.28f)
            lineTo(w * 0.68f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.72f)
            lineTo(w * 0.32f, h * 0.5f)
            close()
        }
        drawPath(inner, color = color)
    }
}

@Composable
fun GoldCoinIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.44f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = color, radius = r, center = c)
        drawCircle(
            color = Color(0xFF8D6E00),
            radius = r * 0.72f,
            center = c,
            style = Stroke(width = r * 0.16f)
        )
        drawCircle(color = Color(0xFFFFF8E1), radius = r * 0.22f, center = Offset(c.x - r * 0.18f, c.y - r * 0.18f))
    }
}

@Composable
fun DiamondGemIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.75f, h * 0.16f)
            lineTo(w * 0.94f, h * 0.42f)
            lineTo(w * 0.5f, h * 0.90f)
            lineTo(w * 0.06f, h * 0.42f)
            close()
        }
        drawPath(path, color = color)
        val facet = Path().apply {
            moveTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.5f, h * 0.42f)
            lineTo(w * 0.5f, h * 0.90f)
            lineTo(w * 0.06f, h * 0.42f)
            close()
        }
        drawPath(facet, color = Color.White.copy(alpha = 0.28f))
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset(w * 0.06f, h * 0.42f),
            end = Offset(w * 0.94f, h * 0.42f),
            strokeWidth = w * 0.06f
        )
    }
}

@Composable
fun CrosshairIcon(color: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val r = minOf(w, h) * 0.34f
        val stroke = w * 0.10f
        drawCircle(color = color, radius = r, center = c, style = Stroke(stroke))
        drawLine(color, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.3f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.5f, h * 0.95f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.05f, h * 0.5f), Offset(w * 0.3f, h * 0.5f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.7f, h * 0.5f), Offset(w * 0.95f, h * 0.5f), stroke, StrokeCap.Round)
        drawCircle(color = color, radius = stroke * 0.8f, center = c)
    }
}

@Composable
fun SettingsGearIcon(color: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val outer = w * 0.40f
        val stroke = w * 0.12f
        for (i in 0 until 8) {
            val angle = i * (Math.PI / 4.0)
            val sx = c.x + (outer * 0.72f * kotlin.math.cos(angle)).toFloat()
            val sy = c.y + (outer * 0.72f * kotlin.math.sin(angle)).toFloat()
            val ex = c.x + (outer * 1.05f * kotlin.math.cos(angle)).toFloat()
            val ey = c.y + (outer * 1.05f * kotlin.math.sin(angle)).toFloat()
            drawLine(color, Offset(sx, sy), Offset(ex, ey), strokeWidth = stroke * 1.15f, cap = StrokeCap.Round)
        }
        drawCircle(color = color, radius = outer * 0.65f, center = c, style = Stroke(stroke))
        drawCircle(color = color, radius = outer * 0.22f, center = c)
    }
}

@Composable
fun ShieldBadgeIcon(color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.80f, h * 0.68f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.20f, h * 0.68f)
            lineTo(w * 0.12f, h * 0.24f)
            close()
        }
        drawPath(path, color = color.copy(alpha = 0.25f))
        drawPath(path, color = color, style = Stroke(width = w * 0.09f))
    }
}

@Composable
fun MusicNoteIcon(color: Color, muted: Boolean = false, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.10f
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.30f, h * 0.72f))
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.72f, h * 0.64f))
        drawLine(color, Offset(w * 0.42f, h * 0.72f), Offset(w * 0.42f, h * 0.22f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.84f, h * 0.64f), Offset(w * 0.84f, h * 0.15f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.22f), Offset(w * 0.84f, h * 0.15f), stroke * 1.2f, StrokeCap.Round)
        if (muted) {
            drawLine(Color(0xFFFF3D57), Offset(w * 0.14f, h * 0.14f), Offset(w * 0.88f, h * 0.88f), stroke * 1.2f, StrokeCap.Round)
        }
    }
}

@Composable
fun BackArrowIcon(color: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = w * 0.12f
        drawLine(color, Offset(w * 0.68f, h * 0.2f), Offset(w * 0.28f, h * 0.5f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.28f, h * 0.5f), Offset(w * 0.68f, h * 0.8f), s, StrokeCap.Round)
    }
}

@Composable
fun NavActionIcon(kind: String, color: Color, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = w * 0.10f
        when (kind) {
            "modes" -> {
                drawRoundRect(color, Offset(w * 0.12f, h * 0.12f), Size(w * 0.32f, h * 0.32f), CornerRadius(3f))
                drawRoundRect(color, Offset(w * 0.56f, h * 0.12f), Size(w * 0.32f, h * 0.32f), CornerRadius(3f))
                drawRoundRect(color, Offset(w * 0.12f, h * 0.56f), Size(w * 0.32f, h * 0.32f), CornerRadius(3f))
                drawRoundRect(color.copy(alpha = 0.55f), Offset(w * 0.56f, h * 0.56f), Size(w * 0.32f, h * 0.32f), CornerRadius(3f))
            }
            "loadout" -> {
                drawLine(color, Offset(w * 0.15f, h * 0.65f), Offset(w * 0.85f, h * 0.35f), s * 1.4f, StrokeCap.Round)
                drawRoundRect(color, Offset(w * 0.25f, h * 0.45f), Size(w * 0.22f, h * 0.30f), CornerRadius(2f))
                drawCircle(color, radius = w * 0.1f, center = Offset(w * 0.80f, h * 0.37f))
            }
            "store" -> {
                drawRoundRect(color, Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.54f), CornerRadius(4f), style = Stroke(s))
                drawArc(color, 180f, 180f, false, Offset(w * 0.30f, h * 0.12f), Size(w * 0.40f, h * 0.36f), style = Stroke(s))
            }
            "royale" -> {
                drawCircle(color, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(s))
                drawLine(color, Offset(w * 0.5f, h * 0.1f), Offset(w * 0.5f, h * 0.9f), s * 0.8f)
                drawLine(color, Offset(w * 0.1f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), s * 0.8f)
                drawCircle(color, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f))
            }
            else -> {
                drawCircle(color, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
    }
}
