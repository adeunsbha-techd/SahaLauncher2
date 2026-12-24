package com.saha.launcher.v3

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

object SahaRecorderState {
    var isRecording by mutableStateOf(false)
    var hideControlsInVideo by mutableStateOf(true)
    var fpsTarget by mutableStateOf(60)
    var bitrateMbps by mutableStateOf(12)
}

@Composable
fun SahaRecorderDialog(onDismiss: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    SahaRecorderState.isRecording = java.io.File(ctx.filesDir, "saha_record").exists()
    val context = LocalContext.current
    val accent = SahaUiConfig.accent

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF709090F),
            border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (SahaRecorderState.isRecording) Color(0xFFFF1744) else Color(0xFF666670),
                                CircleShape
                            )
                    )
                    Text(
                        text = "SAHA IN-GAME RECORDER",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 1.5.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF12121B), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hide Controls in Video", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Mode Clean Capture: sembunyikan overlay tombol di hasil rekaman (kontrol tetap muncul di layar)",
                            color = Color(0xFF9999A6),
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = SahaRecorderState.hideControlsInVideo,
                        onCheckedChange = { SahaRecorderState.hideControlsInVideo = it }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60).forEach { fps ->
                        Button(
                            onClick = { SahaRecorderState.fpsTarget = fps },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (SahaRecorderState.fpsTarget == fps) accent.primary else Color(0xFF1A1A24)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${fps} FPS",
                                color = if (SahaRecorderState.fpsTarget == fps && accent == SahaAccentPreset.MONO) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8, 12, 20).forEach { mbps ->
                        Button(
                            onClick = { SahaRecorderState.bitrateMbps = mbps },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (SahaRecorderState.bitrateMbps == mbps) accent.secondary else Color(0xFF1A1A24)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("${mbps} Mbps", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        SahaRecorderState.isRecording = !SahaRecorderState.isRecording
                        java.io.File(ctx.filesDir, "saha_record").let { if (SahaRecorderState.isRecording) it.createNewFile() else it.delete() }
                        val msg = if (SahaRecorderState.isRecording) {
                            "SahaRecorder SIAP (${SahaRecorderState.fpsTarget} FPS / ${SahaRecorderState.bitrateMbps} Mbps)"
                        } else {
                            "SahaRecorder BERHENTI"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (SahaRecorderState.isRecording) Color(0xFF33333D) else Color(0xFFFF1744)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (SahaRecorderState.isRecording) "MATIKAN MODE REKAM" else "NYALAKAN MODE REKAM",
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
