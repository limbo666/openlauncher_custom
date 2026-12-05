package com.openlauncher.app.ui.widget

import android.content.Intent
import android.media.MediaMetadata
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.openlauncher.app.ui.theme.LocalHelpTextColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.service.MediaListenerService
import com.openlauncher.app.util.TapSound
import org.nwdradio.launcher.RadioState
import kotlin.math.abs
import kotlinx.coroutines.delay

// A background radio app's MediaSession can briefly surface as the "selected"
// session while a music player is between tracks (next/prev). This is how long
// the radio presence must be stable before the widget auto-switches to the radio
// deck — long enough to ride out a skip, short enough to feel instant.
private const val RADIO_AUTO_SWITCH_DEBOUNCE_MS = 800L

/** Source tabs are 20 dp tall and sit 4 dp from the top: clear them by 2 dp. */
private val SOURCE_TAB_HEIGHT = 20.dp
private val SOURCE_TAB_TOP_INSET = 26.dp

@Composable
fun NowPlayingWidget(
    state: NowPlayingState?,
    accent: Color,
    carPlayPackage: String,
    androidAutoPackage: String,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onLaunchCarPlay: () -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onTapToOpenApp: () -> Unit,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    isDayMode: Boolean = false,
    customContentColor: Color? = null,
    hardwareRadio: com.openlauncher.app.viewmodel.LauncherViewModel.HardwareRadioState? = null,
    onLaunchHardwareRadio: () -> Unit = {},
    onStopHardwareRadio: () -> Unit = {},
    onRadioSeekUp: () -> Unit = {},
    onRadioSeekDown: () -> Unit = {},
    onRadioCycleFm: () -> Unit = {},
    onRadioSwitchAm: () -> Unit = {},
    onRadioTune: (band: String, freq: Float) -> Unit = { _, _ -> },
    onAssignRadio: () -> Unit = {},
    showRadioBands: Boolean = false,
    logoScale: Float = 1.0f,
    logoDim: Float = 0.25f,
    artBlend: Float = 0.7f,
    widgetBackground: Color = Color(0xFF0E0E12),
    assignedRadioPackage: String = "",
    nwdRadioState: RadioState? = null,
    nwdRadioMode: Boolean = false,
    onNwdSeekUp: () -> Unit = {},
    onNwdSeekDown: () -> Unit = {},
    onNwdStepUp: () -> Unit = {},
    onNwdStepDown: () -> Unit = {},
    onNwdChangeBand: () -> Unit = {},
    onNwdSetLocalSeek: (Boolean) -> Unit = {},
    onNwdSetAudioSource: (Boolean) -> Unit = {},
    onNwdReturnToFm: () -> Unit = {}
) {
    val context     = LocalContext.current
    val isConnected by MediaListenerService.isConnected.collectAsState()
    val hasCarPlay  = carPlayPackage.isNotEmpty()
    val hasAutoApp  = androidAutoPackage.isNotEmpty()
    val hasContent  = state != null && state.title.isNotEmpty()

    var selectedSource by rememberSaveable { mutableStateOf("Any Player") }

    // Auto-switch to radio view when hardware radio is detected. Keyed on
    // presence (not the state object) so freq/RDS updates don't keep forcing
    // the radio view after the user picks "Any Player".
    //
    // The presence signal is debounced: while a music player is between tracks
    // (next/prev), a background radio app's session can transiently win the
    // media-session selection and look like "the radio is active", which would
    // yank the view to the radio tab and straight back. Requiring the presence
    // to hold for a moment filters that out without affecting live radio data.
    val hasHardwareRadio = hardwareRadio != null
    val stableRadioPresence by produceState(false, hasHardwareRadio) {
        if (hasHardwareRadio) {
            delay(RADIO_AUTO_SWITCH_DEBOUNCE_MS)
            value = true
        } else {
            value = false
        }
    }
    LaunchedEffect(stableRadioPresence) {
        if (stableRadioPresence) selectedSource = "FM/AM Radio"
        else if (selectedSource == "FM/AM Radio") selectedSource = "Any Player"
    }
    // When NWD-radio mode is on, the RADIO tab is the whole point — pin it.
    LaunchedEffect(nwdRadioMode) {
        if (nwdRadioMode) selectedSource = "FM/AM Radio"
    }

    // Does the embedded tuner own the audio right now? The vendor publishes the MCU's
    // current input as mcu_current_source; the controller surfaces it as audioSource
    // (4 = radio). This is a real "the sound is coming from the tuner" signal, so the
    // panel no longer has to guess from media sessions — that guessing is what left it
    // showing a player/stale station while the radio was playing.
    val radioLive = nwdRadioMode &&
        nwdRadioState?.connected == true &&
        (nwdRadioState?.audioSource ?: -1) == 4
    // Debounced like the media-session presence: a momentary source flap must not yank
    // the panel away from whatever the driver is looking at.
    val stableRadioAudio by produceState(false, radioLive) {
        if (radioLive) {
            delay(RADIO_AUTO_SWITCH_DEBOUNCE_MS)
            value = true
        } else {
            value = false
        }
    }
    LaunchedEffect(stableRadioAudio) {
        if (stableRadioAudio) selectedSource = "FM/AM Radio"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(4.dp))
    ) {
        // 1. CONDITIONAL VIEW TOGGLE
        if (selectedSource == "FM/AM Radio") {
            // Radio deck: NWD tuner control when the NWD-radio mode is on, else the
            // older media-session / MCU mirror.
            //
            // The RADIO deck starts with a chip strip whose right-hand group (logo area /
            // DX / AUDIO) ends exactly where the PLAYER|RADIO source tabs sit, so the two
            // used to draw on top of each other. Reserve the tab band at the top instead.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 12.dp, top = SOURCE_TAB_TOP_INSET, bottom = 6.dp)
            ) {
                if (nwdRadioMode) {
                    NwdRadioDeck(
                        state = nwdRadioState,
                        accent = accent,
                        isDayMode = isDayMode,
                        customContentColor = customContentColor,
                        onSeekUp = onNwdSeekUp,
                        onSeekDown = onNwdSeekDown,
                        onStepUp = onNwdStepUp,
                        onStepDown = onNwdStepDown,
                        onChangeBand = onNwdChangeBand,
                        onSetLocalSeek = onNwdSetLocalSeek,
                        onSetAudioSource = onNwdSetAudioSource,
                        onReturnToFm = onNwdReturnToFm,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RadioDeck(
                        accent = accent,
                        isDayMode = isDayMode,
                        customContentColor = customContentColor,
                        hardwareRadio = hardwareRadio,
                        onLaunchHardwareRadio = onLaunchHardwareRadio,
                        onStopHardwareRadio = onStopHardwareRadio,
                        onRadioSeekUp = onRadioSeekUp,
                        onRadioSeekDown = onRadioSeekDown,
                        onRadioCycleFm = onRadioCycleFm,
                        onRadioSwitchAm = onRadioSwitchAm,
                        onRadioTune = onRadioTune,
                        onAssignRadio = onAssignRadio,
                        showRadioBands = showRadioBands,
                        assignedRadioPackage = assignedRadioPackage,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            // Standard Elegant Modern Media Player
            StandardMinimalPlayer(
                state = state,
                accent = accent,
                hasContent = hasContent,
                isEditing = isEditing,
                isDayMode = isDayMode,
                customContentColor = customContentColor,
                isConnected = isConnected,
                hasCarPlay = hasCarPlay,
                hasAutoApp = hasAutoApp,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrev = onPrev,
                onLaunchCarPlay = onLaunchCarPlay,
                onLaunchAndroidAuto = onLaunchAndroidAuto,
                onTapToOpenApp = onTapToOpenApp,
                logoScale = logoScale,
                logoDim = logoDim,
                artBlend = artBlend,
                widgetBackground = widgetBackground,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. VISIBLE SOURCE SELECTOR (Top-Right): PLAYER | RADIO
        // Colours are derived from the tile's own text/theme colour (not the
        // global theme) so the selected/unselected chips stay legible on every
        // theme — the inactive chip can never fall back to an unreadable black.
        val accentLum = 0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue
        val customLum = customContentColor?.let { 0.299f * it.red + 0.587f * it.green + 0.114f * it.blue }
        val tileIsLight = isDayMode || (customLum != null && customLum < 0.5f)
        val contentColor = customContentColor ?: if (tileIsLight) Color(0xFF16181C) else Color(0xFFEDEFF2)

        val segActiveBg   = accent
        val segActiveText = if (accentLum > 0.5f) Color(0xFF141414) else Color.White
        val segInactiveBg = if (tileIsLight) Color(0xFFE8EBEF) else Color(0xFF2B2F35)
        val segDimText    = contentColor.copy(alpha = if (tileIsLight) 0.75f else 0.80f)
        val segBorder     = contentColor.copy(alpha = if (tileIsLight) 0.20f else 0.28f)
        
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 4.dp, top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SourceTab(
                label = "PLAYER", selected = selectedSource != "FM/AM Radio",
                accent = accent, activeBg = segActiveBg, inactiveBg = segInactiveBg,
                activeText = segActiveText, dimText = segDimText, border = segBorder,
                onClick = { selectedSource = "Any Player"; TapSound.play() }
            )
            SourceTab(
                label = "RADIO", selected = selectedSource == "FM/AM Radio",
                accent = accent, activeBg = segActiveBg, inactiveBg = segInactiveBg,
                activeText = segActiveText, dimText = segDimText, border = segBorder,
                live = radioLive,
                onClick = { selectedSource = "FM/AM Radio"; TapSound.play() }
            )
        }
    }
}


/**
 * NWD-radio deck for the NOW PLAYING widget: a compact, consistent tuner control
 * (band strip + live frequency + station name + seek/step chevrons) reusing the
 * same shared radio components as the full RADIO / RADIO MINI widgets.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NwdRadioDeck(
    state: RadioState?,
    accent: Color,
    isDayMode: Boolean,
    customContentColor: Color?,
    onSeekUp: () -> Unit,
    onSeekDown: () -> Unit,
    onStepUp: () -> Unit,
    onStepDown: () -> Unit,
    onChangeBand: () -> Unit,
    onSetLocalSeek: (Boolean) -> Unit,
    onSetAudioSource: (Boolean) -> Unit,
    onReturnToFm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLightMode = isDayMode || (customContentColor != null && customContentColor.luminance() < 0.5f)
    val contentColor = customContentColor ?: if (isLightMode) Color(0xFF16181C) else Color(0xFFEDEFF2)
    val dimColor = customContentColor?.copy(alpha = 0.60f) ?: if (isLightMode) Color(0xFF555555) else Color(0xFF8A8F98)
    val borderColor = customContentColor?.copy(alpha = 0.30f) ?: if (isLightMode) Color(0xFFB9BEC4) else Color(0xFF2B2F35)
    val chipInactiveBg = if (isLightMode) Color(0xFFE8EBEF) else Color(0xFF23262B)
    val chipActiveText = if (accent.luminance() > 0.5f) Color(0xFF141414) else Color.White

    val connected = state?.connected == true
    val canTune = state?.canTuneFm == true
    val freq = state?.frequency
    val waiting = connected && (freq == null || freq <= 0)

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
            modifier = modifier.fillMaxSize()
        )
        else -> BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            // The NOW PLAYING tile is resizable, so this deck must shrink with it. The
            // seek/step chevrons and the frequency used fixed sizes, so a narrowed tile
            // pushed the row past the right edge and got clipped.
            val deckCompact = maxWidth < 300.dp || maxHeight < 130.dp
            val glyphScale  = (maxWidth.value / 360f).coerceIn(0.6f, 1f)
            val freqSp      = (32f * (maxWidth.value / 340f).coerceIn(0.55f, 1f)).coerceAtLeast(15f)

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusStrip(
                    state = state, accent = accent,
                    contentColor = contentColor, dimColor = dimColor,
                    borderColor = borderColor, chipInactiveBg = chipInactiveBg,
                    chipActiveText = chipActiveText, compact = true,
                    showRds = true, psFont = FontFamily.Default,
                    onSetLocalSeek = onSetLocalSeek, onSetAudioSource = onSetAudioSource,
                    onChangeBand = onChangeBand
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArrowGlyph(Icons.Filled.KeyboardDoubleArrowLeft, "Seek down", canTune, accent, dimColor, 30.dp * glyphScale, 48.dp * glyphScale) { onSeekDown() }
                        if (!deckCompact) {
                            ArrowGlyph(Icons.Filled.ChevronLeft, "Step down", canTune, accent, dimColor, 22.dp * glyphScale, 36.dp * glyphScale) { onStepDown() }
                        }
                        Spacer(Modifier.width(10.dp * glyphScale))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (waiting) "Wait" else formatRadioFrequency(freq ?: 0),
                                color = accent,
                                fontSize = freqSp.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                            val ps = state.rdsProgramService?.takeIf { it.isNotBlank() }
                            if (!ps.isNullOrBlank()) {
                                Text(
                                    text = ps,
                                    color = dimColor,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp * glyphScale))
                        if (!deckCompact) {
                            ArrowGlyph(Icons.Filled.ChevronRight, "Step up", canTune, accent, dimColor, 22.dp * glyphScale, 36.dp * glyphScale) { onStepUp() }
                        }
                        ArrowGlyph(Icons.Filled.KeyboardDoubleArrowRight, "Seek up", canTune, accent, dimColor, 30.dp * glyphScale, 48.dp * glyphScale) { onSeekUp() }
                    }
                }
            }
        }
    }
}

/**
 * Radio deck backed by a REAL tuner only — either the vendor MCU (full control,
 * canTune = true) or the radio app's MediaSession (seek/open/stop, read-only
 * band). No simulated static, no demo stations: when no source exists the deck
 * says so and offers to assign the unit's radio app.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RadioDeck(
    accent: Color,
    isDayMode: Boolean,
    customContentColor: Color? = null,
    hardwareRadio: com.openlauncher.app.viewmodel.LauncherViewModel.HardwareRadioState?,
    onLaunchHardwareRadio: () -> Unit,
    onStopHardwareRadio: () -> Unit,
    onRadioSeekUp: () -> Unit,
    onRadioSeekDown: () -> Unit,
    onRadioCycleFm: () -> Unit,
    onRadioSwitchAm: () -> Unit,
    onRadioTune: (band: String, freq: Float) -> Unit,
    onAssignRadio: () -> Unit,
    showRadioBands: Boolean = false,
    assignedRadioPackage: String = "",
    modifier: Modifier = Modifier
) {
    val isLightMode  = isDayMode || (customContentColor != null && (0.299f * customContentColor.red + 0.587f * customContentColor.green + 0.114f * customContentColor.blue) < 0.5f)
    val contentColor = customContentColor ?: if (isLightMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val dimColor     = customContentColor?.copy(alpha = 0.60f) ?: LocalHelpTextColor.current ?: if (isLightMode) Color(0xFF444444) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    val borderColor  = customContentColor?.copy(alpha = 0.25f) ?: if (isLightMode) Color(0xFF777777) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)

    if (hardwareRadio == null) {
        // No real tuner detected — be honest about it instead of simulating one.
        // Distinguish "no tuner on this device" from "radio app assigned but not started".
        val hasAssigned = assignedRadioPackage.isNotBlank()
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                if (hasAssigned) Icons.Default.Radio else Icons.Default.SettingsInputAntenna,
                null,
                tint = dimColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(7.dp))
            Text(
                if (hasAssigned) "RADIO NOT STARTED" else "NO RADIO TUNER",
                color = contentColor.copy(alpha = 0.85f),
                fontSize = 9.sp, fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (hasAssigned)
                    "Open your radio app to start the tuner — this panel mirrors it once it's playing"
                else
                    "No tuner was detected on this device. If your head unit has a radio app, assign it below",
                color = dimColor, fontSize = 7.sp, fontFamily = FontFamily.Monospace,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 10.sp,
                modifier = Modifier.padding(horizontal = 28.dp)
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .height(26.dp)
                    .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { TapSound.play(); if (hasAssigned) onLaunchHardwareRadio() else onAssignRadio() }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (hasAssigned) "OPEN RADIO" else "ASSIGN RADIO APP",
                    color = accent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp
                )
            }
        }
        return
    }

    // Power is a local veil over the live source: stopping doesn't always clear
    // the vendor state, so a fresh emission flips it back on (radio re-engaged)
    var isManuallyOff by remember { mutableStateOf(false) }
    LaunchedEffect(hardwareRadio) {
        if (isManuallyOff) isManuallyOff = false
    }
    val powerOn = !isManuallyOff

    val displayBand = hardwareRadio.band.uppercase()
    val displayFreq = hardwareRadio.freqDisplay
    val freqFloat   = hardwareRadio.freqValue
    val displayUnit = if (hardwareRadio.isAm) "kHz" else "MHz"
    val hasFreq     = freqFloat != null

    val chipInactiveBg = if (isLightMode) Color(0xFFE0E0E0) else Color(0xFF2B2F35)
    val chipActiveBg   = if (isLightMode) Color(0xFF222222) else Color(0xFFDDDDDD)
    val chipActiveText = if (isLightMode) Color.White else Color(0xFF111111)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ── Row 1: power (on its own) + optional band chips (right side)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (powerOn) chipActiveBg else chipInactiveBg)
                    .border(1.5.dp, borderColor, CircleShape)
                    .clickable {
                        TapSound.play()
                        if (powerOn) { onStopHardwareRadio(); isManuallyOff = true }
                        else { onLaunchHardwareRadio(); isManuallyOff = false }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PowerSettingsNew, "PWR",
                    tint = if (powerOn) chipActiveText else dimColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (showRadioBands) {
                if (hardwareRadio.canTune) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("FM1", "FM2", "FM3", "AM").forEach { b ->
                            val active = displayBand == b
                            Box(
                                modifier = Modifier
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (active) chipActiveBg else chipInactiveBg)
                                    .border(1.dp, if (active) borderColor else borderColor.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                    .clickable { TapSound.play(); if (b == "AM") onRadioSwitchAm() else onRadioCycleFm() }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    b,
                                    color = if (active) chipActiveText else dimColor,
                                    fontSize = 8.sp, fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                } else {
                    // Session-mirrored tuner: band is whatever the radio app reports
                    Box(
                        modifier = Modifier
                            .height(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(chipActiveBg)
                            .border(1.dp, borderColor, RoundedCornerShape(3.dp))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            displayBand,
                            color = chipActiveText,
                            fontSize = 8.sp, fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        // ── Row 2: live frequency + station/RDS line (tap to open the radio app) ──
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.clickable { TapSound.play(); onLaunchHardwareRadio() }
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (hasFreq) {
                    Text(
                        displayFreq,
                        color = if (powerOn) contentColor else contentColor.copy(alpha = 0.3f),
                        fontSize = 34.sp, fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace, letterSpacing = 0.sp,
                        maxLines = 1, softWrap = false
                    )
                    Text(
                        displayUnit,
                        color = dimColor, fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                } else {
                    // No parseable frequency — keep it honest instead of a giant "—"
                    Text(
                        "—",
                        color = if (powerOn) contentColor.copy(alpha = 0.6f) else contentColor.copy(alpha = 0.2f),
                        fontSize = 22.sp, fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace, maxLines = 1
                    )
                    Text(
                        "NO FREQ",
                        color = dimColor, fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace, letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = (if (!powerOn) "RADIO OFF" else hardwareRadio.stationName ?: "LIVE").uppercase(),
                    color = if (powerOn) accent else dimColor.copy(alpha = 0.5f),
                    fontSize = 8.sp, fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (powerOn) {
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(accent))
                }
            }
        }

        // ── Row 3: seek (open lives on the frequency text) ─────────────────────
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RadioFlatButton(
                label = "◄ SEEK", enabled = powerOn, active = false,
                accent = accent, borderColor = borderColor, dimColor = dimColor,
                modifier = Modifier.weight(1f),
                onClick = { TapSound.play(); onRadioSeekDown() }
            )
            RadioFlatButton(
                label = "SEEK ►", enabled = powerOn, active = false,
                accent = accent, borderColor = borderColor, dimColor = dimColor,
                modifier = Modifier.weight(1f),
                onClick = { TapSound.play(); onRadioSeekUp() }
            )
        }

        // ── Presets: only when the backend supports direct frequency tuning ──
        if (hardwareRadio.canTune) {
            var fmPresets by rememberSaveable { mutableStateOf(listOf(88.5f, 91.5f, 98.1f, 101.9f, 104.3f, 107.5f)) }
            var amPresets by rememberSaveable { mutableStateOf(listOf(540f, 680f, 820f, 1040f, 1260f, 1420f)) }
            val isFm           = !hardwareRadio.isAm
            val currentPresets = if (isFm) fmPresets else amPresets
            val tolerance      = if (isFm) 0.15f else 5f

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (pIdx in 0 until 6) {
                    val presetFreq = currentPresets[pIdx]
                    val isTuned    = freqFloat != null && abs(freqFloat - presetFreq) < tolerance
                    val presetBg = when {
                        isTuned && isDayMode -> Color(0xFF222222)
                        isTuned              -> accent.copy(alpha = 0.12f)
                        else                 -> Color.Transparent
                    }
                    val presetBorderColor = when {
                        isTuned && isDayMode -> Color(0xFF222222)
                        isTuned              -> accent
                        isDayMode            -> Color(0xFFCCCCCC)
                        else                 -> Color(0xFF1D2024)
                    }
                    val presetNumColor = when {
                        isTuned && isDayMode -> Color.White
                        isTuned              -> accent
                        isDayMode            -> Color(0xFF444444)
                        else                 -> Color(0xFF777777)
                    }
                    val presetFreqColor = when {
                        isTuned && isDayMode -> Color.White.copy(alpha = 0.9f)
                        isTuned              -> accent.copy(alpha = 0.9f)
                        isDayMode            -> Color(0xFF666666)
                        else                 -> Color(0xFF777777).copy(alpha = 0.7f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .border(1.dp, presetBorderColor, RoundedCornerShape(2.dp))
                            .clip(RoundedCornerShape(2.dp))
                            .background(presetBg)
                            .combinedClickable(
                                enabled = powerOn,
                                onClick = { TapSound.play(); onRadioTune(displayBand, presetFreq) },
                                onLongClick = {
                                    // Store the REAL current frequency on this preset
                                    freqFloat?.let { f ->
                                        if (isFm) fmPresets = fmPresets.toMutableList().also { it[pIdx] = f }
                                        else      amPresets = amPresets.toMutableList().also { it[pIdx] = f }
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text("${pIdx + 1}", color = presetNumColor, fontSize = 7.sp,
                                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(
                                if (isFm) "%.1f".format(presetFreq) else "%.0f".format(presetFreq),
                                color = presetFreqColor, fontSize = 6.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceTab(
    label: String,
    selected: Boolean,
    accent: Color,
    activeBg: Color,
    inactiveBg: Color,
    activeText: Color,
    dimText: Color,
    border: Color,
    // Small corner dot shown while audio is actually coming from this source. It is a
    // badge rather than a "● " prefix on the label, because the extra character widened
    // the chip enough to collide with the radio deck's own chips.
    live: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(SOURCE_TAB_HEIGHT)
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) activeBg else inactiveBg)
            .border(1.dp, if (selected) accent.copy(alpha = 0.7f) else border, RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) activeText else dimText,
            fontSize = 7.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        if (live) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .size(3.5.dp)
                    .background(if (selected) activeText else accent, CircleShape)
            )
        }
    }
}

@Composable
private fun RadioFlatButton(
    label: String,
    enabled: Boolean,
    active: Boolean,
    accent: Color,
    borderColor: Color,
    dimColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(28.dp)
            .border(1.dp, if (active) accent else borderColor, RoundedCornerShape(3.dp))
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) accent.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = when {
                !enabled -> dimColor.copy(alpha = 0.35f)
                active   -> accent
                else     -> dimColor
            },
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun StandardMinimalPlayer(
    state: NowPlayingState?,
    accent: Color,
    hasContent: Boolean,
    isEditing: Boolean,
    isDayMode: Boolean,
    customContentColor: Color? = null,
    isConnected: Boolean,
    hasCarPlay: Boolean,
    hasAutoApp: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onLaunchCarPlay: () -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onTapToOpenApp: () -> Unit,
    logoScale: Float = 1.0f,
    logoDim: Float = 0.25f,
    artBlend: Float = 0.7f,
    widgetBackground: Color = Color(0xFF0E0E12),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // UI Theme colors
    val isLightMode      = isDayMode || (customContentColor != null && (0.299f * customContentColor.red + 0.587f * customContentColor.green + 0.114f * customContentColor.blue) < 0.5f)
    val idleIconColor    = customContentColor?.copy(alpha = 0.45f) ?: if (isLightMode) Color(0xFF555555) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f)
    val idleTextColor    = customContentColor?.copy(alpha = 0.45f) ?: if (isLightMode) Color(0xFF555555) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f)
    val contentTextColor = customContentColor ?: if (isLightMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val subTextColor     = LocalHelpTextColor.current ?: customContentColor?.copy(alpha = 0.60f) ?: if (isLightMode) Color(0xFF666666) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f)

    Box(modifier = modifier) {
        if (!hasContent) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !isConnected -> {
                        // Notification access is the root cause — point the user at it
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.NotificationsOff, null, tint = idleIconColor, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("MEDIA CONTROLS NEED ACCESS", color = idleTextColor, fontSize = 7.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(8.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .clickable {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("GRANT NOTIFICATION ACCESS", color = accent, fontSize = 7.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    hasCarPlay || hasAutoApp -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasCarPlay) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .let { if (!isEditing) it.clickable { onLaunchCarPlay() } else it }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.PhoneAndroid, null, tint = accent.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                                        Text("CARPLAY", color = accent.copy(alpha = 0.6f), fontSize = 8.sp, letterSpacing = 2.sp)
                                    }
                                }
                            }
                            if (hasCarPlay && hasAutoApp) {
                                androidx.compose.material3.VerticalDivider(
                                    modifier = Modifier.fillMaxHeight().padding(vertical = 16.dp),
                                    color = if (isDayMode) Color(0xFFBBBBBB) else Color(0xFF1E1E1E)
                                )
                            }
                            if (hasAutoApp) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .let { if (!isEditing) it.clickable { onLaunchAndroidAuto() } else it }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.DirectionsCar, null, tint = accent.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                                        Text("ANDROID AUTO", color = accent.copy(alpha = 0.6f), fontSize = 8.sp, letterSpacing = 2.sp)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.MusicNote, null, tint = idleIconColor, modifier = Modifier.size(24.dp))
                            Text("START YOUR PLAYER", color = idleTextColor, fontSize = 7.sp, letterSpacing = 1.sp)
                            Text("No active media session found", color = subTextColor, fontSize = 6.sp, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }
        } else {
            // Non-null playing track state
            val nonNullState = state!!
            var positionMs by remember { mutableLongStateOf(nonNullState.controller?.playbackState?.position ?: 0L) }
            val durationMs = nonNullState.controller?.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L

            LaunchedEffect(nonNullState.isPlaying, nonNullState.title) {
                while (nonNullState.isPlaying) {
                    positionMs = nonNullState.controller?.playbackState?.position ?: positionMs
                    delay(500)
                }
            }

            // Draw Album Art as background with smooth blur overlay if present.
            // Text/control colours derive from the tile's own background so they
            // stay legible on any custom/follow-theme colour (white-on-white bug).
            val bgLum = 0.299f * widgetBackground.red + 0.587f * widgetBackground.green + 0.114f * widgetBackground.blue
            val bgDark = bgLum < 0.5f
            val hasAlbumArt = nonNullState.albumArt != null || nonNullState.artUri != null
            // Always follow the TILE background (not the artwork): a whitish tile
            // yields dark text even when artwork/logo is present.
            val useDarkTheme = bgDark

            val currentTextColor = when {
                customContentColor != null -> customContentColor
                bgDark -> Color(0xFFF2F2F2)
                else -> Color(0xFF16181C)
            }
            val currentSubTextColor = when {
                customContentColor != null -> customContentColor.copy(alpha = 0.60f)
                bgDark -> Color(0xFFF2F2F2).copy(alpha = 0.60f)
                else -> Color(0xFF16181C).copy(alpha = 0.60f)
            }
            val currentProgressColor = if (useDarkTheme) accent else Color(0xFF16181C)
            val currentProgressTrack = currentTextColor.copy(alpha = 0.15f)
            val currentIconColor = currentTextColor.copy(alpha = 0.75f)
            val currentPlayBgColor = if (useDarkTheme) accent.copy(alpha = 0.9f) else Color(0xFF16181C)
            val currentPlayIconColor = if (useDarkTheme) Color.Black else Color.White

            if (hasAlbumArt) {
                // Prefer the full-resolution art URI when the source app provides one.
                // Key the request by title so a radio app that reuses a stable URI (and
                // swaps the image under it) still loads fresh art per station.
                val artRequest = remember(nonNullState.artUri, nonNullState.title) {
                    nonNullState.artUri?.let { uri ->
                        coil.request.ImageRequest.Builder(context)
                            .data(uri)
                            .memoryCacheKey("$uri#${nonNullState.title.hashCode()}")
                            .diskCacheKey("$uri#${nonNullState.title.hashCode()}")
                            // Decode at the exact view size for the sharpest
                            // downscale, and fade between tracks instead of
                            // hard-swapping the artwork.
                            .precision(coil.size.Precision.EXACT)
                            .crossfade(200)
                            .build()
                    }
                }
                coil.compose.AsyncImage(
                    model = artRequest ?: nonNullState.albumArt,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                    error = nonNullState.albumArt?.let {
                        androidx.compose.ui.graphics.painter.BitmapPainter(it.asImageBitmap())
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(logoScale.coerceIn(0.5f, 1f))
                )
                // Edge blend: fade the artwork into the widget's own background
                // colour (detected per tile) so it reads as part of the tile,
                // not a hard rectangle. Intensity is user-controlled (0 = off).
                if (artBlend > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        0f to Color.Transparent,
                                        0.5f to Color.Transparent,
                                        1f to widgetBackground.copy(alpha = artBlend.coerceIn(0f, 1f)),
                                        center = Offset(size.width / 2f, size.height / 2f),
                                        radius = minOf(size.width, size.height) / 2f
                                    )
                                )
                            }
                    )
                }
                // Adjustable veil so controls/text stay legible over the artwork:
                // darkens art on a dark tile (white text), lightens it on a light
                // tile (dark text).
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background((if (bgDark) Color.Black else Color.White).copy(alpha = logoDim.coerceIn(0f, 0.8f)))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Track info (top — clickable to open app)
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .let { if (!isEditing) it.clickable { onTapToOpenApp() } else it }
                ) {
                    Text(
                        text = nonNullState.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = currentTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 14.sp
                    )
                    Text(
                        text = nonNullState.artist.ifEmpty { "Unknown" },
                        style = MaterialTheme.typography.bodySmall,
                        color = currentSubTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp
                    )
                }

                // Progress + controls (bottom)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (durationMs > 0) {
                        LinearProgressIndicator(
                            progress = { (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(2.dp),
                            color = currentProgressColor,
                            trackColor = currentProgressTrack
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatMs(positionMs), style = MaterialTheme.typography.labelSmall, color = currentSubTextColor.copy(alpha = 0.75f), fontSize = 9.sp)
                            Text(formatMs(durationMs), style = MaterialTheme.typography.labelSmall, color = currentSubTextColor.copy(alpha = 0.75f), fontSize = 9.sp)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { if (!isEditing) { TapSound.play(); onPrev() } }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.SkipPrevious, "Prev", tint = currentIconColor, modifier = Modifier.size(20.dp))
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(currentPlayBgColor)
                        ) {
                            IconButton(onClick = { if (!isEditing) { TapSound.play(); onPlayPause() } }, modifier = Modifier.size(42.dp)) {
                                Icon(
                                    imageVector = if (nonNullState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (nonNullState.isPlaying) "Pause" else "Play",
                                    tint = currentPlayIconColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        IconButton(onClick = { if (!isEditing) { TapSound.play(); onNext() } }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.SkipNext, "Next", tint = currentIconColor, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

