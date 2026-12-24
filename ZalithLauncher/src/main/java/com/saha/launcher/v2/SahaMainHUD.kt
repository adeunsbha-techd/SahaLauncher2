package com.saha.launcher.v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saha.launcher.features.SahaCrashAnalyzer
import com.saha.launcher.features.Skin3DViewer
import java.io.File

@Composable
fun SahaPrecisionHUD() {
    val context = LocalContext.current
    var showSkin by remember { mutableStateOf(true) }
    var showBooster by remember { mutableStateOf(false) }
    var showRecorder by remember { mutableStateOf(false) }
    var crashReport by remember { mutableStateOf<SahaCrashAnalyzer.CrashReport?>(null) }

    Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        // 1. Floating Brand Header (Kiri Atas - Gaya Crimson/AMOLED)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xE608080C), Color(0xCC1A050D))
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(1.dp, Color(0x44FF1744), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Color.White, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
            Column {
                Text(
                    text = "SAHALAUNCHER",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = if (SahaBoosterState.masterBoostEnabled) "ULTRA BOOST ACTIVE • VULKAN" else "STANDARD MODE",
                    color = if (SahaBoosterState.masterBoostEnabled) Color(0xFFFF4081) else Color(0xFF888894),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // 2. Vertical Precision Dock (Kanan Atas - Ganti gaya tombol standar)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .background(Color(0xD907070B), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SahaDockButton("FPS BOOSTER", active = SahaBoosterState.masterBoostEnabled) { showBooster = true }
                SahaDockButton(
                    if (SahaRecorderState.isRecording) "REC ●" else "REC",
                    active = SahaRecorderState.isRecording
                ) { showRecorder = true }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SahaDockButton(if (showSkin) "3D SKIN: ON" else "3D SKIN: OFF", active = showSkin) { showSkin = !showSkin }
                SahaDockButton("CRASH LOG", active = false) {
                    val logFile = File(context.getExternalFilesDir(null), "latestlog.txt")
                    crashReport = SahaCrashAnalyzer.analyzeLog(logFile)
                }
            }
        }

        // 3. 3D Skin Showcase Card (Kanan Bawah - Transparan Glassmorphism)
        if (showSkin) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 8.dp)
                    .width(155.dp)
                    .height(215.dp)
                    .background(Color(0x6606060A), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Skin3DViewer(username = "SahaWeKepo")
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("3D PREVIEW", color = Color(0xFFCCCCCC), fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
        }
    }

    if (showBooster) SahaFpsBoosterDialog(onDismiss = { showBooster = false })
    if (showRecorder) SahaRecorderDialog(onDismiss = { showRecorder = false })

    crashReport?.let { report ->
        AlertDialog(
            onDismissRequest = { crashReport = null },
            containerColor = Color(0xFF140A0E),
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Crash Analyzer: ${report.title}",
                    color = Color(0xFFFF5252),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Penyebab: ${report.reason}", color = Color.White, fontSize = 13.sp)
                    Text(text = "Solusi: ${report.solution}", color = Color(0xFF80CBC4), fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { crashReport = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744))
                ) {
                    Text("Oke", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun SahaDockButton(text: String, active: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        modifier = Modifier.height(28.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color(0xFFFF1744) else Color(0xFF171720)
        )
    ) {
        Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}
