package com.saha.launcher.v3

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.zIndex
import com.saha.launcher.features.SahaCrashAnalyzer
import java.io.File

@Composable
fun SahaPrecisionHUD() {
    val context = LocalContext.current
    val accent = SahaUiConfig.accent
    var showBooster by remember { mutableStateOf(false) }
    var showRecorder by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var crashReport by remember { mutableStateOf<SahaCrashAnalyzer.CrashReport?>(null) }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(84.dp)
            .background(Color(0xF2030306))
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Image(painterResource(com.movtery.zalithlauncher.R.drawable.img_launcher), "SahaLauncher", Modifier.size(46.dp))
        SahaRailItem("Boost", SahaBoosterState.masterBoostEnabled, accent.primary) { showBooster = true }
        SahaRailItem("Rekam", SahaRecorderState.isRecording, Color(0xFFFF1744)) { showRecorder = true }
        SahaRailItem("Cek log", false, accent.primary) {
            crashReport = SahaCrashAnalyzer.analyzeLog(File(context.getExternalFilesDir(null), "latestlog.txt"))
        }
        SahaRailItem("Tema", false, accent.primary) { showThemeDialog = true }
        SahaRailItem("Discord", false, accent.primary) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/6ANsUMJyaa")))
            } catch (_: Exception) {}
        }
    }

    if (showBooster) SahaFpsBoosterDialog(onDismiss = { showBooster = false })
    if (showRecorder) SahaRecorderDialog(onDismiss = { showRecorder = false })

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = Color(0xF509090F),
            shape = RoundedCornerShape(16.dp),
            title = {
                Text("SAHALAUNCHER STYLE", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SahaAccentPreset.entries.forEach { preset ->
                            Button(
                                onClick = { SahaUiConfig.accent = preset },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (SahaUiConfig.accent == preset) preset.primary else Color(0xFF1A1A24)
                                )
                            ) {
                                Text(
                                    text = preset.label,
                                    color = if (SahaUiConfig.accent == preset && preset == SahaAccentPreset.MONO) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Animasi Blackhole HD", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = SahaUiConfig.showBlackhole,
                            onCheckedChange = { SahaUiConfig.showBlackhole = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showThemeDialog = false }) { Text("Selesai") }
            }
        )
    }

    crashReport?.let { report ->
        AlertDialog(
            onDismissRequest = { crashReport = null },
            containerColor = Color(0xF714090E),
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
                    Text("Mengerti", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun SahaRailItem(label: String, active: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (active) color.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (active) Box(Modifier.align(Alignment.CenterEnd).width(3.dp).height(28.dp).background(color))
        Text(label, color = if (active) color else Color(0xFFD8D4CE), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
