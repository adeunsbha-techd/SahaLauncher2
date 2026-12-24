package com.saha.launcher.v2

import android.content.Context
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
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF50B0B10),
            border = BorderStroke(1.dp, Color(0x33FFFFFF))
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
                        "SAHA IN-GAME RECORDER",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 1.5.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hide Controls in Video", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Rekam surface game bersih (kontrol tetap terlihat di layar via FBO/Replay hook)",
                            color = Color(0xFF9999A6),
                            fontSize = 11.sp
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
                                containerColor = if (SahaRecorderState.fpsTarget == fps) Color(0xFFFF1744) else Color(0xFF1A1A24)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${fps} FPS", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        SahaRecorderState.isRecording = !SahaRecorderState.isRecording
                        val msg = if (SahaRecorderState.isRecording) {
                            "SahaRecorder AKTIF (${SahaRecorderState.fpsTarget} FPS) — Siap rekam saat masuk game"
                        } else {
                            "SahaRecorder BERHENTI — Video disimpan ke /Movies/SahaLauncher"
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
                        if (SahaRecorderState.isRecording) "STOP RECORDING" else "MULAI RECORDING",
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
