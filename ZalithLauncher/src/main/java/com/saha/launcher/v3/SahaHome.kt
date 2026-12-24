package com.saha.launcher.v3

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.findBestRAMAllocation
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SahaHome(
    account: @Composable () -> Unit,
    model: @Composable (Modifier) -> Unit,
    onAccount: () -> Unit,
    onVersions: () -> Unit,
    onVersionSettings: (Version) -> Unit,
    onPlay: (Version?) -> Unit,
    onJoin: (Version?, String) -> Unit,
) {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    val recordFile = remember { File(context.filesDir, "saha_record") }
    var recording by remember { mutableStateOf(recordFile.exists()) }
    val card = MaterialTheme.colorScheme.surfaceContainer

    Row(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            Surface(onClick = onAccount, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = card) {
                account()
            }
            Surface(onClick = onVersions, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = card) {
                Row(Modifier.height(48.dp).padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(version?.getVersionName() ?: "Pilih versi", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    version?.let { v ->
                        TextButton(onClick = { onVersionSettings(v) }) { Text("Atur", color = MaterialTheme.colorScheme.onSurface) }
                    }
                }
            }
            Button(onClick = { onPlay(version) }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium) {
                Text("Main", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeButton("Performa", Modifier.weight(1f)) { dialog = "performa" }
                HomeButton("Server", Modifier.weight(1f)) { dialog = "server" }
                Box(Modifier.weight(1f)) {
                    HomeButton("Lainnya", Modifier.fillMaxWidth()) { menu = true }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (recording) "Matikan mode rekam" else "Nyalakan mode rekam") },
                            onClick = {
                                if (recording) recordFile.delete() else recordFile.createNewFile()
                                recording = recordFile.exists()
                                menu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Discord") },
                            onClick = {
                                menu = false
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/6ANsUMJyaa"))) }
                            }
                        )
                    }
                }
            }
        }
        model(Modifier.weight(1f).fillMaxHeight())
    }

    if (dialog == "performa") {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SahaPerformance()
                }
            },
            confirmButton = { TextButton(onClick = { dialog = "" }) { Text("Selesai", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }
    if (dialog == "server") {
        val prefs = remember { context.getSharedPreferences("saha_home", Context.MODE_PRIVATE) }
        var server by remember { mutableStateOf(prefs.getString("server", "") ?: "") }
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text("Gabung server") },
            text = {
                OutlinedTextField(value = server, onValueChange = { server = it.trim() }, label = { Text("Alamat server") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    enabled = version != null && server.isNotEmpty(),
                    onClick = {
                        prefs.edit().putString("server", server).apply()
                        dialog = ""
                        onJoin(version, server)
                    }
                ) { Text("Gabung") }
            }
        )
    }
}

@Composable
private fun HomeButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) { Text(label, maxLines = 1) }
}

@Composable
private fun SahaPerformance() {
    val context = LocalContext.current
    val maxRam = remember {
        val info = ActivityManager.MemoryInfo()
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
        (info.totalMem / 1048576L * 0.6f).toInt().coerceAtLeast(1024)
    }
    val resolution = RendererSettings.resolutionRatio.state
    val sustained = RendererSettings.sustainedPerformance.state
    val savedRam = (GameSettings.ramAllocation.state as Int?) ?: remember { findBestRAMAllocation(context) }

    Text("Performa", fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(Triple("Adem", 55, true), Triple("Seimbang", 75, false), Triple("Tajam", 100, false))
            .forEach { (name, res, steady) ->
                FilterChip(
                    selected = resolution == res && sustained == steady,
                    onClick = {
                        RendererSettings.resolutionRatio.save(res)
                        RendererSettings.sustainedPerformance.save(steady)
                    },
                    label = { Text(name) }
                )
            }
    }
    Column {
        var res by remember(resolution) { mutableStateOf(resolution.toFloat()) }
        Text("Resolusi game ${res.roundToInt()}%")
        Slider(
            value = res.coerceIn(25f, 100f), valueRange = 25f..100f,
            onValueChange = { res = it },
            onValueChangeFinished = { RendererSettings.resolutionRatio.save(res.roundToInt()) }
        )
        var ram by remember(savedRam) { mutableStateOf(savedRam.toFloat()) }
        Text("RAM game ${ram.roundToInt()} MB")
        Slider(
            value = ram.coerceIn(512f, maxRam.toFloat()), valueRange = 512f..maxRam.toFloat(),
            onValueChange = { ram = it },
            onValueChangeFinished = { GameSettings.ramAllocation.save(ram.roundToInt()) }
        )
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Performa stabil (kurangi panas)")
            Switch(checked = sustained, onCheckedChange = { RendererSettings.sustainedPerformance.save(it) })
        }
    }
}
