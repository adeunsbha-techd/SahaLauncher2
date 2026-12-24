package com.saha.launcher.features

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun BlackholeBackground(
    isGameRunning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "blackhole")
    val angle by if (!isGameRunning) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Canvas(modifier = modifier.fillMaxSize().background(Color.Black)) {
        val center = Offset(size.width * 0.45f, size.height * 0.5f)
        val maxRadius = size.minDimension * 0.65f

        rotate(degrees = angle, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0x00000000),
                        Color(0xFF3A0CA3),
                        Color(0xFF7209B7),
                        Color(0xFFF72585),
                        Color(0xFFFF9E00),
                        Color(0xFF3A0CA3),
                        Color(0x00000000)
                    ),
                    center = center
                ),
                radius = maxRadius,
                center = center,
                alpha = 0.45f
            )
        }

        rotate(degrees = -angle * 1.5f, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black,
                        Color.Black,
                        Color(0xFFFFFFFF),
                        Color(0xFFFF6D00),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 0.55f
                ),
                radius = maxRadius * 0.55f,
                center = center
            )
        }

        drawCircle(
            color = Color.Black,
            radius = maxRadius * 0.28f,
            center = center
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Skin3DViewer(
    username: String = "Steve",
    modifier: Modifier = Modifier
) {
    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body { margin: 0; overflow: hidden; background: transparent; display: flex; justify-content: center; align-items: center; height: 100vh; }
                canvas { width: 100% !important; height: 100% !important; }
            </style>
            <script src="https://cdn.jsdelivr.net/npm/skinview3d@3.0.1/bundles/skinview3d.bundle.js"></script>
        </head>
        <body>
            <canvas id="skin_container"></canvas>
            <script>
                let skinViewer = new skinview3d.SkinViewer({
                    canvas: document.getElementById("skin_container"),
                    width: 240,
                    height: 320,
                    skin: "https://mc-heads.net/skin/$username"
                });
                skinViewer.autoRotate = true;
                skinViewer.autoRotateSpeed = 0.8;
                skinViewer.animation = new skinview3d.WalkingAnimation();
                skinViewer.animation.speed = 0.6;
            </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            }
        },
        modifier = modifier.width(220.dp).fillMaxHeight()
    )
}
