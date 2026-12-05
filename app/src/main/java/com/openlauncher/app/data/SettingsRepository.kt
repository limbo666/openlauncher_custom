package com.openlauncher.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_settings")

class SettingsRepository(private val context: Context) {

    private val gson = Gson()

    private object Keys {
        val VEHICLE_NAME       = stringPreferencesKey("vehicle_name")
        val ACCENT_COLOR       = intPreferencesKey("accent_color")
        val BG_COLOR           = intPreferencesKey("bg_color")
        val FONT_COLOR         = intPreferencesKey("font_color")
        val TILE_COLOR_DARK    = intPreferencesKey("tile_color_dark")
        val TILE_COLOR_LIGHT   = intPreferencesKey("tile_color_light")
        val TILE_ALPHA         = floatPreferencesKey("tile_alpha")
        val GLARE_ENABLED      = booleanPreferencesKey("glare_enabled")
        val GLARE_INTENSITY    = floatPreferencesKey("glare_intensity")
        val WALLPAPER_URI      = stringPreferencesKey("wallpaper_uri")
        val FONT_BOLD          = booleanPreferencesKey("font_bold")
        val TEXT_SCALE         = floatPreferencesKey("text_scale")
        val UI_SCALE           = floatPreferencesKey("ui_scale")
        val CLOCK_STYLE        = stringPreferencesKey("clock_style")
        val UNIT_SYSTEM        = stringPreferencesKey("unit_system")
        val APP_FONT           = stringPreferencesKey("app_font")
        val SHOW_WEATHER       = booleanPreferencesKey("show_weather")
        val SHOW_CLOCK         = booleanPreferencesKey("show_clock")
        val SHOW_TELEMETRY     = booleanPreferencesKey("show_telemetry")
        val SHOW_NOW_PLAYING   = booleanPreferencesKey("show_now_playing")
        val SHOW_ALTIMETER     = booleanPreferencesKey("show_altimeter")
        val SHOW_SPEEDOMETER   = booleanPreferencesKey("show_speedometer")
        val SHORTCUTS_JSON     = stringPreferencesKey("shortcuts_json")
        val WIDGET_LAYOUT_JSON = stringPreferencesKey("widget_layout_json")
        val HOME_PAGE_ALT_LAYOUT_JSON = stringPreferencesKey("home_page_alt_layout_json")
        val HOME_PAGE_LAYOUT3_JSON = stringPreferencesKey("home_page_layout3_json")
        val HOME_PAGE_LAYOUT4_JSON = stringPreferencesKey("home_page_layout4_json")
        val HOME_PAGE = intPreferencesKey("home_page")
        val AUTO_SWITCH_PAGES = booleanPreferencesKey("auto_switch_pages")
        val DRIVING_PAGE = intPreferencesKey("driving_page")
        val AUTO_SWITCH_SPEED = floatPreferencesKey("auto_switch_speed")
        val AUTO_SWITCH_IDLE = floatPreferencesKey("auto_switch_idle")
        val CAR_PLAY_PACKAGE      = stringPreferencesKey("car_play_package")
        val ANDROID_AUTO_PACKAGE  = stringPreferencesKey("android_auto_package")
        val USE_GRADIENT          = booleanPreferencesKey("use_gradient")
        val GRADIENT_END_COLOR    = intPreferencesKey("gradient_end_color")
        val WALLPAPER_DIM         = floatPreferencesKey("wallpaper_dim")
        val RIGHT_HAND_DRIVE      = booleanPreferencesKey("right_hand_drive") // kept for migration
        val SIDEBAR_POSITION           = stringPreferencesKey("sidebar_position")
        val SIDEBAR_WIDTH              = intPreferencesKey("sidebar_width")
        val SIDEBAR_ICON_SCALE         = floatPreferencesKey("sidebar_icon_scale")
        val BOTTOM_BAR_SHORTCUTS_RIGHT = booleanPreferencesKey("bottom_bar_shortcuts_right")
        val DAY_NIGHT_MODE        = stringPreferencesKey("day_night_mode")
        val SHOW_PIP              = booleanPreferencesKey("show_pip")
        val PIP_APP_PACKAGE       = stringPreferencesKey("pip_app_package")
        val RADIO_PACKAGE         = stringPreferencesKey("radio_package")
        val NWD_RADIO_ENABLED     = booleanPreferencesKey("nwd_radio_enabled")
        val RADIO_PRESET_FOLDER   = stringPreferencesKey("radio_preset_folder")
        val RADIO_PRESET_FOLDER_2 = stringPreferencesKey("radio_preset_folder_2")
        val RADIO_PRESET_FOLDER_3 = stringPreferencesKey("radio_preset_folder_3")
        val RADIO_LOGO_MODE       = intPreferencesKey("radio_logo_mode")
        val RADIO_PRESETS_JSON    = stringPreferencesKey("radio_presets_json")
        val RADIO_PRESETS_FM2_JSON = stringPreferencesKey("radio_presets_fm2_json")
        val RADIO_PRESETS_FM3_JSON = stringPreferencesKey("radio_presets_fm3_json")
        val RADIO_SHOW_PRESETS    = booleanPreferencesKey("radio_show_presets")
        val RADIO_SHOW_TUNE_BAR   = booleanPreferencesKey("radio_show_tune_bar")
        val RADIO_SHOW_RDS        = booleanPreferencesKey("radio_show_rds")
        val RADIO_SHOW_SEEK       = booleanPreferencesKey("radio_show_seek")
        val RADIO_SHOW_STEP       = booleanPreferencesKey("radio_show_step")
        val RADIO_HYBRID          = booleanPreferencesKey("radio_hybrid_tune")
        val RADIO_PRESET_COUNT    = intPreferencesKey("radio_preset_count")
        val RADIO_PRESETS_SHARED  = booleanPreferencesKey("radio_presets_shared")
        val RADIO_SHOW_PRESET_LABELS = booleanPreferencesKey("radio_show_preset_labels")
        val RADIO_HERO_FONT     = stringPreferencesKey("radio_hero_font")
        val RADIO_PS_FONT       = stringPreferencesKey("radio_ps_font")
        val RADIO_RDS_FONT      = stringPreferencesKey("radio_rds_font")
        val RADIO_HERO_FONT_SCALE = floatPreferencesKey("radio_hero_font_scale")
        val RADIO_FREQ_FONT_SCALE = floatPreferencesKey("radio_freq_font_scale")
        val RADIO_RDS_FONT_SCALE  = floatPreferencesKey("radio_rds_font_scale")
        val RADIO_HERO_IMAGE_SCALE = floatPreferencesKey("radio_hero_image_scale")
        val RADIO_SHOW_HERO_LOGO_BG = booleanPreferencesKey("radio_show_hero_logo_bg")
        val RADIO_PRESET_INSET  = stringPreferencesKey("radio_preset_image_mode")
        // Per-group radio widget colours. -1 = "follow the widget theme".
        val RADIO_COLOR_BORDER    = intPreferencesKey("radio_color_border")
        val RADIO_COLOR_HERO      = intPreferencesKey("radio_color_hero")
        val RADIO_COLOR_FREQ      = intPreferencesKey("radio_color_freq")
        val RADIO_COLOR_PRESET    = intPreferencesKey("radio_color_preset")
        // RADIO MINI (modular) widget — independent visuals, shared preset data.
        val RADIO_MINI_SHOW_FREQ   = booleanPreferencesKey("radio_mini_show_freq")
        val RADIO_MINI_SHOW_BAND   = booleanPreferencesKey("radio_mini_show_band")
        val RADIO_MINI_SHOW_HERO   = booleanPreferencesKey("radio_mini_show_hero")
        val RADIO_MINI_SHOW_HERO_IMG = booleanPreferencesKey("radio_mini_show_hero_img")
        val RADIO_MINI_SHOW_PRESETS = booleanPreferencesKey("radio_mini_show_presets")
        val RADIO_MINI_SHOW_TUNE   = booleanPreferencesKey("radio_mini_show_tune")
        val RADIO_MINI_SHOW_BAR    = booleanPreferencesKey("radio_mini_show_bar")
        val RADIO_MINI_SHOW_RDS    = booleanPreferencesKey("radio_mini_show_rds")
        val RADIO_MINI_HERO_SCALE  = floatPreferencesKey("radio_mini_hero_scale")
        val RADIO_MINI_FREQ_SCALE  = floatPreferencesKey("radio_mini_freq_scale")
        val RADIO_MINI_PRESET_SCALE = floatPreferencesKey("radio_mini_preset_scale")
        val RADIO_MINI_TUNE_MODE   = stringPreferencesKey("radio_mini_tune_mode")
        val RADIO_MINI_PRESET_INSET = stringPreferencesKey("radio_mini_preset_image_mode")
        val RADIO_MINI_COLOR_BORDER = intPreferencesKey("radio_mini_color_border")
        val RADIO_MINI_COLOR_HERO   = intPreferencesKey("radio_mini_color_hero")
        val RADIO_MINI_COLOR_FREQ   = intPreferencesKey("radio_mini_color_freq")
        val RADIO_MINI_COLOR_PRESET = intPreferencesKey("radio_mini_color_preset")
        val RADIO_MINI_HERO_FONT   = stringPreferencesKey("radio_mini_hero_font")
        val RADIO_MINI_HERO_IMAGE_SCALE = floatPreferencesKey("radio_mini_hero_image_scale")
        val RADIO_MINI_SHOW_HERO_LOGO_BG = booleanPreferencesKey("radio_mini_show_hero_logo_bg")
        val RADIO_MINI_SIZE_OVERRIDES = stringPreferencesKey("radio_mini_size_overrides_json")
        val NWD_RADIO_DEBUG       = booleanPreferencesKey("nwd_radio_debug_mode")
        val ONBOARDING_COMPLETED  = booleanPreferencesKey("onboarding_completed")
        val ONBOARDING_VERSION    = intPreferencesKey("onboarding_version")
        val SHOW_VITALS           = booleanPreferencesKey("show_vitals")
        val SHOW_TRIP_TRACKER     = booleanPreferencesKey("show_trip_tracker")
        val COMPASS_OFFSET        = floatPreferencesKey("compass_offset")
        val ALTIMETER_ROLL_OFFSET = floatPreferencesKey("altimeter_roll_offset")
        val ALTIMETER_PITCH_OFFSET = floatPreferencesKey("altimeter_pitch_offset")
        val SHOW_SOUNDBOARD       = booleanPreferencesKey("show_soundboard")
        val SOUNDBOARD_PADS_JSON  = stringPreferencesKey("soundboard_pads_json")
        val VITALS_AS_BARS        = booleanPreferencesKey("vitals_as_bars")
        val VITALS_ELEMENTS_JSON  = stringPreferencesKey("vitals_elements_json")
        val OBD_METRICS_JSON      = stringPreferencesKey("obd_metrics_json")
        val SPEEDOMETER_DIGITAL_ONLY = booleanPreferencesKey("speedometer_digital_only")
        val SPEEDOMETER_ANIMALS   = booleanPreferencesKey("speedometer_animals")
        val GRADIENT_DIRECTION    = stringPreferencesKey("gradient_direction")
        val USE_CUSTOM_BG_COLOR   = booleanPreferencesKey("use_custom_bg_color")
        val SHOW_VOLUME           = booleanPreferencesKey("show_volume")
        val SHOW_QUICK_ACTIONS    = booleanPreferencesKey("show_quick_actions")
        val SHOW_APP_SHORTCUTS    = booleanPreferencesKey("show_app_shortcuts")
        val APP_WIDGET_PACKAGES_JSON = stringPreferencesKey("app_widget_packages_json")
        val QUICK_ACTION_BUTTONS_JSON = stringPreferencesKey("quick_action_buttons_json")
        val SELECTED_APP_PACKAGES_JSON = stringPreferencesKey("selected_app_packages_json")
        val TOOLS_APP_PACKAGES_JSON = stringPreferencesKey("tools_app_packages_json")
        val WEATHER_USE_GPS       = booleanPreferencesKey("weather_use_gps")
        val WEATHER_CUSTOM_LOCATION = stringPreferencesKey("weather_custom_location")
        val WEATHER_PROVIDER      = stringPreferencesKey("weather_provider")
        val WEATHER_FORECAST_DAYS = intPreferencesKey("weather_forecast_days")
        val ADVANCED_WEATHER_ICONS = booleanPreferencesKey("advanced_weather_icons")
        val SHOW_WEATHER_FORECAST = booleanPreferencesKey("show_weather_forecast")
        val GALLERY_FALLBACK_ENABLED = booleanPreferencesKey("gallery_fallback_enabled")
        val GALLERY_DIRECTORY_URI    = stringPreferencesKey("gallery_directory_uri")
        val GALLERY_INTERVAL_MS      = longPreferencesKey("gallery_interval_ms")
        val GALLERY_TRANSITION_MS    = longPreferencesKey("gallery_transition_ms")
        val GALLERY_EFFECT           = stringPreferencesKey("gallery_effect")
        val SHOW_STATUS_ICONS     = booleanPreferencesKey("show_status_icons")
        val SHOW_NETWORK_SPEED    = booleanPreferencesKey("show_network_speed")
        val SHOW_NETWORK_SPEED_INDICATOR = booleanPreferencesKey("show_network_speed_indicator")
        val APP_SHORTCUT_COUNT    = intPreferencesKey("app_shortcut_count")
        val APP_SHORTCUT_ICON_SCALE = floatPreferencesKey("app_shortcut_icon_scale")
        val SOUNDBOARD_BUTTON_COUNT = intPreferencesKey("soundboard_button_count")
        val SHOW_SPECTRUM         = booleanPreferencesKey("show_spectrum")
        val SHOW_MAP              = booleanPreferencesKey("show_map")
        val MAP_PROVIDER          = stringPreferencesKey("map_provider")
        val MAP_WIDGET_TYPE       = stringPreferencesKey("map_widget_type")
        val MAP_SHOW_TRAFFIC      = booleanPreferencesKey("map_show_traffic")
        val MAP_CONTROL_SCALE     = stringPreferencesKey("map_control_scale")
        val TELEGRAM_ENABLED      = booleanPreferencesKey("telegram_enabled")
        val TELEGRAM_BOT_TOKEN    = stringPreferencesKey("telegram_bot_token")
        val TELEGRAM_ALLOWED_SENDERS = stringPreferencesKey("telegram_allowed_senders")
        val TELEGRAM_LOOKBACK_HOURS = intPreferencesKey("telegram_lookback_hours")
        val TELEGRAM_AUTO_DISMISS = booleanPreferencesKey("telegram_auto_dismiss")
        val TELEGRAM_DISMISS_SECONDS = intPreferencesKey("telegram_dismiss_seconds")
        val TELEGRAM_READ_RECEIPTS = booleanPreferencesKey("telegram_read_receipts")
        val TELEGRAM_QUICK_REPLIES = stringPreferencesKey("telegram_quick_replies")
        val TELEGRAM_SHOW_INDICATOR = booleanPreferencesKey("telegram_show_indicator")
        val TELEGRAM_CMD_GPS      = booleanPreferencesKey("telegram_cmd_gps")
        val TELEGRAM_CMD_TRACK    = booleanPreferencesKey("telegram_cmd_track")
        val TELEGRAM_CMD_CLEAR    = booleanPreferencesKey("telegram_cmd_clear")
        val TELEGRAM_CMD_STATUS   = booleanPreferencesKey("telegram_cmd_status")
        val TELEGRAM_CMD_WARN     = booleanPreferencesKey("telegram_cmd_warn")
        val SPECTRUM_BAR_COUNT    = intPreferencesKey("spectrum_bar_count")
        val SPECTRUM_STYLE        = stringPreferencesKey("spectrum_style")
        val SPECTRUM_MIRROR       = booleanPreferencesKey("spectrum_mirror")
        val SPECTRUM_COLOR        = intPreferencesKey("spectrum_color")
        val SPECTRUM_GAIN         = floatPreferencesKey("spectrum_gain")
        val SPECTRUM_FALLBACK_URI = stringPreferencesKey("spectrum_fallback_uri")
        val SPECTRUM_ATTACK_MS    = floatPreferencesKey("spectrum_attack_ms")
        val SPECTRUM_DECAY_MS     = floatPreferencesKey("spectrum_decay_ms")
        val SPECTRUM_RESPONSE     = floatPreferencesKey("spectrum_response")
        val SPECTRUM_AGC_ENABLED  = booleanPreferencesKey("spectrum_agc_enabled")
        val SPECTRUM_AGC_TARGET   = floatPreferencesKey("spectrum_agc_target")
        val APP_DRAWER_FILTER     = stringPreferencesKey("app_drawer_filter")
        val SHOW_OBD              = booleanPreferencesKey("show_obd")
        val OBD_DEVICE_ADDRESS    = stringPreferencesKey("obd_device_address")
        val OBD_DEVICE_NAME       = stringPreferencesKey("obd_device_name")
        val PREFERRED_MEDIA_PACKAGE = stringPreferencesKey("preferred_media_package")
        val LAST_MEDIA_PACKAGE    = stringPreferencesKey("last_media_package")
        val AUTO_LAUNCH_MEDIA     = booleanPreferencesKey("auto_launch_media")
        val VOLUME_PROTOCOL       = stringPreferencesKey("volume_protocol")
        val HELP_TEXT_COLOR       = intPreferencesKey("help_text_color")
        val DISPLAY_ANIMATION     = booleanPreferencesKey("display_animation")
        val CAR_IMAGE_URI         = stringPreferencesKey("car_image_uri")
        val WIDGET_CONTENT_ALT_JSON = stringPreferencesKey("widget_content_alt_json")
        val WIDGET_CONTENT_ALT2_JSON = stringPreferencesKey("widget_content_alt2_json")
        val WIDGET_CONTENT_ALT3_JSON = stringPreferencesKey("widget_content_alt3_json")
        val FLOATING_PANEL_ENABLED  = booleanPreferencesKey("floating_panel_enabled")
        val FLOATING_PANEL_ACTIONS_JSON = stringPreferencesKey("floating_panel_actions_json")
        val FLOATING_PANEL_X        = intPreferencesKey("floating_panel_x")
        val FLOATING_PANEL_Y        = intPreferencesKey("floating_panel_y")
        val FLOATING_PANEL_POS_SET  = booleanPreferencesKey("floating_panel_position_set")
        val SETTINGS_CATEGORY       = stringPreferencesKey("settings_category")
        val DEBUG_LOG_ENABLED       = booleanPreferencesKey("debug_log_enabled")
        val SHOW_RADIO_BANDS        = booleanPreferencesKey("show_radio_bands")
        val SHOW_RADIO_POPUP        = booleanPreferencesKey("show_radio_popup")
        val NOW_PLAYING_LOGO_SCALE  = floatPreferencesKey("now_playing_logo_scale")
        val NOW_PLAYING_LOGO_DIM    = floatPreferencesKey("now_playing_logo_dim")
        val NOW_PLAYING_ART_BLEND   = floatPreferencesKey("now_playing_art_blend")
        val NOW_PLAYING_NWD_RADIO   = booleanPreferencesKey("now_playing_nwd_radio")
        val FLOATING_PANEL_SCALE    = floatPreferencesKey("floating_panel_scale")
        val FLOATING_PANEL_OPACITY  = floatPreferencesKey("floating_panel_opacity")
        val FLOATING_PANEL_VERTICAL = booleanPreferencesKey("floating_panel_vertical")
        val AUTO_LAUNCH_ENABLED    = booleanPreferencesKey("auto_launch_enabled")
        val AUTO_LAUNCH_PACKAGE    = stringPreferencesKey("auto_launch_package")
        val AUTO_LAUNCH_DELAY_SEC  = intPreferencesKey("auto_launch_delay_sec")
        val GESTURE_TWO_FINGER     = stringPreferencesKey("gesture_two_finger")
        val GESTURE_THREE_FINGER   = stringPreferencesKey("gesture_three_finger")
        val TAP_SOUND_ENABLED      = booleanPreferencesKey("tap_sound_enabled")
        val TAP_SOUND_TYPE         = stringPreferencesKey("tap_sound_type")
        val OBD_FALLBACK_URI       = stringPreferencesKey("obd_fallback_uri")
        val ACTIVE_PROFILE         = intPreferencesKey("active_profile")
        val PROFILE_NAMES_JSON     = stringPreferencesKey("profile_names_json")
        val PROFILE_AUTO_SWITCH    = booleanPreferencesKey("profile_auto_switch_enabled")
        val PROFILE_HOTSPOT_JSON   = stringPreferencesKey("profile_hotspot_ssids_json")
        val PROFILE_LOCKS_JSON     = stringPreferencesKey("profile_locks_json")
        val RETRO_THEME_ENABLED    = booleanPreferencesKey("retro_theme_enabled")
        val WALLPAPER_VIDEO_URI    = stringPreferencesKey("wallpaper_video_uri")
        val PARTICLE_EFFECT        = stringPreferencesKey("particle_effect")
        val PARTICLE_EFFECT_AMOUNT = floatPreferencesKey("particle_effect_amount")
        fun PROFILE_SNAPSHOT(id: Int) = stringPreferencesKey("profile_snapshot_$id")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> readSettings(prefs) }

    private fun readSettings(prefs: Preferences): AppSettings {
        val defaults = AppSettings()
        val shortcutsJson = prefs[Keys.SHORTCUTS_JSON]
        val shortcuts = if (shortcutsJson != null) {
            runCatching {
                gson.fromJson<List<ShortcutConfig>>(
                    shortcutsJson,
                    object : TypeToken<List<ShortcutConfig>>() {}.type
                )
            }.getOrNull() ?: defaults.shortcuts
        } else defaults.shortcuts

        val widgetJson = prefs[Keys.WIDGET_LAYOUT_JSON]
        val widgets = if (widgetJson != null) {
            // sanitizeWidgetConfigs() is mandatory: Gson turns fields missing from
            // older JSON into runtime nulls, and the copy() calls below (and all
            // later copies) would throw NPE otherwise (the 0.9.183 crash).
            val loaded = runCatching {
                gson.fromJson<List<WidgetConfig>>(
                    widgetJson,
                    object : TypeToken<List<WidgetConfig>>() {}.type
                )
            }.getOrNull()?.sanitizeWidgetConfigs() ?: defaults.widgetLayout
            // Migrate: old widgets carrying a customBgColor but no bgMode → CUSTOM
            val migrated = loaded.map { w ->
                if (w.customBgColor != null && w.bgMode == WidgetBgMode.DEFAULT) w.copy(bgMode = WidgetBgMode.CUSTOM) else w
            }
            // Migrate: old 3×2 layout coordinates (max spanX <= 3, spanY <= 2) to 6×4
            if (migrated.isNotEmpty() && migrated.all { it.gridX + it.spanX <= 3 && it.gridY + it.spanY <= 2 }) {
                migrated.map { it.copy(gridX = it.gridX * 2, gridY = it.gridY * 2, spanX = it.spanX * 2, spanY = it.spanY * 2) }
            } else if (migrated.none { it.gridX >= 2 }) defaults.widgetLayout else migrated
        } else defaults.widgetLayout

        var s = defaults
        s = readCore(prefs, defaults, s)
        s = readWidgetsFlags(prefs, defaults, s, shortcuts, widgets)
        s = readMediaRadio(prefs, defaults, s)
        s = readLayoutTheme(prefs, defaults, s)
        s = readWidgetDetails(prefs, defaults, s)
        s = readWeatherMapSpectrum(prefs, defaults, s)
        s = readTelegram(prefs, defaults, s)
        s = readMisc(prefs, defaults, s)
        return reconcileWidgetFlags(s)
    }

    private fun readCore(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            vehicleName    = prefs[Keys.VEHICLE_NAME]     ?: defaults.vehicleName,
            accentColor    = prefs[Keys.ACCENT_COLOR]     ?: defaults.accentColor,
            backgroundColor = prefs[Keys.BG_COLOR]        ?: defaults.backgroundColor,
            fontColor      = prefs[Keys.FONT_COLOR]       ?: defaults.fontColor,
            tileColorDark  = prefs[Keys.TILE_COLOR_DARK]  ?: defaults.tileColorDark,
            tileColorLight = prefs[Keys.TILE_COLOR_LIGHT] ?: defaults.tileColorLight,
            tileAlpha      = prefs[Keys.TILE_ALPHA]?.coerceIn(0f, 1f) ?: defaults.tileAlpha,
            glareEnabled   = prefs[Keys.GLARE_ENABLED]    ?: defaults.glareEnabled,
            glareIntensity = prefs[Keys.GLARE_INTENSITY]?.coerceIn(0.15f, 1f) ?: defaults.glareIntensity,
            wallpaperUri   = prefs[Keys.WALLPAPER_URI]    ?: defaults.wallpaperUri,
            wallpaperVideoUri = prefs[Keys.WALLPAPER_VIDEO_URI] ?: defaults.wallpaperVideoUri,
            particleEffect = prefs[Keys.PARTICLE_EFFECT]?.let { runCatching { com.openlauncher.app.data.ParticleEffect.valueOf(it) }.getOrNull() } ?: defaults.particleEffect,
            particleEffectAmount = prefs[Keys.PARTICLE_EFFECT_AMOUNT]?.coerceIn(0.2f, 1.5f) ?: defaults.particleEffectAmount,
            fontBold       = prefs[Keys.FONT_BOLD]        ?: defaults.fontBold,
            textScale      = prefs[Keys.TEXT_SCALE]       ?: defaults.textScale,
            uiScale        = prefs[Keys.UI_SCALE]         ?: defaults.uiScale,
            clockStyle     = prefs[Keys.CLOCK_STYLE]?.let { runCatching { ClockStyle.valueOf(it) }.getOrNull() } ?: defaults.clockStyle,
            unitSystem     = prefs[Keys.UNIT_SYSTEM]?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() } ?: defaults.unitSystem,
            appFont        = prefs[Keys.APP_FONT]?.let { runCatching { AppFont.valueOf(it) }.getOrNull() } ?: defaults.appFont
        )

    private fun readWidgetsFlags(prefs: Preferences, defaults: AppSettings, s: AppSettings, shortcuts: List<ShortcutConfig>, widgets: List<WidgetConfig>): AppSettings =
        s.copy(
            showWeather    = prefs[Keys.SHOW_WEATHER]     ?: defaults.showWeather,
            showClock      = prefs[Keys.SHOW_CLOCK]       ?: defaults.showClock,
            showTelemetry  = prefs[Keys.SHOW_TELEMETRY]   ?: defaults.showTelemetry,
            showNowPlaying = prefs[Keys.SHOW_NOW_PLAYING] ?: defaults.showNowPlaying,
            showAltimeter   = prefs[Keys.SHOW_ALTIMETER]   ?: defaults.showAltimeter,
            showSpeedometer = prefs[Keys.SHOW_SPEEDOMETER] ?: defaults.showSpeedometer,
            shortcuts      = shortcuts,
            widgetLayout   = widgets,
            homePageAltLayout = prefs[Keys.HOME_PAGE_ALT_LAYOUT_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<WidgetConfig>>(json, object : com.google.gson.reflect.TypeToken<List<WidgetConfig>>() {}.type)
                }.getOrNull()?.sanitizeWidgetConfigs()
            } ?: defaults.homePageAltLayout,
            homePageLayout3 = prefs[Keys.HOME_PAGE_LAYOUT3_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<WidgetConfig>>(json, object : com.google.gson.reflect.TypeToken<List<WidgetConfig>>() {}.type)
                }.getOrNull()?.sanitizeWidgetConfigs()
            } ?: defaults.homePageLayout3,
            homePageLayout4 = prefs[Keys.HOME_PAGE_LAYOUT4_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<WidgetConfig>>(json, object : com.google.gson.reflect.TypeToken<List<WidgetConfig>>() {}.type)
                }.getOrNull()?.sanitizeWidgetConfigs()
            } ?: defaults.homePageLayout4,
            homePage       = (prefs[Keys.HOME_PAGE] ?: 0).coerceIn(0, 3),
            autoSwitchPages = prefs[Keys.AUTO_SWITCH_PAGES] ?: defaults.autoSwitchPages,
            drivingPage    = (prefs[Keys.DRIVING_PAGE] ?: defaults.drivingPage).coerceIn(0, 1),
            autoSwitchSpeedKmh = prefs[Keys.AUTO_SWITCH_SPEED]?.coerceIn(5f, 20f) ?: defaults.autoSwitchSpeedKmh,
            autoSwitchIdleSeconds = prefs[Keys.AUTO_SWITCH_IDLE]?.coerceIn(5f, 30f) ?: defaults.autoSwitchIdleSeconds
        )

    private fun readMediaRadio(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            carPlayPackage      = prefs[Keys.CAR_PLAY_PACKAGE]      ?: defaults.carPlayPackage,
            androidAutoPackage  = prefs[Keys.ANDROID_AUTO_PACKAGE]  ?: defaults.androidAutoPackage,
            useGradient      = prefs[Keys.USE_GRADIENT]        ?: defaults.useGradient,
            gradientEndColor = prefs[Keys.GRADIENT_END_COLOR]  ?: defaults.gradientEndColor,
            wallpaperDim     = prefs[Keys.WALLPAPER_DIM]       ?: defaults.wallpaperDim,
            sidebarPosition  = prefs[Keys.SIDEBAR_POSITION]?.let { runCatching { SidebarPosition.valueOf(it) }.getOrNull() }
                               ?: if (prefs[Keys.RIGHT_HAND_DRIVE] == true) SidebarPosition.RIGHT else defaults.sidebarPosition,
            sidebarWidth     = prefs[Keys.SIDEBAR_WIDTH]?.coerceIn(40, 120) ?: defaults.sidebarWidth,
            sidebarIconScale = prefs[Keys.SIDEBAR_ICON_SCALE]?.coerceIn(0.6f, 1.8f) ?: defaults.sidebarIconScale,
            bottomBarShortcutsRight = prefs[Keys.BOTTOM_BAR_SHORTCUTS_RIGHT] ?: defaults.bottomBarShortcutsRight,
            dayNightMode     = prefs[Keys.DAY_NIGHT_MODE]?.let { runCatching { DayNightMode.valueOf(it) }.getOrNull() } ?: defaults.dayNightMode,
            showPip          = prefs[Keys.SHOW_PIP]         ?: defaults.showPip,
            pipAppPackage    = prefs[Keys.PIP_APP_PACKAGE]  ?: defaults.pipAppPackage,
            radioPackage     = prefs[Keys.RADIO_PACKAGE]    ?: defaults.radioPackage,
            nwdRadioEnabled  = prefs[Keys.NWD_RADIO_ENABLED] ?: defaults.nwdRadioEnabled,
            nwdRadioDebugMode = prefs[Keys.NWD_RADIO_DEBUG] ?: defaults.nwdRadioDebugMode,
            radioPresetFolderUri = prefs[Keys.RADIO_PRESET_FOLDER] ?: defaults.radioPresetFolderUri,
            radioPresetFolderUri2 = prefs[Keys.RADIO_PRESET_FOLDER_2] ?: defaults.radioPresetFolderUri2,
            radioPresetFolderUri3 = prefs[Keys.RADIO_PRESET_FOLDER_3] ?: defaults.radioPresetFolderUri3,
            radioLogoMode = prefs[Keys.RADIO_LOGO_MODE]?.coerceIn(0, 3) ?: defaults.radioLogoMode,
            radioPresets     = prefs[Keys.RADIO_PRESETS_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<RadioPreset>>(json, object : com.google.gson.reflect.TypeToken<List<RadioPreset>>() {}.type)
                }.getOrNull()?.sanitizeRadioPresets()
            } ?: defaults.radioPresets,
            radioPresetsFm2  = prefs[Keys.RADIO_PRESETS_FM2_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<RadioPreset>>(json, object : com.google.gson.reflect.TypeToken<List<RadioPreset>>() {}.type)
                }.getOrNull()?.sanitizeRadioPresets()
            } ?: defaults.radioPresetsFm2,
            radioPresetsFm3  = prefs[Keys.RADIO_PRESETS_FM3_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<RadioPreset>>(json, object : com.google.gson.reflect.TypeToken<List<RadioPreset>>() {}.type)
                }.getOrNull()?.sanitizeRadioPresets()
            } ?: defaults.radioPresetsFm3,
            radioShowPresets = prefs[Keys.RADIO_SHOW_PRESETS] ?: defaults.radioShowPresets,
            radioShowTuneBar = prefs[Keys.RADIO_SHOW_TUNE_BAR] ?: defaults.radioShowTuneBar,
            radioShowRds     = prefs[Keys.RADIO_SHOW_RDS] ?: defaults.radioShowRds,
            radioShowSeekButtons = prefs[Keys.RADIO_SHOW_SEEK] ?: defaults.radioShowSeekButtons,
            radioShowStepButtons = prefs[Keys.RADIO_SHOW_STEP] ?: defaults.radioShowStepButtons,
            radioHybridTuneButtons = prefs[Keys.RADIO_HYBRID] ?: defaults.radioHybridTuneButtons,
            radioPresetCount = snapPresetCount(prefs[Keys.RADIO_PRESET_COUNT] ?: defaults.radioPresetCount),
            radioPresetsShared = prefs[Keys.RADIO_PRESETS_SHARED] ?: defaults.radioPresetsShared,
            radioShowPresetLabels = prefs[Keys.RADIO_SHOW_PRESET_LABELS] ?: defaults.radioShowPresetLabels,
            radioBorderColor = prefs[Keys.RADIO_COLOR_BORDER]?.takeIf { it != -1 },
            radioHeroColor   = prefs[Keys.RADIO_COLOR_HERO]?.takeIf { it != -1 },
            radioFreqColor   = prefs[Keys.RADIO_COLOR_FREQ]?.takeIf { it != -1 },
            radioPresetColor = prefs[Keys.RADIO_COLOR_PRESET]?.takeIf { it != -1 },
            radioHeroFont = prefs[Keys.RADIO_HERO_FONT]?.let { runCatching { AppFont.valueOf(it) }.getOrNull() } ?: defaults.radioHeroFont,
            radioPsFont   = prefs[Keys.RADIO_PS_FONT]?.let { runCatching { AppFont.valueOf(it) }.getOrNull() } ?: defaults.radioPsFont,
            radioRdsFont  = prefs[Keys.RADIO_RDS_FONT]?.let { runCatching { AppFont.valueOf(it) }.getOrNull() } ?: defaults.radioRdsFont,
            radioPresetImageMode = prefs[Keys.RADIO_PRESET_INSET]?.let { runCatching { PresetImageMode.valueOf(it) }.getOrNull() } ?: defaults.radioPresetImageMode,
            radioHeroFontScale = prefs[Keys.RADIO_HERO_FONT_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioHeroFontScale,
            radioFreqFontScale = prefs[Keys.RADIO_FREQ_FONT_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioFreqFontScale,
            radioRdsFontScale = prefs[Keys.RADIO_RDS_FONT_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioRdsFontScale,
            radioHeroImageScale = prefs[Keys.RADIO_HERO_IMAGE_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioHeroImageScale,
            radioShowHeroLogoBackground = prefs[Keys.RADIO_SHOW_HERO_LOGO_BG] ?: defaults.radioShowHeroLogoBackground,
            radioMiniShowFrequency = prefs[Keys.RADIO_MINI_SHOW_FREQ] ?: defaults.radioMiniShowFrequency,
            radioMiniShowBand     = prefs[Keys.RADIO_MINI_SHOW_BAND] ?: defaults.radioMiniShowBand,
            radioMiniShowHero     = prefs[Keys.RADIO_MINI_SHOW_HERO] ?: defaults.radioMiniShowHero,
            radioMiniShowHeroImage = prefs[Keys.RADIO_MINI_SHOW_HERO_IMG] ?: defaults.radioMiniShowHeroImage,
            radioMiniShowPresets  = prefs[Keys.RADIO_MINI_SHOW_PRESETS] ?: defaults.radioMiniShowPresets,
            radioMiniShowTuneControls = prefs[Keys.RADIO_MINI_SHOW_TUNE] ?: defaults.radioMiniShowTuneControls,
            radioMiniShowTuneBar  = prefs[Keys.RADIO_MINI_SHOW_BAR] ?: defaults.radioMiniShowTuneBar,
            radioMiniShowRds      = prefs[Keys.RADIO_MINI_SHOW_RDS] ?: defaults.radioMiniShowRds,
            radioMiniHeroScale    = prefs[Keys.RADIO_MINI_HERO_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioMiniHeroScale,
            radioMiniFreqScale    = prefs[Keys.RADIO_MINI_FREQ_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioMiniFreqScale,
            radioMiniPresetScale  = prefs[Keys.RADIO_MINI_PRESET_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioMiniPresetScale,
            radioMiniTuneMode     = prefs[Keys.RADIO_MINI_TUNE_MODE]?.let { runCatching { RadioTuneMode.valueOf(it) }.getOrNull() } ?: defaults.radioMiniTuneMode,
            radioMiniPresetImageMode = prefs[Keys.RADIO_MINI_PRESET_INSET]?.let { runCatching { PresetImageMode.valueOf(it) }.getOrNull() } ?: defaults.radioMiniPresetImageMode,
            radioMiniBorderColor = prefs[Keys.RADIO_MINI_COLOR_BORDER]?.takeIf { it != -1 },
            radioMiniHeroColor   = prefs[Keys.RADIO_MINI_COLOR_HERO]?.takeIf { it != -1 },
            radioMiniFreqColor   = prefs[Keys.RADIO_MINI_COLOR_FREQ]?.takeIf { it != -1 },
            radioMiniPresetColor = prefs[Keys.RADIO_MINI_COLOR_PRESET]?.takeIf { it != -1 },
            radioMiniHeroFont = prefs[Keys.RADIO_MINI_HERO_FONT]?.let { runCatching { AppFont.valueOf(it) }.getOrNull() } ?: defaults.radioMiniHeroFont,
            radioMiniHeroImageScale = prefs[Keys.RADIO_MINI_HERO_IMAGE_SCALE]?.coerceIn(0.5f, 2.5f) ?: defaults.radioMiniHeroImageScale,
            radioMiniShowHeroLogoBackground = prefs[Keys.RADIO_MINI_SHOW_HERO_LOGO_BG] ?: defaults.radioMiniShowHeroLogoBackground,
            radioMiniSizeOverrides = prefs[Keys.RADIO_MINI_SIZE_OVERRIDES]?.let { json ->
                runCatching {
                    gson.fromJson<List<RadioMiniSizeOverride>>(json, object : com.google.gson.reflect.TypeToken<List<RadioMiniSizeOverride>>() {}.type)
                }.getOrNull()
            } ?: defaults.radioMiniSizeOverrides
        )

    private fun readLayoutTheme(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: defaults.onboardingCompleted,
            onboardingVersion   = prefs[Keys.ONBOARDING_VERSION] ?: defaults.onboardingVersion,
            showVitals       = prefs[Keys.SHOW_VITALS]      ?: defaults.showVitals,
            showTripTracker  = prefs[Keys.SHOW_TRIP_TRACKER] ?: defaults.showTripTracker,
            compassOffset    = prefs[Keys.COMPASS_OFFSET]    ?: defaults.compassOffset,
            altimeterRollOffset = prefs[Keys.ALTIMETER_ROLL_OFFSET] ?: defaults.altimeterRollOffset,
            altimeterPitchOffset = prefs[Keys.ALTIMETER_PITCH_OFFSET] ?: defaults.altimeterPitchOffset,
            showSoundboard   = prefs[Keys.SHOW_SOUNDBOARD]   ?: defaults.showSoundboard
        )

    private fun readWidgetDetails(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            soundboardPads   = prefs[Keys.SOUNDBOARD_PADS_JSON]?.let {
                runCatching {
                    val list = gson.fromJson<List<SoundPadConfig>>(it, object : com.google.gson.reflect.TypeToken<List<SoundPadConfig>>() {}.type)
                    // Sanitize first: `synthType` may be a runtime null in JSON
                    // written before that field existed, and `.lowercase()` would NPE.
                    list?.sanitizeSoundboardPads()?.map { pad ->
                        when (pad.synthType.lowercase().trim()) {
                            "mario_jump", "horn", "beep", "alert" -> pad.copy(label = if (pad.label == "mario_jump" || pad.label == "jump") "doc" else pad.label, synthType = "whats_up_doc")
                            "mario_coin", "kick", "snare", "bass" -> pad.copy(label = if (pad.label == "mario_coin" || pad.label == "coin") "be_back" else pad.label, synthType = "adhimahadi_arnold_ill_be_back_8276")
                            "boom" -> pad.copy(label = if (pad.label == "boom") "later" else pad.label, synthType = "a_few_moments_later")
                            "loud_fart", "fart" -> pad.copy(label = if (pad.label == "loud_fart" || pad.label == "fart") "stamata" else pad.label, synthType = "stamataaaaaaa")
                            else -> pad
                        }
                    }
                }.getOrNull()
            } ?: defaults.soundboardPads,
            vitalsAsBars     = prefs[Keys.VITALS_AS_BARS] ?: defaults.vitalsAsBars,
            vitalsElements   = prefs[Keys.VITALS_ELEMENTS_JSON]?.let { json ->
                runCatching {
                    val parsed = gson.fromJson<List<Any?>>(json, object : com.google.gson.reflect.TypeToken<List<Any?>>() {}.type)
                    parsed?.mapNotNull { item ->
                        when (item) {
                            is String -> item.trim()
                            is Map<*, *> -> (item["id"] ?: item["label"])?.toString()?.trim()
                            else -> item?.toString()?.trim()
                        }
                    }?.filter { it.isNotBlank() }
                }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: defaults.vitalsElements,
            obdMetrics = prefs[Keys.OBD_METRICS_JSON]?.let {
                runCatching {
                    gson.fromJson<List<String>>(it, object : com.google.gson.reflect.TypeToken<List<String>>() {}.type)
                }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: defaults.obdMetrics,
            speedometerDigitalOnly = prefs[Keys.SPEEDOMETER_DIGITAL_ONLY] ?: defaults.speedometerDigitalOnly,
            speedometerAnimals     = prefs[Keys.SPEEDOMETER_ANIMALS] ?: defaults.speedometerAnimals,
            gradientDirection = prefs[Keys.GRADIENT_DIRECTION]?.let { runCatching { GradientDirection.valueOf(it) }.getOrNull() } ?: defaults.gradientDirection,
            useCustomBackgroundColor = prefs[Keys.USE_CUSTOM_BG_COLOR] ?: defaults.useCustomBackgroundColor,
            showVolume       = prefs[Keys.SHOW_VOLUME] ?: defaults.showVolume,
            showQuickActions = prefs[Keys.SHOW_QUICK_ACTIONS] ?: defaults.showQuickActions,
            showAppShortcuts = prefs[Keys.SHOW_APP_SHORTCUTS] ?: defaults.showAppShortcuts,
            appWidgetPackages = prefs[Keys.APP_WIDGET_PACKAGES_JSON]?.let {
                runCatching {
                    gson.fromJson<List<String>>(it, object : com.google.gson.reflect.TypeToken<List<String>>() {}.type)
                }.getOrNull()
            } ?: defaults.appWidgetPackages,
            quickActionButtons = prefs[Keys.QUICK_ACTION_BUTTONS_JSON]?.let { json ->
                runCatching {
                    val parsed = gson.fromJson<List<Any?>>(json, object : com.google.gson.reflect.TypeToken<List<Any?>>() {}.type)
                    parsed?.mapNotNull { item ->
                        when (item) {
                            is String -> item.trim()
                            is Map<*, *> -> (item["id"] ?: item["label"])?.toString()?.trim()
                            else -> item?.toString()?.trim()
                        }
                    }?.filter { it.isNotBlank() }
                }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: defaults.quickActionButtons,
            selectedAppPackages = prefs[Keys.SELECTED_APP_PACKAGES_JSON]?.let {
                runCatching {
                    gson.fromJson<List<String>>(it, object : com.google.gson.reflect.TypeToken<List<String>>() {}.type)
                }.getOrNull()
            } ?: defaults.selectedAppPackages,
            toolsAppPackages = prefs[Keys.TOOLS_APP_PACKAGES_JSON]?.let {
                runCatching {
                    gson.fromJson<List<String>>(it, object : com.google.gson.reflect.TypeToken<List<String>>() {}.type)
                }.getOrNull()
            } ?: defaults.toolsAppPackages,
            appDrawerFilter = prefs[Keys.APP_DRAWER_FILTER]?.let { runCatching { AppDrawerFilter.valueOf(it) }.getOrNull() } ?: defaults.appDrawerFilter
        )

    private fun readWeatherMapSpectrum(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            weatherUseGps = prefs[Keys.WEATHER_USE_GPS] ?: defaults.weatherUseGps,
            weatherCustomLocation = prefs[Keys.WEATHER_CUSTOM_LOCATION] ?: defaults.weatherCustomLocation,
            weatherProvider = prefs[Keys.WEATHER_PROVIDER]?.let { runCatching { WeatherProvider.valueOf(it) }.getOrNull() } ?: defaults.weatherProvider,
            weatherForecastDays = prefs[Keys.WEATHER_FORECAST_DAYS] ?: defaults.weatherForecastDays,
            advancedWeatherIcons = prefs[Keys.ADVANCED_WEATHER_ICONS] ?: defaults.advancedWeatherIcons,
            showWeatherForecast = prefs[Keys.SHOW_WEATHER_FORECAST] ?: defaults.showWeatherForecast,
            galleryFallbackEnabled = prefs[Keys.GALLERY_FALLBACK_ENABLED] ?: defaults.galleryFallbackEnabled,
            galleryDirectoryUri   = prefs[Keys.GALLERY_DIRECTORY_URI] ?: defaults.galleryDirectoryUri,
            galleryIntervalMs     = prefs[Keys.GALLERY_INTERVAL_MS]?.coerceIn(2000L, 30000L) ?: defaults.galleryIntervalMs,
            galleryTransitionMs   = prefs[Keys.GALLERY_TRANSITION_MS]?.coerceIn(200L, 3000L) ?: defaults.galleryTransitionMs,
            galleryEffect         = prefs[Keys.GALLERY_EFFECT]?.let { runCatching { GalleryEffect.valueOf(it) }.getOrNull() } ?: defaults.galleryEffect,
            showStatusIcons       = prefs[Keys.SHOW_STATUS_ICONS] ?: defaults.showStatusIcons,
            showNetworkSpeed      = prefs[Keys.SHOW_NETWORK_SPEED] ?: defaults.showNetworkSpeed,
            showNetworkSpeedIndicator = prefs[Keys.SHOW_NETWORK_SPEED_INDICATOR] ?: defaults.showNetworkSpeedIndicator,
            appShortcutCount      = prefs[Keys.APP_SHORTCUT_COUNT]?.coerceIn(1, 4) ?: defaults.appShortcutCount,
            appShortcutIconScale  = prefs[Keys.APP_SHORTCUT_ICON_SCALE]?.coerceIn(0.6f, 1.6f) ?: defaults.appShortcutIconScale,
            soundboardButtonCount = prefs[Keys.SOUNDBOARD_BUTTON_COUNT]?.coerceIn(1, 6) ?: defaults.soundboardButtonCount,
            showSpectrum          = prefs[Keys.SHOW_SPECTRUM] ?: defaults.showSpectrum,
            showMap               = prefs[Keys.SHOW_MAP] ?: defaults.showMap,
            mapProvider           = prefs[Keys.MAP_PROVIDER]?.let { runCatching { com.openlauncher.app.data.MapProvider.valueOf(it) }.getOrNull() } ?: defaults.mapProvider,
            mapWidgetType         = prefs[Keys.MAP_WIDGET_TYPE]?.let { runCatching { com.openlauncher.app.data.MapType.valueOf(it) }.getOrNull() } ?: defaults.mapWidgetType,
            mapShowTraffic        = prefs[Keys.MAP_SHOW_TRAFFIC] ?: defaults.mapShowTraffic,
            mapControlScale       = prefs[Keys.MAP_CONTROL_SCALE]?.let { runCatching { com.openlauncher.app.data.MapControlScale.valueOf(it) }.getOrNull() } ?: defaults.mapControlScale
        )

    private fun readTelegram(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            telegramEnabled       = prefs[Keys.TELEGRAM_ENABLED] ?: defaults.telegramEnabled,
            telegramBotToken      = prefs[Keys.TELEGRAM_BOT_TOKEN] ?: defaults.telegramBotToken,
            telegramAllowedSenders = prefs[Keys.TELEGRAM_ALLOWED_SENDERS] ?: defaults.telegramAllowedSenders,
            telegramLookbackHours = prefs[Keys.TELEGRAM_LOOKBACK_HOURS]?.coerceIn(1, 12) ?: defaults.telegramLookbackHours,
            telegramAutoDismiss   = prefs[Keys.TELEGRAM_AUTO_DISMISS] ?: defaults.telegramAutoDismiss,
            telegramDismissSeconds = prefs[Keys.TELEGRAM_DISMISS_SECONDS]?.coerceIn(5, 60) ?: defaults.telegramDismissSeconds,
            telegramReadReceipts  = prefs[Keys.TELEGRAM_READ_RECEIPTS] ?: defaults.telegramReadReceipts,
            telegramQuickReplies  = prefs[Keys.TELEGRAM_QUICK_REPLIES]?.let { runCatching { gson.fromJson(it, Array<String>::class.java)?.toList() }.getOrNull() } ?: defaults.telegramQuickReplies,
            telegramShowIndicator = prefs[Keys.TELEGRAM_SHOW_INDICATOR] ?: defaults.telegramShowIndicator,
            telegramCommandGps    = prefs[Keys.TELEGRAM_CMD_GPS] ?: defaults.telegramCommandGps,
            telegramCommandTrack  = prefs[Keys.TELEGRAM_CMD_TRACK] ?: defaults.telegramCommandTrack,
            telegramCommandClear  = prefs[Keys.TELEGRAM_CMD_CLEAR] ?: defaults.telegramCommandClear,
            telegramCommandStatus = prefs[Keys.TELEGRAM_CMD_STATUS] ?: defaults.telegramCommandStatus,
            telegramCommandWarn   = prefs[Keys.TELEGRAM_CMD_WARN] ?: defaults.telegramCommandWarn,
            spectrumBarCount      = prefs[Keys.SPECTRUM_BAR_COUNT]?.coerceIn(8, 64) ?: defaults.spectrumBarCount,
            spectrumStyle         = prefs[Keys.SPECTRUM_STYLE]?.let { runCatching { com.openlauncher.app.data.SpectrumStyle.valueOf(it) }.getOrNull() } ?: defaults.spectrumStyle,
            spectrumMirror        = prefs[Keys.SPECTRUM_MIRROR] ?: defaults.spectrumMirror,
            spectrumColor         = prefs[Keys.SPECTRUM_COLOR],
            spectrumGain          = prefs[Keys.SPECTRUM_GAIN]?.coerceIn(0.3f, 3f) ?: defaults.spectrumGain,
            spectrumFallbackImageUri = prefs[Keys.SPECTRUM_FALLBACK_URI] ?: defaults.spectrumFallbackImageUri,
            spectrumAttackMs      = prefs[Keys.SPECTRUM_ATTACK_MS]?.coerceIn(5f, 200f) ?: defaults.spectrumAttackMs,
            spectrumDecayMs       = prefs[Keys.SPECTRUM_DECAY_MS]?.coerceIn(50f, 1500f) ?: defaults.spectrumDecayMs,
            spectrumResponse      = prefs[Keys.SPECTRUM_RESPONSE]?.coerceIn(0.4f, 2.5f) ?: defaults.spectrumResponse,
            spectrumAgcEnabled    = prefs[Keys.SPECTRUM_AGC_ENABLED] ?: defaults.spectrumAgcEnabled,
            spectrumAgcTarget     = prefs[Keys.SPECTRUM_AGC_TARGET]?.coerceIn(0.2f, 1f) ?: defaults.spectrumAgcTarget
        )

    private fun readMisc(prefs: Preferences, defaults: AppSettings, s: AppSettings): AppSettings =
        s.copy(
            showObd               = prefs[Keys.SHOW_OBD] ?: defaults.showObd,
            obdDeviceAddress      = prefs[Keys.OBD_DEVICE_ADDRESS] ?: defaults.obdDeviceAddress,
            obdDeviceName         = prefs[Keys.OBD_DEVICE_NAME] ?: defaults.obdDeviceName,
            preferredMediaPackage = prefs[Keys.PREFERRED_MEDIA_PACKAGE] ?: defaults.preferredMediaPackage,
            lastMediaPackage      = prefs[Keys.LAST_MEDIA_PACKAGE] ?: defaults.lastMediaPackage,
            autoLaunchMedia       = prefs[Keys.AUTO_LAUNCH_MEDIA] ?: defaults.autoLaunchMedia,
            volumeProtocol        = prefs[Keys.VOLUME_PROTOCOL] ?: defaults.volumeProtocol,
            helpTextColor         = prefs[Keys.HELP_TEXT_COLOR],
            displayAnimation      = prefs[Keys.DISPLAY_ANIMATION] ?: defaults.displayAnimation,
            carImageUri           = prefs[Keys.CAR_IMAGE_URI] ?: defaults.carImageUri,
            widgetContentAlt      = prefs[Keys.WIDGET_CONTENT_ALT_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<WidgetContent>(json, WidgetContent::class.java)
                }.getOrNull()?.sanitized()
            },
            widgetContentAlt2     = prefs[Keys.WIDGET_CONTENT_ALT2_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<WidgetContent>(json, WidgetContent::class.java)
                }.getOrNull()?.sanitized()
            },
            widgetContentAlt3     = prefs[Keys.WIDGET_CONTENT_ALT3_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<WidgetContent>(json, WidgetContent::class.java)
                }.getOrNull()?.sanitized()
            },
            floatingPanelEnabled  = prefs[Keys.FLOATING_PANEL_ENABLED] ?: defaults.floatingPanelEnabled,
            floatingPanelActions  = prefs[Keys.FLOATING_PANEL_ACTIONS_JSON]?.let { json ->
                runCatching {
                    gson.fromJson<List<FloatingPanelAction>>(json, object : com.google.gson.reflect.TypeToken<List<FloatingPanelAction>>() {}.type)
                }.getOrNull()
            } ?: defaults.floatingPanelActions,
            floatingPanelX        = prefs[Keys.FLOATING_PANEL_X] ?: defaults.floatingPanelX,
            floatingPanelY        = prefs[Keys.FLOATING_PANEL_Y] ?: defaults.floatingPanelY,
            floatingPanelPositionSet = prefs[Keys.FLOATING_PANEL_POS_SET] ?: defaults.floatingPanelPositionSet,
            settingsCategory        = prefs[Keys.SETTINGS_CATEGORY] ?: defaults.settingsCategory,
            debugLogEnabled         = prefs[Keys.DEBUG_LOG_ENABLED] ?: defaults.debugLogEnabled,
            showRadioBands          = prefs[Keys.SHOW_RADIO_BANDS] ?: defaults.showRadioBands,
            showRadioPopup          = prefs[Keys.SHOW_RADIO_POPUP] ?: defaults.showRadioPopup,
            nowPlayingLogoScale     = prefs[Keys.NOW_PLAYING_LOGO_SCALE]?.coerceIn(0.5f, 1f) ?: defaults.nowPlayingLogoScale,
            nowPlayingLogoDim       = prefs[Keys.NOW_PLAYING_LOGO_DIM]?.coerceIn(0f, 0.8f) ?: defaults.nowPlayingLogoDim,
            nowPlayingArtBlend      = prefs[Keys.NOW_PLAYING_ART_BLEND]?.coerceIn(0f, 1f) ?: defaults.nowPlayingArtBlend,
            nowPlayingNwdRadio      = prefs[Keys.NOW_PLAYING_NWD_RADIO] ?: defaults.nowPlayingNwdRadio,
            floatingPanelScale    = prefs[Keys.FLOATING_PANEL_SCALE]?.coerceIn(0.5f, 2f) ?: defaults.floatingPanelScale,
            floatingPanelOpacity  = prefs[Keys.FLOATING_PANEL_OPACITY]?.coerceIn(0f, 1f) ?: defaults.floatingPanelOpacity,
            floatingPanelVertical = prefs[Keys.FLOATING_PANEL_VERTICAL] ?: defaults.floatingPanelVertical,
            autoLaunchEnabled    = prefs[Keys.AUTO_LAUNCH_ENABLED] ?: defaults.autoLaunchEnabled,
            autoLaunchPackage    = prefs[Keys.AUTO_LAUNCH_PACKAGE] ?: defaults.autoLaunchPackage,
            autoLaunchDelaySec   = prefs[Keys.AUTO_LAUNCH_DELAY_SEC]?.coerceIn(1, 30) ?: defaults.autoLaunchDelaySec,
            gestureTwoFingerPackage = prefs[Keys.GESTURE_TWO_FINGER] ?: defaults.gestureTwoFingerPackage,
            gestureThreeFingerPackage = prefs[Keys.GESTURE_THREE_FINGER] ?: defaults.gestureThreeFingerPackage,
            tapSoundEnabled       = prefs[Keys.TAP_SOUND_ENABLED] ?: defaults.tapSoundEnabled,
            tapSoundType          = prefs[Keys.TAP_SOUND_TYPE]?.let { runCatching { com.openlauncher.app.data.TapSoundType.valueOf(it) }.getOrNull() } ?: defaults.tapSoundType,
            obdFallbackImageUri   = prefs[Keys.OBD_FALLBACK_URI] ?: defaults.obdFallbackImageUri,
            activeProfile         = prefs[Keys.ACTIVE_PROFILE]?.coerceIn(0, 3) ?: defaults.activeProfile,
            profileNames          = prefs[Keys.PROFILE_NAMES_JSON]?.let { json ->
                runCatching { gson.fromJson<List<String>>(json, object : TypeToken<List<String>>() {}.type) }.getOrNull()
            }?.let { names -> (names + defaultProfileNames()).take(4) } ?: defaults.profileNames,
            profileAutoSwitchEnabled = prefs[Keys.PROFILE_AUTO_SWITCH] ?: defaults.profileAutoSwitchEnabled,
            profileHotspotSsids  = prefs[Keys.PROFILE_HOTSPOT_JSON]?.let { json ->
                runCatching { gson.fromJson<List<String>>(json, object : TypeToken<List<String>>() {}.type) }.getOrNull()
            }?.let { ssids -> (ssids + listOf("", "", "", "")).take(4) } ?: defaults.profileHotspotSsids,
            profileLocks         = prefs[Keys.PROFILE_LOCKS_JSON]?.let { json ->
                runCatching { gson.fromJson<List<Boolean>>(json, object : TypeToken<List<Boolean>>() {}.type) }.getOrNull()
            }?.let { locks -> (locks + List(4) { false }).take(4) } ?: defaults.profileLocks,
            retroThemeEnabled    = prefs[Keys.RETRO_THEME_ENABLED] ?: defaults.retroThemeEnabled
        )


    suspend fun saveSettings(s: AppSettings) {
        context.dataStore.edit { prefs -> writeSettings(prefs, s) }
    }

    /**
     * Atomic read-modify-write. DataStore serializes edit blocks, so concurrent
     * updates can't overwrite each other (unlike transforming a stale snapshot).
     * No-op transforms are detected and skipped entirely — no disk write, no
     * flow emission — which keeps duplicate/unchanged updates free.
     */
    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { prefs ->
            val current = readSettings(prefs)
            val next = transform(current)
            if (next != current) writeSettings(prefs, next)
        }
    }

    private fun writeSettings(prefs: MutablePreferences, s: AppSettings) {
            prefs[Keys.VEHICLE_NAME]       = s.vehicleName
            prefs[Keys.ACCENT_COLOR]       = s.accentColor
            prefs[Keys.BG_COLOR]           = s.backgroundColor
            prefs[Keys.FONT_COLOR]         = s.fontColor
            prefs[Keys.TILE_COLOR_DARK]    = s.tileColorDark
            prefs[Keys.TILE_COLOR_LIGHT]   = s.tileColorLight
            prefs[Keys.TILE_ALPHA]         = s.tileAlpha
            prefs[Keys.GLARE_ENABLED]      = s.glareEnabled
            prefs[Keys.GLARE_INTENSITY]    = s.glareIntensity
            prefs[Keys.WALLPAPER_URI]      = s.wallpaperUri
            prefs[Keys.WALLPAPER_VIDEO_URI] = s.wallpaperVideoUri
            prefs[Keys.PARTICLE_EFFECT]     = s.particleEffect.name
            prefs[Keys.PARTICLE_EFFECT_AMOUNT] = s.particleEffectAmount
            prefs[Keys.FONT_BOLD]          = s.fontBold
            prefs[Keys.TEXT_SCALE]         = s.textScale
            prefs[Keys.UI_SCALE]           = s.uiScale
            prefs[Keys.CLOCK_STYLE]        = s.clockStyle.name
            prefs[Keys.UNIT_SYSTEM]        = s.unitSystem.name
            prefs[Keys.APP_FONT]           = s.appFont.name
            prefs[Keys.SHOW_WEATHER]       = s.showWeather
            prefs[Keys.SHOW_CLOCK]         = s.showClock
            prefs[Keys.SHOW_TELEMETRY]     = s.showTelemetry
            prefs[Keys.SHOW_NOW_PLAYING]   = s.showNowPlaying
            prefs[Keys.SHOW_ALTIMETER]     = s.showAltimeter
            prefs[Keys.SHOW_SPEEDOMETER]   = s.showSpeedometer
            prefs[Keys.SHORTCUTS_JSON]     = gson.toJson(s.shortcuts)
            prefs[Keys.WIDGET_LAYOUT_JSON] = gson.toJson(s.widgetLayout)
            prefs[Keys.HOME_PAGE_ALT_LAYOUT_JSON] = gson.toJson(s.homePageAltLayout)
            prefs[Keys.HOME_PAGE_LAYOUT3_JSON] = gson.toJson(s.homePageLayout3)
            prefs[Keys.HOME_PAGE_LAYOUT4_JSON] = gson.toJson(s.homePageLayout4)
            prefs[Keys.HOME_PAGE] = s.homePage
            prefs[Keys.AUTO_SWITCH_PAGES] = s.autoSwitchPages
            prefs[Keys.DRIVING_PAGE] = s.drivingPage
            prefs[Keys.AUTO_SWITCH_SPEED] = s.autoSwitchSpeedKmh
            prefs[Keys.AUTO_SWITCH_IDLE] = s.autoSwitchIdleSeconds
            prefs[Keys.CAR_PLAY_PACKAGE]      = s.carPlayPackage
            prefs[Keys.ANDROID_AUTO_PACKAGE]  = s.androidAutoPackage
            prefs[Keys.USE_GRADIENT]       = s.useGradient
            prefs[Keys.GRADIENT_END_COLOR] = s.gradientEndColor
            prefs[Keys.WALLPAPER_DIM]      = s.wallpaperDim
            prefs[Keys.SIDEBAR_POSITION]           = s.sidebarPosition.name
            prefs[Keys.SIDEBAR_WIDTH]              = s.sidebarWidth
            prefs[Keys.SIDEBAR_ICON_SCALE]         = s.sidebarIconScale
            prefs[Keys.BOTTOM_BAR_SHORTCUTS_RIGHT] = s.bottomBarShortcutsRight
            prefs[Keys.DAY_NIGHT_MODE]     = s.dayNightMode.name
            prefs[Keys.SHOW_PIP]           = s.showPip
            prefs[Keys.PIP_APP_PACKAGE]    = s.pipAppPackage
            prefs[Keys.RADIO_PACKAGE]      = s.radioPackage
            prefs[Keys.NWD_RADIO_ENABLED]  = s.nwdRadioEnabled
            prefs[Keys.NWD_RADIO_DEBUG]    = s.nwdRadioDebugMode
            prefs[Keys.RADIO_PRESET_FOLDER] = s.radioPresetFolderUri
            prefs[Keys.RADIO_PRESET_FOLDER_2] = s.radioPresetFolderUri2
            prefs[Keys.RADIO_PRESET_FOLDER_3] = s.radioPresetFolderUri3
            prefs[Keys.RADIO_LOGO_MODE] = s.radioLogoMode
            prefs[Keys.RADIO_PRESETS_JSON] = gson.toJson(s.radioPresets)
            prefs[Keys.RADIO_PRESETS_FM2_JSON] = gson.toJson(s.radioPresetsFm2)
            prefs[Keys.RADIO_PRESETS_FM3_JSON] = gson.toJson(s.radioPresetsFm3)
            prefs[Keys.RADIO_SHOW_PRESETS] = s.radioShowPresets
            prefs[Keys.RADIO_SHOW_TUNE_BAR] = s.radioShowTuneBar
            prefs[Keys.RADIO_SHOW_RDS]     = s.radioShowRds
            prefs[Keys.RADIO_SHOW_SEEK]    = s.radioShowSeekButtons
            prefs[Keys.RADIO_SHOW_STEP]    = s.radioShowStepButtons
            prefs[Keys.RADIO_HYBRID]       = s.radioHybridTuneButtons
            prefs[Keys.RADIO_PRESET_COUNT] = s.radioPresetCount
            prefs[Keys.RADIO_PRESETS_SHARED] = s.radioPresetsShared
            prefs[Keys.RADIO_SHOW_PRESET_LABELS] = s.radioShowPresetLabels
            prefs[Keys.RADIO_COLOR_BORDER] = s.radioBorderColor ?: -1
            prefs[Keys.RADIO_COLOR_HERO]   = s.radioHeroColor ?: -1
            prefs[Keys.RADIO_COLOR_FREQ]   = s.radioFreqColor ?: -1
            prefs[Keys.RADIO_COLOR_PRESET] = s.radioPresetColor ?: -1
            prefs[Keys.RADIO_HERO_FONT]    = s.radioHeroFont.name
            prefs[Keys.RADIO_PS_FONT]      = s.radioPsFont.name
            prefs[Keys.RADIO_RDS_FONT]     = s.radioRdsFont.name
            prefs[Keys.RADIO_PRESET_INSET] = s.radioPresetImageMode.name
            prefs[Keys.RADIO_HERO_FONT_SCALE] = s.radioHeroFontScale
            prefs[Keys.RADIO_FREQ_FONT_SCALE] = s.radioFreqFontScale
            prefs[Keys.RADIO_RDS_FONT_SCALE]  = s.radioRdsFontScale
            prefs[Keys.RADIO_HERO_IMAGE_SCALE] = s.radioHeroImageScale
            prefs[Keys.RADIO_SHOW_HERO_LOGO_BG] = s.radioShowHeroLogoBackground
            prefs[Keys.RADIO_MINI_SHOW_FREQ]   = s.radioMiniShowFrequency
            prefs[Keys.RADIO_MINI_SHOW_BAND]   = s.radioMiniShowBand
            prefs[Keys.RADIO_MINI_SHOW_HERO]   = s.radioMiniShowHero
            prefs[Keys.RADIO_MINI_SHOW_HERO_IMG] = s.radioMiniShowHeroImage
            prefs[Keys.RADIO_MINI_SHOW_PRESETS] = s.radioMiniShowPresets
            prefs[Keys.RADIO_MINI_SHOW_TUNE]   = s.radioMiniShowTuneControls
            prefs[Keys.RADIO_MINI_SHOW_BAR]    = s.radioMiniShowTuneBar
            prefs[Keys.RADIO_MINI_SHOW_RDS]    = s.radioMiniShowRds
            prefs[Keys.RADIO_MINI_HERO_SCALE]  = s.radioMiniHeroScale
            prefs[Keys.RADIO_MINI_FREQ_SCALE]  = s.radioMiniFreqScale
            prefs[Keys.RADIO_MINI_PRESET_SCALE] = s.radioMiniPresetScale
            prefs[Keys.RADIO_MINI_TUNE_MODE]   = s.radioMiniTuneMode.name
            prefs[Keys.RADIO_MINI_PRESET_INSET] = s.radioMiniPresetImageMode.name
            prefs[Keys.RADIO_MINI_COLOR_BORDER] = s.radioMiniBorderColor ?: -1
            prefs[Keys.RADIO_MINI_COLOR_HERO]   = s.radioMiniHeroColor ?: -1
            prefs[Keys.RADIO_MINI_COLOR_FREQ]   = s.radioMiniFreqColor ?: -1
            prefs[Keys.RADIO_MINI_COLOR_PRESET] = s.radioMiniPresetColor ?: -1
            prefs[Keys.RADIO_MINI_HERO_FONT]   = s.radioMiniHeroFont.name
            prefs[Keys.RADIO_MINI_HERO_IMAGE_SCALE] = s.radioMiniHeroImageScale
            prefs[Keys.RADIO_MINI_SHOW_HERO_LOGO_BG] = s.radioMiniShowHeroLogoBackground
            prefs[Keys.RADIO_MINI_SIZE_OVERRIDES] = gson.toJson(s.radioMiniSizeOverrides)
            prefs[Keys.ONBOARDING_COMPLETED] = s.onboardingCompleted
            prefs[Keys.ONBOARDING_VERSION]   = s.onboardingVersion
            prefs[Keys.SHOW_VITALS]        = s.showVitals
            prefs[Keys.SHOW_TRIP_TRACKER]  = s.showTripTracker
            prefs[Keys.COMPASS_OFFSET]     = s.compassOffset
            prefs[Keys.ALTIMETER_ROLL_OFFSET] = s.altimeterRollOffset
            prefs[Keys.ALTIMETER_PITCH_OFFSET] = s.altimeterPitchOffset
            prefs[Keys.SHOW_SOUNDBOARD]    = s.showSoundboard
            prefs[Keys.SOUNDBOARD_PADS_JSON] = gson.toJson(s.soundboardPads)
            prefs[Keys.VITALS_AS_BARS]     = s.vitalsAsBars
            prefs[Keys.VITALS_ELEMENTS_JSON] = gson.toJson(s.vitalsElements)
            prefs[Keys.OBD_METRICS_JSON]     = gson.toJson(s.obdMetrics)
            prefs[Keys.SPEEDOMETER_DIGITAL_ONLY] = s.speedometerDigitalOnly
            prefs[Keys.SPEEDOMETER_ANIMALS]    = s.speedometerAnimals
            prefs[Keys.GRADIENT_DIRECTION] = s.gradientDirection.name
            prefs[Keys.USE_CUSTOM_BG_COLOR] = s.useCustomBackgroundColor
            prefs[Keys.SHOW_VOLUME]        = s.showVolume
            prefs[Keys.SHOW_QUICK_ACTIONS] = s.showQuickActions
            prefs[Keys.SHOW_APP_SHORTCUTS] = s.showAppShortcuts
            prefs[Keys.APP_WIDGET_PACKAGES_JSON] = gson.toJson(s.appWidgetPackages)
            prefs[Keys.QUICK_ACTION_BUTTONS_JSON] = gson.toJson(s.quickActionButtons)
            prefs[Keys.SELECTED_APP_PACKAGES_JSON] = gson.toJson(s.selectedAppPackages)
            prefs[Keys.TOOLS_APP_PACKAGES_JSON]    = gson.toJson(s.toolsAppPackages)
            prefs[Keys.WEATHER_USE_GPS]         = s.weatherUseGps
            prefs[Keys.WEATHER_CUSTOM_LOCATION] = s.weatherCustomLocation
            prefs[Keys.WEATHER_PROVIDER]        = s.weatherProvider.name
            prefs[Keys.WEATHER_FORECAST_DAYS]   = s.weatherForecastDays
            prefs[Keys.ADVANCED_WEATHER_ICONS]  = s.advancedWeatherIcons
            prefs[Keys.SHOW_WEATHER_FORECAST]   = s.showWeatherForecast
            prefs[Keys.GALLERY_FALLBACK_ENABLED] = s.galleryFallbackEnabled
            prefs[Keys.GALLERY_DIRECTORY_URI]    = s.galleryDirectoryUri
            prefs[Keys.GALLERY_INTERVAL_MS]      = s.galleryIntervalMs
            prefs[Keys.GALLERY_TRANSITION_MS]    = s.galleryTransitionMs
            prefs[Keys.GALLERY_EFFECT]           = s.galleryEffect.name
            prefs[Keys.SHOW_STATUS_ICONS]       = s.showStatusIcons
            prefs[Keys.SHOW_NETWORK_SPEED]      = s.showNetworkSpeed
            prefs[Keys.SHOW_NETWORK_SPEED_INDICATOR] = s.showNetworkSpeedIndicator
            prefs[Keys.APP_SHORTCUT_COUNT]      = s.appShortcutCount
            prefs[Keys.APP_SHORTCUT_ICON_SCALE] = s.appShortcutIconScale
            prefs[Keys.SOUNDBOARD_BUTTON_COUNT] = s.soundboardButtonCount
            prefs[Keys.SHOW_SPECTRUM]           = s.showSpectrum
            prefs[Keys.SHOW_MAP]                = s.showMap
            prefs[Keys.MAP_PROVIDER]            = s.mapProvider.name
            prefs[Keys.MAP_WIDGET_TYPE]         = s.mapWidgetType.name
            prefs[Keys.MAP_SHOW_TRAFFIC]        = s.mapShowTraffic
            prefs[Keys.MAP_CONTROL_SCALE]       = s.mapControlScale.name
            prefs[Keys.TELEGRAM_ENABLED]        = s.telegramEnabled
            prefs[Keys.TELEGRAM_BOT_TOKEN]      = s.telegramBotToken
            prefs[Keys.TELEGRAM_ALLOWED_SENDERS] = s.telegramAllowedSenders
            prefs[Keys.TELEGRAM_LOOKBACK_HOURS] = s.telegramLookbackHours
            prefs[Keys.TELEGRAM_AUTO_DISMISS]   = s.telegramAutoDismiss
            prefs[Keys.TELEGRAM_DISMISS_SECONDS] = s.telegramDismissSeconds
            prefs[Keys.TELEGRAM_READ_RECEIPTS]  = s.telegramReadReceipts
            prefs[Keys.TELEGRAM_QUICK_REPLIES]  = gson.toJson(s.telegramQuickReplies)
            prefs[Keys.TELEGRAM_SHOW_INDICATOR] = s.telegramShowIndicator
            prefs[Keys.TELEGRAM_CMD_GPS]        = s.telegramCommandGps
            prefs[Keys.TELEGRAM_CMD_TRACK]      = s.telegramCommandTrack
            prefs[Keys.TELEGRAM_CMD_CLEAR]      = s.telegramCommandClear
            prefs[Keys.TELEGRAM_CMD_STATUS]     = s.telegramCommandStatus
            prefs[Keys.TELEGRAM_CMD_WARN]       = s.telegramCommandWarn
            prefs[Keys.SPECTRUM_BAR_COUNT]      = s.spectrumBarCount
            prefs[Keys.SPECTRUM_STYLE]          = s.spectrumStyle.name
            prefs[Keys.SPECTRUM_MIRROR]         = s.spectrumMirror
            if (s.spectrumColor != null) prefs[Keys.SPECTRUM_COLOR] = s.spectrumColor else prefs.remove(Keys.SPECTRUM_COLOR)
            prefs[Keys.SPECTRUM_GAIN]           = s.spectrumGain
            prefs[Keys.SPECTRUM_FALLBACK_URI]   = s.spectrumFallbackImageUri
            prefs[Keys.SPECTRUM_ATTACK_MS]      = s.spectrumAttackMs
            prefs[Keys.SPECTRUM_DECAY_MS]       = s.spectrumDecayMs
            prefs[Keys.SPECTRUM_RESPONSE]       = s.spectrumResponse
            prefs[Keys.SPECTRUM_AGC_ENABLED]    = s.spectrumAgcEnabled
            prefs[Keys.SPECTRUM_AGC_TARGET]     = s.spectrumAgcTarget
            prefs[Keys.APP_DRAWER_FILTER]       = s.appDrawerFilter.name
            prefs[Keys.SHOW_OBD]                = s.showObd
            prefs[Keys.OBD_DEVICE_ADDRESS]     = s.obdDeviceAddress
            prefs[Keys.OBD_DEVICE_NAME]        = s.obdDeviceName
            prefs[Keys.PREFERRED_MEDIA_PACKAGE] = s.preferredMediaPackage
            prefs[Keys.LAST_MEDIA_PACKAGE]     = s.lastMediaPackage
            prefs[Keys.AUTO_LAUNCH_MEDIA]      = s.autoLaunchMedia
            prefs[Keys.VOLUME_PROTOCOL]        = s.volumeProtocol
            val htc = s.helpTextColor
            if (htc != null) prefs[Keys.HELP_TEXT_COLOR] = htc else prefs.remove(Keys.HELP_TEXT_COLOR)
            prefs[Keys.DISPLAY_ANIMATION]      = s.displayAnimation
            prefs[Keys.CAR_IMAGE_URI]          = s.carImageUri
            val wca = s.widgetContentAlt
            if (wca != null) prefs[Keys.WIDGET_CONTENT_ALT_JSON] = gson.toJson(wca) else prefs.remove(Keys.WIDGET_CONTENT_ALT_JSON)
            val wca2 = s.widgetContentAlt2
            if (wca2 != null) prefs[Keys.WIDGET_CONTENT_ALT2_JSON] = gson.toJson(wca2) else prefs.remove(Keys.WIDGET_CONTENT_ALT2_JSON)
            val wca3 = s.widgetContentAlt3
            if (wca3 != null) prefs[Keys.WIDGET_CONTENT_ALT3_JSON] = gson.toJson(wca3) else prefs.remove(Keys.WIDGET_CONTENT_ALT3_JSON)
            prefs[Keys.FLOATING_PANEL_ENABLED]   = s.floatingPanelEnabled
            prefs[Keys.FLOATING_PANEL_ACTIONS_JSON] = gson.toJson(s.floatingPanelActions)
            prefs[Keys.FLOATING_PANEL_X]         = s.floatingPanelX
            prefs[Keys.FLOATING_PANEL_Y]         = s.floatingPanelY
            prefs[Keys.FLOATING_PANEL_POS_SET]   = s.floatingPanelPositionSet
            prefs[Keys.SETTINGS_CATEGORY]        = s.settingsCategory
            prefs[Keys.DEBUG_LOG_ENABLED]        = s.debugLogEnabled
            prefs[Keys.SHOW_RADIO_BANDS]         = s.showRadioBands
            prefs[Keys.SHOW_RADIO_POPUP]         = s.showRadioPopup
            prefs[Keys.NOW_PLAYING_LOGO_SCALE]   = s.nowPlayingLogoScale
            prefs[Keys.NOW_PLAYING_LOGO_DIM]     = s.nowPlayingLogoDim
            prefs[Keys.NOW_PLAYING_ART_BLEND]    = s.nowPlayingArtBlend
            prefs[Keys.NOW_PLAYING_NWD_RADIO]    = s.nowPlayingNwdRadio
            prefs[Keys.FLOATING_PANEL_SCALE]     = s.floatingPanelScale
            prefs[Keys.FLOATING_PANEL_OPACITY]   = s.floatingPanelOpacity
            prefs[Keys.FLOATING_PANEL_VERTICAL]  = s.floatingPanelVertical
            prefs[Keys.AUTO_LAUNCH_ENABLED]     = s.autoLaunchEnabled
            prefs[Keys.AUTO_LAUNCH_PACKAGE]     = s.autoLaunchPackage
            prefs[Keys.AUTO_LAUNCH_DELAY_SEC]   = s.autoLaunchDelaySec
            prefs[Keys.GESTURE_TWO_FINGER]      = s.gestureTwoFingerPackage
            prefs[Keys.GESTURE_THREE_FINGER]    = s.gestureThreeFingerPackage
            prefs[Keys.TAP_SOUND_ENABLED]       = s.tapSoundEnabled
            prefs[Keys.TAP_SOUND_TYPE]          = s.tapSoundType.name
            prefs[Keys.OBD_FALLBACK_URI]        = s.obdFallbackImageUri
            prefs[Keys.ACTIVE_PROFILE]          = s.activeProfile
            prefs[Keys.PROFILE_NAMES_JSON]      = gson.toJson(s.profileNames)
            prefs[Keys.PROFILE_AUTO_SWITCH]     = s.profileAutoSwitchEnabled
            prefs[Keys.PROFILE_HOTSPOT_JSON]    = gson.toJson(s.profileHotspotSsids)
            prefs[Keys.PROFILE_LOCKS_JSON]      = gson.toJson(s.profileLocks)
            prefs[Keys.RETRO_THEME_ENABLED]     = s.retroThemeEnabled
    }

    /**
     * Switches the active user profile. The current settings are snapshotted to
     * the old profile's slot, then the target profile's snapshot (or a fresh
     * default when it has never been used) is loaded. Hardware-tied fields
     * (OBD pairing, radio app, volume channel, CarPlay/AA/PiP apps, onboarding)
     * are carried over so every driver shares them.
     */
    suspend fun switchProfile(newProfile: Int) {
        val target = newProfile.coerceIn(0, 3)
        // Do the whole switch inside ONE serialized edit, reading the active slot
        // from the store (not from a stale settingsFlow.first() snapshot) so two
        // overlapping switches can't write the outgoing profile to the wrong slot.
        context.dataStore.edit { prefs ->
            val active = prefs[Keys.ACTIVE_PROFILE]?.coerceIn(0, 3) ?: 0
            if (active == target) return@edit

            val current = readSettings(prefs)
            val currentJson = SettingsBackup.encode(current)

            val targetKey = Keys.PROFILE_SNAPSHOT(target)
            val targetJson = prefs[targetKey]
            val loaded = targetJson?.let { runCatching { SettingsBackup.decode(it) }.getOrNull() }
                ?: defaultProfileAppearance(target)

            val merged = loaded
                .withSharedFieldsFrom(current)
                .copy(activeProfile = target)

            prefs[Keys.PROFILE_SNAPSHOT(active)] = currentJson
            writeSettings(prefs, merged)
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { it.clear() }
    }

    /** JSON snapshot of one profile slot (or null if that slot has never been used). */
    suspend fun exportProfile(slot: Int): String? {
        val s = slot.coerceIn(0, 3)
        val current = settingsFlow.first()
        return if (s == current.activeProfile) {
            SettingsBackup.encode(current)
        } else {
            context.dataStore.data.first()[Keys.PROFILE_SNAPSHOT(s)]
        }
    }

    /**
     * Imports a profile JSON into [slot]. Hardware/shared fields (OBD pairing,
     * radio app, volume channel, CarPlay/AA/PiP apps, onboarding, profile names)
     * are preserved from the current unit — only the driver's dashboard, colors
     * and options are replaced. Returns null on success, or an error message.
     */
    suspend fun importProfile(slot: Int, json: String): String? {
        val s = slot.coerceIn(0, 3)
        if (json.isBlank()) return "Empty file"
        val decoded = runCatching { SettingsBackup.decode(json) }.getOrNull()
            ?: return "Invalid profile file"
        val current = settingsFlow.first()
        val merged = decoded
            .withSharedFieldsFrom(current)
            .copy(activeProfile = current.activeProfile)
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_SNAPSHOT(s)] = SettingsBackup.encode(merged)
            if (s == current.activeProfile) writeSettings(prefs, merged)
        }
        return null
    }

    /**
     * Reads a profile's full settings: the active profile comes from the flat
     * keys, an inactive one from its snapshot (or a fresh default when it has
     * never been used).
     */
    private suspend fun readProfileFor(slot: Int): AppSettings {
        val s = slot.coerceIn(0, 3)
        val current = settingsFlow.first()
        if (s == current.activeProfile) return current
        val json = context.dataStore.data.first()[Keys.PROFILE_SNAPSHOT(s)]
        return json?.let { runCatching { SettingsBackup.decode(it) }.getOrNull() }
            ?: defaultProfileAppearance(s)
    }

    /**
     * Persists a full profile back to its slot. "Active" is decided from the
     * ACTIVE_PROFILE key in the store — never from the `activeProfile` field on
     * [value], because a stored snapshot legitimately carries `activeProfile ==
     * its own slot` and would otherwise be mistaken for the live profile (which
     * clobbered the flat settings and skipped the snapshot — the copy bug).
     */
    private suspend fun persistProfile(slot: Int, value: AppSettings) {
        val s = slot.coerceIn(0, 3)
        context.dataStore.edit { prefs ->
            val active = prefs[Keys.ACTIVE_PROFILE] ?: 0
            val normalized = value.copy(activeProfile = s)
            if (s == active) {
                writeSettings(prefs, normalized)
            } else {
                prefs[Keys.PROFILE_SNAPSHOT(s)] = SettingsBackup.encode(normalized)
            }
        }
    }

    /**
     * Copies ONE screen (widget placement + properties + inner content) from one
     * profile to another, replacing only the target screen. Everything else in
     * both profiles is left untouched, and the source is never modified.
     */
    suspend fun copyScreen(fromProfile: Int, fromPage: Int, toProfile: Int, toPage: Int) {
        val fp = fromProfile.coerceIn(0, 3)
        val tp = toProfile.coerceIn(0, 3)
        val fPage = fromPage.coerceIn(0, 3)
        val tPage = toPage.coerceIn(0, 3)
        if (fp == tp && fPage == tPage) return

        val src = readProfileFor(fp)
        val dst = readProfileFor(tp)
        val snap = src.screenSnapshot(fPage)
        val merged = dst.withScreenSnapshot(tPage, snap, enableWidgets = true)
        persistProfile(tp, merged)
    }

    /**
     * Copies all four screens from one profile to another, replacing the target
     * profile's screens while leaving every other target setting (colors, names,
     * gestures, sounds …) intact.
     */
    suspend fun copyAllScreens(fromProfile: Int, toProfile: Int) {
        val fp = fromProfile.coerceIn(0, 3)
        val tp = toProfile.coerceIn(0, 3)
        if (fp == tp) return

        val src = readProfileFor(fp)
        val dst = readProfileFor(tp)
        var merged = dst
        for (p in 0..3) merged = merged.withScreenSnapshot(p, src.screenSnapshot(p), enableWidgets = true)
        persistProfile(tp, merged)
    }
}
