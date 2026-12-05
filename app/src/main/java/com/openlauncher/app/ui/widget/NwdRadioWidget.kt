package com.openlauncher.app.ui.widget

import android.content.Context
import android.net.Uri
import android.widget.Toast
import android.provider.DocumentsContract
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.PresetImageMode
import com.openlauncher.app.data.RadioPreset
import com.openlauncher.app.ui.theme.LocalHelpTextColor
import com.openlauncher.app.util.TapSound
import java.util.Locale
import org.nwdradio.launcher.ManualTuneBar
import org.nwdradio.launcher.RadioState

/** Format an FM firmware frequency (e.g. 9520) as a display string ("95.20"). */
fun formatRadioFrequency(frequency: Int): String =
    String.format(Locale.ROOT, "%.2f", frequency / 100.0)

private val RADIO_IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")

// ── Widget height budget ─────────────────────────────────────────────────────
/** Tallest a single preset row may get (was 56 dp — the tiles read too small). */
private const val PRESET_ROW_MAX_DP = 66
/** The hero always keeps enough room for its 44 sp station name. */
private const val HERO_MIN_DP = 56
/** Tallest manual tune ruler (112 dp is the ruler's natural size). */
private const val TUNE_ROW_MAX_DP = 168
/** ManualTuneBar's own scale clamp is 1.6 — keep the widget inside it. */
private const val TUNE_SCALE_MAX = 1.5f

/**
 * Lists image files (by content URI) inside a SAF tree directory using the
 * framework DocumentsContract API (no androidx.documentfile dependency).
 * Empty on any failure.
 */
fun loadRadioFolderImages(context: Context, directoryUri: String): List<Uri> =
    runCatching {
        val treeUri = Uri.parse(directoryUri)
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val result = mutableListOf<Uri>()
        context.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null, null, null
        )?.use { cursor ->
            val idIdx   = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val docId = if (idIdx >= 0) cursor.getString(idIdx) else null ?: continue
                val mime  = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
                val name  = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                if (mime != DocumentsContract.Document.MIME_TYPE_DIR &&
                    name?.substringAfterLast('.')?.lowercase() in RADIO_IMAGE_EXTENSIONS
                ) {
                    result.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, docId))
                }
            }
        }
        result
    }.getOrDefault(emptyList())

/**
 * Legacy helper kept for the settings dialog: maps folder images onto presets in listing
 * order. Stations are now matched by frequency pattern instead ([matchArtwork]), so this
 * is only used when the user explicitly asks for the old behaviour.
 */
fun assignPresetImages(
    presets: List<RadioPreset>,
    presetCount: Int,
    images: List<Uri>
): List<RadioPreset> {
    val padded = (0 until presetCount.coerceAtLeast(1)).map { presets.getOrNull(it) ?: RadioPreset() }
    return padded.mapIndexed { i, p -> p.copy(imageUri = images.getOrNull(i)?.toString() ?: p.imageUri) }
}

/** European RDS PTY code → short readable label. */
private fun ptyLabel(pty: Int?): String = when (pty) {
    null    -> ""
    0       -> "NO TYPE"
    1       -> "NEWS"
    2       -> "AFFAIRS"
    3       -> "INFO"
    4       -> "SPORT"
    5       -> "EDUCATE"
    6       -> "DRAMA"
    7       -> "CULTURE"
    8       -> "SCIENCE"
    9       -> "VARIED"
    10      -> "POP"
    11      -> "ROCK"
    12      -> "EASY"
    13      -> "LIGHT CLASS"
    14      -> "CLASSICAL"
    15      -> "OTHER MUSIC"
    16      -> "WEATHER"
    17      -> "FINANCE"
    18      -> "CHILDREN"
    19      -> "SOCIAL"
    20      -> "RELIGION"
    21      -> "PHONE IN"
    22      -> "TRAVEL"
    23      -> "LEISURE"
    24      -> "JAZZ"
    25      -> "COUNTRY"
    26      -> "NATIONAL"
    27      -> "OLDIES"
    28      -> "FOLK"
    29      -> "DOCUMENTARY"
    30      -> "ALARM TEST"
    31      -> "ALARM"
    else    -> "PTY $pty"
}

/**
 * Main NWD tuner widget.
 *
 * Layout order (top → bottom) is deliberate: status strip, hero (+station artwork),
 * manual tune bar, seek/step controls, presets. The tune bar sits as high as possible so
 * the finger does not have to travel to the bottom; presets wrap to a second row of up
 * to six tiles each instead of squeezing everything into one strip.
 *
 * Station artwork is matched from the preset image folder by FREQUENCY embedded in the
 * file name (see [RadioArtwork]); the station name is taken from the rest of the name.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NwdRadioWidget(
    state: RadioState?,
    accent: Color,
    isDayMode: Boolean,
    customContentColor: Color? = null,
    isEditing: Boolean = false,
    showPresets: Boolean = true,
    showTuneBar: Boolean = true,
    showRds: Boolean = true,
    showSeekButtons: Boolean = true,
    showStepButtons: Boolean = true,
    hybridTuneButtons: Boolean = false,
    presetCount: Int = 6,
    presets: List<RadioPreset> = emptyList(),
    presetFolderUri: String = "",
    showPresetLabels: Boolean = true,
    heroColor: Color? = null,
    freqColor: Color? = null,
    presetColor: Color? = null,
    borderColorOverride: Color? = null,
    // Hero / RDS fonts and preset-logo display mode.
    heroFont: FontFamily = FontFamily.Default,
    psFont: FontFamily = FontFamily.Default,
    rdsFont: FontFamily = FontFamily.Default,
    // Full-widget font scales.
    heroFontScale: Float = 1.0f,
    freqFontScale: Float = 1.0f,
    rdsFontScale: Float = 1.0f,
    heroImageScale: Float = 1.0f,
    showHeroLogoBackground: Boolean = false,
    showLogos: Boolean = true,
    logoAreaLabel: String = "",
    onLogoAreaLongPress: () -> Unit = {},
    presetImageMode: PresetImageMode = PresetImageMode.FULL_FACE,
    // The tile paints its own title label at the top-left; keep the chips clear of it.
    showWidgetTitle: Boolean = false,
    onSeekUp: () -> Unit = {},
    onSeekDown: () -> Unit = {},
    onStepUp: () -> Unit = {},
    onStepDown: () -> Unit = {},
    onTune: (Int) -> Unit = {},
    onReturnToFm: () -> Unit = {},
    onEditPreset: (Int) -> Unit = {},
    onSetLocalSeek: (Boolean) -> Unit = {},
    onSetAudioSource: (Boolean) -> Unit = {},
    // Hardware memory bank + band switching.
    onChangeBand: () -> Unit = {},
    onSaveHardwarePreset: (Int) -> Unit = {},              // slot 1..6
    onRecallHardwarePreset: (Int, Int) -> Unit = { _, _ -> }, // slot 1..6, fallback freq
    onUpdateSettings: (AppSettings.() -> AppSettings) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // A visible tile title (top-left label) needs vertical room above the chips.
    val contentTopPad = if (showWidgetTitle) 26.dp else 14.dp

    val isLightMode  = isDayMode || (customContentColor != null && customContentColor.luminance() < 0.5f)
    val contentColor = customContentColor ?: if (isLightMode) Color(0xFF16181C) else Color(0xFFEDEFF2)
    val dimColor     = customContentColor?.copy(alpha = 0.60f)
        ?: LocalHelpTextColor.current
        ?: if (isLightMode) Color(0xFF555555) else Color(0xFF8A8F98)
    val borderColor  = borderColorOverride
        ?: customContentColor?.copy(alpha = 0.30f)
        ?: if (isLightMode) Color(0xFFB9BEC4) else Color(0xFF2B2F35)
    // Per-group overrides — each zone can be recoloured independently of the theme.
    val heroText     = heroColor ?: contentColor
    val freqText     = freqColor ?: dimColor
    val presetAccent = presetColor ?: accent
    // Preset tile text follows the hero colour (item 9).
    val presetText   = heroText
    val chipInactiveBg = if (isLightMode) Color(0xFFE8EBEF) else Color(0xFF23262B)
    val accentLum = accent.luminance()
    val chipActiveText = if (accentLum > 0.5f) Color(0xFF141414) else Color.White

    val connected = state?.connected == true
    val canTune   = state?.canTuneFm == true
    val liveFrequency = state?.frequency
    // True while the tuner is connected but hasn't reported a real frequency yet.
    val waitingForRadio = connected && (liveFrequency == null || liveFrequency <= 0)

    // Station artwork: the HERO logo comes from the ROOT of the chosen folder;
    // preset-button logos come from the matching subfolder (Full / Center / Left)
    // and fall back to the root when that subfolder is missing/empty. Retry after
    // boot for the SAF permission / storage race.
    val rootArtwork by produceState<List<RadioArtwork>>(emptyList(), presetFolderUri) {
        value = loadRadioArtworkWithRetry(context, presetFolderUri)
    }
    val presetSubfolderArtwork by produceState<List<RadioArtwork>>(emptyList(), presetFolderUri, presetImageMode) {
        value = loadRadioArtworkWithRetry(context, presetFolderUri, subfolder = radioImageSubfolder(presetImageMode))
    }
    // Preset resolution: subfolder first, root as the per-preset fallback.
    val presetArtworkList = if (presetSubfolderArtwork.isEmpty()) rootArtwork
                            else presetSubfolderArtwork + rootArtwork
    val tunedPreset = presets.firstOrNull { p ->
        p.frequency > 0 && liveFrequency != null && kotlin.math.abs(p.frequency - liveFrequency) < 5
    }
    val heroArtwork = if (!showLogos) null else presetArtwork(
        artwork = rootArtwork,
        manualImageUri = tunedPreset?.imageUri,
        // Match against the preset's exact frequency when one is tuned, so the hero
        // logo/name stay in lock-step with the preset button (live freq may differ by
        // a few firmware units after a seek).
        firmwareFrequency = tunedPreset?.frequency ?: (liveFrequency ?: 0),
        manualName = tunedPreset?.name,
        nameIsManual = tunedPreset?.manualName ?: false
    )

    // Long-press a preset: store the LIVE frequency (and RDS name, when present).
    // Slots 1..6 also write the tuner's hardware memory bank so the steering
    // wheel controls land on the same stations.
    val savePreset: (Int) -> Unit = { index ->
        val s = state
        val freq = s?.frequency
        if (s != null && s.isFm && freq != null) {
            onUpdateSettings {
                val padded = (0 until radioPresetCount.coerceAtLeast(1))
                    .map { radioPresets.getOrNull(it) ?: RadioPreset() }
                copy(
                    radioPresets = padded.mapIndexed { i, p ->
                        if (i == index) RadioPreset(
                            name = s.rdsProgramService?.takeIf { it.isNotBlank() } ?: p.name,
                            frequency = freq,
                            imageUri = p.imageUri,
                            manualName = false
                        ) else p
                    }
                )
            }
            if (index < 6) onSaveHardwarePreset(index + 1)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boxHeight = maxHeight
        val compact   = maxHeight < 200.dp || maxWidth < 260.dp
        val wide      = !compact && maxWidth > maxHeight * 2.2f
        val showArt   = !compact && heroArtwork != null && maxWidth >= 320.dp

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
            else -> Box(modifier = Modifier.fillMaxSize()) {
                // Optional: large dimmed station logo behind all controls.
                if (showHeroLogoBackground && showArt && heroArtwork != null) {
                    AsyncImage(
                        model = heroArtwork.uri,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        alpha = 0.22f,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = contentTopPad, bottom = 6.dp)
                ) {
                StatusStrip(
                    state = state, accent = accent,
                    contentColor = contentColor, dimColor = dimColor,
                    borderColor = borderColor, chipInactiveBg = chipInactiveBg,
                    chipActiveText = chipActiveText, compact = compact,
                    showRds = showRds,
                    psFont = psFont,
                    onSetLocalSeek = onSetLocalSeek, onSetAudioSource = onSetAudioSource,
                    onChangeBand = onChangeBand,
                    logoAreaLabel = logoAreaLabel,
                    onLogoAreaLongPress = onLogoAreaLongPress
                )

                if (state.isAm) {
                    ReturnToFmPanel(
                        state = state, accent = accent,
                        contentColor = contentColor, dimColor = dimColor,
                        onReturnToFm = onReturnToFm,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    // ── Height budget ──────────────────────────────────────────
                    // The tile has a FIXED height; a Column does not shrink fixed
                    // children, so every zone is budgeted explicitly. Otherwise the
                    // tune bar + two preset rows silently overflow and get clipped
                    // (that is exactly what happened on a 4×2 tile with 12 presets).
                    val wantControls = showSeekButtons || showStepButtons || hybridTuneButtons
                    val presetRows = ((presetCount.coerceAtLeast(1) + 5) / 6).coerceIn(1, 2)
                    val gap = 3.dp
                    val contentH = boxHeight - contentTopPad - 6.dp   // widget vertical padding
                    // Reserve the PS line whenever RDS + FM is shown, so the controls
                    // never jump when the PS text appears/disappears.
                    val showPsLine = showRds && !state.isAm
                    // Chips (DX/AUDIO/FM/ST) are 30% larger, and the PS label sits
                    // 10 dp lower, so the strip is taller.
                    val stripH = if (showPsLine) 48.dp else 23.dp

                    // One tune row now holds the ruler AND the seek/step arrows at its
                    // left/right edges, freeing the vertical space a separate button row
                    // used to eat. Gaps: before the tune row, before the RDS text, and
                    // the preset rows themselves (one gap + one between rows).
                    // RDS radio-text bar is ALWAYS reserved (even empty) so the controls
                    // never jump when text appears/disappears.
                    val showRtBar  = showRds && !compact
                    val rtH        = if (showRtBar) 18.dp else 0.dp
                    val rtGap      = if (showRtBar) gap else 0.dp
                    // RDS text sits higher: a full rtH gap separates it from the presets.
                    val gapBeforePresets = if (showRtBar) rtH else gap
                    val tuneGaps   = if (showTuneBar || wantControls) gap else 0.dp
                    val presetGaps = if (showPresets) gapBeforePresets + gap * (presetRows - 1) else 0.dp
                    val flexBase   = contentH - stripH - tuneGaps - rtGap - rtH - presetGaps

                    // ── Height budget ──────────────────────────────────────────
                    // The zones SHARE flexBase and must add up to it exactly — any
                    // shortfall shows as dead space under the presets. Allocation:
                    //   presets  = 42% of flexBase  (38–66 dp per row)
                    //   tune row = up to 168 dp (a ~1.5× ruler) / 64 dp (chevrons only)
                    //   hero     = the remainder (station name), never below 56 dp so
                    //              the big hero type always has room. The logo is sized
                    //              independently by Hero Logo Size and may overflow the
                    //              row via requiredSize.
                    val presetsWant = if (!showPresets) 0.dp
                        else (flexBase * 0.42f).coerceIn((presetRows * 38).dp, (presetRows * PRESET_ROW_MAX_DP).dp)
                    val rowH = (presetsWant / presetRows).coerceIn(32.dp, PRESET_ROW_MAX_DP.dp)

                    val tuneHeroRoom = (flexBase - presetsWant).coerceAtLeast(0.dp)
                    // A taller ruler is what the car UI needs: it is the main control.
                    // Grow it as far as the hero's 56 dp floor allows.
                    var tuneH = if (!showTuneBar) 0.dp
                        else (tuneHeroRoom - HERO_MIN_DP.dp).coerceIn(0.dp, TUNE_ROW_MAX_DP.dp)
                    if (tuneH in 0.dp..55.dp) tuneH = 0.dp
                    val tuneScale = if (tuneH <= 0.dp) 0f
                        else (tuneH / 112.dp).coerceIn(0.5f, TUNE_SCALE_MAX)
                    val tuneRowH = when {
                        showTuneBar && tuneH > 0.dp -> tuneH
                        wantControls               -> 64.dp.coerceAtMost(tuneHeroRoom)
                        else                       -> 0.dp
                    }
                    // Hero takes the remainder so the zones sum to flexBase (no gap).
                    // On a very short tile the floor relaxes to whatever is left, so the
                    // hero can never push the preset strip past the tile edge.
                    val heroFloor = minOf(HERO_MIN_DP.dp, tuneHeroRoom.coerceAtLeast(0.dp))
                    val heroHeight = (tuneHeroRoom - tuneRowH).coerceIn(heroFloor, 340.dp)
                    // Logo size is independent of the row (slider-driven; may overflow).
                    val heroArtSize = if (showArt)
                        (96.dp * heroImageScale).coerceIn(32.dp, 280.dp)
                    else 0.dp

                    // ── Hero (+ station artwork) ──────────────────────────────
                    Box(
                        // zIndex lifts the (possibly oversized) logo above the tune
                        // row and presets so it stays visible at any size.
                        modifier = Modifier.height(heroHeight).fillMaxWidth().zIndex(1f),
                        contentAlignment = if (wide) Alignment.CenterStart else Alignment.Center
                    ) {
                        HeroBlock(
                            state = state,
                            artwork = if (showArt) heroArtwork else null,
                            artSize = heroArtSize,
                            tunedPresetName = if (!showLogos) tunedPreset?.name?.takeIf { it.isNotBlank() }
                                else tunedPreset?.let { preset ->
                                    // Match the preset button: the logo file name wins when a
                                    // folder logo is matched, unless the user renamed it.
                                    presetArtwork(
                                        rootArtwork, preset.imageUri, preset.frequency,
                                        preset.name, preset.manualName
                                    )?.stationName?.takeIf { it.isNotBlank() }
                                        ?: preset.name.takeIf { it.isNotBlank() }
                                },
                            showRds = showRds,
                            compact = compact,
                            contentColor = heroText,
                            heroFont = heroFont,
                            waiting = waitingForRadio,
                            textScale = heroFontScale
                        )
                    }

                    // ── Tune ruler flanked by seek/step arrows ────────────────
                    if (showTuneBar || wantControls) {
                        Spacer(Modifier.height(gap))
                        TuneControlsRow(
                            state = state,
                            canTune = canTune,
                            accent = accent,
                            dimColor = dimColor,
                            freqColor = freqColor,
                            showTune = tuneH > 0.dp,
                            showSeek = showSeekButtons,
                            showStep = showStepButtons,
                            hybrid = hybridTuneButtons,
                            heightDp = tuneRowH.value.toInt(),
                            scaleFactor = tuneScale,
                            onSeekDown = onSeekDown, onSeekUp = onSeekUp,
                            onStepDown = onStepDown, onStepUp = onStepUp,
                            onTune = onTune,
                            waiting = waitingForRadio,
                            freqScale = freqFontScale
                        )
                    }

                    // ── RDS text (radio text) below the tune row ──────────────
                    // Always present (fixed height) so the controls never jump; the text
                    // fits the ruler width with constant padding and no fade.
                    if (showRtBar) {
                        Spacer(Modifier.height(gap))
                        var rdsInset = 0.dp
                        if (hybridTuneButtons) {
                            rdsInset += 58.dp + gap
                        } else {
                            if (showStepButtons) rdsInset += 50.dp + gap
                            if (showSeekButtons) rdsInset += 72.dp + gap
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rtH)
                                .padding(horizontal = rdsInset),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            val rt = state.rt
                            val rtText = when {
                                waitingForRadio -> "Please wait for radio tuner to get connected"
                                !rt.isNullOrBlank() -> rt
                                else -> null
                            }
                            if (rtText != null) {
                                Text(
                                    text = rtText,
                                    color = if (waitingForRadio) accent else dimColor.copy(alpha = 0.95f),
                                    fontSize = (10 * rdsFontScale).sp,
                                    fontFamily = rdsFont,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // ── Presets: up to 6 per row, second row when needed ─────
                    if (showPresets) {
                        Spacer(Modifier.height(gapBeforePresets))
                        PresetGrid(
                            presetCount = presetCount,
                            presets = presets,
                            artwork = presetArtworkList,
                            state = state,
                            canTune = canTune,
                            isLightMode = isLightMode,
                            accent = presetAccent,
                            contentColor = presetText,
                            dimColor = dimColor,
                            freqColor = freqText,
                            borderColor = borderColor,
                            chipInactiveBg = chipInactiveBg,
                            tileHeight = rowH.value.toInt(),
                            showLabels = showPresetLabels,
                            mode = presetImageMode,
                            onTune = onTune,
                            onSave = savePreset,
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

// ── Status strip ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun StatusStrip(
    state: RadioState,
    accent: Color,
    contentColor: Color,
    dimColor: Color,
    borderColor: Color,
    chipInactiveBg: Color,
    chipActiveText: Color,
    compact: Boolean,
    showRds: Boolean,
    psFont: FontFamily,
    onSetLocalSeek: (Boolean) -> Unit,
    onSetAudioSource: (Boolean) -> Unit,
    onChangeBand: () -> Unit,
    logoAreaLabel: String = "",
    onLogoAreaLongPress: () -> Unit = {}
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
        if (!state.isAm) {
            // Single BAND chip: the tuner only exposes a cyclic changeBand(), so
            // tapping cycles FM1→FM2→FM3 (and back); the label shows the current band.
            val bandName = when (state.band) { 0 -> "FM1"; 1 -> "FM2"; 2 -> "FM3"; else -> "FM" }
            StatusChip(
                label = bandName, active = true, clickable = true,
                accent = accent, contentColor = contentColor, dimColor = dimColor,
                borderColor = borderColor, chipInactiveBg = chipInactiveBg, chipActiveText = chipActiveText,
                onClick = { TapSound.play(); onChangeBand() }
            )
        }

        val stereoOn = state.stereo == true && state.isFm
        Box(
            modifier = Modifier
                .size(if (compact) 21.dp else 23.dp)
                .clip(CircleShape)
                .background(if (stereoOn) accent.copy(alpha = 0.85f) else chipInactiveBg)
                .border(1.dp, if (stereoOn) accent else borderColor.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "ST",
                color = if (stereoOn) chipActiveText else dimColor.copy(alpha = 0.6f),
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        // Genre (PTY) sits right after the stereo indicator, with a small gap so it
        // never collides with the ST chip.
        if (showRds && !state.isAm) {
            val pty = ptyLabel(state.pty)
            if (pty.isNotEmpty()) {
                Text(
                    text = pty,
                    color = dimColor,
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Logo-area switch: a short tap only explains itself, a long press cycles
        // Home → Area 2 → Area 3 → No logos (see onLogoAreaLongPress).
        if (logoAreaLabel.isNotBlank()) {
            Box(
                modifier = Modifier
                    .height(23.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(chipInactiveBg)
                    .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                    .combinedClickable(
                        onClick = {
                            TapSound.play()
                            Toast.makeText(context, "Long press to change area", Toast.LENGTH_SHORT).show()
                        },
                        onLongClick = { TapSound.play(); onLogoAreaLongPress() }
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    logoAreaLabel,
                    color = contentColor.copy(alpha = 0.8f),
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }
        }

        StatusChip(
            label = if (state.localSeek == true) "LOC" else "DX",
            active = state.localSeek == true,
            clickable = state.canTuneFm,
            accent = accent, contentColor = contentColor, dimColor = dimColor,
            borderColor = borderColor, chipInactiveBg = chipInactiveBg, chipActiveText = chipActiveText,
            onClick = { TapSound.play(); onSetLocalSeek(state.localSeek != true) }
        )

        // Audio routing: only ever changed by the user (never tied to visibility).
        //
        // The label reports the CURRENT state, never the action, so "AUDIO ON" always
        // means the MCU is feeding radio audio to the speakers right now. The old
        // "MUTE"/"AUDIO" pair read like a button that mutes, which is exactly what
        // confused the driver.
        //
        // Tap  = toggle (release the audio source / take it back).
        // Hold = force a fresh "bring the radio audio in" request EVEN IF the chip
        //        already says AUDIO ON. That is the cure for a unit that is slow (or
        //        has lost) the automatic source switch: one long press re-kicks it
        //        instead of waiting for the MU to route audio by itself.
        val audioOn = state.audioSource == 4 || state.canReleaseAudioSource
        StatusChip(
            label = if (audioOn) "AUDIO ON" else "AUDIO OFF",
            active = audioOn,
            clickable = true,
            accent = accent, contentColor = contentColor, dimColor = dimColor,
            borderColor = borderColor, chipInactiveBg = chipInactiveBg, chipActiveText = chipActiveText,
            onClick = { TapSound.play(); onSetAudioSource(!audioOn) },
            onLongClick = { TapSound.play(); onSetAudioSource(true) }
        )
        }
        // RDS PS (program service) name under the band / stereo indications.
        // Always reserved (even when the PS is momentarily empty) so the controls
        // below never jump; the label sits 10 dp lower than before.
        if (showRds && !state.isAm) {
            val ps = state.rdsProgramService?.takeIf { it.isNotBlank() }
            Text(
                text = ps ?: "",
                color = accent,
                fontSize = 8.sp,
                fontFamily = psFont,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 2.dp, top = 14.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StatusChip(
    label: String,
    active: Boolean,
    clickable: Boolean,
    accent: Color,
    contentColor: Color,
    dimColor: Color,
    borderColor: Color,
    chipInactiveBg: Color,
    chipActiveText: Color,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .height(23.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (active) accent else chipInactiveBg)
            .border(1.dp, if (active) accent else borderColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
            .then(
                when {
                    !clickable -> Modifier
                    onLongClick != null -> Modifier.combinedClickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                    else -> Modifier.clickable(onClick = onClick)
                }
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = when {
                active    -> chipActiveText
                clickable -> contentColor.copy(alpha = 0.75f)
                else      -> dimColor.copy(alpha = 0.75f)
            },
            fontSize = 8.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1
        )
    }
}

// ── Hero: big bold station name with the logo on the right ────────────────────

@Composable
internal fun HeroBlock(
    state: RadioState,
    artwork: ArtworkMatch?,
    artSize: Dp,
    tunedPresetName: String?,
    showRds: Boolean,
    compact: Boolean,
    contentColor: Color,
    heroFont: FontFamily,
    waiting: Boolean = false,
    textScale: Float = 1.0f,
    showLogo: Boolean = true
) {
    val freq = state.frequency
    // Station name comes only from a preset or the logo file name — never from RDS PS
    // (the PS is shown separately under the strip). No name → show the frequency.
    val stationName = tunedPresetName?.takeIf { it.isNotBlank() }
        ?: artwork?.stationName?.takeIf { it.isNotBlank() }
    val name = when {
        waiting          -> "Open Launcher Radio"
        stationName != null -> stationName
        freq != null     -> formatRadioFrequency(freq)
        else             -> "----"
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // The hero row has a hard minimum height (see the widget's height budget). The
        // custom display font's DEFAULT line box is nearly 2× its font size, so the big
        // station name used to have its top and bottom sliced off once the row got
        // tight. Pin the line height to the font size and cap the size to the row.
        val baseSp = when {
            compact -> 24f
            waiting -> 30f
            // One fixed size for both the station name and the frequency fallback so
            // the hero never changes size between logo / no-logo.
            else    -> 44f
        } * textScale
        val capSp = with(LocalDensity.current) { (maxHeight * 0.80f).toSp().value }
        val heroSp = minOf(baseSp, capSp).coerceAtLeast(9f)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = name,
                color = contentColor,
                fontSize = heroSp.sp,
                lineHeight = (heroSp * 1.02f).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = heroFont,
                letterSpacing = 0.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp)
            )
            if (showLogo && artwork != null) {
                AsyncImage(
                    model = artwork.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    // requiredSize bypasses the parent height constraint, so the
                    // logo can render larger than the hero row (the "trick").
                    modifier = Modifier.requiredSize(if (compact) 40.dp else artSize)
                )
            }
        }
    }
}

// ── Tune row: ruler in the middle, seek/step arrows on the outer edges ────────
// Frameless large glyphs (no button frame) so they read as directional controls,
// not as four separate tiles. SEEK = double chevron, STEP = single chevron.

@Composable
internal fun TuneControlsRow(
    state: RadioState,
    canTune: Boolean,
    accent: Color,
    dimColor: Color,
    freqColor: Color?,
    showTune: Boolean,
    showSeek: Boolean,
    showStep: Boolean,
    hybrid: Boolean = false,
    heightDp: Int,
    scaleFactor: Float,
    onSeekDown: () -> Unit,
    onSeekUp: () -> Unit,
    onStepDown: () -> Unit,
    onStepUp: () -> Unit,
    onTune: (Int) -> Unit,
    waiting: Boolean = false,
    freqScale: Float = 1.0f
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(heightDp.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // The flanking arrows are part of the same control as the ruler, so they grow
        // with it (never below the legacy sizes on a short tile).
        val arrowScale = if (scaleFactor <= 0f) 1f else scaleFactor.coerceIn(1f, 1.45f)
        if (hybrid) {
            // One combined button on each side: tap = fine step, long-press = seek.
            ArrowGlyph(
                icon = Icons.Filled.KeyboardDoubleArrowLeft,
                contentDescription = "Tap to step down, hold to seek down",
                enabled = canTune, accent = accent, dimColor = dimColor,
                iconSize = 38.dp * arrowScale, boxSize = 58.dp * arrowScale,
                onClick = { onStepDown() },
                onLongClick = { onSeekDown() }
            )
        } else {
            // Seek (double chevron) sits at the outer edge, step (single) just inside it,
            // with a small gap between them so the ruler keeps the maximum width.
            if (showSeek) ArrowGlyph(Icons.Filled.KeyboardDoubleArrowLeft, "Seek down", canTune, accent, dimColor, 46.dp * arrowScale, 72.dp * arrowScale) { onSeekDown() }
            if (showStep) ArrowGlyph(Icons.Filled.ChevronLeft, "Step down", canTune, accent, dimColor, 32.dp * arrowScale, 50.dp * arrowScale) { onStepDown() }
        }

        if (showTune) {
            TuneBar(
                state = state,
                onTune = onTune,
                scaleFactor = scaleFactor,
                lineColor = (freqColor?.copy(alpha = 0.55f) ?: dimColor).toArgb(),
                valueColor = (freqColor ?: accent).toArgb(),
                waiting = waiting,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        } else {
            // No ruler: centre the frequency label in its place so there is still a
            // frequency readout in the same format.
            val f = state.frequency
            if (f != null) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text(
                        text = formatRadioFrequency(f),
                        color = freqColor ?: accent,
                        fontSize = (22 * freqScale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }

        if (hybrid) {
            ArrowGlyph(
                icon = Icons.Filled.KeyboardDoubleArrowRight,
                contentDescription = "Tap to step up, hold to seek up",
                enabled = canTune, accent = accent, dimColor = dimColor,
                iconSize = 38.dp * arrowScale, boxSize = 58.dp * arrowScale,
                onClick = { onStepUp() },
                onLongClick = { onSeekUp() }
            )
        } else {
            if (showStep) ArrowGlyph(Icons.Filled.ChevronRight, "Step up", canTune, accent, dimColor, 32.dp * arrowScale, 50.dp * arrowScale) { onStepUp() }
            if (showSeek) ArrowGlyph(Icons.Filled.KeyboardDoubleArrowRight, "Seek up", canTune, accent, dimColor, 46.dp * arrowScale, 72.dp * arrowScale) { onSeekUp() }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ArrowGlyph(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    accent: Color,
    dimColor: Color,
    iconSize: Dp,
    boxSize: Dp = 64.dp,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.82f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tune button press scale"
    )
    val click = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = { TapSound.play(); onClick() },
            onLongClick = { TapSound.play(); onLongClick() }
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) { TapSound.play(); onClick() }
    }
    Box(
        modifier = Modifier
            .size(boxSize)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(click),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) accent else dimColor.copy(alpha = 0.35f),
            // Nudge the glyph up so it reads centred on the ruler's horizontal line.
            modifier = Modifier.size(iconSize).offset(y = (-4).dp)
        )
    }
}

// ── Manual tune bar (classic View bridged into Compose) ──────────────────────

@Composable
internal fun TuneBar(
    state: RadioState,
    onTune: (Int) -> Unit,
    scaleFactor: Float,
    lineColor: Int,
    valueColor: Int,
    modifier: Modifier = Modifier,
    waiting: Boolean = false
) {
    AndroidView(
        factory = { ctx -> ManualTuneBar(ctx) { freq -> onTune(freq) } },
        update = { bar ->
            bar.setMetrics(scaleFactor, lineColor, valueColor)
            bar.setWaiting(waiting)
            bar.showStation(state)
        },
        modifier = modifier
    )
}

// ── Presets: up to 6 per row, frequency-matched artwork, station names ──────

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PresetGrid(
    presetCount: Int,
    presets: List<RadioPreset>,
    artwork: List<RadioArtwork>,
    state: RadioState,
    canTune: Boolean,
    isLightMode: Boolean,
    accent: Color,
    contentColor: Color,
    dimColor: Color,
    freqColor: Color,
    borderColor: Color,
    chipInactiveBg: Color,
    tileHeight: Int,
    showLabels: Boolean,
    mode: PresetImageMode,
    onTune: (Int) -> Unit,
    onSave: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    isEditing: Boolean,
    hardwareSlots: Int = 6,
    onRecallHardwarePreset: (Int, Int) -> Unit = { _, _ -> },
    showLogos: Boolean = true
) {
    val indices = (0 until presetCount.coerceAtLeast(1)).toList()
    // Two rows split evenly: 8 → 4+4, 10 → 5+5, 12 → 6+6. 4/5/6 stay on one line.
    val perRow = if (presetCount > 6) (presetCount + 1) / 2 else presetCount
    val rows = indices.chunked(perRow)
    // Sticky hardware-bank selection: the last recalled preset slot stays
    // highlighted after an ordinary tune/seek (the steering wheel's prev/next is
    // anchored at that slot). Updated whenever the tuner reports a recalled slot.
    var lastBankSlot by remember { mutableStateOf(-1) }
    LaunchedEffect(state.presetPosition) {
        val p = state.presetPosition
        if (p != null && p in 1..6) lastBankSlot = p - 1
    }
    // Fixed total height + equal-weight rows: guarantees every preset row is EXACTLY
    // the same height (the second row used to stretch on short tiles).
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((rows.size * tileHeight).dp + (4 * (rows.size - 1)).dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { index ->
                    val preset = presets.getOrNull(index)
                    val freq = preset?.frequency ?: 0
                    val art = if (!showLogos) null else presetArtwork(
                        artwork = artwork,
                        manualImageUri = preset?.imageUri,
                        firmwareFrequency = freq,
                        manualName = preset?.name,
                        nameIsManual = preset?.manualName ?: false
                    )
                    val displayName = art?.stationName?.takeIf { it.isNotBlank() }
                        ?: preset?.name?.takeIf { it.isNotBlank() }
                    val liveFreq = state.frequency
                    val tuned = freq > 0 && liveFreq != null && kotlin.math.abs(freq - liveFreq) < 5
                    // The hardware-bank "anchor" is shown by the DOT only; the border
                    // lights solely on the preset matching the live frequency (works
                    // whether the tuning came from a recall, seek or manual tune).
                    val bankSelected = index == lastBankSlot
                    val highlighted = tuned
                    val tileBorder = when {
                        highlighted && isLightMode -> Color(0xFF222222)
                        highlighted                -> accent
                        isLightMode          -> Color(0xFFCCCCCC)
                        else                 -> borderColor
                    }
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val rippleAlpha by animateFloatAsState(
                        targetValue = if (pressed) 0.45f else 0f,
                        animationSpec = tween(durationMillis = 160),
                        label = "preset tap ripple"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(1.dp, tileBorder, RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    highlighted && !isLightMode -> accent.copy(alpha = 0.12f)
                                    isLightMode          -> Color.Transparent
                                    else                 -> chipInactiveBg.copy(alpha = 0.35f)
                                }
                            )
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = null,
                                enabled = !isEditing,
                                onClick = {
                                    if (freq > 0 && canTune) {
                                        TapSound.play()
                                        // Slots 1..6 recall the hardware bank so the
                                        // steering wheel stays in lock-step with the tile.
                                        if (index < hardwareSlots) onRecallHardwarePreset(index + 1, freq)
                                        else onTune(freq)
                                    }
                                },
                                onLongClick = {
                                    // Always open Edit / Replace (Replace = save live).
                                    TapSound.play()
                                    onEdit(index)
                                }
                            )
                    ) {
                        if (art != null) {
                            when (mode) {
                                PresetImageMode.CENTER_INSET -> {
                                    // 60%-width centred icon with name + frequency in the border.
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        if (showLabels) {
                                            Text(
                                                text = displayName ?: formatRadioFrequency(freq),
                                                color = contentColor,
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 2.dp)
                                            )
                                        }
                                        AsyncImage(
                                            model = art.uri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth(0.6f)
                                                .fillMaxHeight(0.5f)
                                        )
                                        if (showLabels && freq > 0) {
                                            Text(
                                                text = formatRadioFrequency(freq),
                                                color = freqColor,
                                                fontSize = 7.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                PresetImageMode.LEFT_THUMB -> {
                                    // Image on the left (~80% height), text to its right.
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AsyncImage(
                                            model = art.uri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxHeight(0.8f)
                                                .aspectRatio(1f)
                                        )
                                        if (showLabels) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.Start
                                            ) {
                                                Text(
                                                    text = displayName ?: formatRadioFrequency(freq),
                                                    color = contentColor,
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (freq > 0) {
                                                    Text(
                                                        text = formatRadioFrequency(freq),
                                                        color = freqColor,
                                                        fontSize = 7.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    AsyncImage(
                                        model = art.uri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (showLabels) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.30f))
                                        )
                                        Text(
                                            text = displayName ?: formatRadioFrequency(freq),
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(horizontal = 4.dp, vertical = 3.dp)
                                        )
                                        if (freq > 0) {
                                            Text(
                                                text = formatRadioFrequency(freq),
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 7.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(horizontal = 4.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (freq > 0) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = displayName ?: formatRadioFrequency(freq),
                                    color = if (highlighted) accent else contentColor,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                Text(
                                    text = formatRadioFrequency(freq),
                                    color = if (highlighted) accent.copy(alpha = 0.85f) else freqColor,
                                    fontSize = 7.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "P${index + 1}",
                                    color = dimColor.copy(alpha = 0.8f),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        // Hardware-synced dot: this slot is mirrored to the tuner's
                        // memory bank and is reachable from the steering wheel. The
                        // active (last recalled) bank slot stands out in the accent
                        // colour; the rest stay blue.
                        if (index < hardwareSlots) {
                            val dotColor = if (bankSelected) accent else Color(0xFF1E88E5)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(3.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(1.dp, if (isLightMode) Color.White else Color.Black, CircleShape)
                            )
                        }
                        // Tap ripple: a colour overlay that blooms within the button
                        // face (drawn over the artwork) so a tap registers visually.
                        if (rippleAlpha > 0f) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                accent.copy(alpha = rippleAlpha),
                                                accent.copy(alpha = rippleAlpha * 0.5f),
                                                Color.Transparent
                                            ),
                                            radius = 220f
                                        )
                                    )
                            )
                        }
                    }
                }
                // Keep a full row the same width when the last row is short.
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// ── AM / offline states ──────────────────────────────────────────────────────

@Composable
internal fun ReturnToFmPanel(
    state: RadioState,
    accent: Color,
    contentColor: Color,
    dimColor: Color,
    onReturnToFm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "AM",
            color = contentColor.copy(alpha = 0.9f),
            fontSize = 30.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (state.returningToFm) "SWITCHING TO FM…" else "AM IS NOT SUPPORTED",
            color = contentColor,
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(
            "The launcher keeps FM only",
            color = dimColor,
            fontSize = 7.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .height(28.dp)
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                .clip(RoundedCornerShape(3.dp))
                .clickable(enabled = !state.returningToFm) { TapSound.play(); onReturnToFm() }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "RETURN TO FM",
                color = accent,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
internal fun CenterNotice(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    accent: Color,
    contentColor: Color,
    dimColor: Color
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = accent.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(7.dp))
        Text(
            title,
            color = contentColor.copy(alpha = 0.9f),
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
        Spacer(Modifier.height(3.dp))
        Text(
            detail,
            color = dimColor,
            fontSize = 7.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            lineHeight = 10.sp,
            maxLines = 3
        )
    }
}
