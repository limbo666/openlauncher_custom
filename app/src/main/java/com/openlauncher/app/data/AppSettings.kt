package com.openlauncher.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

enum class ClockStyle { DIGITAL, ANALOG }
enum class UnitSystem { METRIC, IMPERIAL }
enum class MapType { ROADMAP, SATELLITE, HYBRID, TERRAIN }
enum class MapProvider { GOOGLE, OSM }

/** Size of the map widget's on-screen controls (chips, zoom, search, navigate). */
enum class MapControlScale(val multiplier: Float) { NORMAL(1f), LARGE(1.15f) }
enum class ParticleEffect { NONE, SNOW, RAIN, STARS, CONSTELLATION }
enum class AppFont {
    SYSTEM,
    JETBRAINS_MONO,
    SOURCE_CODE_PRO,
    CAL_SANS,
    FUGAZ_ONE,
    GEOM,
    NOTO_SANS_DISPLAY,
    ROBOTO,
    DSEG14_CLASSIC,
    IBM_VGA_9X16,
    COMMISSIONER,
    DIDACT,
    FIRA,
    HANDJET,
    NEOHELLENIC,
    PLAY,
    PLAYPEN,
    SANSATION,
    TEKTUR,
    UBUNTU,
    BITCOUNT,
    BITCOUNT_SINGLE,
    BUNGEE,
    CHANGA_ONE,
    CHANGO,
    JOCKEY_ONE,
    NOVA_SQUARE,
    RIGHTEOUS
}
enum class DayNightMode { DARK, LIGHT, CUSTOM, AUTO, SYSTEM }
enum class AppDrawerFilter { SELECTED, TOOLS, USER, SYSTEM, ALL }
enum class SidebarPosition { LEFT, RIGHT, BOTTOM }
enum class GradientDirection { TOP_TO_BOTTOM, LEFT_TO_RIGHT, DIAGONAL, RADIAL }
enum class PresetImageMode { FULL_FACE, CENTER_INSET, LEFT_THUMB }
enum class RadioTuneMode { SEEK_STEP, HYBRID, OFF }

/**
 * Per-footprint visual override for the RADIO MINI widget. A null field means
 * "use the global setting / auto-degrade"; a non-null field overrides it for
 * exactly one tile footprint (e.g. "2x2"). Lets one mini widget look right at
 * every size without a separate configuration per placement.
 */
data class RadioMiniSizeOverride(
    val footprint: String = "2x2",          // "1x1".."3x3"
    val showFrequency: Boolean? = null,
    val showBand: Boolean? = null,
    val showHero: Boolean? = null,
    val showHeroImage: Boolean? = null,
    val showPresets: Boolean? = null,
    val showTuneControls: Boolean? = null,
    val showTuneBar: Boolean? = null,
    val showRds: Boolean? = null,
    val heroScale: Float? = null,
    val freqScale: Float? = null,
    val presetScale: Float? = null,
    val presetCount: Int? = null,
    val tuneMode: RadioTuneMode? = null
)
enum class WeatherProvider { WTTR_IN, OPEN_METEO }
enum class WidgetBgMode { DEFAULT, FOLLOW_THEME, CUSTOM }
enum class SpectrumStyle { BARS, ROUNDED, DOTS }
enum class GalleryEffect { CROSSFADE, SLIDE, ZOOM, FADE_THROUGH }

enum class FloatingActionType { HOME, BACK, VOL_UP, VOL_DOWN, MUTE, BLACKOUT, DAY_NIGHT, APP }

enum class TapSoundType { TICK, BEEP }

data class FloatingPanelAction(
    val type: FloatingActionType = FloatingActionType.HOME,
    val packageName: String = ""
)

fun defaultFloatingActions() = listOf(
    FloatingPanelAction(FloatingActionType.HOME),
    FloatingPanelAction(FloatingActionType.VOL_DOWN),
    FloatingPanelAction(FloatingActionType.VOL_UP)
)

fun defaultProfileNames() = listOf("DRIVER 1", "DRIVER 2", "DRIVER 3", "DRIVER 4")

enum class DefaultShortcutIcon {
    NONE,
    // Navigation & vehicle
    RADIO, CAMERA, PHONE, MAP, NAVIGATION, CAR, GAS_STATION, DASHBOARD,
    // Audio & media
    MUSIC, SPEAKER, HEADSET, EQUALIZER, VOLUME_UP, PLAY, PAUSE, MIC,
    // Connectivity & utility
    BLUETOOTH, WIFI, USB, CLOUD, STORE, GAMEPAD, CALCULATOR, NOTIFICATIONS, REFRESH,
    // Lighting & climate
    LIGHTBULB, BRIGHTNESS, AC, THERMOSTAT,
    // General utility & car
    TV, VIDEOCAM, STAR, MESSAGE, TIMER, LOCK, SETTINGS, FAVORITE,
    BATTERY, POWER, SHIELD, WRENCH, PARKING, EV_STATION, WARNING, INFO, EXPLORE, SPEEDOMETER, COMPASS,
    // Web / location
    GLOBE
}

data class SoundPadConfig(
    val label: String,
    val audioUri: String = "",
    val synthType: String = "BEEP"
)

/** One NWD radio preset: a frequency (firmware units, e.g. FM 95.20 MHz = 9520),
 *  an optional station name, and an optional image picked from the preset folder. */

val PRESET_COUNT_CHOICES = listOf(4, 5, 6, 8, 10, 12)

fun snapPresetCount(n: Int): Int =
    PRESET_COUNT_CHOICES.minByOrNull { kotlin.math.abs(it - n) } ?: 6
data class RadioPreset(
    val name: String = "",
    val frequency: Int = 0,
    val imageUri: String = "",
    // True when the user typed this name in the preset editor — then it overrides the
    // auto-derived name from the station logo file name.
    val manualName: Boolean = false
)

fun defaultSoundboardPads() = listOf(
    SoundPadConfig("whats_up_doc", synthType = "whats_up_doc"),
    SoundPadConfig("be_back",      synthType = "adhimahadi_arnold_ill_be_back_8276"),
    SoundPadConfig("later",        synthType = "a_few_moments_later"),
    SoundPadConfig("stamata",      synthType = "stamataaaaaaa"),
    SoundPadConfig("meow",         synthType = "dragon_studio_cute_cat_meow_472372"),
    SoundPadConfig("wah_wah",      synthType = "universfield_wah_wah_horn_117724"),
    SoundPadConfig("rooster",      synthType = "rooster"),
    SoundPadConfig("boing",        synthType = "spring_boing"),
    SoundPadConfig("chime",        synthType = "attention_chime")
)

data class ShortcutConfig(
    val packageName: String = "",
    val label: String = "",
    val isDefault: Boolean = false,
    val defaultIcon: DefaultShortcutIcon = DefaultShortcutIcon.NONE,
    // null = native app icon; non-null = override with this vector icon
    val customIconOverride: DefaultShortcutIcon? = null,
    // null = launch an app (packageName); 0..3 = jump to that home screen instead.
    val pageIndex: Int? = null,
    // Page shortcuts only: also request the head unit's radio audio source on the same
    // tap, so one button switches to the radio screen AND brings the tuner sound in.
    // A one-way request (never a toggle), so repeat taps can never silence the radio.
    val radioAudioOn: Boolean = false
)

const val GRID_COLS = 6
const val GRID_ROWS = 4

data class WidgetConfig(
    val id: String,          // "CLOCK" | "WEATHER" | "TELEMETRY" | "NOW_PLAYING" | "VOLUME" | "QUICK_ACTIONS" | "APP_SHORTCUTS"
    val gridX: Int,          // column 0..(GRID_COLS-1)
    val gridY: Int,          // row    0..(GRID_ROWS-1)
    val spanX: Int = 2,
    val spanY: Int = 2,
    val enabled: Boolean = true,
    val bgMode: WidgetBgMode = WidgetBgMode.DEFAULT,
    val customBgColor: Long? = null,
    // Optional background image drawn across the whole widget face, behind all
    // controls (SAF URI, empty = none). NULLABLE on purpose: Gson deserializes
    // layouts saved by older versions WITHOUT this field to null, and a non-null
    // declaration makes every later copy() throw NPE (migration crash, 0.9.183).
    val bgImageUri: String? = null,
    val showTitle: Boolean? = true
) {
    val isTitleVisible: Boolean get() = showTitle != false
}

data class AppSettings(
    val vehicleName: String = "MY CAR",
    val accentColor: Int = Color(0xFF9624BA).toArgb(),   // profile base: purple (ref.json)
    val backgroundColor: Int = Color.Black.toArgb(),
    val fontColor: Int = Color.White.toArgb(),
    val tileColorDark: Int = Color.Black.toArgb(),
    val tileColorLight: Int = Color.White.toArgb(),
    val tileAlpha: Float = 0.65f,
    // Light glare: a soft diagonal light sweep passing across the widget tiles
    val glareEnabled: Boolean = false,
    val glareIntensity: Float = 0.5f,  // 0.15..1.0 strength of the sheen
    val wallpaperUri: String = "",
    // Video wallpaper: looping muted video behind the UI (SAF URI, empty = off)
    val wallpaperVideoUri: String = "",
    // Ambient particle overlay behind the widgets (snow / rain / stars)
    val particleEffect: ParticleEffect = ParticleEffect.NONE,
    val particleEffectAmount: Float = 0.6f,  // 0.2..1.5 particle count multiplier
    val fontBold: Boolean = false,
    val textScale: Float = 1.2f,
    val uiScale: Float = 1.0f,
    val clockStyle: ClockStyle = ClockStyle.DIGITAL,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val appFont: AppFont = AppFont.CAL_SANS,
    val showWeather: Boolean = true,
    val showClock: Boolean = true,
    val showTelemetry: Boolean = true,
    val showNowPlaying: Boolean = true,
    val shortcuts: List<ShortcutConfig> = defaultShortcuts(),
    val widgetLayout: List<WidgetConfig> = defaultWidgetLayout(),
    // Second home page ("swipe left/right") — independent widget placement per page
    val homePageAltLayout: List<WidgetConfig> = emptyList(),
    // Third & fourth home pages (2×2 grid, bottom row) — independent per page
    val homePageLayout3: List<WidgetConfig> = emptyList(),
    val homePageLayout4: List<WidgetConfig> = emptyList(),
    // Which home page is currently shown (persisted across restarts) — 0..3
    val homePage: Int = 0,
    // Auto-switch pages by driving state (GPS speed) — Stage 2
    val autoSwitchPages: Boolean = false,
    // Which COLUMN shows while driving (the other column shows while parked).
    // 0 = left column (pages 1 & 3), 1 = right column (pages 2 & 4).
    val drivingPage: Int = 1,
    // Enter "driving" above this speed (km/h)
    val autoSwitchSpeedKmh: Float = 8f,
    // Seconds stopped before switching back to the parked page
    val autoSwitchIdleSeconds: Float = 10f,
    val carPlayPackage: String = "",
    val androidAutoPackage: String = "",
    val useGradient: Boolean = false,
    val gradientEndColor: Int = Color.Black.toArgb(),
    val wallpaperDim: Float = 0.55f,
    val sidebarPosition: SidebarPosition = SidebarPosition.LEFT,
    val sidebarWidth: Int = 56,
    val sidebarIconScale: Float = 1.0f,
    val bottomBarShortcutsRight: Boolean = false,
    val showAltimeter: Boolean = true,
    val showSpeedometer: Boolean = true,
    val dayNightMode: DayNightMode = DayNightMode.LIGHT,
    val showPip: Boolean = false,
    val pipAppPackage: String = "",
    // Head unit's radio app — mirrored & controlled via its MediaSession
    val radioPackage: String = "",
    // NWD/Qualcomm direct tuner integration (device-gated, opt-in)
    val nwdRadioEnabled: Boolean = false,
    // Hidden debug override (revealed by tapping the "Head-Unit Radio (NWD)"
    // settings header 5×): bypasses NWD device detection and feeds a SIMULATED
    // tuner state so the RADIO widget interface can be inspected on any device
    // (e.g. the emulator) without the vendor radio service. Never touches hardware.
    val nwdRadioDebugMode: Boolean = false,
    val radioPresetFolderUri: String = "",
    // Alternative logo areas for travelling: Area 2 / Area 3 folders, plus the
    // active mode (0=Home, 1=Area 2, 2=Area 3, 3=No logos / text only).
    val radioPresetFolderUri2: String = "",
    val radioPresetFolderUri3: String = "",
    val radioLogoMode: Int = 0,
    // radioPresets = FM1 bank (band 0); the two fields below hold FM2/FM3 so each
    // hardware bank keeps its own names/artwork/frequencies.
    val radioPresets: List<RadioPreset> = emptyList(),
    val radioPresetsFm2: List<RadioPreset> = emptyList(),
    val radioPresetsFm3: List<RadioPreset> = emptyList(),
    val radioShowPresets: Boolean = true,
    val radioShowTuneBar: Boolean = true,
    val radioShowRds: Boolean = true,
    val radioShowSeekButtons: Boolean = true,
    val radioShowStepButtons: Boolean = true,
    // Combine the seek + step buttons into one hybrid pair: tap = fine step,
    // long-press = seek to the next strong station.
    val radioHybridTuneButtons: Boolean = false,
    val radioPresetCount: Int = 6,
    // When a preset shows a station logo, whether to overlay the name + frequency on it.
    val radioShowPresetLabels: Boolean = true,
    // Per-group colours for the radio widget (null = follow the widget theme).
    // Deliberately independent of the widget's theme colours so a driver can keep
    // the station name bright while the preset strip stays dim, etc.
    val radioBorderColor: Int? = null,
    val radioHeroColor: Int? = null,
    val radioFreqColor: Int? = null,
    val radioPresetColor: Int? = null,
    // Hero / RDS fonts (share the AppFont list, including the new bundled faces).
    val radioHeroFont: AppFont = AppFont.ROBOTO,
    val radioPsFont: AppFont = AppFont.SYSTEM,
    val radioRdsFont: AppFont = AppFont.SYSTEM,
    // Preset logo display: full-face cover, centred 60% inset, or left thumbnail.
    val radioPresetImageMode: PresetImageMode = PresetImageMode.FULL_FACE,
    // Full-widget font scales (0.5..2.5) for the hero name, frequency and RDS text.
    val radioHeroFontScale: Float = 1.0f,
    val radioFreqFontScale: Float = 1.0f,
    val radioRdsFontScale: Float = 1.0f,
    // Station-logo size in the hero (0.5..2.5 × the auto-computed size).
    val radioHeroImageScale: Float = 1.0f,
    // Optional: also draw the station logo large + dimmed behind the controls.
    val radioShowHeroLogoBackground: Boolean = false,
    // ── RADIO MINI (modular) widget — independent visuals, SHARED preset data ──
    val radioMiniShowFrequency: Boolean = true,
    val radioMiniShowBand: Boolean = true,
    val radioMiniShowHero: Boolean = true,
    val radioMiniShowHeroImage: Boolean = true,
    val radioMiniShowPresets: Boolean = true,
    val radioMiniShowTuneControls: Boolean = true,
    val radioMiniShowTuneBar: Boolean = false,
    val radioMiniShowRds: Boolean = true,
    val radioMiniHeroScale: Float = 1.0f,
    val radioMiniFreqScale: Float = 1.0f,
    val radioMiniPresetScale: Float = 1.0f,
    val radioMiniTuneMode: RadioTuneMode = RadioTuneMode.SEEK_STEP,
    val radioMiniPresetImageMode: PresetImageMode = PresetImageMode.FULL_FACE,
    val radioMiniBorderColor: Int? = null,
    val radioMiniHeroColor: Int? = null,
    val radioMiniFreqColor: Int? = null,
    val radioMiniPresetColor: Int? = null,
    val radioMiniHeroFont: AppFont = AppFont.ROBOTO,
    val radioMiniHeroImageScale: Float = 1.0f,
    val radioMiniShowHeroLogoBackground: Boolean = false,
    val radioMiniSizeOverrides: List<RadioMiniSizeOverride> = emptyList(),
    // First-run wizard: shows on every fresh install (default false), and once
    // more when onboardingVersion < the current wizard version (wizard revamps).
    val onboardingCompleted: Boolean = false,
    val onboardingVersion: Int = 0,
    val showVitals: Boolean = true,
    val showTripTracker: Boolean = false,
    val compassOffset: Float = 0f,
    val altimeterRollOffset: Float = 0f,
    val altimeterPitchOffset: Float = 0f,
    val showSoundboard: Boolean = true,
    val soundboardPads: List<SoundPadConfig> = defaultSoundboardPads(),
    val vitalsAsBars: Boolean = false,
    val vitalsElements: List<String> = defaultVitalsElements(),
    val obdMetrics: List<String> = defaultObdMetrics(),
    val speedometerDigitalOnly: Boolean = false,
    val speedometerAnimals: Boolean = false,
    val gradientDirection: GradientDirection = GradientDirection.DIAGONAL,
    val useCustomBackgroundColor: Boolean = false,
    val showVolume: Boolean = true,
    val showQuickActions: Boolean = true,
    val showAppShortcuts: Boolean = true,
    val appWidgetPackages: List<String> = listOf("", "", "", ""),
    val quickActionButtons: List<String> = defaultQuickActionButtons(),
    val selectedAppPackages: List<String> = emptyList(),
    val toolsAppPackages: List<String> = emptyList(),
    val appDrawerFilter: AppDrawerFilter = AppDrawerFilter.USER,
    val weatherUseGps: Boolean = true,
    val weatherCustomLocation: String = "Athens",
    val weatherProvider: WeatherProvider = WeatherProvider.OPEN_METEO,
    val weatherForecastDays: Int = 5,
    val showWeatherForecast: Boolean = true,
    val advancedWeatherIcons: Boolean = true,
    // Weather fallback gallery: when weather is offline/stale, show a slideshow
    // from a user-picked folder (SAF tree URI) instead of the offline placeholder.
    val galleryFallbackEnabled: Boolean = false,
    val galleryDirectoryUri: String = "",       // SAF tree URI string ("" = none)
    val galleryIntervalMs: Long = 6000L,        // time each image shows
    val galleryTransitionMs: Long = 700L,       // transition duration
    val galleryEffect: GalleryEffect = GalleryEffect.CROSSFADE,
    val showStatusIcons: Boolean = true,
    val showNetworkSpeed: Boolean = false,
    val showNetworkSpeedIndicator: Boolean = false,
    val appShortcutCount: Int = 4,
    val appShortcutIconScale: Float = 1.0f,   // 0.6..1.6 — app-shortcut icon size
    val soundboardButtonCount: Int = 6,
    // Sound visualizer / spectrum widget
    val showSpectrum: Boolean = false,
    val spectrumBarCount: Int = 24,          // 8..64
    val spectrumStyle: SpectrumStyle = SpectrumStyle.BARS,
    val spectrumMirror: Boolean = false,      // reflect bars around the vertical center
    val spectrumColor: Int? = null,           // null = follow the accent color
    val spectrumGain: Float = 1.0f,           // 0.3..3.0 — bar sensitivity
    val spectrumFallbackImageUri: String = "", // shown when there's no audio signal (e.g. a car logo)
    val spectrumAttackMs: Float = 40f,         // 5..200 — bar rise time constant (ms)
    val spectrumDecayMs: Float = 350f,         // 50..1500 — bar fall-off time constant (ms)
    val spectrumResponse: Float = 1.0f,        // 0.4..2.5 — curve: higher spreads bars (less all-peaking)
    val spectrumAgcEnabled: Boolean = true,    // auto gain control keeps bars responsive across volumes
    val spectrumAgcTarget: Float = 0.6f,       // 0.2..1.0 — desired peak level for AGC
    val showObd: Boolean = false,
    val obdDeviceAddress: String = "",
    val obdDeviceName: String = "",
    val preferredMediaPackage: String = "",
    val lastMediaPackage: String = "",
    val autoLaunchMedia: Boolean = true,
    // Head-unit volume channel id ("auto" = detect, or a VolumeProtocols id)
    val volumeProtocol: String = "auto",
    // Global "help text" / secondary text color (settings categories, sublabels,
    // widget secondary text). null = follow the active theme.
    val helpTextColor: Int? = null,
    // Decorative "display animation": a user-selected car PNG that rests beside
    // the vehicle name and "drives" across the screen when movement is detected.
    val displayAnimation: Boolean = false,
    val carImageUri: String = "",
    // Page 1 (second home screen) overrides for widget content. null = mirror page 0.
    val widgetContentAlt: WidgetContent? = null,
    // Page 2 & 3 (bottom row) content overrides. null = mirror page 0.
    val widgetContentAlt2: WidgetContent? = null,
    val widgetContentAlt3: WidgetContent? = null,
    // Last settings category the user was viewing (persisted so Settings reopens there)
    val settingsCategory: String = "Display",
    // Opt-in diagnostic log collector (off by default to avoid logging overhead)
    val debugLogEnabled: Boolean = false,
    // Now Playing / Radio widget options
    val showRadioBands: Boolean = false,       // FM/AM band chips in the radio deck
    val showRadioPopup: Boolean = false,       // glassmorphism station-change popup on the home screen
    val nowPlayingLogoScale: Float = 1.0f,     // 0.5..1.0 — album-art/logo size in the player card
    val nowPlayingLogoDim: Float = 0.25f,      // 0..0.8 — dark veil over the artwork for control contrast
    val nowPlayingArtBlend: Float = 0.7f,      // 0..1.0 — edge blend of the artwork into the widget background
    // When the NWD tuner is enabled, let the NOW PLAYING widget's RADIO tab drive
    // the NWD radio directly (frequency, station, seek/step, band) instead of the
    // older media-session radio mirror.
    val nowPlayingNwdRadio: Boolean = false,
    // Floating quick-controls panel (drawn over other apps via SYSTEM_ALERT_WINDOW)
    val floatingPanelEnabled: Boolean = false,
    val floatingPanelActions: List<FloatingPanelAction> = defaultFloatingActions(),
    val floatingPanelX: Int = -1,          // -1 = auto/default placement
    val floatingPanelY: Int = -1,
    val floatingPanelPositionSet: Boolean = false,  // true once the user has dragged it
    val floatingPanelScale: Float = 1.0f,  // scales icons + panel padding
    val floatingPanelOpacity: Float = 0.55f,
    val floatingPanelVertical: Boolean = false,  // stack buttons vertically instead of side-by-side
    // Auto-launch an app after the launcher starts (once per boot/session)
    val autoLaunchEnabled: Boolean = false,
    val autoLaunchPackage: String = "",
    val autoLaunchDelaySec: Int = 5,          // 1..30
    // Multi-finger tap gestures on the home screen → launch a chosen app ("" = disabled)
    val gestureTwoFingerPackage: String = "",
    val gestureThreeFingerPackage: String = "",
    // Tap sound (tick / light beep) for interactive taps
    val tapSoundEnabled: Boolean = false,
    val tapSoundType: TapSoundType = TapSoundType.TICK,
    // OBD2 widget: fallback image shown when there's no adapter connection
    val obdFallbackImageUri: String = "",
    // User profiles (0..3) — each profile keeps its own widgets, colors, layout & settings
    val activeProfile: Int = 0,
    val profileNames: List<String> = defaultProfileNames(),
    // Auto-switch profile by Wi-Fi: when the unit connects to profile i's SSID,
    // that profile is activated automatically ("" = no rule, feature opt-in below).
    val profileAutoSwitchEnabled: Boolean = false,
    val profileHotspotSsids: List<String> = listOf("", "", "", ""),
    // Per-profile layout lock: profileLocks[i] = profile i is locked against
    // layout edits and screen-copy overwrites (safety against accidental changes).
    val profileLocks: List<Boolean> = listOf(false, false, false, false),
    // Share the radio presets (FM1/FM2/FM3, station folder, preset count) across
    // ALL profiles so every driver tunes the same stations without reconfiguring
    // each one. Off = each profile keeps its own stations (the legacy behaviour).
    val radioPresetsShared: Boolean = false,
    // Hidden retro LCD theme (easter egg — long-press the version line in Settings)
    val retroThemeEnabled: Boolean = false,
    // Google Maps widget (requires Play Services + the Maps API key in the manifest)
    val showMap: Boolean = false,
    val mapProvider: MapProvider = MapProvider.GOOGLE,
    val mapWidgetType: MapType = MapType.ROADMAP,
    val mapShowTraffic: Boolean = false,
    val mapControlScale: MapControlScale = MapControlScale.NORMAL,
    // Telegram remote messages (bot API — no phone number / no app needed on the unit)
    val telegramEnabled: Boolean = false,
    val telegramBotToken: String = "",
    val telegramAllowedSenders: String = "",   // comma-separated Telegram user IDs ("" = answer nobody)
    val telegramLookbackHours: Int = 3,        // 1..12 — how old a message may be and still show
    val telegramAutoDismiss: Boolean = true,
    val telegramDismissSeconds: Int = 15,      // 5..60
    val telegramReadReceipts: Boolean = true,  // bot replies "✅ Read" on dismiss
    val telegramQuickReplies: List<String> = listOf("OK", "On my way", "Call you later", "No — driving"),
    val telegramShowIndicator: Boolean = true,
    val telegramCommandGps: Boolean = true,
    val telegramCommandTrack: Boolean = true,
    val telegramCommandClear: Boolean = true,
    val telegramCommandStatus: Boolean = true,
    val telegramCommandWarn: Boolean = true
)

/**
 * Fields tied to the unit rather than to a driver (OBD pairing, the radio app,
 * the MCU volume channel, CarPlay/AA/PiP app assignments and onboarding state).
 * These are preserved when switching profiles so every driver shares the
 * hardware-level configuration. Everything else — colors, widgets, layouts,
 * gestures, sounds — is per-profile.
 */
fun AppSettings.withSharedFieldsFrom(source: AppSettings): AppSettings = copy(
    obdDeviceAddress    = source.obdDeviceAddress,
    obdDeviceName       = source.obdDeviceName,
    radioPackage        = source.radioPackage,
    volumeProtocol      = source.volumeProtocol,
    carPlayPackage      = source.carPlayPackage,
    androidAutoPackage  = source.androidAutoPackage,
    pipAppPackage       = source.pipAppPackage,
    onboardingCompleted = source.onboardingCompleted,
    onboardingVersion   = source.onboardingVersion,
    profileNames        = source.profileNames,
    profileAutoSwitchEnabled = source.profileAutoSwitchEnabled,
    profileHotspotSsids = source.profileHotspotSsids,
    profileLocks        = source.profileLocks,
    radioPresetsShared  = source.radioPresetsShared,
    retroThemeEnabled   = source.retroThemeEnabled,
    // Radio presets are unit-shared only when the "sync presets" option is on.
    radioPresets        = if (source.radioPresetsShared) source.radioPresets        else radioPresets,
    radioPresetsFm2     = if (source.radioPresetsShared) source.radioPresetsFm2     else radioPresetsFm2,
    radioPresetsFm3     = if (source.radioPresetsShared) source.radioPresetsFm3     else radioPresetsFm3,
    radioPresetFolderUri= if (source.radioPresetsShared) source.radioPresetFolderUri else radioPresetFolderUri,
    radioPresetFolderUri2 = if (source.radioPresetsShared) source.radioPresetFolderUri2 else radioPresetFolderUri2,
    radioPresetFolderUri3 = if (source.radioPresetsShared) source.radioPresetFolderUri3 else radioPresetFolderUri3,
    radioPresetCount    = if (source.radioPresetsShared) source.radioPresetCount    else radioPresetCount
)

/** True when profile [profile] is locked against layout edits / screen copies. */
fun AppSettings.isProfileLocked(profile: Int): Boolean =
    profileLocks.getOrElse(profile.coerceIn(0, 3)) { false }

/** Returns a copy with profile [profile] locked or unlocked. */
fun AppSettings.withProfileLock(profile: Int, locked: Boolean): AppSettings {
    val idx = profile.coerceIn(0, 3)
    val list = profileLocks.toMutableList()
    while (list.size < 4) list.add(false)
    list[idx] = locked
    return copy(profileLocks = list)
}

/** The preset list for an FM band (0=FM1, 1=FM2, 2=FM3). */
fun AppSettings.radioPresetsForBand(band: Int?): List<RadioPreset> = when ((band ?: 0).coerceIn(0, 2)) {
    1 -> radioPresetsFm2
    2 -> radioPresetsFm3
    else -> radioPresets
}

/** Returns a copy with [presets] stored under the given FM band. */
fun AppSettings.withRadioPresetsForBand(band: Int?, presets: List<RadioPreset>): AppSettings =
    when ((band ?: 0).coerceIn(0, 2)) {
        1 -> copy(radioPresetsFm2 = presets)
        2 -> copy(radioPresetsFm3 = presets)
        else -> copy(radioPresets = presets)
    }

/** The station-image folder for a logo mode (0=Home, 1=Area 2, 2=Area 3, 3=none). */
fun AppSettings.radioLogoFolderFor(mode: Int): String = when (mode.coerceIn(0, 3)) {
    1 -> radioPresetFolderUri2
    2 -> radioPresetFolderUri3
    else -> radioPresetFolderUri
}

/** Short display label for a logo mode. */
fun radioLogoModeLabel(mode: Int): String = when (mode.coerceIn(0, 3)) {
    1 -> "AREA 2"
    2 -> "AREA 3"
    3 -> "NO LOGO"
    else -> "HOME"
}

/** Returns the RADIO MINI visual override for a tile footprint, or null. */
fun AppSettings.radioMiniOverrideFor(footprint: String): RadioMiniSizeOverride? =
    radioMiniSizeOverrides.firstOrNull { it.footprint == footprint }

/** Replaces (or removes, when [override] is null) the override for one footprint. */
fun AppSettings.withRadioMiniOverride(override: RadioMiniSizeOverride?): AppSettings {
    val others = radioMiniSizeOverrides.filter { it.footprint != override?.footprint }
    return copy(radioMiniSizeOverrides = if (override == null) others else others + override)
}

/**
 * Distinct default appearance for each driver profile slot, so a fresh install
 * and switching to a never-used profile each look visibly different. Profile 0
 * is the reference appearance (purple / Cal Sans / light). The others vary the
 * accent, font and light/dark mode — the highest-visibility appearance knobs —
 * so switching profiles gives an immediate visual change.
 */
fun defaultProfileAppearance(profile: Int): AppSettings = when (profile.coerceIn(0, 3)) {
    0 -> AppSettings()
    1 -> AppSettings().copy(
        accentColor   = Color(0xFF00ACC1).toArgb(),   // teal
        dayNightMode  = DayNightMode.DARK,
        appFont       = AppFont.COMMISSIONER
    )
    2 -> AppSettings().copy(
        accentColor   = Color(0xFF43A047).toArgb(),   // green
        dayNightMode  = DayNightMode.LIGHT,
        appFont       = AppFont.FIRA
    )
    else -> AppSettings().copy(
        accentColor   = Color(0xFFFB8C00).toArgb(),   // amber
        dayNightMode  = DayNightMode.DARK,
        appFont       = AppFont.PLAY
    )
}

/**
 * Per-page "content" for widgets whose inner content is user-selectable (clock
 * style, vitals elements, quick actions, soundboard pads, app shortcuts, etc.).
 * Page 0 is backed by AppSettings' legacy flat fields; page 1 uses [widgetContentAlt]
 * and mirrors page 0 when null.
 */
data class WidgetContent(
    val clockStyle: ClockStyle = ClockStyle.DIGITAL,
    val speedometerDigitalOnly: Boolean = false,
    val speedometerAnimals: Boolean = false,
    val vitalsAsBars: Boolean = false,
    val vitalsElements: List<String> = defaultVitalsElements(),
    val obdMetrics: List<String> = defaultObdMetrics(),
    val quickActionButtons: List<String> = defaultQuickActionButtons(),
    val soundboardPads: List<SoundPadConfig> = defaultSoundboardPads(),
    val soundboardButtonCount: Int = 6,
    val appWidgetPackages: List<String> = listOf("", "", "", ""),
    val appShortcutCount: Int = 4,
    val appShortcutIconScale: Float = 1.0f,
    val spectrumBarCount: Int = 24,
    val spectrumStyle: SpectrumStyle = SpectrumStyle.BARS,
    val spectrumMirror: Boolean = false,
    val spectrumColor: Int? = null,
    val spectrumGain: Float = 1.0f,
    val spectrumFallbackImageUri: String = "",
    val spectrumAttackMs: Float = 40f,
    val spectrumDecayMs: Float = 350f,
    val spectrumResponse: Float = 1.0f,
    val spectrumAgcEnabled: Boolean = true,
    val spectrumAgcTarget: Float = 0.6f,
    val showWeatherForecast: Boolean = true
)

fun AppSettings.pageZeroWidgetContent(): WidgetContent = WidgetContent(
    clockStyle              = clockStyle,
    speedometerDigitalOnly  = speedometerDigitalOnly,
    speedometerAnimals      = speedometerAnimals,
    vitalsAsBars            = vitalsAsBars,
    vitalsElements          = vitalsElements,
    obdMetrics              = obdMetrics,
    quickActionButtons      = quickActionButtons,
    soundboardPads          = soundboardPads,
    soundboardButtonCount   = soundboardButtonCount,
    appWidgetPackages       = appWidgetPackages,
    appShortcutCount        = appShortcutCount,
    appShortcutIconScale    = appShortcutIconScale,
    spectrumBarCount        = spectrumBarCount,
    spectrumStyle           = spectrumStyle,
    spectrumMirror          = spectrumMirror,
    spectrumColor           = spectrumColor,
    spectrumGain            = spectrumGain,
    spectrumFallbackImageUri = spectrumFallbackImageUri,
    spectrumAttackMs        = spectrumAttackMs,
    spectrumDecayMs         = spectrumDecayMs,
    spectrumResponse        = spectrumResponse,
    spectrumAgcEnabled      = spectrumAgcEnabled,
    spectrumAgcTarget       = spectrumAgcTarget,
    showWeatherForecast     = showWeatherForecast
)

fun AppSettings.widgetContentFor(page: Int): WidgetContent = when (page) {
    1 -> widgetContentAlt  ?: pageZeroWidgetContent()
    2 -> widgetContentAlt2 ?: pageZeroWidgetContent()
    3 -> widgetContentAlt3 ?: pageZeroWidgetContent()
    else -> pageZeroWidgetContent()
}

fun AppSettings.withWidgetContent(page: Int, transform: (WidgetContent) -> WidgetContent): AppSettings {
    val updated = transform(widgetContentFor(page))
    if (page == 0) {
        return copy(
            clockStyle             = updated.clockStyle,
            speedometerDigitalOnly = updated.speedometerDigitalOnly,
            speedometerAnimals     = updated.speedometerAnimals,
            vitalsAsBars           = updated.vitalsAsBars,
            vitalsElements         = updated.vitalsElements,
            obdMetrics             = updated.obdMetrics,
            quickActionButtons     = updated.quickActionButtons,
            soundboardPads         = updated.soundboardPads,
            soundboardButtonCount  = updated.soundboardButtonCount,
            appWidgetPackages      = updated.appWidgetPackages,
            appShortcutCount       = updated.appShortcutCount,
            appShortcutIconScale   = updated.appShortcutIconScale,
            spectrumBarCount       = updated.spectrumBarCount,
            spectrumStyle          = updated.spectrumStyle,
            spectrumMirror         = updated.spectrumMirror,
            spectrumColor          = updated.spectrumColor,
            spectrumGain           = updated.spectrumGain,
            spectrumFallbackImageUri = updated.spectrumFallbackImageUri,
            spectrumAttackMs       = updated.spectrumAttackMs,
            spectrumDecayMs        = updated.spectrumDecayMs,
            spectrumResponse       = updated.spectrumResponse,
            spectrumAgcEnabled     = updated.spectrumAgcEnabled,
            spectrumAgcTarget      = updated.spectrumAgcTarget,
            showWeatherForecast    = updated.showWeatherForecast
        )
    }
    return when (page) {
        1 -> copy(widgetContentAlt = updated)
        2 -> copy(widgetContentAlt2 = updated)
        3 -> copy(widgetContentAlt3 = updated)
        else -> copy(widgetContentAlt = updated)
    }
}

/** The per-page widget layout by page index (0..3). */
fun AppSettings.widgetLayoutFor(page: Int): List<WidgetConfig> = when (page) {
    1 -> homePageAltLayout
    2 -> homePageLayout3
    3 -> homePageLayout4
    else -> widgetLayout
}

fun AppSettings.withWidgetLayout(page: Int, layout: List<WidgetConfig>): AppSettings = when (page) {
    1 -> copy(homePageAltLayout = layout)
    2 -> copy(homePageLayout3 = layout)
    3 -> copy(homePageLayout4 = layout)
    else -> copy(widgetLayout = layout)
}

/**
 * Reconcile the per-page `enabled` flag with the global show flags.
 *
 * Fixes settings migrated from the old single-page model, where `removeWidget` only
 * toggled the show flag and left `enabled = true` in the layout. Without this,
 * re-adding a widget on page 2 (which turns the show flag back on) would resurrect a
 * stale `enabled = true` copy on page 1.
 */
fun reconcileWidgetFlags(s: AppSettings): AppSettings {
    val flags = mapOf(
        "CLOCK" to s.showClock,
        "WEATHER" to s.showWeather,
        "NOW_PLAYING" to s.showNowPlaying,
        "TELEMETRY" to s.showTelemetry,
        "ALTIMETER" to s.showAltimeter,
        "SPEEDOMETER" to s.showSpeedometer,
        "VITALS" to s.showVitals,
        "TRIP_TRACKER" to s.showTripTracker,
        "SOUNDBOARD" to s.showSoundboard,
        "VOLUME" to s.showVolume,
        "QUICK_ACTIONS" to s.showQuickActions,
        "APP_SHORTCUTS" to s.showAppShortcuts,
        "OBD" to s.showObd,
        "NETWORK_SPEED" to s.showNetworkSpeed,
        "SPECTRUM" to s.showSpectrum,
        "MAP" to s.showMap
    )
    fun rec(layout: List<WidgetConfig>): List<WidgetConfig> =
        layout.map { w -> if (flags[w.id] == false) w.copy(enabled = false) else w }
    return s.copy(
        widgetLayout = rec(s.widgetLayout),
        homePageAltLayout = rec(s.homePageAltLayout),
        homePageLayout3 = rec(s.homePageLayout3),
        homePageLayout4 = rec(s.homePageLayout4)
    )
}

/**
 * A screen's complete movable payload: widget placement/sizes/colours plus the
 * per-widget inner content (clock style, quick actions, soundboard, spectrum …).
 * This is the single unit moved by "rearrange screens" and "copy screen".
 */
data class ScreenSnapshot(
    val layout: List<WidgetConfig>,
    val content: WidgetContent
)

fun AppSettings.screenSnapshot(page: Int): ScreenSnapshot =
    ScreenSnapshot(widgetLayoutFor(page), widgetContentFor(page))

/**
 * Writes a screen's payload into [page]. When [enableWidgets] is true the global
 * show-flags for every enabled widget are turned on (never off), so a copied or
 * pasted screen can't arrive with its widgets hidden by a stale flag.
 */
fun AppSettings.withScreenSnapshot(page: Int, snap: ScreenSnapshot, enableWidgets: Boolean): AppSettings {
    var s = withWidgetLayout(page, snap.layout)
        .withWidgetContent(page) { snap.content }
    if (enableWidgets) {
        s = s.withShowFlagsEnabled(snap.layout.filter { it.enabled }.map { it.id }.toSet())
    }
    return s
}

/** The ids of widgets enabled on any of the four pages. */
fun AppSettings.enabledWidgetIdsAcrossPages(): Set<String> = buildSet {
    for (p in 0..3) widgetLayoutFor(p).filter { it.enabled }.forEach { add(it.id) }
}

/** Turns ON the global show-flag for every id in [ids]; never turns any off. */
fun AppSettings.withShowFlagsEnabled(ids: Set<String>): AppSettings {
    var s = this
    for (id in ids) s = s.withShowFlag(id, true)
    return s
}

/** Maps a widget id to its global on/off flag (mirrors activeWidgetIds). */
fun AppSettings.withShowFlag(id: String, on: Boolean): AppSettings = when (id) {
    "CLOCK"         -> copy(showClock = on)
    "WEATHER"       -> copy(showWeather = on)
    "NOW_PLAYING"   -> copy(showNowPlaying = on)
    "TELEMETRY"     -> copy(showTelemetry = on)
    "ALTIMETER"     -> copy(showAltimeter = on)
    "SPEEDOMETER"   -> copy(showSpeedometer = on)
    "VITALS"        -> copy(showVitals = on)
    "TRIP_TRACKER"  -> copy(showTripTracker = on)
    "SOUNDBOARD"    -> copy(showSoundboard = on)
    "VOLUME"        -> copy(showVolume = on)
    "QUICK_ACTIONS" -> copy(showQuickActions = on)
    "APP_SHORTCUTS" -> copy(showAppShortcuts = on)
    "OBD"           -> copy(showObd = on)
    "NETWORK_SPEED" -> copy(showNetworkSpeed = on)
    "SPECTRUM"      -> copy(showSpectrum = on)
    "MAP"           -> copy(showMap = on)
    "NWD_RADIO"     -> copy(nwdRadioEnabled = on)
    "RADIO_MINI"    -> copy(nwdRadioEnabled = on)
    else            -> this
}

/**
 * Reorders the four screens. [order] is a permutation of [0,1,2,3] where
 * `order[i]` is the OLD page whose payload now occupies position `i`.
 * Positions (Screen A/B/C/D), shortcuts and the driving-page pointer all keep
 * referring to positions — only the payloads move.
 */
fun AppSettings.applyScreenOrder(order: List<Int>): AppSettings {
    if (order.size != 4 || order.toSet() != setOf(0, 1, 2, 3)) return this
    if (order == listOf(0, 1, 2, 3)) return this
    val snaps = (0..3).map { screenSnapshot(it) }
    var s = this
    for (i in 0..3) s = s.withScreenSnapshot(i, snaps[order[i]], enableWidgets = false)
    return s
}

/**
 * Defensive normalisation for objects parsed from JSON by Gson.
 *
 * Gson bypasses Kotlin constructor defaults: a field that is missing from an older
 * JSON document arrives as `null` even when the Kotlin property is declared non-null.
 * Calling `copy()` on such an object then throws "Parameter specified as non-null is
 * null" — the 0.9.183 startup crash (WidgetConfig.bgImageUri). Every Gson parse site
 * must run its result through one of these sanitizers.
 *
 * Properties are read into nullable local vals on purpose: that is the only way to
 * detect a runtime-null in a non-null-typed field without a crash on read.
 */
fun WidgetConfig.sanitized(): WidgetConfig {
    val idSafe: String? = id
    val bgModeSafe: WidgetBgMode? = bgMode
    val bgImageSafe: String? = bgImageUri
    return WidgetConfig(
        id = idSafe.orEmpty(),
        gridX = gridX,
        gridY = gridY,
        spanX = if (spanX > 0) spanX else 2,
        spanY = if (spanY > 0) spanY else 2,
        enabled = enabled,
        bgMode = bgModeSafe ?: WidgetBgMode.DEFAULT,
        customBgColor = customBgColor,
        bgImageUri = bgImageSafe.orEmpty(),
        showTitle = showTitle
    )
}

fun List<WidgetConfig>.sanitizeWidgetConfigs(): List<WidgetConfig> = map { it.sanitized() }

fun SoundPadConfig.sanitized(): SoundPadConfig {
    val labelSafe: String? = label
    val audioSafe: String? = audioUri
    val synthSafe: String? = synthType
    return SoundPadConfig(
        label = labelSafe.orEmpty(),
        audioUri = audioSafe.orEmpty(),
        synthType = synthSafe?.takeIf { it.isNotBlank() } ?: "BEEP"
    )
}

fun List<SoundPadConfig>.sanitizeSoundboardPads(): List<SoundPadConfig> = map { it.sanitized() }

fun RadioPreset.sanitized(): RadioPreset {
    val nameSafe: String? = name
    val imageSafe: String? = imageUri
    return RadioPreset(
        name = nameSafe.orEmpty(),
        frequency = frequency,
        imageUri = imageSafe.orEmpty(),
        manualName = manualName
    )
}

fun List<RadioPreset>.sanitizeRadioPresets(): List<RadioPreset> = map { it.sanitized() }

fun WidgetContent.sanitized(): WidgetContent {
    val clockStyleSafe: ClockStyle? = clockStyle
    val spectrumStyleSafe: SpectrumStyle? = spectrumStyle
    val vitalsSafe: List<String>? = vitalsElements
    val obdSafe: List<String>? = obdMetrics
    val quickSafe: List<String>? = quickActionButtons
    val padsSafe: List<SoundPadConfig>? = soundboardPads
    val widgetPkgsSafe: List<String>? = appWidgetPackages
    val fallbackSafe: String? = spectrumFallbackImageUri
    return WidgetContent(
        clockStyle = clockStyleSafe ?: ClockStyle.DIGITAL,
        speedometerDigitalOnly = speedometerDigitalOnly,
        speedometerAnimals = speedometerAnimals,
        vitalsAsBars = vitalsAsBars,
        vitalsElements = vitalsSafe ?: defaultVitalsElements(),
        obdMetrics = obdSafe ?: defaultObdMetrics(),
        quickActionButtons = quickSafe ?: defaultQuickActionButtons(),
        soundboardPads = (padsSafe ?: defaultSoundboardPads()).sanitizeSoundboardPads(),
        soundboardButtonCount = soundboardButtonCount,
        appWidgetPackages = widgetPkgsSafe ?: listOf("", "", "", ""),
        appShortcutCount = appShortcutCount,
        appShortcutIconScale = appShortcutIconScale,
        spectrumBarCount = spectrumBarCount,
        spectrumStyle = spectrumStyleSafe ?: SpectrumStyle.BARS,
        spectrumMirror = spectrumMirror,
        spectrumColor = spectrumColor,
        spectrumGain = spectrumGain,
        spectrumFallbackImageUri = fallbackSafe.orEmpty(),
        spectrumAttackMs = spectrumAttackMs,
        spectrumDecayMs = spectrumDecayMs,
        spectrumResponse = spectrumResponse,
        spectrumAgcEnabled = spectrumAgcEnabled,
        spectrumAgcTarget = spectrumAgcTarget,
        showWeatherForecast = showWeatherForecast
    )
}

fun defaultQuickActionButtons() = listOf("BLUETOOTH", "WIFI", "BLACKOUT", "MUTE", "SETTINGS")
fun defaultVitalsElements() = listOf("CPU", "RAM", "TEMP")
fun defaultObdMetrics() = listOf("RPM", "SPEED", "COOLANT", "THROTTLE", "LOAD", "FUEL", "INTAKE", "BATTERY")

fun defaultShortcuts() = listOf(
    ShortcutConfig(label = "Radio", isDefault = true, defaultIcon = DefaultShortcutIcon.RADIO),
    ShortcutConfig(label = "Camera", isDefault = true, defaultIcon = DefaultShortcutIcon.CAMERA),
    ShortcutConfig(label = "Music", isDefault = true, defaultIcon = DefaultShortcutIcon.MUSIC),
    ShortcutConfig(label = "Phone", isDefault = true, defaultIcon = DefaultShortcutIcon.PHONE)
)

fun defaultWidgetLayout() = listOf(
    WidgetConfig("CLOCK",         gridX = 0, gridY = 0, spanX = 1, spanY = 1),
    WidgetConfig("TELEMETRY",     gridX = 1, gridY = 0, spanX = 1, spanY = 1),
    WidgetConfig("QUICK_ACTIONS", gridX = 2, gridY = 0, spanX = 2, spanY = 1),
    WidgetConfig("VITALS",        gridX = 4, gridY = 0, spanX = 2, spanY = 1),
    WidgetConfig("NOW_PLAYING",   gridX = 0, gridY = 1, spanX = 2, spanY = 2),
    WidgetConfig("SPEEDOMETER",   gridX = 2, gridY = 1, spanX = 1, spanY = 1),
    WidgetConfig("ALTIMETER",     gridX = 3, gridY = 1, spanX = 1, spanY = 1),
    WidgetConfig("WEATHER",       gridX = 4, gridY = 1, spanX = 2, spanY = 2),
    WidgetConfig("VOLUME",        gridX = 2, gridY = 2, spanX = 2, spanY = 1),
    WidgetConfig("SOUNDBOARD",    gridX = 0, gridY = 3, spanX = 1, spanY = 1),
    WidgetConfig("APP_SHORTCUTS", gridX = 2, gridY = 3, spanX = 2, spanY = 1),
    WidgetConfig("OBD",           gridX = 4, gridY = 3, spanX = 2, spanY = 1)
)

fun AppSettings.activeWidgetIds(): Set<String> = buildSet {
    if (showClock) add("CLOCK")
    if (showWeather) add("WEATHER")
    if (showNowPlaying) add("NOW_PLAYING")
    if (showTelemetry) add("TELEMETRY")
    if (showAltimeter) add("ALTIMETER")
    if (showSpeedometer) add("SPEEDOMETER")
    if (showVitals) add("VITALS")
    if (showTripTracker) add("TRIP_TRACKER")
    if (showSoundboard) add("SOUNDBOARD")
    if (showVolume) add("VOLUME")
    if (showQuickActions) add("QUICK_ACTIONS")
    if (showAppShortcuts) add("APP_SHORTCUTS")
    if (showObd) add("OBD")
    if (showNetworkSpeed) add("NETWORK_SPEED")
    if (showSpectrum) add("SPECTRUM")
    if (showMap) add("MAP")
    // Head-unit radio widgets. Without this the ids are treated as inactive by the
    // move/resize/add layout maths, which made the radio widget impossible to drag.
    if (nwdRadioEnabled) add("NWD_RADIO")
    if (nwdRadioEnabled) add("RADIO_MINI")
}

/**
 * Moves [movingId] to ([targetX], [targetY]) and pushes any displaced widgets to the
 * first available free cell, cascading until all conflicts are resolved.
 * Operates only on the supplied [layout] list — callers should pass only active/enabled widgets.
 */
fun computeWidgetMove(
    layout: List<WidgetConfig>,
    movingId: String,
    targetX: Int,
    targetY: Int
): List<WidgetConfig> {
    val moving = layout.find { it.id == movingId } ?: return layout
    val placed = moving.copy(
        gridX = targetX.coerceIn(0, GRID_COLS - moving.spanX),
        gridY = targetY.coerceIn(0, GRID_ROWS - moving.spanY)
    )

    val others  = layout.filter { it.id != movingId }
    val result  = mutableListOf(placed)
    val occupied = buildOccupied(result).toMutableSet()

    // Stable widgets that don't conflict go first; displaced ones are pushed afterwards
    val (stable, displaced) = others.partition { w -> result.none { widgetsOverlap(it, w) } }

    for (w in stable) {
        result.add(w)
        for (dx in 0 until w.spanX) for (dy in 0 until w.spanY) occupied.add(w.gridX + dx to w.gridY + dy)
    }

    for (w in displaced) {
        val pos = firstFreeGridPos(w.spanX, w.spanY, occupied)
        val resolved = if (pos != null) w.copy(gridX = pos.first, gridY = pos.second) else w
        result.add(resolved)
        for (dx in 0 until resolved.spanX) for (dy in 0 until resolved.spanY) occupied.add(resolved.gridX + dx to resolved.gridY + dy)
    }

    return result
}

private fun buildOccupied(widgets: List<WidgetConfig>) = buildSet<Pair<Int, Int>> {
    widgets.forEach { w -> for (dx in 0 until w.spanX) for (dy in 0 until w.spanY) add(w.gridX + dx to w.gridY + dy) }
}

private fun widgetsOverlap(a: WidgetConfig, b: WidgetConfig): Boolean =
    a.gridX < b.gridX + b.spanX && a.gridX + a.spanX > b.gridX &&
    a.gridY < b.gridY + b.spanY && a.gridY + a.spanY > b.gridY

private fun firstFreeGridPos(spanX: Int, spanY: Int, occupied: Set<Pair<Int, Int>>): Pair<Int, Int>? {
    for (row in 0 until GRID_ROWS) for (col in 0 until GRID_COLS) {
        if (col + spanX > GRID_COLS || row + spanY > GRID_ROWS) continue
        if ((0 until spanX).all { dx -> (0 until spanY).all { dy -> (col + dx to row + dy) !in occupied } })
            return col to row
    }
    return null
}
