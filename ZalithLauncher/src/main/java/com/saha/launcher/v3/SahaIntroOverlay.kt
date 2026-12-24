package com.saha.launcher.v3

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

@Composable
fun SahaSplashAndDiscordHost(
    logoResId: Int,
    soundResId: Int? = null
) {
    var showSplash by remember { mutableStateOf(true) }
    var showDiscord by remember { mutableStateOf(false) }

    if (showSplash) {
        SahaFullscreenSplash(
            logoResId = logoResId,
            soundResId = soundResId,
            onFinished = {
                showSplash = false
                showDiscord = true
            }
        )
    }

    if (showDiscord) {
        SahaDiscordDialogV3(onDismiss = { showDiscord = false })
    }
}

@Composable
private fun SahaFullscreenSplash(
    logoResId: Int,
    soundResId: Int?,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(650),
        label = "saha_splash_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.82f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "saha_splash_scale"
    )

    LaunchedEffect(Unit) {
        visible = true
        var mp: MediaPlayer? = null
        if (soundResId != null && soundResId != 0) {
            try {
                mp = MediaPlayer.create(context, soundResId)
                mp?.start()
            } catch (_: Exception) {}
        }
        delay(2000)
        mp?.release()
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(999f)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha)
                .scale(scale)
        ) {
            Image(
                painter = painterResource(id = logoResId),
                contentDescription = "SahaLauncher",
                modifier = Modifier.size(116.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "SAHALAUNCHER",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "PRECISION BOOST ENGINE",
                color = Color(0xFFFF1744),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
        }
    }
}

@Composable
fun SahaDiscordDialogV3(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val discordUrl = "https://discord.gg/6ANsUMJyaa"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFA09090F),
        shape = RoundedCornerShape(18.dp),
        title = {
            Column {
                Text(
                    text = "SAHALAUNCHER COMMUNITY",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Official Discord Server",
                    color = Color(0xFF5865F2),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Text(
                text = "Gabung ke Discord resmi SahaLauncher buat update APK terbaru, config FPS boost, modpack ringan, dan lapor bug.",
                color = Color(0xFFCCCCCC),
                fontSize = 13.sp
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(discordUrl))
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5865F2)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("JOIN DISCORD", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Nanti", color = Color(0xFFAAAAAA), fontSize = 12.sp)
            }
        }
    )
}
