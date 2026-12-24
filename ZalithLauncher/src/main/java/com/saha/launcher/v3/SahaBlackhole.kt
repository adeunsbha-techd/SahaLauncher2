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

    if (android.os.Build.VERSION.SDK_INT >= 33) {
        SahaShaderHole(isPaused, modifier)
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

private const val HOLE_AGSL = """
uniform float2 res;
uniform float time;
uniform float power;

float hash(float2 p) { return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453); }
float noise(float2 p) {
    float2 i = floor(p); float2 f = fract(p); f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + float2(1.0, 0.0)), f.x),
               mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), f.x), f.y);
}
float3 gas(float r, float a) {
    float swirl = a + time * 1.4 / (r + 0.15) ;
    float2 q = float2(cos(swirl), sin(swirl)) * 3.0 + r * 11.0;
    float n = noise(q) * 0.65 + noise(q * 2.7) * 0.35;
    float edge = smoothstep(0.23, 0.31, r) * (1.0 - smoothstep(0.55, 1.05, r));
    float heat = clamp(1.0 - (r - 0.25) * 1.6, 0.0, 1.0);
    float3 c = mix(float3(0.85, 0.22, 0.03), float3(1.0, 0.93, 0.78), heat * heat);
    return c * edge * (0.25 + 1.5 * n * n);
}
half4 main(float2 xy) {
    float2 p = (xy - 0.5 * res) / min(res.x, res.y);
    float t = -0.12;
    p = float2(cos(t) * p.x - sin(t) * p.y, sin(t) * p.x + cos(t) * p.y);
    float d = length(p);

    float2 s = (p + p * 0.035 / (d * d + 0.02)) * 90.0;
    float star = step(0.985, hash(floor(s))) * smoothstep(0.35, 0.0, length(fract(s) - 0.5));
    float3 col = float3(star * hash(floor(s) + 7.0));

    float2 h = float2(p.x, p.y * (p.y < 0.0 ? 1.0 : 1.75));
    float hr = length(h);
    col += gas(0.25 + (hr - 0.215) * 2.6, atan(h.y, h.x)) * (p.y < 0.0 ? 1.0 : 0.55);

    col *= smoothstep(0.185, 0.2, d);
    col += float3(1.0, 0.8, 0.55) * exp(-abs(d - 0.205) * 130.0);

    float2 k = float2(p.x, p.y * 6.5);
    float front = smoothstep(-0.015, 0.015, p.y);
    float kr = length(k);
    float3 disk = gas(kr, atan(k.y, k.x)) * (kr > 0.0 ? 1.0 : 0.0);
    col += disk * max(front, smoothstep(0.195, 0.215, d));

    col *= 1.0 - 0.45 * clamp(p.x * 1.6, -1.0, 1.0);
    col = 1.0 - exp(-col * 1.5 * power);
    return half4(half3(col), 1.0);
}
"""

@androidx.annotation.RequiresApi(33)
@Composable
private fun SahaShaderHole(isPaused: Boolean, modifier: Modifier) {
    val shader = remember { android.graphics.RuntimeShader(HOLE_AGSL) }
    val brush = remember { androidx.compose.ui.graphics.ShaderBrush(shader) }
    var time by remember { mutableStateOf(0f) }
    LaunchedEffect(isPaused) {
        var last = withFrameNanos { it }
        while (!isPaused) {
            withFrameNanos { now ->
                time = (time + (now - last) / 1_000_000_000f) % 600f
                last = now
            }
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        shader.setFloatUniform("res", size.width, size.height)
        shader.setFloatUniform("time", time)
        shader.setFloatUniform("power", SahaUiConfig.blackholeIntensity.coerceIn(0.4f, 1.2f))
        drawRect(brush)
    }
}
