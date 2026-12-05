package com.openlauncher.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.openlauncher.app.data.DayNightMode
import com.openlauncher.app.data.SidebarPosition
import com.openlauncher.app.data.GradientDirection
import com.openlauncher.app.data.AppFont
import com.openlauncher.app.data.ParticleEffect
import com.openlauncher.app.data.widgetLayoutFor
import com.openlauncher.app.data.telegram.IncomingTelegramMessage
import com.openlauncher.app.data.telegram.TelegramBot
import com.openlauncher.app.model.NavDestination
import com.openlauncher.app.service.FloatingPanelService
import com.openlauncher.app.service.MediaListenerService

import com.openlauncher.app.ui.components.ParticleOverlay
import com.openlauncher.app.ui.components.RadioChangePopup
import com.openlauncher.app.ui.components.RetroDisplayOverlay
import com.openlauncher.app.ui.components.Sidebar
import com.openlauncher.app.ui.components.VideoWallpaperLayer
import com.openlauncher.app.ui.screen.*
import com.openlauncher.app.ui.theme.LocalUiScales
import com.openlauncher.app.ui.theme.OpenLauncherTheme
import com.openlauncher.app.ui.theme.RetroBackground
import com.openlauncher.app.ui.theme.RetroPrimary
import com.openlauncher.app.ui.theme.UiScales
import com.openlauncher.app.util.AlertSound
import com.openlauncher.app.util.TapSound
import com.openlauncher.app.util.VolumeController
import com.openlauncher.app.viewmodel.LauncherViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Swipe direction for home-page navigation (2×2 grid — no diagonals). */
private enum class SwipeDir { NONE, LEFT, RIGHT, UP, DOWN }

class MainActivity : ComponentActivity() {

    private val vm: LauncherViewModel by viewModels()
    private var autoLaunchDone = false

    // Bump when the setup wizard gets a meaningful revamp — forces it to show
    // once on installs that already completed an older wizard.
    private val ONBOARDING_WIZARD_VERSION = 2

    // Compose state held by the activity: whether the launcher is currently in
    // the foreground. The video wallpaper pauses itself while false (onStop).
    private val launcherInForeground = mutableStateOf(true)

    private val locationPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            vm.startLocationUpdates()
        }
    }

    private fun checkAndRequestLocationPermission() {
        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) {
            locationPermissions.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            vm.startLocationUpdates()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
            vm.startLocationUpdates()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()
        checkAndRequestLocationPermission()

        setContent {
            // Toast channel for transient notices (profile lock, blocked edits, …).
            LaunchedEffect(Unit) {
                vm.toast.collect { msg ->
                    android.widget.Toast.makeText(this@MainActivity, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            val settingsLoaded by vm.settingsLoaded.collectAsStateWithLifecycle()
            val settings       by vm.settings.collectAsStateWithLifecycle()
            val nav            by vm.nav.collectAsStateWithLifecycle()
            val apps        by vm.apps.collectAsStateWithLifecycle()
            val appsLoading by vm.appsLoading.collectAsStateWithLifecycle()
            val nowPlaying  by vm.nowPlaying.collectAsStateWithLifecycle()
            val weather     by vm.weather.collectAsStateWithLifecycle()
            val weatherError by vm.weatherError.collectAsStateWithLifecycle()
            val isWeatherRefreshing by vm.isWeatherRefreshing.collectAsStateWithLifecycle()
            val location    by vm.location.collectAsStateWithLifecycle()
            val bearing     by vm.compassBearing.collectAsStateWithLifecycle()
            val isWifi      by vm.isWifi.collectAsStateWithLifecycle()
            val isData      by vm.isData.collectAsStateWithLifecycle()
            val isOnline    by vm.isOnline.collectAsStateWithLifecycle()
            val isBluetoothOn by vm.isBluetoothOn.collectAsStateWithLifecycle()
            val isBluetoothConnected by vm.isBluetoothConnected.collectAsStateWithLifecycle()
            val isDayModeVM by vm.isDayMode.collectAsStateWithLifecycle()
            val isScreenBlanked by vm.isScreenBlanked.collectAsStateWithLifecycle()
            val hardwareRadio by vm.hardwareRadio.collectAsStateWithLifecycle()
            val nwdRadioState by vm.nwdRadioState.collectAsStateWithLifecycle()
            val radioPopup by vm.radioPopup.collectAsStateWithLifecycle()
            val mediaSessions by MediaListenerService.sessions.collectAsStateWithLifecycle()
            val rearrangeMode by vm.rearrangeMode.collectAsStateWithLifecycle()
            val carPhase by vm.carPhase.collectAsStateWithLifecycle()
            val networkSpeed by vm.networkSpeed.collectAsStateWithLifecycle()
            val soundSpectrum by vm.soundSpectrum.collectAsStateWithLifecycle()
            val soundVisualizerAvailable by vm.soundVisualizerAvailable.collectAsStateWithLifecycle()
            val soundVisualizerHasSignal by vm.soundVisualizerHasSignal.collectAsStateWithLifecycle()
            val soundVisualizerStatus by vm.soundVisualizerStatus.collectAsStateWithLifecycle()
            val systemIsDark = isSystemInDarkTheme()
            val isCustom = settings.dayNightMode == DayNightMode.CUSTOM
            // Retro LCD easter egg: force the dark phosphor look regardless of
            // the day/night setting — the green-on-black palette is inherently dark.
            val retroOn = settings.retroThemeEnabled
            val isDayMode = if (retroOn) false
                else if (settings.dayNightMode == DayNightMode.SYSTEM) !systemIsDark else isDayModeVM
            val appPickerTarget by vm.appPickerTarget.collectAsStateWithLifecycle()
            val profileSwitchedAt by vm.profileSwitchedAt.collectAsStateWithLifecycle()

            // ── Telegram remote messages ──────────────────────────────────────
            // FIFO queue so every message is shown and acknowledged in order
            // (a single slot would silently drop + never-ack earlier messages).
            val telegramQueue = remember { mutableStateListOf<TgBanner>() }
            var telegramWarn by remember { mutableStateOf<TgWarn?>(null) }
            var telegramTrackJob by remember { mutableStateOf<Job?>(null) }
            val tgScope = rememberCoroutineScope()
            val tgSettings by rememberUpdatedState(settings)
            val tgLocation by rememberUpdatedState(location)
            val tgBearing by rememberUpdatedState(bearing)
            val tgIsWifi by rememberUpdatedState(isWifi)
            val tgIsData by rememberUpdatedState(isData)

            fun tgSend(chatId: Long, text: String) {
                val token = tgSettings.telegramBotToken
                tgScope.launch {
                    if (TelegramBot.send(token, chatId, text)) TelegramBot.log("→ ${text.take(48)}")
                    else TelegramBot.log("Send failed")
                }
            }

            fun tgAck(chatId: Long) {
                if (tgSettings.telegramReadReceipts) tgSend(chatId, "✅ Read")
            }

            fun startTrack(chatId: Long, minutes: Int) {
                telegramTrackJob?.cancel()
                telegramTrackJob = tgScope.launch {
                    val endAt = SystemClock.elapsedRealtime() + minutes * 60_000L
                    tgSend(chatId, "🛰 Tracking for $minutes min")
                    while (SystemClock.elapsedRealtime() < endAt) {
                        val loc = tgLocation
                        if (loc != null) {
                            val spd = loc.speedMps * 3.6f
                            val dir = bearingToCompass(tgBearing)
                            tgSend(chatId, "🛰 %.0f km/h · %s · %.5f, %.5f\nhttps://maps.google.com/?q=%.5f,%.5f"
                                .format(spd, dir, loc.latitude, loc.longitude, loc.latitude, loc.longitude))
                        }
                        delay(60_000L)
                    }
                    telegramTrackJob = null
                    tgSend(chatId, "✅ Tracking finished")
                }
            }

            fun handleTelegram(m: IncomingTelegramMessage) {
                val s = tgSettings
                if (!s.telegramEnabled) return
                val entries = s.telegramAllowedSenders.split(',')
                    .map { it.trim() }.filter { it.isNotEmpty() }
                val allowAll = entries.any { it.equals("@all", true) || it.equals("all", true) || it == "*" }
                val allowed = allowAll || entries.any { e ->
                    if (e.startsWith("@")) {
                        m.fromUsername.isNotEmpty() && e.substring(1).equals(m.fromUsername, ignoreCase = true)
                    } else {
                        e.toLongOrNull() == m.fromId
                    }
                }
                if (!allowed) {
                    TelegramBot.log("Ignored ${m.fromName} @${m.fromUsername} (not allowed)")
                    return
                }
                val ageMin = (System.currentTimeMillis() / 1000 - m.dateSec) / 60.0
                if (ageMin > s.telegramLookbackHours * 60.0) {
                    TelegramBot.log("Ignored old message from ${m.fromName}")
                    return
                }
                TelegramBot.log("← ${m.fromName}: ${m.text.take(48)}")
                // Priority markers ($1 / $2 / $3) — stripped from the text, then
                // trigger one of three distinct alert sounds on the unit.
                val raw = m.text
                val priority = listOf(3, 2, 1).firstOrNull { p -> raw.contains("$$p") } ?: 0
                val clean = raw.replace(Regex("\\$[123]"), "").trim()
                if (priority > 0) AlertSound.play(priority)
                val cmd = clean
                when {
                    cmd.equals("?", ignoreCase = true) || cmd.equals("help", ignoreCase = true) -> {
                        val cmds = buildList {
                            if (s.telegramCommandGps) add("GPS")
                            if (s.telegramCommandTrack) add("TRACK [minutes]")
                            if (s.telegramCommandStatus) add("STATUS")
                            if (s.telegramCommandWarn) add("WARN <text>")
                            if (s.telegramCommandClear) add("CLEAR")
                        }.joinToString(", ")
                        tgSend(m.chatId, "🤖 Remote commands: $cmds\n\nAdd \$1, \$2 or \$3 to any message for an alert tone on the unit.")
                    }
                    s.telegramCommandWarn && cmd.startsWith("WARN", ignoreCase = true) -> {
                        val t = cmd.substringAfter(" ", "").ifBlank { cmd }
                        telegramWarn = TgWarn(m.chatId, t, SystemClock.elapsedRealtime())
                    }
                    s.telegramCommandClear && cmd.equals("CLEAR", ignoreCase = true) -> {
                        telegramTrackJob?.cancel(); telegramTrackJob = null
                        telegramQueue.clear(); telegramWarn = null
                        tgSend(m.chatId, "✅ Cleared")
                    }
                    s.telegramCommandGps && cmd.equals("GPS", ignoreCase = true) -> {
                        val loc = tgLocation
                        if (loc == null) tgSend(m.chatId, "📍 No GPS fix yet")
                        else tgSend(m.chatId, "📍 %.5f, %.5f\nhttps://maps.google.com/?q=%.5f,%.5f"
                            .format(loc.latitude, loc.longitude, loc.latitude, loc.longitude))
                    }
                    s.telegramCommandTrack && cmd.startsWith("TRACK", ignoreCase = true) -> {
                        val mins = cmd.substringAfter(" ", "3").trim().toIntOrNull()?.coerceIn(1, 60) ?: 3
                        startTrack(m.chatId, mins)
                    }
                    s.telegramCommandStatus && cmd.equals("STATUS", ignoreCase = true) -> {
                        val loc = tgLocation
                        val spd = (loc?.speedMps ?: 0f) * 3.6f
                        val profile = s.profileNames.getOrElse(s.activeProfile) { "Driver ${s.activeProfile + 1}" }
                        val batt = batteryLevel(this@MainActivity)
                        val uptime = SystemClock.elapsedRealtime() / 60_000L
                        val locStr = loc?.let { "%.5f, %.5f".format(it.latitude, it.longitude) } ?: "no fix"
                        val network = when {
                            tgIsWifi -> "Wi-Fi"
                            tgIsData -> "Mobile data"
                            else -> "Offline"
                        }
                        val senders = s.telegramAllowedSenders.ifBlank { "none" }
                        tgSend(m.chatId, "🚗 Status\nSpeed: %.0f km/h\nGPS: %s\nProfile: %s\nBattery: %d%%\nUptime: %d min\nNetwork: %s\nAllowed senders: %s"
                            .format(spd, locStr, profile, batt, uptime, network, senders))
                    }
                    else -> telegramQueue.add(TgBanner(m.chatId, m.fromName, clean, SystemClock.elapsedRealtime()))
                }
            }

            // Register the listener once, then keep polling in sync with settings
            LaunchedEffect(Unit) { TelegramBot.listener = { handleTelegram(it) } }
            LaunchedEffect(settings.telegramEnabled, settings.telegramBotToken) {
                if (settings.telegramEnabled && settings.telegramBotToken.isNotBlank()) {
                    TelegramBot.start(settings.telegramBotToken)
                } else {
                    TelegramBot.stop()
                }
            }
            // Auto-dismiss the head of the queue (read receipt on timeout), then
            // the next message becomes the head and gets its own timer.
            LaunchedEffect(
                telegramQueue.firstOrNull(), telegramWarn,
                settings.telegramAutoDismiss, settings.telegramDismissSeconds
            ) {
                val b = telegramQueue.firstOrNull() ?: return@LaunchedEffect
                if (!settings.telegramAutoDismiss) return@LaunchedEffect
                if (telegramWarn != null) return@LaunchedEffect  // pause while a WARN is pinned
                delay(settings.telegramDismissSeconds * 1000L)
                if (telegramQueue.firstOrNull() == b) {
                    telegramQueue.removeAt(0)
                    tgAck(b.chatId)
                }
            }

            LaunchedEffect(settings.volumeProtocol) {
                VolumeController.setProtocol(settings.volumeProtocol)
            }

            // Auto-launch a chosen app once per session, after a configurable delay.
            LaunchedEffect(settingsLoaded) {
                if (settingsLoaded && !autoLaunchDone && settings.autoLaunchEnabled && settings.autoLaunchPackage.isNotEmpty()) {
                    autoLaunchDone = true
                    kotlinx.coroutines.delay(settings.autoLaunchDelaySec * 1000L)
                    vm.launchApp(settings.autoLaunchPackage)
                }
            }

            // Keep the tap-sound util in sync with settings.
            LaunchedEffect(settings.tapSoundEnabled, settings.tapSoundType) {
                TapSound.enabled = settings.tapSoundEnabled
                TapSound.type = settings.tapSoundType
            }

            // Start/stop the floating quick-controls service with its toggle.
            LaunchedEffect(settings.floatingPanelEnabled) {
                if (settings.floatingPanelEnabled) {
                    FloatingPanelService.start(this@MainActivity)
                } else {
                    FloatingPanelService.stop(this@MainActivity)
                }
            }

            // RECORD_AUDIO enables the spectrum visualizer's master-audio capture
            // (REMOTE_SUBMIX) and the output-mix fallback on some ROMs.
            val recordAudioLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted -> vm.setRecordAudioGranted(granted) }
            LaunchedEffect(settings.showSpectrum) {
                if (settings.showSpectrum) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    vm.setRecordAudioGranted(granted)
                    if (!granted) recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else {
                    vm.setRecordAudioGranted(false)
                }
            }

            // System Back returns to home; on the home screen it is consumed so the
            // system never re-launches the launcher (which caused a visible reload flicker).
            BackHandler {
                if (nav != NavDestination.HOME) {
                    vm.navigate(NavDestination.HOME)
                }
            }

            val accent         = if (retroOn) RetroPrimary else Color(settings.accentColor)
            val bg             = if (retroOn) {
                RetroBackground
            } else if (isCustom && settings.useCustomBackgroundColor) {
                Color(settings.backgroundColor)
            } else {
                if (isDayMode) Color(0xFFEEEEEE) else Color.Black
            }
            val textColor      = if (retroOn) {
                Color.White
            } else if (isDayMode) {
                Color(0xFF111111)
            } else if (isCustom) {
                Color(settings.fontColor)
            } else {
                Color.White
            }
            val bgGradientEnd  = Color(settings.gradientEndColor)
            val bgBrush        = if (isCustom && settings.useCustomBackgroundColor && settings.useGradient) {
                val colors = listOf(bg, bgGradientEnd)
                when (settings.gradientDirection) {
                    GradientDirection.TOP_TO_BOTTOM -> androidx.compose.ui.graphics.Brush.verticalGradient(colors)
                    GradientDirection.LEFT_TO_RIGHT -> androidx.compose.ui.graphics.Brush.horizontalGradient(colors)
                    GradientDirection.DIAGONAL -> androidx.compose.ui.graphics.Brush.linearGradient(colors)
                    GradientDirection.RADIAL -> androidx.compose.ui.graphics.Brush.radialGradient(colors)
                }
            } else null

            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density   = baseDensity.density * settings.uiScale,
                    fontScale = baseDensity.fontScale
                ),
                LocalUiScales provides UiScales(settings.textScale, settings.uiScale)
            ) {
                if (!settingsLoaded) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                } else OpenLauncherTheme(
                    accent     = accent,
                    background = bg,
                    textColor  = textColor,
                    fontBold   = settings.fontBold,
                    textScale  = settings.textScale,
                    appFont    = if (retroOn) AppFont.IBM_VGA_9X16 else settings.appFont,
                    isDayMode  = isDayMode,
                    isCustom   = isCustom,
                    useCustomBg = isCustom && settings.useCustomBackgroundColor && !retroOn,
                    helpTextColor = if (retroOn) null else settings.helpTextColor?.let { Color(it) }
                ) {
                // Wizard gate: shows on a fresh install (default false), and once
                // more on upgraded installs whenever the wizard itself was revamped
                // (onboardingVersion below the current wizard version).
                if (!settings.onboardingCompleted || settings.onboardingVersion < ONBOARDING_WIZARD_VERSION) {
                    OnboardingScreen(
                        accent = accent,
                        onComplete = {
                            vm.updateSettings {
                                copy(
                                    onboardingCompleted = true,
                                    onboardingVersion = ONBOARDING_WIZARD_VERSION
                                )
                            }
                            // Start location updates immediately upon completion
                            vm.startLocationUpdates()
                        }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().let { m ->
                        if (bgBrush != null) m.background(bgBrush) else m.background(bg)
                    }) {
                        // Optional wallpaper layer (static image — also the fallback
                        // behind the video wallpaper if the video can't decode)
                        if (settings.wallpaperUri.isNotEmpty()) {
                            // Re-key the image shortly after boot so a first attempt
                            // that ran before the SAF grant / storage was ready is retried.
                            var wallpaperRetry by remember { mutableIntStateOf(0) }
                            LaunchedEffect(settings.wallpaperUri) {
                                delay(1600)
                                wallpaperRetry++
                            }
                            key(wallpaperRetry) {
                                AsyncImage(
                                    model              = android.net.Uri.parse(settings.wallpaperUri),
                                    contentDescription = null,
                                    contentScale       = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier           = Modifier.fillMaxSize()
                                )
                            }
                            Box(modifier = Modifier.fillMaxSize()
                                .background(Color.Black.copy(alpha = settings.wallpaperDim)))
                        }

                        // Video wallpaper (muted, looping) — drawn above the static
                        // image; hidden in retro mode where the CRT look takes over.
                        if (settings.wallpaperVideoUri.isNotEmpty() && !retroOn) {
                            VideoWallpaperLayer(
                                videoUri = settings.wallpaperVideoUri,
                                dim      = settings.wallpaperDim,
                                visible  = launcherInForeground.value,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        val isBottomBar    = settings.sidebarPosition == SidebarPosition.BOTTOM
                        val layoutDivColor = if (isDayMode) Color(0xFFCCCCCC) else Color(0xFF1A1A1A)

                        val sidebarContent: @Composable () -> Unit = {
                            val sidebarDensity = Density(
                                density = baseDensity.density * (1.0f + (settings.uiScale - 1.0f) * 0.35f),
                                fontScale = baseDensity.fontScale
                            )
                            CompositionLocalProvider(LocalDensity provides sidebarDensity) {
                                Sidebar(
                                    currentDest   = nav,
                                    settings      = settings,
                                    isHorizontal  = isBottomBar,
                                    apps          = apps,
                                    installedIconFor = { pkg ->
                                        apps.find { it.packageName == pkg }?.icon
                                    },
                                    onNavigate    = { dest ->
                                        vm.cancelCarPlayPicker()
                                        vm.exitRearrangeMode()
                                        vm.navigate(dest)
                                    },
                                    onShortcutClick = { slot ->
                                        val shortcut = settings.shortcuts.getOrNull(slot)
                                        if (shortcut != null) {
                                            val page = shortcut.pageIndex
                                            if (page != null && page in 0..3) {
                                                vm.navigate(NavDestination.HOME)
                                                vm.setHomePage(page)
                                                // Optional side-effect so one tap both lands on
                                                // the radio screen and brings its sound in.
                                                // A request, never a toggle: repeat taps are safe.
                                                if (shortcut.radioAudioOn) {
                                                    vm.nwdRadio.setAudioSource(true)
                                                }
                                            } else if (shortcut.packageName.isNotEmpty()) {
                                                vm.launchApp(shortcut.packageName)
                                            }
                                        }
                                    },
                                    onShortcutAssignApp = { slot, pkg ->
                                        apps.find { it.packageName == pkg }?.let { vm.assignShortcut(slot, it) }
                                    },
                                    onShortcutRemove     = { slot -> vm.removeShortcut(slot) },
                                    onShortcutSetIcon    = { slot, icon -> vm.setShortcutIcon(slot, icon) },
                                    onShortcutSetPage    = { slot, page -> vm.setShortcutPage(slot, page) },
                                    onShortcutSetAudioOn = { slot, on -> vm.setShortcutAudioOn(slot, on) },
                                    onReorder            = { from, to -> vm.reorderShortcut(from, to) }
                                )
                            }
                        }

                        val mainPane: @Composable (Modifier) -> Unit = { paneModifier ->
                            // ── Main content pane ─────────────────────────────
                            AnimatedContent(
                                targetState   = nav,
                                transitionSpec = {
                                    fadeIn() + slideInHorizontally { it / 10 } togetherWith
                                    fadeOut() + slideOutHorizontally { -it / 10 }
                                },
                                modifier = paneModifier,
                                label    = "pane_transition"
                            ) { destination ->
                                when (destination) {
                                    NavDestination.VOLUME_CALIBRATION -> VolumeCalibrationScreen(
                                        currentProtocol = settings.volumeProtocol,
                                        accent = accent,
                                        isDayMode = isDayMode,
                                        onSelectProtocol = { id -> vm.setVolumeProtocol(id) },
                                        onBack = { vm.navigate(NavDestination.SETTINGS) }
                                    )

                                    NavDestination.HOME -> {
                                        val currentPage = settings.homePage.coerceIn(0, 3)
                                        var swipeDirection by remember { mutableStateOf(SwipeDir.NONE) }
                                        LaunchedEffect(currentPage) {
                                            delay(400)
                                            swipeDirection = SwipeDir.NONE
                                        }
                                        Box(modifier = Modifier.fillMaxSize()) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                                    .then(
                                                        if (!rearrangeMode) Modifier.pointerInput(currentPage) {
                                                            var startY = 0f
                                                            var totalX = 0f
                                                            var totalY = 0f
                                                            // Reserve the top strip for the Android notification-shade /
                                                            // taskbar pull-down so reaching for it never flips pages.
                                                            val topEdgeZone = size.height * 0.15f
                                                            detectDragGestures(
                                                                onDragStart = { offset ->
                                                                    startY = offset.y
                                                                    totalX = 0f
                                                                    totalY = 0f
                                                                },
                                                                onDragEnd = {
                                                                    val adx = abs(totalX)
                                                                    val ady = abs(totalY)
                                                                    val threshold = 40.dp.toPx()
                                                                    if (adx > threshold || ady > threshold) {
                                                                        if (adx > ady) {
                                                                            swipeDirection = if (totalX < 0) SwipeDir.LEFT else SwipeDir.RIGHT
                                                                            vm.setHomePage(currentPage xor 1)
                                                                        } else {
                                                                            val goingDown = totalY > 0
                                                                            if (goingDown && startY < topEdgeZone) {
                                                                                // top-edge pull — leave it for the system shade
                                                                            } else {
                                                                                swipeDirection = if (totalY < 0) SwipeDir.UP else SwipeDir.DOWN
                                                                                vm.setHomePage(currentPage xor 2)
                                                                            }
                                                                        }
                                                                    }
                                                                    totalX = 0f; totalY = 0f
                                                                },
                                                                onDragCancel = { totalX = 0f; totalY = 0f }
                                                            ) { _, dragAmount ->
                                                                totalX += dragAmount.x
                                                                totalY += dragAmount.y
                                                            }
                                                        } else Modifier
                                                    )
                                            ) {
                                                AnimatedContent(
                                                    targetState   = currentPage,
                                                    transitionSpec = {
                                                        when (swipeDirection) {
                                                            SwipeDir.LEFT  -> (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                                                            SwipeDir.RIGHT -> (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
                                                            SwipeDir.UP    -> (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                                                            SwipeDir.DOWN  -> (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                                                            else           -> fadeIn() togetherWith fadeOut()
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxSize(),
                                                    label = "home_page_transition"
                                                ) { page ->
                                        HomeScreen(
                                        settings            = settings,
                                        weather             = weather,
                                        nowPlaying          = nowPlaying,
                                        location            = location,
                                        bearing             = bearing,
                                        isWifi              = isWifi,
                                        isData              = isData,
                                        isOnline            = isOnline,
                                        isBluetoothOn       = isBluetoothOn,
                                        isBluetoothConnected = isBluetoothConnected,
                                        isDayMode           = isDayMode,
                                        isWeatherRefreshing = isWeatherRefreshing,
                                        onRefreshWeather    = { vm.refreshWeather() },
                                        onPlayPause         = vm::playPause,
                                        onNext              = vm::skipNext,
                                        onPrev              = vm::skipPrev,
                                        onLaunchCarPlay     = { vm.launchApp(settings.carPlayPackage) },
                                        onLaunchAndroidAuto = { vm.launchApp(settings.androidAutoPackage) },
                                        onAssignCarPlay     = { vm.startCarPlayPicker() },
                                        onAssignAndroidAuto = { vm.startAndroidAutoPicker() },
                                        onClearCarPlay      = { vm.clearCarPlayApp() },
                                        onClearAndroidAuto  = { vm.clearAndroidAutoApp() },
                                        onAssignPip         = { vm.startPipPicker() },
                                        onClearPip          = { vm.clearPipApp() },
                                        onLaunchPip         = { vm.launchApp(settings.pipAppPackage) },
                                        onTapNowPlaying     = {
                                            val pkg = nowPlaying?.controller?.packageName
                                            if (!pkg.isNullOrEmpty()) vm.launchApp(pkg)
                                        },
                                        widgetLayoutOverride = settings.widgetLayoutFor(page),
                                        page                = page,
                                        onUpdateWidget      = { id, sx, sy -> vm.updateWidgetConfig(page, id, sx, sy) },
                                        onMoveWidget        = { id, gx, gy -> vm.moveWidgetConfig(page, id, gx, gy) },
                                        onAddWidget         = { id -> vm.addWidget(page, id) },
                                        onRemoveWidget      = { id -> vm.removeWidget(page, id) },
                                        onSetClockStyle     = { style -> vm.setClockStyle(page, style) },
                                        onSetVitalsAsBars   = { asBars -> vm.setVitalsAsBars(page, asBars) },
                                        onSetSpeedometerDigitalOnly = { digital -> vm.setSpeedometerDigitalOnly(page, digital) },
                                        onSetSpeedometerAnimals = { animals -> vm.setSpeedometerAnimals(page, animals) },
                                         onSetAppShortcutCount = { count -> vm.setAppShortcutCount(page, count) },
                                         onSetAppShortcutIconScale = { scale -> vm.setAppShortcutIconScale(page, scale) },
                                         onSetSoundboardButtonCount = { count -> vm.setSoundboardButtonCount(page, count) },
                                        onUpdateSoundPad    = { idx, pad -> vm.updateSoundboardPad(page, idx, pad) },
                                        hardwareRadio         = hardwareRadio,
                                        onLaunchHardwareRadio = { vm.launchHardwareRadioApp() },
                                        onStopHardwareRadio   = { vm.stopHardwareRadioApp() },
                                        onRadioSeekUp         = { vm.radioSeekUp() },
                                        onRadioSeekDown       = { vm.radioSeekDown() },
                                        onRadioCycleFm        = { vm.radioCycleFm() },
                                        onRadioSwitchAm       = { vm.radioSwitchAm() },
                                        onRadioTune           = { band, freq -> vm.radioTune(band, freq) },
                                        onAssignRadio         = { vm.startRadioPicker() },
                                        isScreenBlanked       = isScreenBlanked,
                                        onToggleScreenBlanked = { vm.toggleScreenBlanked() },
                                        installedApps         = apps,
                                        onLaunchApp           = { pkg -> vm.launchApp(pkg) },
                                        onSetWidgetBgColor    = { id, color -> vm.setWidgetBgColor(page, id, color) },
                                        onSetWidgetBgMode     = { id, mode -> vm.setWidgetBgMode(page, id, mode) },
                                        onSetWidgetBgImage    = { id, uri -> vm.setWidgetBgImage(page, id, uri) },
                                        onSetAllWidgetsBgColor = { color -> vm.setAllWidgetsBgColor(color) },
                                        onSetAllWidgetsBgMode  = { mode -> vm.setAllWidgetsBgMode(mode) },
                                        onSetAllWidgetsBgImage = { uri -> vm.setAllWidgetsBgImage(uri) },
                                        onSetMapType      = { type -> vm.updateSettings { copy(mapWidgetType = type) } },
                                        onToggleMapTraffic = { vm.updateSettings { copy(mapShowTraffic = !mapShowTraffic) } },
                                        onSetMapProvider  = { provider -> vm.updateSettings { copy(mapProvider = provider) } },
                                        onSetMapControlScale = { scale -> vm.updateSettings { copy(mapControlScale = scale) } },
                                        onUpdateSettings  = { block -> vm.updateSettings(block) },
                                        onSetAppShortcutPackage = { slot, pkg -> vm.setAppShortcutPackage(page, slot, pkg) },
                                        onToggleDayNight      = { vm.toggleDayNightMode() },
                                        onToggleQuickActionButton = { id -> vm.toggleQuickActionButton(page, id) },
                                        onResetQuickActionButtons = { vm.resetQuickActionButtons(page) },
                                        onToggleVitalsElement = { id -> vm.toggleVitalsElement(page, id) },
                                        onResetVitalsElements = { vm.resetVitalsElements(page) },
                                        onToggleObdMetric = { id -> vm.toggleObdMetric(page, id) },
                                        onResetObdMetrics = { vm.resetObdMetrics(page) },
                                        onToggleWidgetTitle   = { id -> vm.toggleWidgetTitle(page, id) },
                                        onZeroAltimeter       = { roll, pitch -> vm.zeroAltimeter(roll, pitch) },
                                        onResetAltimeterZero  = { vm.resetAltimeterZero() },
                                        onSetAdvancedWeatherIcons = { advanced -> vm.setAdvancedWeatherIcons(advanced) },
                                        onSetShowWeatherForecast = { enabled -> vm.setShowWeatherForecast(page, enabled) },
                                        weatherProvider       = settings.weatherProvider,
                                        weatherUseGps         = settings.weatherUseGps,
                                        weatherCustomLocation = settings.weatherCustomLocation,
                                        weatherForecastDays   = settings.weatherForecastDays,
                                        onSetWeatherProvider  = { provider -> vm.setWeatherProvider(provider) },
                                        onSetWeatherUseGps    = { enabled -> vm.setWeatherUseGps(enabled) },
                                        onSetWeatherCustomLocation = { location -> vm.setWeatherCustomLocation(location) },
                                        onSetWeatherForecastDays   = { days -> vm.setWeatherForecastDays(days) },
                                        onSelectObdAdapter    = { address, name ->
                                            vm.updateSettings { copy(obdDeviceAddress = address, obdDeviceName = name) }
                                        },
                                        carImageUri           = settings.carImageUri,
                                        carRestingVisible     = settings.displayAnimation && carPhase == LauncherViewModel.CarPhase.RESTING,
                                        carDriving            = settings.displayAnimation && carPhase == LauncherViewModel.CarPhase.DRIVING,
                                        onCarDriveDone        = { vm.clearCarPhase() },
                                        networkSpeed          = networkSpeed,
                                        soundSpectrum         = soundSpectrum,
                                        soundVisualizerAvailable = soundVisualizerAvailable,
                                        soundVisualizerHasSignal = soundVisualizerHasSignal,
                                        onSwitchProfile      = { id -> vm.switchProfile(id) },
                                        profileSwitchedAt    = profileSwitchedAt,
                                        nwdRadioState        = nwdRadioState,
                                        nwdRadio             = vm.nwdRadio
                                    )
                                            }
                                            }
                                            // Page indicator dots (2×2 grid — tap to switch, safer while driving than swiping)
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                repeat(2) { row ->
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        repeat(2) { col ->
                                                            val page = row * 2 + col
                                                            val activeDot = currentPage == page
                                                            Box(
                                                                modifier = Modifier
                                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                                                    .size(if (activeDot) 9.dp else 7.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (activeDot) accent else textColor.copy(alpha = 0.3f))
                                                                    .clickable { vm.setHomePage(page) }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        RadioChangePopup(
                                            event = radioPopup,
                                            enabled = settings.showRadioPopup,
                                            accent = accent,
                                            isDayMode = isDayMode,
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(top = 4.dp)
                                        )
                                        }
                                    }

                                    NavDestination.APP_LIBRARY -> AppLibraryScreen(
                                        apps                = apps,
                                        isLoading           = appsLoading,
                                        isCarPlayPickerMode = appPickerTarget != null,
                                        carPlayPickerLabel  = when (appPickerTarget) {
                                            com.openlauncher.app.viewmodel.LauncherViewModel.AppPickerTarget.ANDROID_AUTO -> "CHOOSE ANDROID AUTO APP"
                                            com.openlauncher.app.viewmodel.LauncherViewModel.AppPickerTarget.PIP          -> "CHOOSE PIP APP"
                                            com.openlauncher.app.viewmodel.LauncherViewModel.AppPickerTarget.RADIO        -> "CHOOSE RADIO APP"
                                            else -> "CHOOSE CARPLAY APP"
                                        },
                                        accent              = accent,
                                        selectedAppPackages = settings.selectedAppPackages,
                                        toolsAppPackages    = settings.toolsAppPackages,
                                        currentFilter       = settings.appDrawerFilter,
                                        onFilterChange      = { filter -> vm.updateSettings { copy(appDrawerFilter = filter) } },
                                        onAppClick          = { app -> vm.launchApp(app.packageName) },
                                        onCarPlaySelect     = { app -> vm.assignPickerApp(app) },
                                        onToggleSelectedApp = vm::toggleSelectedApp,
                                        onToggleToolsApp    = vm::toggleToolsApp,
                                        onUninstallApp      = { pkg -> vm.uninstallApp(this@MainActivity, pkg) }
                                    )

                                    NavDestination.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        accent   = accent,
                                        onUpdate = { block -> vm.updateSettings(block) },
                                        onReset  = { vm.resetSettings() },
                                        onOpenDiagnostics = { vm.navigate(NavDestination.DIAGNOSTICS) },
                                        onOpenVolumeCalibration = { vm.navigate(NavDestination.VOLUME_CALIBRATION) },
                                        onOpenTelegram = { vm.navigate(NavDestination.TELEGRAM) },
                                        onSwitchProfile = { id -> vm.switchProfile(id) },
                                        onExportProfile = { slot, cb -> vm.exportProfile(slot, cb) },
                                        onImportProfile = { slot, json, cb -> vm.importProfile(slot, json, cb) },
                                        onReorderScreens = { order -> vm.reorderScreens(order) },
                                        onCopyScreen = { fp, fpage, tp, tpage -> vm.copyScreen(fp, fpage, tp, tpage) },
                                        onCopyAllScreens = { fp, tp -> vm.copyAllScreens(fp, tp) },
                                        onSetProfileLock = { p, locked -> vm.setProfileLock(p, locked) },
                                        apps = apps
                                    )

                                    NavDestination.TELEGRAM -> TelegramSettingsScreen(
                                        settings = settings,
                                        accent   = accent,
                                        onUpdate = { block -> vm.updateSettings(block) },
                                        onBack   = { vm.navigate(NavDestination.SETTINGS) },
                                        isOnline = isOnline
                                    )

                                    NavDestination.DIAGNOSTICS -> DiagnosticsScreen(
                                        settings     = settings,
                                        accent       = accent,
                                        isDayMode    = isDayMode,
                                        location     = location,
                                        bearing      = bearing,
                                        isOnline     = isOnline,
                                        isWifi       = isWifi,
                                        isData       = isData,
                                        weather      = weather,
                                        weatherError = weatherError,
                                        onRefresh    = {
                                            vm.refreshConnectivity()
                                            vm.refreshBluetoothStatus()
                                            vm.startLocationUpdates()
                                            vm.refreshWeather(force = true)
                                        },
                                        onBack       = { vm.navigate(NavDestination.SETTINGS) },
                                        onOpenVolumeCalibration = { vm.navigate(NavDestination.VOLUME_CALIBRATION) },
                                        sessions = mediaSessions,
                                        apps = apps,
                                        hardwareRadio = hardwareRadio,
                                        onRadioSeekUp = { vm.radioSeekUp() },
                                        onRadioSeekDown = { vm.radioSeekDown() },
                                        visualizerStatus = soundVisualizerStatus,
                                        visualizerAvailable = soundVisualizerAvailable,
                                        nwdRadioState = nwdRadioState
                                    )
                                }
                            }
                        }

                        if (isBottomBar) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                mainPane(Modifier.weight(1f).fillMaxWidth())
                                androidx.compose.material3.HorizontalDivider(color = layoutDivColor)
                                sidebarContent()
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxSize()) {
                                val vDivider: @Composable () -> Unit = {
                                    androidx.compose.material3.VerticalDivider(
                                        modifier = Modifier.fillMaxHeight(),
                                        color    = layoutDivColor
                                    )
                                }
                                if (settings.sidebarPosition == SidebarPosition.LEFT) {
                                    sidebarContent()
                                    vDivider()
                                }
                                mainPane(Modifier.weight(1f).fillMaxHeight())
                                if (settings.sidebarPosition == SidebarPosition.RIGHT) {
                                    vDivider()
                                    sidebarContent()
                                }
                            }
                        }

                        // Retro LCD easter egg: full-screen CRT overlay drawn on
                        // top of everything (draw-only — cannot intercept touches).
                        if (retroOn) {
                            RetroDisplayOverlay(
                                modifier = Modifier
                                    .matchParentSize()
                                    .zIndex(1000f)
                            )
                        }

                        // Ambient particles (snow / rain / stars / constellation) above the content
                        if (settings.particleEffect != ParticleEffect.NONE) {
                            ParticleOverlay(
                                style    = settings.particleEffect,
                                amount   = settings.particleEffectAmount,
                                accent   = accent,
                                modifier = Modifier
                                    .matchParentSize()
                                    .zIndex(900f)
                            )
                        }

                        // ── Telegram message overlay (above everything) ─────────
                        if (telegramWarn != null) {
                            val w = telegramWarn!!
                            val elapsed = SystemClock.elapsedRealtime() - w.atMs
                            val canDismiss = elapsed >= 30_000L
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                                    .widthIn(max = 640.dp)
                                    .zIndex(1200f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xE6B71C1C))
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "⚠ WARNING",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        if (canDismiss) "DISMISS" else "${((30_000 - elapsed) / 1000 + 1)}s",
                                        color = if (canDismiss) Color.White else Color(0xFFFFB4AB),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(enabled = canDismiss) {
                                                telegramWarn = null; tgAck(w.chatId)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Text(w.text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        val headBanner = telegramQueue.firstOrNull()
                        if (headBanner != null && telegramWarn == null) {
                            val b = headBanner
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                                    .widthIn(max = 640.dp)
                                    .zIndex(1200f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xE61A1A1A))
                                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        b.from.uppercase(),
                                        color = accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (telegramQueue.size > 1) {
                                        Text(
                                            "+${telegramQueue.size - 1}",
                                            color = accent.copy(alpha = 0.8f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    }
                                    Text(
                                        "✕",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { telegramQueue.removeAt(0); tgAck(b.chatId) }
                                            .padding(6.dp)
                                    )
                                }
                                Text(b.text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                if (tgSettings.telegramQuickReplies.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    QuickRepliesRow(tgSettings.telegramQuickReplies, accent) { r ->
                                        telegramQueue.removeAt(0)
                                        tgSend(b.chatId, r)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            } // CompositionLocalProvider
        }
    }

    override fun onResume() {
        super.onResume()
        FloatingPanelService.setLauncherVisible(true)
        hideSoftKeyboard()
        vm.refreshConnectivity()
        vm.refreshBluetoothStatus()
        vm.refreshMedia()
    }

    private fun hideSoftKeyboard() {
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(window.decorView.windowToken, 0)
        window.decorView.clearFocus()
    }

    /**
     * Because this activity is the HOME app in `singleTask` mode, pressing the device Home
     * button re-delivers the HOME intent here instead of restarting the activity — so we
     * reset the internal navigation back to the launcher home page.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            vm.navigate(NavDestination.HOME)
        }
    }

    override fun onStop() {
        super.onStop()
        launcherInForeground.value = false
        FloatingPanelService.setLauncherVisible(false)
        vm.stopLocationUpdates()
    }

    override fun onStart() {
        super.onStart()
        launcherInForeground.value = true
        checkAndRequestLocationPermission()
    }
}

// ── Telegram overlay state + helpers ─────────────────────────────────────────

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun QuickRepliesRow(replies: List<String>, accent: Color, onReply: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement   = Arrangement.spacedBy(6.dp)
    ) {
        replies.take(6).forEach { r ->
            Text(
                r,
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.85f))
                    .clickable { onReply(r) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

private data class TgBanner(val chatId: Long, val from: String, val text: String, val atMs: Long)
private data class TgWarn(val chatId: Long, val text: String, val atMs: Long)

private fun bearingToCompass(b: Float): String {
    val dirs = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
    val idx = ((((b % 360f) + 360f) % 360f) / 22.5f).toInt() % 16
    return dirs[idx]
}

private fun batteryLevel(ctx: android.content.Context): Int = runCatching {
    val bm = ctx.getSystemService(android.content.Context.BATTERY_SERVICE) as? BatteryManager
    bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
}.getOrDefault(-1)
