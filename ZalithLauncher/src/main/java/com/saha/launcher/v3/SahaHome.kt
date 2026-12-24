package com.saha.launcher.v3

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import kotlin.math.roundToInt

@Composable
fun SahaHome(
    account: @Composable () -> Unit,
    onAccount: () -> Unit,
    onVersions: () -> Unit,
    onVersionSettings: (Version) -> Unit,
    onPlay: (Version?) -> Unit,
    onJoin: (Version?, String) -> Unit,
) {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val prefs = remember { context.getSharedPreferences("saha_home", Context.MODE_PRIVATE) }
    var server by remember { mutableStateOf(prefs.getString("server", "") ?: "") }

    Row(Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Panel { Box(Modifier.fillMaxWidth().clickable(onClick = onAccount)) { account() } }
            Text(
                version?.getVersionName() ?: "Belum ada versi",
                fontSize = 28.sp, fontWeight = FontWeight.Black,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onVersions) { Text("Ganti versi") }
                version?.let { v -> OutlinedButton(onClick = { onVersionSettings(v) }) { Text("Atur versi") } }
            }
            Button(
                onClick = { onPlay(version) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = MaterialTheme.shapes.large
            ) { Text("Main", fontSize = 22.sp, fontWeight = FontWeight.Black) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = server,
                    onValueChange = { server = it.trim(); prefs.edit().putString("server", server).apply() },
                    label = { Text("Alamat server") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { onJoin(version, server) }, enabled = version != null && server.isNotEmpty()) {
                    Text("Gabung")
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SahaPerformance()
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium)
            .padding(12.dp),
        content = content
    )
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
    Panel {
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
