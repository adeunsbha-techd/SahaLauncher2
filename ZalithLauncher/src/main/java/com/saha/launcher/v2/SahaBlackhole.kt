package com.saha.launcher.v2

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

@Composable
fun SahaBlackholeBackground(
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "saha_bh")
    val angle by if (!isPaused) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bh_rot"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF030305))) {
        val center = Offset(size.width * 0.52f, size.height * 0.5f)
        val r = size.minDimension * 0.62f

        // Outer Accretion Disk (Crimson - Violet - White)
        rotate(degrees = angle, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF1A0033),
                        Color(0xFFB5179E),
                        Color(0xFFFF0055),
                        Color(0xFFFF9E00),
                        Color(0xFF3A0CA3),
                        Color.Transparent
                    ),
                    center = center
                ),
                radius = r,
                center = center,
                alpha = 0.55f
            )
        }

        // Photon Ring
        rotate(degrees = -angle * 1.4f, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black,
                        Color.Black,
                        Color(0xFFFFFFFF),
                        Color(0xFFFF2A5F),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r * 0.52f
                ),
                radius = r * 0.52f,
                center = center
            )
        }

        // Event Horizon Core
        drawCircle(
            color = Color.Black,
            radius = r * 0.27f,
            center = center
        )
    }
}
