<div align="center">
  <img width="256" height="256" alt="logoo" src="https://github.com/user-attachments/assets/4c5c4ddb-836d-4c59-8325-76b8c8d78bb3" />
  <h1>Open Launcher Custom </h1><h3> (Fork) </h3>
  <p><strong>A customized version of the open-source, offline-first Android launcher built specifically for aftermarket car head units.</strong></p>

  [![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](https://opensource.org/licenses/MIT)

</div>

---
### Why this fork exists

Android head units are quite different from each other, and there are many models on the market. On top of that, every driver prefers different information and layouts. Although the original OpenLauncher is an amazing base and implementation, I found that it didn't quite fit my specific needs.

Having a stable open-source project like OpenLauncher provides a great foundation to develop further and add features that are useful for me, and potentially for others as well. Features like volume control, auto-launching apps, auto-switching widgets, and color/style customization can be essential for users.

> **Note:** While development is faster with AI tools, testing on an actual physical unit is still required, and nothing can guarantee 100% compatibility across every head unit model. Real-world testing is essential, and tweaking may be needed to fit specific devices. For this reason, built-in calibration tools and system information extraction utilities have been added to help with setup and troubleshooting.

---


> [!TIP]
> **Documentation:** Looking for full setup instructions, widget breakdowns, gesture shortcuts, or driver profile configuration? Check out the **[Complete User Guide & Reference (USER_GUIDE.md)](USER_GUIDE.md)**.

---

> [!WARNING]
> **Work in Progress:** This customized fork is actively under development. While tested on specific hardware, it needs to be thoroughly verified across different Android head units, screen resolutions, and MCU architectures. There is no guarantee for app suitability and compatibility for any head unit.

---

<table>
  <tr>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/dashboard1.png" alt="Dashboard 1" width="100%" />
      <br /><sub><b>Dashboard 1</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/dashboard2.png" alt="Dashboard 2" width="100%" />
      <br /><sub><b>Dashboard 2</b></sub>
    </td>
  </tr>
    <tr>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/dashboard3.png" alt="Dashboard 3" width="100%" />
      <br /><sub><b>Dashboard 3</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/dashboard4.png" alt="Dashboard 4" width="100%" />
      <br /><sub><b>Dashboard 4</b></sub>
    </td>
  </tr>
  
  <tr>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/dashboard5.png" alt="Dashboard 5" width="100%" />
      <br /><sub><b>Dashboard 5</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/app_drawer.png" alt="App Drawer" width="100%" />
      <br /><sub><b>App Drawer</b></sub>
    </td>
  </tr>

  <tr>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/system_status.png" alt="System Status" width="100%" />
      <br /><sub><b>System Status</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="https://raw.githubusercontent.com/limbo666/openlauncher_custom/main/Screenshots/widget_settings.png" alt="Widget Settings" width="100%" />
      <br /><sub><b>Widget Settings</b></sub>
    </td>
  </tr>

  
</table>


## Credits & Acknowledgements

This project is built upon the wonderful work of the open-source community:

- **David ([@dw2lam](https://github.com/dw2lam))**: Huge thanks to David for creating the original [Open Launcher](https://github.com/dw2lam/openlauncher). The core launcher architecture, lightweight design, and car-centric foundation originate from his work.  
  **Please consider supporting David for his original work:** [Donate via PayPal](https://paypal.me/dw2lam)
  This specific compilation borrowed and copied ideas from other forks that worth a look as well:
- **itsTwistys ([@itsTwistys](https://github.com/itsTwistys))**
- **ojciechCzeronko ([@ojciechCzeronko](https://github.com/WojciechCzeronko/retrolauncher))**
- **pphan93 ([@pphan93](https://github.com/pphan93/openlauncher))**
- **thenewzealander ([@thenewzealander](https://github.com/thenewzealander/headunit-launcher/))**
  
Kudos to all the above mentioned developers for their work

---

## Key Features & Enhancements in This Fork

### Multiple driver profiles
  - Each driver can set layout, widgets, functions, shortcuts, colors etc. and switch to their own preferences with just two taps from the home screen.
  - **Distinct default appearances per profile**: on a fresh install each profile slot boots with its own accent color, font and light/dark mode, so switching profiles gives an immediate visible change.
  - Auto profile switching is available by hotspot name detection. The app can switch to a specific profile when the connected Wi-Fi matches a specific name. 
---
### 2×2 Dashboard Grid (4 pages) & Driving State Auto-Switching
- **Four independent home pages in a 2×2 grid**: swipe left/right to move within a row (1↔2, 3↔4), up/down to move within a column (1↔3, 2↔4) — no diagonal jumps. Each page has its own widget layout **and** its own per-page widget settings (clock style, app shortcuts + icon count/size, vitals, OBD metrics, soundboard, spectrum, weather forecast, etc.).
- **Smart Driving Mode Auto-Switch** (column-based):
  - Automatically switches to the "Driving" column (right pages 2 & 4) when vehicle GPS speed exceeds a configured threshold (e.g. 8 km/h).
  - Automatically reverts to the "Parked" column (left pages 1 & 3) when the vehicle has been stopped for a set idle duration (e.g. 10 seconds), preserving the current row.
- The last-used page is remembered and restored on launch.
---
### Multi finger gestures
  - Two key tap and three key tap can assigned to specific app launching.
---
### Sound feedback
  - Selectable sound feedback is availble for better feedback during driving.
---
### Settings grouping and search
  - Settings are splitted to categories for easy navigation and search function for settings is also available.
  - Native Android settings call button available to access system settings.

---
### App auto launch
  - Launcher can auto start an app on its start-up with selectable delay time.

### Vehicle Integration & Telemetry
- **OBD-II Bluetooth Telemetry Widget (`ObdWidget`)**:
  - Direct connection to ELM327 Bluetooth OBD-II adapters without needing external companion apps.
  - Live vehicle gauges: Engine RPM (`010C`), Speed (`010D`), Coolant Temperature (`0105`), Throttle Position (`0111`), Calculated Engine Load (`0104`), Fuel Level (`012F`), Intake Air Temperature (`010F`), and Battery Voltage (`ATRV`).
  - Redesigned automotive-styled adapter picker dialog with one-click access to system pairing.
  - Robust parser filtering out echoes, prompts, and noisy multi-ECU replies.
- **Car Display Animation & Avatar (`CarAnimation`)**:
  - Set a custom car PNG image on your dashboard.
  - **Drive-by Overlay**: Smooth, full-screen animation where your vehicle drives across the dashboard upon movement detection.

---

### Audio Spectrum Visualizer & Sound Analyzer
- **Real-Time Equalizer Spectrum Widget (`SpectrumWidget`)**:
  - Audio spectrum analyzer with animated dancing bars reacting to playing media.
  - **Automatic Gain Control (AGC)**: a slow-moving reference peak keeps the bars responsive across quiet and loud sources, with an on/off toggle and a target-level slider.
  - Dual analysis engine via **`SoundVisualizerManager`**:
    - **Native Visualizer Engine**: Attaches directly to active media session IDs or global mix via Android AudioFX for true Fast Fourier Transform (FFT) frequency bands.
  - Visual customization: configurable bar count (8 to 64 bars), style (bars/rounded/dots), mirroring, per-page sensitivity gain, response/peak-low contrast, custom color, and a zoom-fill fallback image for when there's no audio signal.

---

### Floating Action Panel & Universal Controls
- **System-Wide Floating Assistive Panel (`FloatingPanelService`)**:
  - Overlay floating bubble or dockable bar that stays accessible across any third-party app (navigation, music, OBD apps).
  - Quick hardware actions at your fingertips:
    - Volume Up, Volume Down, and 1-tap Mute toggle.
    - Direct Home shortcut.
    - System Back navigation via Accessibility service (`GlobalActionService`).
    - App Library drawer overlay.
    - Day/Night theme switch.
    - Screen Blackout mode for dark nighttime driving.
  - Draggable, dockable edge snapping with auto-collapsing handle and opacity controls.

---

### Advanced Head Unit Volume Protocols & Calibration
Many Android car head units do not use standard Android audio streams for the physical volume dial. This fork introduces deep head-unit audio integration:
- **Multiple Built-in Volume Protocols**:
  - Standard Android (`STREAM_MUSIC`) — for emulators, phones, and Qualcomm/Snapdragon units.
  - Microntek / MTC (`com.microntek.volumechange`) — for Rockchip PX3, PX5, PX6 units.
  - Junsun / Forfan (`forfan.intent.action.VOLUMESET`).
  - FYT / Joying / SYU (`com.syu.volumechange`).
  - HCT (`com.hct.volumechange`).
  - Rockchip Audio HAL (`av_volume`, `amp_volume`, `mcu_volume`).
- **Hardware Volume Knob Sniffer (`HeadUnitInspector`)**:
  - Non-root, non-ADB diagnostic tool. Watches `Settings.System`/`Settings.Global` changes and system broadcast intents in real time when you turn the physical volume knob to discover your unit's volume protocol.
- **Volume Calibration Wizard (`VolumeCalibrationScreen`)**:
  - Step-by-step interactive test wizard with audio test tones to test each protocol and lock in the right one for your vehicle.

---

### Head-Unit Radio Integration & Station Alerts
- **Hardware & MediaSession Radio Deck**:
  - Full support for head-unit vendor radio apps and MCU tuner broadcasts.
  - Frequency dial, AM/FM band switching, station presets, and steering-wheel seek controls.
- **Station Change Popup (`RadioChangePopup`)**:
  - Unobtrusive floating banner that pops up on frequency/station changes and auto-dismisses after a few seconds.

---

### Network & System Performance
- **Live Network Speed Widget (`NetworkSpeedWidget`)**:
  - Compact real-time speedometer tile tracking instantaneous download and upload transfer rates (`NetworkSpeedManager`).
  - Formats traffic dynamically (KB/s, MB/s) with visual arrows and network connectivity indicators (Wi-Fi, Cellular, Ethernet).


---

### Reworked & New Widgets
- **Expanded Grid (6×4)**: More flexible widget sizing and layout options.
- **Volume Widget (`VolumeWidget`)**: Dedicated tile with quick slider, step controls, mute toggle, and protocol status.
- **Quick Actions Widget (`QuickActionsWidget`)**: 1-tap toggles for Bluetooth, Wi-Fi, Screen Blackout (for night driving), Mute, and Launcher Settings.
- **App Shortcuts Widget (`AppShortcutsWidget`)**: Customizable launcher tile holding 1 to 4 apps with selectable vector icons.
- **Dynamic Weather Widget (`WeatherWidget`)**:
  - High-quality animated weather icons (Meteocons Lottie and SVG vector assets); the Lottie animation pauses when the app isn't visible to save CPU.
  - Dual weather providers: **Open-Meteo** and **wttr.in**.
  - Multi-day forecasts (up to 7 days), with a per-page "Hide/Show forecast" toggle.
  - GPS-based weather with configurable fallback location (e.g., city name).
  - **Offline fallback gallery**: when offline, the widget can show a slideshow of images from a user-selected folder (configurable transition effect, duration, and time per image) instead of the plain offline placeholder.
- **Custom Soundboard Widget (`SoundboardWidget`)**:
  - Up to 9 configurable audio pads.
  - Preloaded fun audio clips (What's Up Doc, Arnold "I'll be back", A Few Moments Later, Greek Stamata, Cat meow, Horn, Rooster, Boing, Chime) with support for custom audio URIs.
- **Telemetry, Speedometer & Altimeter**: Digital-only options, compass offset calibration, and pitch/roll level calibration. The speedometer offers three display modes — analog dial, digital, and a fun **"Animals" mode** that shows an animal for the current speed range (tree → tortoise → … → peregrine falcon) with a small numeric readout.

---

### Navigation-Ready Map Widget
- A live position map with two selectable tile providers (Google tiles or free OpenStreetMap tiles with an offline cache and an OFFLINE badge).
- **Place search and driving directions** built on free, open services (OpenStreetMap) — no per-request billing.
- Map-type / traffic overlays, zoom + recenter controls, and a configurable **control-size** scale (Normal or 30% larger) for easy tapping on head units.

---

### Remote "Driver Inbox" (Telegram)
- Receive and acknowledge messages on the head unit via a Telegram bot — no phone number or server of your own required.
- Pinned alerts (WARN) and auto-dismissing banners with quick replies and read receipts.
- Command replies: `GPS`, `TRACK`, `CLEAR`, `STATUS`, `WARN` — with location/speed/battery/status answers and tappable map links.

---

### Settings Navigation Aids
- Color-coded section edges and a sticky "current section" banner while scrolling, so you always know where you are in Settings at a glance.
- A ✕ clear button on the Settings search field for quick term clearing on car keyboards.

---

### Diagnostics, Safety & Backup Tools
- **Full Diagnostics Screen (`DiagnosticsScreen`)**: Real-time display of GPS coordinates, altitude, bearing, accuracy, sensors, active media playback sessions, network status, OBD connection status, and head unit hardware/firmware details.
- **Settings Backup & Restore (`SettingsBackup`)**: Versioned JSON export and import for all launcher preferences, coordinates, and widget layouts.
- **SAF Safe Export (`SafeExport`)**: Dual-write verification with internal fallback to prevent 0-byte corrupt exports on unstable head-unit storage providers.
- **Enhanced App Library (`AppLibraryScreen`)**: Filter applications by categories (User, System, Tools, Selected), memory of last selected tab, and direct app uninstall capability.

---

### Personalization & Visual Styling
- **Expanded Fonts**: Includes 20 typography choices (JetBrains Mono, Source Code Pro, Cal Sans, Fugaz One, Geom, Noto Sans Display, Roboto, DSEG14, IBM VGA, Commissioner, Didact, Fira, Handjet, Neohellenic, Play, Playpen, Sansation, Tektur, Ubuntu, and System default).
- **Flexible Theming**: Dark, Light, Custom, Auto (day/night based on sunrise/sunset or light sensor), and System modes.
- **Per-Tile Widget Colors**: Each widget can follow the active theme, use default styling, or use a custom background color and transparency.
- **Widget Title Toggle**: Option to toggle widget title headers on or off for a cleaner minimalist appearance.
- **Background Gradients**: Support for Top-to-Bottom, Left-to-Right, Diagonal, and Radial gradients with customizable endpoint colors.
- **Status Indicators Toggle**: Option to hide top-right Bluetooth and Wi-Fi icons if your head unit already displays them in a system status bar.
- **Wallpaper Dimming**: Adjustable dim slider for improved widget legibility over wallpapers.

---

### Build & Release Packaging
- **Automatic APK Artifact Naming**:
  - Custom Gradle build task (`RenameApk`) automatically packages and versions the output APK into `app/build/dist/OpenLauncher_Custom-v<versionName>.apk`.

---

## Repository layout

- `app/`, `launcher-module/`, `gradle/` — the buildable project.
- `README.md`, `USER_GUIDE.md`, `AI_DEVELOPMENT_GUIDE.md` — documentation.
- `SIDEWORK/` — **git-ignored** side work, kept out of the build tree: diagnostics and
  screenshots, old session logs, vendor reference dumps (`RADIO/`), sound/font source
  drops (`SFX/`, `new fonts/`), restore points, and onboarding/assessment notes.

---

## Building & Installing

### Prerequisites
- Android Studio Ladybug | 2024.2.1 or newer (or command line Gradle)
- Android SDK 36 (minSdk 21, targetSdk 34)
- JDK 17

### Build via Command Line
```bash
# Clone the repository
git clone https://github.com/limbo666/openlauncher_custom.git
cd openlauncher_custom

# Build debug APK
./gradlew assembleDebug

# Build signed release APK
./gradlew assembleRelease
```


---

## Support Original Creators

Please remember to support David for the original project that made this possible:
- **Original Repository:** [https://github.com/dw2lam/openlauncher](https://github.com/dw2lam/openlauncher)
- **Donate to David:** [https://paypal.me/dw2lam](https://paypal.me/dw2lam)
