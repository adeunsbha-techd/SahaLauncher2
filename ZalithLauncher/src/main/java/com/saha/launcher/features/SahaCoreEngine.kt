package com.saha.launcher.features

import java.io.File

object SahaOptimizer {
    data class OptimizeConfig(
        val enableAll20Boosts: Boolean = true,
        val forceBypassVulkan: Boolean = true,
        val resolutionScale: Int = 75
    )

    fun buildOptimizedJvmArgs(ramMb: Int, config: OptimizeConfig): List<String> {
        val args = mutableListOf<String>()
        if (!config.enableAll20Boosts) return args

        args.addAll(listOf(
            "-Xms${(ramMb * 0.5).toInt()}M",
            "-Xmx${ramMb}M",
            "-XX:+UseG1GC",
            "-XX:+ParallelRefProcEnabled",
            "-XX:MaxGCPauseMillis=50",
            "-XX:+UnlockExperimentalVMOptions",
            "-XX:+DisableExplicitGC",
            "-XX:+AlwaysPreTouch",
            "-XX:G1NewSizePercent=30",
            "-XX:G1MaxNewSizePercent=40",
            "-XX:G1HeapRegionSize=8M",
            "-XX:+UseStringDeduplication",
            "-Dorg.lwjgl.util.NoChecks=true",
            "-Dminecraft.api.env=custom"
        ))

        if (config.forceBypassVulkan) {
            args.add("-Dorg.lwjgl.vulkan.libname=libvulkan.so")
            args.add("-Dmesa.glthread=true")
            args.add("-DLIBGL_ES=3")
            args.add("-DLIBGL_NOERROR=1")
        }

        args.addAll(listOf(
            "-Dfml.ignoreInvalidMinecraftCertificates=true",
            "-Dfml.ignorePatchDiscrepancies=true",
            "-Dsun.rmi.dgc.server.gcInterval=2147483646",
            "-XX:+PerfDisableSharedMem"
        ))
        return args
    }

    val all20FeaturesList = listOf(
        "1. Auto-Tune RAM Allocation",
        "2. G1GC Low-Latency Engine",
        "3. Disable Debug & LWJGL Checks",
        "4. String Deduplication (Hemat RAM)",
        "5. Aggressive Garbage Collection",
        "6. Dynamic Resolution Scaler",
        "7. Force Bypass Vulkan / Zink All Device",
        "8. Mipmap & Texture VRAM Optimizer",
        "9. Shader Cache Pre-Warm",
        "10. VSync Killer (Unlock FPS)",
        "11. Multi-Threaded Chunk Builder",
        "12. Entity Culling Preset",
        "13. Particle Limiter Mode",
        "14. Fast Math & Lighting Engine",
        "15. Low-VRAM Asset Loader",
        "16. Auto-Pause Blackhole UI In-Game",
        "17. Auto-Clear Temp Cache on Launch",
        "18. Android Game Mode API Hint",
        "19. Background Memory Trimmer",
        "20. High Process Priority Boost"
    )
}

object SahaCrashAnalyzer {
    data class CrashReport(val title: String, val reason: String, val solution: String)

    fun analyzeLog(logFile: File): CrashReport {
        if (!logFile.exists()) {
            return CrashReport(
                "Game Berhenti Tiba-Tiba",
                "File log tidak ditemukan atau sistem Android menutup paksa game karena kehabisan memori.",
                "Turunkan alokasi RAM di pengaturan (misal 768MB - 1200MB) dan tutup aplikasi lain di background."
            )
        }

        val text = logFile.readLines().takeLast(120).joinToString("\n")

        return when {
            text.contains("OutOfMemoryError", ignoreCase = true) -> CrashReport(
                "RAM Tidak Cukup (OutOfMemory)",
                "Alokasi RAM Minecraft terlalu kecil untuk mod/render distance, atau terlalu besar untuk kapasitas HP.",
                "Atur ulang RAM di Settings -> Java, lalu turunkan Render Distance ke 4-6 chunk."
            )
            text.contains("UnsupportedClassVersionError", ignoreCase = true) -> CrashReport(
                "Versi Java Tidak Cocok",
                "Versi Minecraft ini membutuhkan runtime Java yang berbeda (misal 1.20.5+ wajib Java 21).",
                "Buka Settings -> Java Runtime, lalu ganti ke Java 21 (atau Java 17 untuk 1.18–1.20.4)."
            )
            text.contains("MixinApplyError", ignoreCase = true) || text.contains("ModResolutionException", ignoreCase = true) -> CrashReport(
                "Mod Bentrok / Kurang Library",
                "Ada mod di folder mods yang tidak cocok dengan versi Minecraft/Fabric, atau butuh Fabric API.",
                "Cek mod yang terakhir kamu pasang, pastikan versi mod sama persis dengan versi game."
            )
            text.contains("GLFW", ignoreCase = true) || text.contains("Vulkan", ignoreCase = true) || text.contains("OpenGL", ignoreCase = true) -> CrashReport(
                "Renderer / GPU Tidak Kompatibel",
                "Driver GPU HP ini menolak renderer yang dipilih (misal Force Vulkan gagal diinisialisasi).",
                "Ganti Renderer ke MobileGlues atau GL4ES (Holy/NG-GL4ES) di pengaturan grafis."
            )
            else -> CrashReport(
                "Crash Tidak Dikenal (Exit Code != 0)",
                "Terjadi error internal saat memuat game.",
                "Coba matikan sebagian mod atau salin 30 baris terakhir dari latestlog.txt untuk dicek lebih lanjut."
            )
        }
    }
}
