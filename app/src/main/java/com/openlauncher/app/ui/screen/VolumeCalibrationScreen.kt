package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.openlauncher.app.util.FileLog
import com.openlauncher.app.util.TapSound
import com.openlauncher.app.util.VolumeController
import com.openlauncher.app.util.VolumeProtocols
import com.openlauncher.app.util.VolumeSessionRecorder
import kotlinx.coroutines.delay

/**
 * Volume calibration: pick the channel that actually reaches the amplifier, and run the
 * volume diagnostics (probe + session recorder) from here.
 *
 * Typography/spacing deliberately match the Settings screens (13 sp labels, 11 sp
 * sublabels, 10 sp monospace captions, 14 sp page title). Scales are applied globally
 * in MainActivity via LocalDensity, so no extra ts()/us() multiplication here.
 */
@Composable
fun VolumeCalibrationScreen(
    currentProtocol: String,
    accent: Color,
    isDayMode: Boolean,
    onSelectProtocol: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedProtocol by VolumeController.vendor.collectAsState()
    val recording by VolumeSessionRecorder.recording.collectAsState()

    var testingId by remember { mutableStateOf<String?>(null) }
    var confirmId by remember { mutableStateOf<String?>(null) }
    var showVolumeProbe by remember { mutableStateOf(false) }
    var needsStartingVolume by remember { mutableStateOf(false) }

    val screenBg  = MaterialTheme.colorScheme.background
    val textColor = if (isDayMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val subColor  = if (isDayMode) Color(0xFF888888) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    val cardBg    = if (isDayMode) Color(0xFFF5F5F5) else Color(0xFF141414)
    val cardBound = if (isDayMode) Color(0xFFDDDDDD) else Color(0xFF202020)

    fun startTest(id: String) {
        if (testingId != null) return
        testingId = id
        confirmId = null
    }

    LaunchedEffect(testingId) {
        val id = testingId ?: return@LaunchedEffect
        val proto = VolumeProtocols.byId(id)
        val nwd = VolumeProtocols.isNwdRoute(id)
        val currentLevel = if (nwd) {
            android.provider.Settings.System.getInt(context.contentResolver, "mcu_system_volume", -1)
        } else VolumeController.level.value ?: 0
        if (nwd && currentLevel <= 0) {
            testingId = null
            needsStartingVolume = true
            return@LaunchedEffect
        }
        val before = currentLevel.takeIf { it > 0 }
            ?: (VolumeController.max.value / 2).coerceAtLeast(1)
        FileLog.log("Volume", "wizard start ${proto.id} before=$before")
        VolumeController.applyProtocolForTest(context, proto, 0)
        try {
            delay(1700)
        } finally {
            VolumeController.applyProtocolForTest(context, proto, before)
        }
        testingId = null
        confirmId = id
    }

    // ── Dialogs ────────────────────────────────────────────────────────────────
    if (showVolumeProbe) {
        VolumeProbeDialog(accent = accent, isDayMode = isDayMode, onDismiss = { showVolumeProbe = false })
    }

    if (needsStartingVolume) {
        CalibDialog(
            title = "Set a listening level",
            body = "Play audio and turn the physical volume knob up before testing the factory volume control.",
            accent = accent, isDayMode = isDayMode,
            confirmLabel = "OK",
            onConfirm = { needsStartingVolume = false },
            onDismiss = { needsStartingVolume = false }
        )
    }

    if (confirmId != null) {
        val id = confirmId!!
        CalibDialog(
            title = "Did the sound cut out?",
            body = "If you heard the audio drop for a moment and come back, this channel works. Use it everywhere?",
            accent = accent, isDayMode = isDayMode,
            confirmLabel = "Yes, use it",
            dismissLabel = "No",
            onConfirm = {
                onSelectProtocol(id)
                FileLog.log("Volume", "wizard confirmed $id")
                confirmId = null
            },
            onDismiss = { confirmId = null }
        )
    }

    // ── Screen ─────────────────────────────────────────────────────────────────
    Column(modifier = modifier.fillMaxSize().background(screenBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack, "Back",
                tint = textColor,
                modifier = Modifier.size(20.dp).clickable { TapSound.play(); onBack() }
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "VOLUME CALIBRATION",
                style = MaterialTheme.typography.titleLarge,
                color = textColor,
                letterSpacing = 3.sp,
                fontSize = 14.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (VolumeController.isMicrontek.value) "MCU DETECTED" else "AUTO",
                color = accent,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }
        HorizontalDivider(color = cardBound)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                "Head units expose volume differently. Press TEST on a channel, listen for the audio to drop for ~1.5 s, then confirm. The selected channel is used everywhere.",
                color = subColor,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Spacer(Modifier.height(14.dp))

            // Active protocol
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(cardBg)
                    .border(1.dp, cardBound, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "ACTIVE",
                    color = subColor,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (currentProtocol == VolumeProtocols.AUTO)
                        "Auto · ${VolumeProtocols.byId(resolvedProtocol).name}"
                    else VolumeProtocols.byId(currentProtocol).name,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
            }
            Spacer(Modifier.height(10.dp))

            // Diagnostics submenu (probe + session recorder)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalibAction("VOLUME PROBE", enabled = testingId == null, active = false, accent = accent, subColor = subColor, modifier = Modifier.weight(1f)) {
                    showVolumeProbe = true
                }
                CalibAction(
                    label = if (recording) "RECORDING…" else "RECORD 30 s",
                    enabled = testingId == null && !recording,
                    active = recording,
                    accent = accent, subColor = subColor,
                    modifier = Modifier.weight(1f)
                ) {
                    VolumeSessionRecorder.start(context)
                }
            }
            if (!FileLog.enabled) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Session recording needs Log Collector: Settings → Maintenance.",
                    color = subColor,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                )
            }
            Spacer(Modifier.height(16.dp))

            // Protocol cards
            for (proto in VolumeProtocols.all) {
                val isActive = currentProtocol == proto.id
                val isTesting = testingId == proto.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(cardBg)
                        .border(1.dp, if (isActive) accent.copy(alpha = 0.55f) else cardBound, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                proto.name,
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                proto.detail,
                                color = subColor,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                        if (isActive) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "USING",
                                color = accent,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalibAction(
                            label = if (isTesting) "LISTENING…" else "TEST",
                            enabled = testingId == null,
                            active = isTesting,
                            accent = accent, subColor = subColor
                        ) { startTest(proto.id) }
                        CalibAction(
                            label = if (isActive) "ACTIVE" else "USE THIS",
                            enabled = testingId == null && !isActive,
                            active = isActive,
                            accent = accent, subColor = subColor
                        ) {
                            onSelectProtocol(proto.id)
                            FileLog.log("Volume", "wizard selected ${proto.id}")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Nothing worked? Try Standard Android, then check Diagnostics → Volume Diagnostics (knob sniffer + audio layer).",
                color = subColor,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Flat bordered action in the house style (same visual language as the widgets). */
@Composable
private fun CalibAction(
    label: String,
    enabled: Boolean,
    active: Boolean,
    accent: Color,
    subColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) accent.copy(alpha = 0.15f) else Color.Transparent)
            .border(
                1.dp,
                if (active) accent else if (enabled) subColor.copy(alpha = 0.45f) else subColor.copy(alpha = 0.2f),
                RoundedCornerShape(4.dp)
            )
            .clickable(enabled = enabled) { TapSound.play(); onClick() }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            color = when {
                active  -> accent
                enabled -> subColor
                else    -> subColor.copy(alpha = 0.4f)
            },
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            maxLines = 1
        )
    }
}

/** House-style confirmation dialog (card + flat actions, no oversized text). */
@Composable
private fun CalibDialog(
    title: String,
    body: String,
    accent: Color,
    isDayMode: Boolean,
    confirmLabel: String,
    dismissLabel: String? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val dialogBg     = if (isDayMode) Color(0xFFFFFFFF) else Color(0xFF111111)
    val dialogBorder = if (isDayMode) Color(0xFFDDE1E5) else Color(0xFF222222)
    val textColor    = if (isDayMode) Color(0xFF111111) else Color(0xFFEEEEEE)
    val subColor     = if (isDayMode) Color(0xFF666666) else Color(0xFF888888)
    val luma = 0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue
    val onAccent = if (luma > 0.5f) Color.Black else Color.White

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(dialogBg)
                .border(1.dp, dialogBorder, RoundedCornerShape(8.dp))
                .padding(16.dp)
                .widthIn(min = 300.dp, max = 420.dp)
        ) {
            Text(
                title,
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                body,
                color = subColor,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (dismissLabel != null) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, subColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .clickable { TapSound.play(); onDismiss() }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            dismissLabel,
                            color = subColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                        .clickable { TapSound.play(); onConfirm() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        confirmLabel,
                        color = onAccent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
