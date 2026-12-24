#!/data/data/com.termux/files/usr/bin/bash
set -e

TARGET="ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/activities/MainActivity.kt"

echo "[1/4] Patch MainActivity.kt (Splash + Sound, Discord, Blackhole)..."
if ! grep -q "SahaSplashScreen" "$TARGET"; then
    cp "$TARGET" "${TARGET}.bak"
    sed -i '/import com.movtery.zalithlauncher.R/a \
import androidx.compose.runtime.mutableStateOf\n\
import androidx.compose.runtime.remember\n\
import androidx.compose.runtime.setValue\n\
import androidx.compose.ui.window.Dialog\n\
import androidx.compose.ui.window.DialogProperties\n\
import com.saha.launcher.features.BlackholeBackground\n\
import com.saha.launcher.features.SahaDiscordPromoDialog\n\
import com.saha.launcher.features.SahaSplashScreen' "$TARGET"

    sed -i '/ObserveFullScreenSetting(LauncherSettings.launcherFullScreen.state)/a \
        var showSahaSplash by remember { mutableStateOf(true) }\n\
        var showSahaDiscord by remember { mutableStateOf(false) }\n\
        val sahaSoundId = remember { resources.getIdentifier("saha_splash", "raw", packageName) }\n\
        if (showSahaSplash) {\n\
            Dialog(\n\
                onDismissRequest = {},\n\
                properties = DialogProperties(usePlatformDefaultWidth = false)\n\
            ) {\n\
                SahaSplashScreen(\n\
                    logoResId = R.drawable.ic_saha_logo,\n\
                    soundResId = if (sahaSoundId != 0) sahaSoundId else null,\n\
                    onFinished = {\n\
                        showSahaSplash = false\n\
                        showSahaDiscord = true\n\
                    }\n\
                )\n\
            }\n\
        }\n\
        if (showSahaDiscord) {\n\
            SahaDiscordPromoDialog(onDismiss = { showSahaDiscord = false })\n\
        }' "$TARGET"

    sed -i '/viewModel = backgroundViewModel/{N;s/\n[[:space:]]*)/\n            )\n            BlackholeBackground()/}' "$TARGET"
fi

echo "[2/4] Install Java 21 & AAPT2 ARM64..."
pkg install -y openjdk-21 aapt2 wget unzip

echo "[3/4] Setup Android SDK..."
export ANDROID_HOME="$HOME/android-sdk"
if [ ! -d "$ANDROID_HOME/cmdline-tools/latest" ]; then
    mkdir -p "$ANDROID_HOME/cmdline-tools"
    wget -q --show-progress https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O cmd.zip
    unzip -q cmd.zip -d "$ANDROID_HOME/cmdline-tools"
    mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
    rm cmd.zip
    yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1 || true
    "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-35" "build-tools;35.0.0"
fi
echo "sdk.dir=$ANDROID_HOME" > local.properties

echo "[4/4] Mulai Build APK SahaLauncher..."
chmod +x gradlew
./gradlew :ZalithLauncher:assembleDebug -Pandroid.aapt2FromMavenOverride=$(which aapt2) --no-daemon

APK_FILE=$(find ZalithLauncher/build/outputs/apk/debug -name "*.apk" | head -n 1)
if [ -n "$APK_FILE" ]; then
    cp "$APK_FILE" /sdcard/Download/SahaLauncher.apk
    echo "========================================="
    echo "BERHASIL! APK sudah disalin ke:"
    echo "/sdcard/Download/SahaLauncher.apk"
    echo "========================================="
fi
