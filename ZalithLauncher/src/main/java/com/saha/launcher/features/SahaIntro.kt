package com.saha.launcher.features

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SahaSplashScreen(
    logoResId: Int,
    soundResId: Int? = null,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var startAnim by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        var mp: MediaPlayer? = null
        if (soundResId != null && soundResId != 0) {
            try {
                mp = MediaPlayer.create(context, soundResId)
                mp?.start()
            } catch (_: Exception) {}
        }
        delay(2200)
        mp?.release()
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)
        ) {
            Image(
                painter = painterResource(id = logoResId),
                contentDescription = "SahaLauncher Logo",
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "SAHALAUNCHER",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            Text(
                text = "ULTRA BOOST EDITION",
                color = Color(0xFF888888),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun SahaDiscordPromoDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val discordUrl = "https://discord.gg/6ANsUMJyaa"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E0E12),
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Join Komunitas SahaLauncher!",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Text(
                text = "Gabung ke server Discord resmi kami buat dapetin update terbaru, config FPS boost, modpack ringan, dan lapor bug.",
                color = Color(0xFFCCCCCC),
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(discordUrl))
                    context.startActivity(intent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5865F2))
            ) {
                Text("Join Discord", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Nanti Saja", color = Color(0xFF888888))
            }
        }
    )
}
