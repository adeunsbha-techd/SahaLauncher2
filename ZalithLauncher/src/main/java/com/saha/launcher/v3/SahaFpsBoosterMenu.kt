package com.saha.launcher.v3

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

object SahaBoosterState {
    var masterBoostEnabled by mutableStateOf(true)
    var forceVulkanAllDevice by mutableStateOf(true)
    var resolutionScale by mutableStateOf(75f)
    var activePreset by mutableStateOf("POTATO ULTRA")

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

    fun applyPreset(name: String) {
        activePreset = name
        masterBoostEnabled = true
        when (name) {
            "BALANCED" -> {
                resolutionScale = 90f
                for (i in 0 until 20) featureStates[i] = i < 12
            }
            "COMPETITIVE" -> {
                resolutionScale = 80f
                for (i in 0 until 20) featureStates[i] = i < 17
            }
            else -> {
                resolutionScale = 70f
                forceVulkanAllDevice = true
                for (i in 0 until 20) featureStates[i] = true
            }
        }
    }
}

@Composable
fun SahaFpsBoosterDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val accent = SahaUiConfig.accent

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF507070C),
            border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SAHA FPS BOOSTER STUDIO",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "20 Engine Optimizations • Force Vulkan • Res ${SahaBoosterState.resolutionScale.toInt()}%",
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
                                Toast.makeText(
                                    context,
                                    if (next) "20x FPS Boost AKTIF!" else "FPS Boost Dimatikan",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (SahaBoosterState.masterBoostEnabled) accent.primary else Color(0xFF23232E)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (SahaBoosterState.masterBoostEnabled) "MASTER: ON" else "MASTER: OFF",
                                color = if (SahaBoosterState.masterBoostEnabled && accent == SahaAccentPreset.MONO) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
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

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("BALANCED", "COMPETITIVE", "POTATO ULTRA").forEach { preset ->
                        val selected = SahaBoosterState.activePreset == preset
                        Button(
                            onClick = { SahaBoosterState.applyPreset(preset) },
                            modifier = Modifier.weight(1f).height(34.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) accent.primary else Color(0xFF14141E)
                            )
                        ) {
                            Text(
                                text = preset,
                                color = if (selected && accent == SahaAccentPreset.MONO) Color.Black else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF11111A), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Force Support Vulkan All Device", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Bypass GPU blacklist + Auto-Fallback ke MobileGlues/GL4ES", color = Color(0xFF8C8C9A), fontSize = 10.sp)
                        }
                        Switch(
                            checked = SahaBoosterState.forceVulkanAllDevice,
                            onCheckedChange = { SahaBoosterState.forceVulkanAllDevice = it }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Resolusi: ${SahaBoosterState.resolutionScale.toInt()}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Slider(
                            value = SahaBoosterState.resolutionScale,
                            onValueChange = { SahaBoosterState.resolutionScale = it },
                            valueRange = 50f..100f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    itemsIndexed(SahaBoosterState.features) { idx, title ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0E0E15), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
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
