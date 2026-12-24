package com.saha.launcher.v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

object SahaBoosterState {
    var masterBoostEnabled by mutableStateOf(true)
    var forceVulkanAllDevice by mutableStateOf(true)
    var resolutionScale by mutableStateOf(75f)
    val featureStates = mutableStateListOf<Boolean>().apply {
        repeat(20) { add(true) }
    }

    val features = listOf(
        "Auto-Tune RAM Allocation",
        "G1GC Low-Latency Engine",
        "Disable LWJGL Debug Checks",
        "String Deduplication (Hemat RAM)",
        "Aggressive Garbage Collection",
        "Dynamic Resolution Scaler",
        "Force Bypass Vulkan / Zink All Device",
        "Mipmap & Texture VRAM Optimizer",
        "Shader Cache Pre-Warm",
        "VSync Killer (Unlock FPS)",
        "Multi-Threaded Chunk Builder",
        "Entity Culling Preset",
        "Particle Limiter Mode",
        "Fast Math & Lighting Engine",
        "Low-VRAM Asset Loader",
        "Auto-Pause Blackhole UI In-Game",
        "Auto-Clear Temp Cache on Launch",
        "Android Game Mode API Hint",
        "Background Memory Trimmer",
        "High Process Priority Boost"
    )
}

@Composable
fun SahaFpsBoosterDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF209090D),
            border = BorderStroke(1.dp, Color(0x33FFFFFF))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SAHA FPS BOOSTER",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "20 Engine Optimizations + Force Vulkan",
                            color = Color(0xFF9E9EA8),
                            fontSize = 11.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val next = !SahaBoosterState.masterBoostEnabled
                                SahaBoosterState.masterBoostEnabled = next
                                for (i in 0 until 20) SahaBoosterState.featureStates[i] = next
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (SahaBoosterState.masterBoostEnabled) Color(0xFFFF1744) else Color(0xFF252530)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (SahaBoosterState.masterBoostEnabled) "ULTRA BOOST: ON" else "ULTRA BOOST: OFF",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0x44FFFFFF))
                        ) {
                            Text("Tutup", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Force Vulkan & Resolution Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF12121A), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Force Vulkan All Device", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Bypass blacklist GPU + Auto-fallback aman", color = Color(0xFF888894), fontSize = 11.sp)
                    }
                    Switch(
                        checked = SahaBoosterState.forceVulkanAllDevice,
                        onCheckedChange = { SahaBoosterState.forceVulkanAllDevice = it }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // List 20 Fitur
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(SahaBoosterState.features) { idx, title ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF101016), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. $title",
                                color = if (SahaBoosterState.featureStates[idx]) Color.White else Color(0xFF666672),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Checkbox(
                                checked = SahaBoosterState.featureStates[idx],
                                onCheckedChange = { SahaBoosterState.featureStates[idx] = it }
                            )
                        }
                    }
                }
            }
        }
    }
}
