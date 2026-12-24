package com.saha.launcher.v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Brand Badge Kiri Atas (Anti-Slop Minimalist)
        Surface(
            modifier = Modifier.align(Alignment.TopStart),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xCC08080C),
            border = BorderStroke(1.dp, Color(0x33FFFFFF))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "S",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
                Text(
                    "SAHALAUNCHER",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )
            }
        }

        // 3D Skin Viewer di Kanan
        if (showSkin) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(155.dp)
                    .height(225.dp)
            ) {
                Skin3DViewer(username = "SahaWeKepo")
            }
        }

        // Precision Control Dock (Kanan Atas)
        Surface(
            modifier = Modifier.align(Alignment.TopEnd),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xCC08080C),
            border = BorderStroke(1.dp, Color(0x28FFFFFF))
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill("FPS BOOSTER", active = SahaBoosterState.masterBoostEnabled) { showBooster = true }
                HudPill(
                    if (SahaRecorderState.isRecording) "REC ●" else "REC",
                    active = SahaRecorderState.isRecording
                ) { showRecorder = true }
                HudPill(if (showSkin) "3D" else "3D OFF", active = showSkin) { showSkin = !showSkin }
                HudPill("CRASH", active = false) {
                    val logFile = File(context.getExternalFilesDir(null), "latestlog.txt")
                    crashReport = SahaCrashAnalyzer.analyzeLog(logFile)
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
            title = { Text("Crash Analyzer: ${report.title}", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Penyebab:
${report.reason}", color = Color.White, fontSize = 13.sp)
                    Text("Solusi:
${report.solution}", color = Color(0xFF80CBC4), fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { crashReport = null }) { Text("Oke") }
            }
        )
    }
}

@Composable
private fun HudPill(text: String, active: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        modifier = Modifier.height(28.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color(0xFFFF1744) else Color(0xFF181822)
        )
    ) {
        Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}
