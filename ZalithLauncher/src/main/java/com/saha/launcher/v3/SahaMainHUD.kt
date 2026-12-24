package com.saha.launcher.v3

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(50f)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xEB06060A), accent.primary.copy(alpha = 0.25f))
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(1.dp, accent.primary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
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
                    letterSpacing = 2.2.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                if (SahaBoosterState.masterBoostEnabled) Color(0xFF00E676) else Color(0xFF888894),
                                CircleShape
                            )
                    )
                    Text(
                        text = if (SahaBoosterState.masterBoostEnabled) {
                            "20x BOOST • ${if (SahaBoosterState.forceVulkanAllDevice) "VULKAN" else "GL"}"
                        } else {
                            "STANDARD ENGINE"
                        },
                        color = Color(0xFFDDDDDF),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomStart),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xE007070C),
            border = BorderStroke(1.dp, Color(0x38FFFFFF))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SahaDockPill(
                    label = "FPS BOOSTER",
                    active = SahaBoosterState.masterBoostEnabled,
                    activeColor = accent.primary
                ) { showBooster = true }

                SahaDockPill(
                    label = if (SahaRecorderState.isRecording) "REC ●" else "REC",
                    active = SahaRecorderState.isRecording,
                    activeColor = Color(0xFFFF1744)
                ) { showRecorder = true }

                SahaDockPill(
                    label = "CRASH",
                    active = false,
                    activeColor = accent.primary
                ) {
                    val logFile = File(context.getExternalFilesDir(null), "latestlog.txt")
                    crashReport = SahaCrashAnalyzer.analyzeLog(logFile)
                }

                SahaDockPill(
                    label = "TEMA",
                    active = false,
                    activeColor = accent.secondary
                ) { showThemeDialog = true }

                SahaDockPill(
                    label = "DISCORD",
                    active = true,
                    activeColor = Color(0xFF5865F2)
                ) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/6ANsUMJyaa"))
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                }
            }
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
private fun SahaDockPill(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val isMonoWhite = active && activeColor == Color.White
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        modifier = Modifier.height(30.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) activeColor else Color(0xFF171722)
        )
    ) {
        Text(
            text = label,
            color = if (isMonoWhite) Color.Black else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.7.sp
        )
    }
}
