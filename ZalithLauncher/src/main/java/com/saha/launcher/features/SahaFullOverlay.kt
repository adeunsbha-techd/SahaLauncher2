package com.saha.launcher.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import java.io.File

@Composable
fun SahaFullOverlay() {
    val context = LocalContext.current
    var showSkin by remember { mutableStateOf(true) }
    var showOptimize by remember { mutableStateOf(false) }
    var boostOn by remember { mutableStateOf(true) }
    var vulkanOn by remember { mutableStateOf(true) }
    var crashReport by remember { mutableStateOf<SahaCrashAnalyzer.CrashReport?>(null) }

    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Panel 3D Skin di Kanan
        if (showSkin) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(160.dp)
                    .height(230.dp)
            ) {
                Skin3DViewer(username = "SahaWeKepo")
            }
        }

        // Bar Tombol Cepat SahaLauncher di Kanan Atas
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SmallActionChip(text = if (showSkin) "3D Skin: ON" else "3D Skin: OFF") {
                showSkin = !showSkin
            }
            SmallActionChip(text = "20 Boost", highlight = boostOn) {
                showOptimize = true
            }
            SmallActionChip(text = "Cek Crash") {
                val logFile = File(context.getExternalFilesDir(null), "latestlog.txt")
                crashReport = SahaCrashAnalyzer.analyzeLog(logFile)
            }
        }
    }

    // Popup 20 Fitur Optimize + Force Vulkan
    if (showOptimize) {
        AlertDialog(
            onDismissRequest = { showOptimize = false },
            containerColor = Color(0xFF0E0E12),
            shape = RoundedCornerShape(16.dp),
            title = {
                Text("SahaLauncher 20x Optimize", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Force Vulkan All Device", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Switch(checked = vulkanOn, onCheckedChange = { vulkanOn = it })
                    }
                    HorizontalDivider(color = Color(0xFF2A2A35))
                    LazyColumn(modifier = Modifier.height(190.dp)) {
                        items(SahaOptimizer.all20FeaturesList) { item ->
                            Text(item, color = Color(0xFFCCCCCC), fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        boostOn = !boostOn
                        showOptimize = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (boostOn) Color(0xFF00C853) else Color(0xFF6200EE))
                ) {
                    Text(if (boostOn) "Boost AKTIF" else "Aktifkan Boost", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOptimize = false }) {
                    Text("Tutup", color = Color(0xFF888888))
                }
            }
        )
    }

    // Popup Smart Crash Analyzer
    crashReport?.let { report ->
        AlertDialog(
            onDismissRequest = { crashReport = null },
            containerColor = Color(0xFF1A0F12),
            shape = RoundedCornerShape(16.dp),
            title = {
                Text("Crash Analyzer: ${report.title}", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Penyebab:\n${report.reason}", color = Color.White, fontSize = 13.sp)
                    Text("Solusi:\n${report.solution}", color = Color(0xFF80CBC4), fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { crashReport = null }) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun SmallActionChip(text: String, highlight: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.height(30.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (highlight) Color(0xCC6200EE) else Color(0xCC121218)
        )
    ) {
        Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
