package com.saha.launcher.v3

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SahaBlackholeBackground(
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!SahaUiConfig.showBlackhole) {
        Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF040407))) {}
        return
    }

    val accent = SahaUiConfig.accent
    val intensity = SahaUiConfig.blackholeIntensity
    val infiniteTransition = rememberInfiniteTransition(label = "saha_bh_v3")

    val angle by if (!isPaused) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(15000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bh_rot"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val pulse by if (!isPaused) {
        infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bh_pulse"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    val stars = remember {
        List(42) { i ->
            val fx = ((i * 73 + 19) % 100) / 100f
            val fy = ((i * 41 + 37) % 100) / 100f
            val r = 1.2f + (i % 3) * 0.9f
            Triple(fx, fy, r)
        }
    }

    Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF020204))) {
        val center = Offset(size.width * 0.50f, size.height * 0.48f)
        val baseRadius = size.minDimension * 0.64f * pulse

        stars.forEachIndexed { idx, (fx, fy, sr) ->
            val a = (0.25f + (idx % 5) * 0.12f) * intensity
            drawCircle(
                color = Color.White.copy(alpha = a.coerceIn(0.1f, 0.85f)),
                radius = sr,
                center = Offset(size.width * fx, size.height * fy)
            )
        }

        rotate(degrees = angle, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        accent.secondary.copy(alpha = 0.45f * intensity),
                        accent.primary.copy(alpha = 0.85f * intensity),
                        Color(0xFFFFB300).copy(alpha = 0.70f * intensity),
                        accent.primary.copy(alpha = 0.55f * intensity),
                        Color.Transparent
                    ),
                    center = center
                ),
                radius = baseRadius,
                center = center,
                alpha = 0.65f
            )
        }

        rotate(degrees = -angle * 1.6f, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.75f * intensity),
                        accent.primary.copy(alpha = 0.9f * intensity),
                        Color.Transparent,
                        accent.secondary.copy(alpha = 0.6f * intensity),
                        Color.Transparent
                    ),
                    center = center
                ),
                radius = baseRadius * 0.72f,
                center = center,
                alpha = 0.50f
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black,
                    Color.Black,
                    Color.White.copy(alpha = 0.95f * intensity),
                    accent.primary.copy(alpha = 0.85f * intensity),
                    Color.Transparent
                ),
                center = center,
                radius = baseRadius * 0.54f
            ),
            radius = baseRadius * 0.54f,
            center = center
        )

        for (i in 0 until 8) {
            val rad = Math.toRadians((angle * 1.8 + i * 45.0))
            val dist = baseRadius * (0.42f + (i % 3) * 0.11f)
            val px = center.x + (cos(rad) * dist).toFloat()
            val py = center.y + (sin(rad) * dist).toFloat()
            drawCircle(
                color = if (i % 2 == 0) Color.White else accent.primary,
                radius = 2.6f,
                center = Offset(px, py),
                alpha = 0.75f * intensity
            )
        }

        drawCircle(
            color = Color.Black,
            radius = baseRadius * 0.27f,
            center = center
        )
    }
}
