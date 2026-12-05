package com.openlauncher.app.ui.widget

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.openlauncher.app.data.PresetImageMode
import com.openlauncher.app.data.RadioMiniSizeOverride
import com.openlauncher.app.data.RadioPreset
import com.openlauncher.app.data.RadioTuneMode
import com.openlauncher.app.util.TapSound
import org.nwdradio.launcher.RadioState

/**
 * RADIO MINI — the modular, size-adaptive radio widget (1×1 … 3×3).
 *
 * Shares the same presets / station images / hardware bank as [NwdRadioWidget], but
 * owns an independent set of visual settings (zone toggles, font scales, tune mode).
 * A zone only renders when BOTH its toggle is on AND the tile is large enough to fit
 * it — so the widget auto-degrades instead of clipping (the fix for the fixed-height
 * overflow the full widget suffers at small footprints).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NwdRadioMiniWidget(
    state: RadioState?,
    accent: Color,
    isDayMode: Boolean,
    customContentColor: Color? = null,
    isEditing: Boolean = false,
    presets: List<RadioPreset> = emptyList(),
    presetFolderUri: String = "",
    presetCount: Int = 6,
    showPresetLabels: Boolean = true,
    presetImageMode: PresetImageMode = PresetImageMode.FULL_FACE,
    heroFont: FontFamily = FontFamily.Default,
    heroColor: Color? = null,
    freqColor: Color? = null,
    presetColor: Color? = null,
    borderColorOverride: Color? = null,
    showFrequency: Boolean = true,
    showBand: Boolean = true,
    showHero: Boolean = true,
    showHeroImage: Boolean = true,
    showPresets: Boolean = true,
    showTuneControls: Boolean = true,
    showTuneBar: Boolean = false,
    showRds: Boolean = true,
    heroScale: Float = 1.0f,
    freqScale: Float = 1.0f,
    heroImageScale: Float = 1.0f,
    showHeroLogoBackground: Boolean = false,
    showLogos: Boolean = true,
    logoAreaLabel: String = "",
    onLogoAreaLongPress: () -> Unit = {},
    tuneMode: RadioTuneMode = RadioTuneMode.SEEK_STEP,
    spanX: Int = 2,
    spanY: Int = 2,
    sizeOverrides: List<RadioMiniSizeOverride> = emptyList(),
    onSeekUp: () -> Unit = {},
    onSeekDown: () -> Unit = {},
    onStepUp: () -> Unit = {},
    onStepDown: () -> Unit = {},
    onTune: (Int) -> Unit = {},
    onReturnToFm: () -> Unit = {},
    onEditPreset: (Int) -> Unit = {},
    onSetLocalSeek: (Boolean) -> Unit = {},
    onSetAudioSource: (Boolean) -> Unit = {},
    onChangeBand: () -> Unit = {},
    onRecallHardwarePreset: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isLightMode  = isDayMode || (customContentColor != null && customContentColor.luminance() < 0.5f)
    val contentColor = customContentColor ?: if (isLightMode) Color(0xFF16181C) else Color(0xFFEDEFF2)
    val dimColor     = customContentColor?.copy(alpha = 0.60f)
        ?: if (isLightMode) Color(0xFF555555) else Color(0xFF8A8F98)
    val borderColor  = borderColorOverride
        ?: customContentColor?.copy(alpha = 0.30f)
        ?: if (isLightMode) Color(0xFFB9BEC4) else Color(0xFF2B2F35)
    val heroText     = heroColor ?: contentColor
    val freqText     = freqColor ?: accent
    val presetAccent = presetColor ?: accent
    val chipInactiveBg = if (isLightMode) Color(0xFFE8EBEF) else Color(0xFF23262B)
    val accentLum = accent.luminance()
    val chipActiveText = if (accentLum > 0.5f) Color(0xFF141414) else Color.White

    val connected = state?.connected == true
    val canTune   = state?.canTuneFm == true
    val liveFrequency = state?.frequency
    val waitingForRadio = connected && (liveFrequency == null || liveFrequency <= 0)

    // Station artwork: hero logo from the ROOT, preset logos from the matching
    // subfolder (Full / Center / Left) with the root as the per-preset fallback.
    val rootArtwork by produceState<List<RadioArtwork>>(emptyList(), presetFolderUri) {
        value = loadRadioArtworkWithRetry(context, presetFolderUri)
    }
    val presetSubfolderArtwork by produceState<List<RadioArtwork>>(emptyList(), presetFolderUri, presetImageMode) {
        value = loadRadioArtworkWithRetry(context, presetFolderUri, subfolder = radioImageSubfolder(presetImageMode))
    }
    val presetArtworkList = if (presetSubfolderArtwork.isEmpty()) rootArtwork
                            else presetSubfolderArtwork + rootArtwork
    val tunedPreset = presets.firstOrNull { p ->
        p.frequency > 0 && liveFrequency != null && kotlin.math.abs(p.frequency - liveFrequency) < 5
    }
    val heroArtwork = if (!showLogos) null else presetArtwork(
        artwork = rootArtwork,
        manualImageUri = tunedPreset?.imageUri,
        firmwareFrequency = tunedPreset?.frequency ?: (liveFrequency ?: 0),
        manualName = tunedPreset?.name,
        nameIsManual = tunedPreset?.manualName ?: false
    )

    // Per-footprint override: a configured size preset wins over the global knobs.
    val footprint = "${spanX.coerceIn(1, 3)}x${spanY.coerceIn(1, 3)}"
    val ov = sizeOverrides.firstOrNull { it.footprint == footprint }
    val effShowFrequency = ov?.showFrequency ?: showFrequency
    val effShowBand = ov?.showBand ?: showBand
    val effShowHero = ov?.showHero ?: showHero
    val effShowHeroImage = ov?.showHeroImage ?: showHeroImage
    val effShowPresets = ov?.showPresets ?: showPresets
    val effShowTuneControls = ov?.showTuneControls ?: showTuneControls
    val effShowTuneBar = ov?.showTuneBar ?: showTuneBar
    val effShowRds = ov?.showRds ?: showRds
    val effHeroScale = ov?.heroScale ?: heroScale
    val effFreqScale = ov?.freqScale ?: freqScale
    val effTuneMode = ov?.tuneMode ?: tuneMode
    val effPresetCount = ov?.presetCount ?: presetCount

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        // Footprint classification (dp).
        val isTiny = w < 260.dp || h < 160.dp
        val fitsHero = !isTiny
        val fitsHeroImage = !isTiny && w >= 280.dp && h >= 180.dp
        val fitsPresets = !isTiny && (w >= 300.dp || h >= 300.dp)
        val fitsTune = !isTiny && h >= 90.dp
        val fitsRuler = !isTiny && w >= 340.dp && h >= 120.dp
        val fitsRds = !isTiny && w >= 300.dp

        when {
            state == null -> CenterNotice(
                icon = Icons.Default.SettingsInputAntenna,
                title = "RADIO UNAVAILABLE",
                detail = "Enable the NWD tuner in Settings → Launcher → Head-Unit Radio",
                accent = accent, contentColor = contentColor, dimColor = dimColor
            )
            !connected -> CenterNotice(
                icon = Icons.Default.Radio,
                title = state.connectionMessage.uppercase(),
                detail = "Waiting for the head unit's radio service…",
                accent = accent, contentColor = contentColor, dimColor = dimColor
            )
            state.isAm -> ReturnToFmPanel(
                state = state, accent = accent,
                contentColor = contentColor, dimColor = dimColor,
                onReturnToFm = onReturnToFm,
                modifier = Modifier.fillMaxSize()
            )
            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Optional: large dimmed station logo behind the controls.
                    if (showHeroLogoBackground && heroArtwork != null && fitsHeroImage) {
                        AsyncImage(
                            model = heroArtwork.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            alpha = 0.20f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                    // 1) FM / band indicator (thin, always present when enabled).
                    if (effShowBand) {
                        StatusStrip(
                            state = state, accent = accent,
                            contentColor = contentColor, dimColor = dimColor,
                            borderColor = borderColor, chipInactiveBg = chipInactiveBg,
                            chipActiveText = chipActiveText, compact = true,
                            showRds = false, psFont = FontFamily.Default,
                            onSetLocalSeek = onSetLocalSeek, onSetAudioSource = onSetAudioSource,
                            onChangeBand = onChangeBand,
                            logoAreaLabel = logoAreaLabel,
                            onLogoAreaLongPress = onLogoAreaLongPress
                        )
                    }

                    // 2) Hero: station name (+ logo when the tile is big enough).
                    if (effShowHero && fitsHero) {
                        val stationName = heroArtwork?.stationName?.takeIf { it.isNotBlank() }
                            ?: tunedPreset?.name?.takeIf { it.isNotBlank() }
                        val name = when {
                            waitingForRadio -> "Open Launcher Radio"
                            stationName != null -> stationName
                            liveFrequency != null -> formatRadioFrequency(liveFrequency)
                            else -> "----"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = name,
                                color = heroText,
                                fontSize = (16 * effHeroScale).sp,
                                fontFamily = heroFont,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            if (effShowHeroImage && fitsHeroImage && heroArtwork != null) {
                                Spacer(Modifier.width(8.dp))
                                AsyncImage(
                                    model = heroArtwork.uri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(((h * 0.4f).coerceIn(32.dp, 96.dp) * heroImageScale).coerceIn(24.dp, 160.dp))
                                )
                            }
                        }
                    }

                    // 3) Frequency + flanking tune chevrons.
                    val freq = state.frequency
                    val wantChevrons = effShowTuneControls && fitsTune && effTuneMode != RadioTuneMode.OFF
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (wantChevrons && effTuneMode == RadioTuneMode.SEEK_STEP) {
                            ArrowGlyph(Icons.Filled.KeyboardDoubleArrowLeft, "Seek down", canTune, accent, dimColor, 26.dp, 44.dp) { onSeekDown() }
                            ArrowGlyph(Icons.Filled.ChevronLeft, "Step down", canTune, accent, dimColor, 20.dp, 32.dp) { onStepDown() }
                        } else if (wantChevrons && effTuneMode == RadioTuneMode.HYBRID) {
                            ArrowGlyph(
                                Icons.Filled.KeyboardDoubleArrowLeft, "Tap to step down, hold to seek down",
                                canTune, accent, dimColor, 26.dp, 44.dp,
                                onClick = { onStepDown() }, onLongClick = { onSeekDown() }
                            )
                        }
                        if (effShowFrequency) {
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (waitingForRadio) "Wait" else if (freq != null) formatRadioFrequency(freq) else "--.--",
                                    color = freqText,
                                    fontSize = (30 * effFreqScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        if (wantChevrons && effTuneMode == RadioTuneMode.SEEK_STEP) {
                            ArrowGlyph(Icons.Filled.ChevronRight, "Step up", canTune, accent, dimColor, 20.dp, 32.dp) { onStepUp() }
                            ArrowGlyph(Icons.Filled.KeyboardDoubleArrowRight, "Seek up", canTune, accent, dimColor, 26.dp, 44.dp) { onSeekUp() }
                        } else if (wantChevrons && effTuneMode == RadioTuneMode.HYBRID) {
                            ArrowGlyph(
                                Icons.Filled.KeyboardDoubleArrowRight, "Tap to step up, hold to seek up",
                                canTune, accent, dimColor, 26.dp, 44.dp,
                                onClick = { onStepUp() }, onLongClick = { onSeekUp() }
                            )
                        }
                    }

                    // 4) Optional drag tune ruler.
                    if (effShowTuneBar && fitsRuler) {
                        TuneBar(
                            state = state,
                            onTune = onTune,
                            scaleFactor = 1.0f,
                            lineColor = (freqColor?.copy(alpha = 0.55f) ?: dimColor).toArgb(),
                            valueColor = (freqColor ?: accent).toArgb(),
                            waiting = waitingForRadio,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        )
                    }

                    // 5) Optional RDS / radio-text line.
                    if (effShowRds && fitsRds) {
                        val rt = state.rt
                        val text = when {
                            waitingForRadio -> "Please wait for radio tuner to get connected"
                            !rt.isNullOrBlank() -> rt
                            else -> null
                        }
                        if (text != null) {
                            Text(
                                text = text,
                                color = if (waitingForRadio) accent else dimColor.copy(alpha = 0.95f),
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }
                    }

                    // 6) Preset buttons.
                    if (effShowPresets && fitsPresets) {
                        Spacer(Modifier.height(4.dp))
                        PresetGrid(
                            presetCount = effPresetCount,
                            presets = presets,
                            artwork = presetArtworkList,
                            state = state,
                            canTune = canTune,
                            isLightMode = isLightMode,
                            accent = presetAccent,
                            contentColor = heroText,
                            dimColor = dimColor,
                            freqColor = freqText,
                            borderColor = borderColor,
                            chipInactiveBg = chipInactiveBg,
                            tileHeight = 40,
                            showLabels = showPresetLabels,
                            mode = presetImageMode,
                            onTune = onTune,
                            onSave = {},
                            onEdit = onEditPreset,
                            isEditing = isEditing,
                            hardwareSlots = 6,
                            onRecallHardwarePreset = onRecallHardwarePreset,
                            showLogos = showLogos
                        )
                    }
                }
                }
            }
        }
    }
}
