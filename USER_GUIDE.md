# OpenLauncher Custom — User Guide & Reference

**Version covered: 0.9.258 (versionCode 258)**

A launcher built for Android car head units (PX30 "NaviRadio" rigs, FYT/Microntek and similar). It replaces the stock launcher with a fully customisable dashboard: widgets on a grid, live GPS/telemetry, media control, hardware-radio mirroring, OBD2 telemetry, an audio spectrum, per-driver profiles, and a floating quick-controls panel — designed to be operated with one finger while driving.

---

## 1. First run

When the launcher starts for the first time a 5-step wizard walks you through:

1. **Introduction** — tap the ✕ (top-right) at any time to exit the wizard; you can bring it back from Settings → Maintenance → Run Setup Wizard.
2. **Location Services** — needed for the GPS speedometer, compass, altimeter, weather and trip meter.
3. **Media Integration** — notification access so the Now Playing widget can read and control music.
4. **Audio & System** — microphone (spectrum visualizer), usage access (floating panel auto-hide), **draw-over-apps** (floating panel above other apps), **accessibility** (floating BACK key), **Bluetooth** (OBD2) — each with a live granted/missing status.
5. **Ready to Go** — optionally set OpenLauncher as the default Home app.

Every permission can be granted or re-checked later in **Settings → Permissions**. You can re-run the wizard anytime from **Settings → Maintenance → Run Setup Wizard**.

---

## 2. The home screen

- **Header** — edit (✏️) button enters *edit mode*; the vehicle name is tappable and opens the **driver profile picker** (see §7). The title itself is smart: it shows the **active driver's name**, unless the car has been renamed from the default "MY CAR" (Settings → Vehicle & OBD → Vehicle Name), in which case it shows the car name. Right after a profile switch, the driver name flashes for 5 seconds before this rule kicks in.
- **Four pages (2×2 grid)** — swipe left/right to move within a row (1↔2, 3↔4), up/down to move within a column (1↔3, 2↔4); no diagonal jumps. Tap the 2×2 page-dot grid to jump directly. The last-used page is remembered and restored on launch. Each page has its own widget layout **and** its own per-page widget settings (shortcuts, clock style, spectrum, weather forecast, etc.).
- **Sidebar (menu bar)** — can be on the left, right or bottom (Settings → Display → Sidebar). Contains:
  - **Shortcut slots** — tap to launch the assigned app; **long-press** for the action sheet (Open app / Change app / Customize icon / Remove); **drag** to reorder; an empty slot opens the unified app picker on tap. A slot can also be a **Screen jump** (A/B/C/D) instead of an app — and a Screen-jump slot gets one extra row in its action sheet: **RADIO AUDIO ON**. Turn it on and that single button both switches to the screen **and** asks the head unit to bring the radio's sound in, so parking on the radio page with sound takes one tap instead of three. It is a request, never a toggle — pressing it repeatedly can never silence the radio. It's only offered on Screen-jump slots.
  - **Nav buttons** — Apps, Settings, Home.
- **Edit mode** (✏️ icon):
  - **Drag** widgets to move them, drag the bottom-right corner to resize.
  - **+** opens the widget library (add/remove widgets).
  - **Palette** (appears next to Done/+ while editing) opens the glass-tint dialog for **all active widgets at once** — pick a preset tint or "Follow theme" / "Default (smoke)".
  - **Long-press** a widget for its context menu: background color/mode, per-widget configuration, remove, etc.
- **Two-finger tap** and **three-finger tap** on the home screen can launch any app (Settings → Launcher → Gestures).
- **Tap sound** — every real control (buttons, switches, chips, widget controls) plays a short tick/beep if enabled (Settings → Launcher → Sound on Tap).

### Widgets

| Widget | What it shows |
|---|---|
| Clock | Digital or analog clock |
| Weather | Current conditions + multi-day forecast (wttr.in or Open-Meteo); optional offline **fallback gallery** (image slideshow from a folder) |
| Now Playing | Track/artist, album art background, play/pause/next/prev, radio deck |
| Telemetry (Compass) | Compass rose, heading, GPS status |
| Volume | Volume up / down / mute |
| Quick Actions | Toggles: Bluetooth, Wi-Fi, blackout, mute, system settings, day/night |
| Altimeter | Roll, pitch & altitude (with zero calibration) |
| Speedometer | GPS speed — three modes via long-press: **Dial track** (analog gauge), **Digital only** (big number), **Animals** (animal for your speed range from the sprite sheet — tree at 0, tortoise → peregrine falcon up to 141+ km/h — with a small speed readout at the bottom) |
| Vitals | Head-unit health (CPU/RAM/temp etc.), configurable elements |
| Trip Tracker | Trip distance, drive/idle time, average speed + 0–100 accel test (see §8) |
| Soundboard | Custom sound pads |
| App Shortcuts | Quick app launch pad (1–4 shortcuts; count, apps and icon size are per-page) |
| OBD2 | Live engine & sensor telemetry from a Bluetooth ELM327 adapter |
| Network Speed | Upload/download speed |
| Spectrum | Live audio spectrum visualizer (with Automatic Gain Control for stable levels) |
| Map | Live map with position — Google or OSM tiles (see Maps settings). Chips: map type + traffic (Google) or OSM badge; **SEARCH** chip (online only) finds places and can navigate; zoom buttons + recenter; drag to browse (recenter resumes follow). An **OFFLINE** badge appears when there is no internet — the widget then serves cached OSM tiles only |
| Radio | **NWD head-unit tuner control** — FM only (AM shows a "Return to FM" state). Live frequency + RDS (station name, PTY, radio text), stereo dot, DX/LOC seek chip, audio-routing chip (audio is always user-controlled — see "The AUDIO chip" below), seek/step buttons, drag-to-tune bar and your own preset strip (long-press a preset to save the live station; images come from a folder you pick in Radio Settings). Only appears on NWD/Qualcomm units and only while **Settings → Launcher → Head-Unit Radio (NWD)** is enabled |

Widgets can be added on **each page independently** (the same widget can exist on both pages with different content — see Widget Content below).

---

## 3. App Library

Open via the sidebar **Apps** button.

- **Search** by app name.
- **Filter chips**: `Selected` · `Tools` · `Installed` · `System` · `All`.
- **Tap** an app to launch it.
- **Long-press** an app for the management dialog:
  - ⭐ **Star** — mark as "Selected" (pinned to the Selected filter)
  - 🛠️ **Tool** — mark as a diagnostic tool (Tools filter)
  - **Uninstall**
- The app library is also used full-screen as the picker for CarPlay / Android Auto / PiP / radio app assignments.

### The unified app picker

Every "choose an app" action in the launcher — sidebar shortcuts, app-shortcut widget slots, floating-panel buttons, radio app, gestures, auto-launch — uses the **same dialog**:

- search by app name *or* package,
- the same `Selected / Tools / Installed / System / All` filters,
- an icon grid with the currently assigned app highlighted,
- a red **CLEAR** button (labelled `AUTO-DETECT` in the radio-app picker) to remove the assignment.

---

## 4. Settings reference

Settings are organised in 6 categories (top of the screen): **All · Display · Dashboard · Widgets · Vehicle & OBD · Launcher**. There is also a **search field** — type a keyword to filter sections.

Each subcategory (section) has its **own colour** shown as a left-edge bar, and while you scroll a small **sticky banner** at the top-left shows the current section's name with the same colour dot — so you always know where you are without reading the small headers.

### Display

| Section | Options |
|---|---|
| **Appearance** | Display Mode (Light / Dark / Custom / Auto / follow system), Accent Color (6 presets + picker), custom Background color, Font Color, Help Text Color, **Gradient** background + direction, **Wallpaper** (image + dim; picking a new image also turns the video wallpaper off, and REMOVE WALLPAPER clears both), **Video Wallpaper** (looping muted video — H.264 MP4 recommended, pauses when the launcher is hidden, picker opens in Downloads with all file categories), **Particle Effect** (snow / rain / stars + amount), Status Bar Indicators (BT/Wi-Fi/data), Network Speed Indicator |
| **Typography** | Font (opens a grid of live preview cards — each renders its name and "Free by Limbo666" in its own face; System, JetBrains Mono, Source Code Pro, Cal Sans, Fugaz One, Geom, Noto Sans Display, Roboto, DSEG14 LCD, IBM VGA 9x16, Commissioner, Didact Gothic, Fira Sans, Handjet, GFS Neohellenic, Play, Playpen Sans, Sansation, Tektur, Ubuntu), Bold Font, Text Scale, UI Scale |
| **Tiles** | Tile color for dark/light mode, tile transparency |
| **Sidebar** | Sidebar Position (Left/Right/Bottom), Menubar Width, Menubar Icon Size, Shortcuts Side (which edge the shortcut slots sit on), shortcut slots (assign an app per slot), **Add Slot** |

### Dashboard

| Section | Options |
|---|---|
| **Home Pages** | **Auto-Switch Pages** by driving state (column-based: right = driving pages 2 & 4, left = parked 1 & 3, row preserved), Driving Column (LEFT/RIGHT), Switch Speed (km/h), Idle Time |
| **Display Animation** | Car image beside the vehicle name — drives across when moving, rests when stopped; choose your own car image |

### Widgets

> **Widget settings live in each widget's long-press context menu** — the old per-widget Settings sections (Weather / Map / Spectrum / Now Playing / Widget Content) were removed. Long-press a widget to open its menu: Weather (provider, GPS/custom location, forecast days, hide-forecast, icons, **fallback gallery**), Map (provider, map type, traffic, control size), Spectrum (bars, style, mirror, color, gain, AGC, rise/fall/contrast, fallback image), Now Playing (radio app, artwork size/dim, edge blend), App Shortcuts (count, icon size), Soundboard, OBD (adapter, metrics, fallback image), etc.

### Vehicle & OBD

| Section | Options |
|---|---|
| **Vehicle & OBD** | Vehicle Name (tappable on home = profile picker), Unit System (metric/imperial), **OBD2 Bluetooth Adapter** (pair an ELM327), OBD fallback image |
| **GPS & Calibration** | Reset A-GPS data, Magnetometer Sweep (parking-lot calibration), Compass Heading Offset (−180°…+180°) |

### Launcher

| Section | Options |
|---|---|
| **Profiles** | Active profile (4 buttons), Rename Profile, **Auto-Switch by Wi-Fi** (see §7); each profile boots with its own default appearance (accent/font/light-dark) |
| **Sound on Tap** | Enable + sound type (tick / beep) |
| **Gestures** | Two-Finger Tap → app, Three-Finger Tap → app (hidden by default — tap the **Sound on Tap** header 5× to reveal) |
| **Telegram Messages** | **Driver Inbox** — remote messages from a Telegram bot (see §9a): token, allowed senders, look-back window, auto-dismiss, read receipts, quick replies, command toggles, header indicator, test + log |
| **Startup** | Auto-Launch App + delay (1–30 s) |
| **Recovery** | Restart Launcher |
| **Backup & Restore** | Export settings to JSON file, Restore from JSON |
| **Permissions** | Status + shortcuts for: Default Launcher, Notification Access, Location, Draw Over Other Apps, Microphone, Usage Access, Accessibility (Back key), **Modify System Settings** (volume) |
| **Maintenance** | **System Status** (diagnostics screen incl. a full volume/audio report), **Log Collector** (opt-in), **Export Debug Log**, **Volume Calibration**, Re-run Setup Wizard |
| **About** | Link to the fork (GitHub) |

---

## 5. Media, radio & OBD

- **Now Playing** mirrors the active Android media session (Spotify, Radio apps, local players…) with playback controls and album-art background. Tap the track title to open the source app. When the **embedded NWD tuner** is running, the RADIO tab drives that tuner directly (a **●** on the RADIO chip means the tuner currently owns the audio).
- **Radio deck**: if your unit exposes a hardware radio (auto-detected, e.g. szchoiceway/Microntek MCU), the deck mirrors FM/AM — band chips, seek, presets, frequency display. A "station change" glass popup can be enabled from the Now Playing widget's long-press menu. Otherwise you can assign a radio app, or leave it on AUTO-DETECT.
- **OBD2**: pair an ELM327 Bluetooth adapter (Vehicle & OBD → OBD2 Bluetooth Adapter) to get live engine sensors in the OBD widget.

### The AUDIO chip (radio audio routing) — and the two different "mutes"

There are **two** things on screen that look like a mute, and they do completely different jobs:

| Control | Where | What it actually does |
|---|---|---|
| **AUDIO ON / AUDIO OFF** chip | RADIO widget strip, RADIO MINI, Now Playing → RADIO tab | Tells the head unit's radio chip whether its sound is allowed through to the speakers (the MCU "audio source"). It is **not** a volume control — it does not change the volume level. |
| **MUTE / MUTED** key | VOLUME widget, Quick Actions, floating panel | Ordinary volume mute: silences the current audio at the current volume and restores it on the next tap. |

The AUDIO chip **always shows the current state, never the action**:

- **AUDIO ON** (bright) — the unit is feeding radio sound to the speakers right now.
- **AUDIO OFF** (dim) — the radio is tuned but its sound is not being routed.

**Tap** = toggle it. Tapping a bright AUDIO ON hands the audio source back (radio goes quiet, e.g. to let another app play); tapping a dim AUDIO OFF requests it back.

**Long-press** = force a fresh "bring the radio audio in" request, *even if the chip already says AUDIO ON*. Use this when the tuner is playing but you hear nothing, or when the unit is slow to switch audio by itself: one long press re-sends the request immediately instead of waiting for the head unit to route audio on its own. On the emulator/simulated tuner the chip updates after ~0.9 s because the app re-reads the unit's real source state, so a press can take a moment to show up.

---

## 6. Floating quick-controls panel

Enable in **Dashboard → Floating Panel → Floating Quick Controls**.

- A draggable overlay panel that floats **above other apps** (Home / Back / Volume / Mute / Screen blackout / Day-Night / any app).
- **Drag the handle** to move it; the position is remembered.
- **Tap a button row** (Settings → Floating Panel → Buttons) to change its action — up to 4 buttons, the "Launch App" action uses the unified app picker.
- Options: Panel Size, Panel Opacity, Vertical Layout.
- The panel **auto-hides** while the launcher is visible and over sensitive apps (needs Usage Access).

---

## 7. Driver profiles

Four independent profiles (DRIVER 1–4, renameable). Each keeps its **own** widgets, colors, layout, gestures, sounds, pages and all settings.

**Shared across profiles** (hardware-level, not per-driver): OBD pairing, radio app, volume channel, CarPlay/AA/PiP apps, profile names, Wi-Fi auto-switch rules, retro theme.

Ways to switch:
- **Home header**: tap the vehicle name → picker dialog.
- **Settings → Launcher → Profiles**: tap a profile button.
- **Automatically by Wi-Fi**: enable *Auto-Switch by Wi-Fi* and type your phone hotspot's name (SSID) into your profile's field. When the unit connects to that Wi-Fi, your profile activates automatically. (Requires Location permission — Android redacts the SSID without it.)

**Export / Import a profile** (Settings → Launcher → Profiles): pick a **slot**, then *Export Profile* writes that driver's layout/colors/options to a JSON file; *Import Profile* overwrites the chosen slot from a file. This is how you build a profile on an emulator and bring it onto the head unit — hardware/shared settings (OBD, radio, volume, CarPlay/AA/PiP, names) are **never** overwritten by an import.

---

## 8. Trip Tracker & 0–100 accel test

The trip widget is a manual session meter (does **not** survive launcher restarts):

- **OPR** — start/stop the trip (counts only above ~1.8 km/h; idle time counts below that).
- **RST** — reset distance / drive time / idle time / average speed.
- **EXT** — switch to the **0–100 accel test** (0–60 in imperial): arms automatically when the vehicle moves, times the run to 100 km/h, keeps the best record.
- **SET** — reserved.
- Hidden toy: in accel mode while READY, **tap the speed readout** to run a simulated acceleration.

---

## 9. Diagnostics, calibration & recovery

- **System Status** (Settings → Maintenance): live permissions, sensors, network, screen info — with a **Save Status Report** export.
- **Volume Calibration**: test or select the head unit’s volume protocol, including the G5 factory volume service. Open **Volume Probe** on this screen to compare readings before and after a command. **Knob Sniffer** logs Settings keys and broadcasts as you use the physical knob.
- **Restart Launcher** (Settings → Launcher → Recovery) — last line of defence for runtime issues.
- **Backup & Restore** — export/import the complete configuration as JSON.

---

## 9a. Driver Inbox (Telegram remote messages)

Receive messages on the head unit from a **Telegram bot** — no phone number, no Telegram app, no server of your own.

**One-time setup:** create a bot with **@BotFather** (one message), then on the unit go to *Settings → Launcher → Telegram Messages → Driver Inbox*, paste the **bot token**, add your **Telegram user ID** under *Allowed Senders*, and flip *Master Switch* on. Anyone on the allow-list just opens a normal chat with the bot and types.

- **Normal messages** pop up as a top banner for the *Dismiss After* time (default 15 s), with **quick replies** and a ✕. Messages are **queued** — each one is shown and acknowledged ("✅ Read") in order, with a "+N" badge when more are waiting. Dismissal sends a **"✅ Read"** receipt back to the sender.
- **Commands** (case-insensitive): `GPS` → location + Maps link · `TRACK 5` → position/speed/heading every minute for 5 minutes, each with a Maps link · `CLEAR` → clears pinned messages + stops tracking · `STATUS` → speed, GPS, profile, battery, uptime, network path (Wi-Fi/mobile) and allowed senders · `WARN <text>` → a pinned alert that cannot be dismissed for 30 s · `?` / `help` → lists the available commands.
- **Priority markers** — add `$1`, `$2` or `$3` to any message: it's trimmed from the shown text and plays one of three escalating alert sounds on the unit.
- **Look-back window** ignores messages older than the selected age (1–12 h) so stale backlog doesn't flood the screen after being offline.
- A small **header dot** shows while the bot is connected (independent toggle).
- Security: the bot **only answers allowed senders** (numeric IDs, `@usernames`, or `@all` for anyone — `@all` is insecure); the token never leaves the device.

---

## 10. Hidden easter eggs

- **Speed-tinted vehicle name** — the name in the header changes color with speed (green ≥ 50, orange ≥ 100, red ≥ 120 km/h).
- **Speedometer test boost** — **triple-tap** the speedometer widget: it adds **+10 km/h** to the indicated speed, **holds for 500 ms** so you can read it, then falls back at **20 km/h per second**. Works in all three speedometer modes (dial, digital, animals) to test the display while stationary.
- **Retro 80s LCD theme** — long-press the version line at the bottom of Settings (*"v0.9.87 • Original by David Lam…"*) to toggle a phosphor-green CRT theme: scanlines, flicker, IBM VGA font, DSEG14 digits. Long-press again to return to normal.
- **Trip accel simulation** — tap the speed readout in the 0–100 mode (see §8).

---

## 11. Troubleshooting quick reference

| Symptom | Likely fix |
|---|---|
| No speed/GPS data | Grant Location access; run the setup wizard again |
| Now Playing empty | Grant Notification Access (Settings → Permissions) |
| Floating panel won't show over apps | Grant "Draw over other apps" |
| Panel never appears / stays hidden | Check panel toggle + Usage Access; it hides over sensitive apps by design |
| Spectrum stays idle | Grant Microphone (RECORD_AUDIO); start playing audio; enable the widget |
| Auto-switch profile never fires | Grant Location (SSID is redacted without it); check the SSID spelling |
| Volume controls do nothing | Run Volume Calibration to find the right MCU channel |
| Album art looks soft | Normal — the source app decides the resolution; the launcher already prefers full-res art URIs and renders with high-quality filtering |
| Something feels broken | Restart Launcher (Settings → Launcher → Recovery), then Export Debug Log if it persists |

---

## 12. Map search & navigation (free, online only)

The map widget has a **SEARCH** chip — it appears **only while the device is online** (offline it stays hidden, and the widget falls back to cached tiles + the OFFLINE badge).

- Tap **SEARCH** → type a place (e.g. "Kalamata" or a street/POI) → results appear live (up to 5). Tap a result: the map centers on it and drops a pin.
- A small bar appears bottom-left with the place name, **NAVIGATE** and ✕. Tap **NAVIGATE** to draw the driving route from your GPS position and show distance + ETA.
- Tap ✕ (or pick another result) to clear the pin/route. Tap the recenter button to return to follow mode.
- Everything uses **free OpenStreetMap services** (Nominatim for search, Valhalla for routing) — no Google billing involved, on either map provider. Search/routing need internet at the moment of use; tiles keep working from the OSM cache when offline.

## 13. Version history (recent)

- **0.9.258** — Three field fixes.
  *Car animation* — the moving car now drives **inside the header**, one pass: it sets off from the exact spot and height where the resting car sits (right after the vehicle name) and finishes at the network icons. It no longer sweeps across the middle of the screen twice.
  *Radio tune ruler* — much bolder: a thicker main line, longer ticks, larger tick labels and a larger, thicker needle + frequency readout. Nothing above or below it moves.
  *Now Playing → RADIO* — the deck now shrinks with the tile: the chevrons and the frequency scale down, and the step chevrons drop away on narrow tiles, so nothing is clipped off the right edge any more.

- **0.9.257** — Fixed **overlapping controls in the Now Playing widget's RADIO tab**: the PLAYER / RADIO source tabs were drawn on top of the radio deck's own chip strip (the DX / AUDIO ON chips). The deck now starts below the source tabs, so nothing overlaps at any tile size. The "live audio" marker moved from a `●` in front of the RADIO label (which widened the chip and made the collision worse) to a small dot in the chip's corner.

- **0.9.256** — **Screen-jump sidebar shortcuts can now request radio audio too.** Long-press a Screen A/B/C/D shortcut → new **RADIO AUDIO ON** row. With it on, one tap on that slot switches to the screen *and* asks the head unit to bring the radio's sound in — no more tapping the sidebar, then the radio widget's AUDIO chip. It sends a one-way request (never a toggle), so repeat presses are safe, and it's deliberately offered **only** on Screen-jump slots. See §2, sidebar shortcut slots.

- **0.9.255** — The radio **AUDIO chip no longer says "MUTE"**: it now reads **AUDIO ON / AUDIO OFF** and always describes the current state, so it can't be mistaken for a volume mute. **Long-press it to force a fresh "bring the radio audio in" request** even when it already reads AUDIO ON — that skips waiting for the head unit to route audio by itself when the tuner is playing but you hear nothing. See §5, "The AUDIO chip".

- **0.9.254** — Field-report sweep.
  *Map* — opens at a usable zoom instead of the whole planet (the camera is now seated as soon as the map is ready, from the cached position when there is no live fix yet), and the "swings back to a previous position for a fraction of a second" jitter is gone: a location fix that is a replay of an old one, or that implies an impossible jump, is now discarded, and the camera gets a single update per fix instead of two competing animations.
  *Speed animals* — the sprite no longer flickers between neighbours when the vehicle cruises right on a tier boundary: the speed is smoothed and a new animal has to hold for a moment before the sprite changes.
  *Radio* — the manual tune ruler is roughly 1.5× taller (its seek/step chevrons scale with it), the preset tiles are ~18% taller, and the controls above them move up to make room.
  *Now Playing* — the RADIO tab now drives the **embedded** tuner automatically; it no longer tells you to "open your radio app" while the head unit is already playing through the embedded tuner, and a live dot on the RADIO chip shows when the tuner actually owns the audio.
  *Constellation wallpaper* — roughly twice the dots, each noticeably larger, with longer links so the network still reads as one effect.

- **0.9.253** — Emulator preset recall fixed: tapping a preset that is linked to the head unit's hardware memory bank (slots 1–6) used to jump to the **simulated tuner's demo bank** instead of the frequency printed on the tile — on the emulator, where there is no real tuner, the six tiles therefore appeared to "randomise" after every restart. The simulated tuner now follows the launcher's own preset frequency and mirrors it into its bank, so the tile, the tuned frequency and the station logo always agree. Real G5 units are unchanged: the tuner's bank stays authoritative and the launcher keeps it in step through Save and Sync Bank.

- **0.9.252** — Station-image matching hardened: a short frequency token (e.g. `107` for 107.00) could match the `107` inside `107.3 Blue Space.png` and leak `3 Blue Space` into the title. A decimal point now counts as part of the number, so 107.00 no longer matches 107.3 (and 88.00 no longer matches 88.5), while correct matches like 107.3 → "Blue Space" still resolve.

- **0.9.251** — Radio widget space fix: the height budget now **fills the tile** (no more dead space under the presets), the **Manual Tune Bar** can grow back to ~96dp (taller ruler, bigger tick labels and a clearly legible frequency), and the hero takes the remainder. The station logo stays independently resizable via Hero Logo Size.

- **0.9.250** — Restored the **Manual Tune Bar**: the hero row was reserving too much fixed height and pushing the drag-to-tune ruler out of the budget. The hero row is now 54dp (enough for the station name, with the logo still able to grow via the Hero Logo Size control), so the tune bar appears again on smaller tiles.

- **0.9.249** — Fixed a crash on short radio tiles: the hero-row height math could hit an empty range (min 60dp > max 54dp) and throw, crashing the launcher. The hero row now degrades gracefully on very small tiles.

- **0.9.248** — Band-change sync: after switching band (FM1/FM2/FM3), the launcher now re-reads the current frequency and the new band's hardware bank, so the widget's band view and the steering-wheel recall stay locked to the band the tuner actually landed on.

- **0.9.247** — Preset highlight refinement: the sticky bank "anchor" is now shown by the **dot only** (the border no longer stays lit after you tune away), and the tile **border** now lights only on the preset matching the live frequency — whether that frequency came from a recall, seek, or manual tune.

- **0.9.246** — Release-readiness hardening pass: fixed a reconnect bug (a radio-service crash no longer leaves the tuner permanently stuck — it now auto-rebinds with bounded retries); fixed the hardware bank sync so empty preset slots no longer shift other stations into the wrong slots; fixed FM tuning being silently disabled when the unit doesn't report an AM bounds point; fixed a profile-switch race that could lose a snapshot on rapid switching; aligned the mini hero name with the full widget; shared the Area 2/Area 3 logo folders across profiles when "Sync Presets" is on; plus minor consistency and dead-code cleanups.

- **0.9.245** — Layout stability: the radio widget's hero row now has a **fixed height** whether or not a station logo is present (and however big the logo is), so the tune ruler and preset tiles no longer resize or reposition when switching between logos on/off. The Hero Logo Size slider only scales the logo image itself. Verified: element bounds are identical with logos on vs off.

- **0.9.244** — Preset bank dots polish: moved from top-right to **middle-right** (no overlap with the frequency), the **active bank slot** (last recalled preset) now lights up in the accent colour and stays lit after a manual tune as the steering-wheel anchor, and the preset border/highlight now also follows the hardware-bank selection.

- **0.9.243** — **Logo areas**: the radio widgets now support **3 station-logo areas** (Home + Area 2 + Area 3) plus a **No Logos** (text-only) mode. A small area chip (left of the DX button) cycles the area on **long-press** (a short press just tells you to long-press), and RADIO SETTINGS lets you assign a folder to each area. In No-logos mode, the hero and presets show text only.

- **0.9.242** — Hero logo "trick": the inline logo now renders with `requiredSize` and is lifted above the tune row/presets, so it bypasses the layout height cap entirely and can actually be made much larger. The **Hero Logo Size** slider now scales it up to ~280dp.

- **0.9.241** — Fixed the hero logo size control: the inline logo was being silently clamped by the hero row's height, so the slider barely changed anything. The widget now allocates space **hero-first**, so the inline logo genuinely grows with the slider (the tune row and presets give up the room).

- **0.9.240** — Hero logo fixes: the logo is back at its original inline position and can now actually be made larger there (raised the size cap). The big dimmed logo is now an optional **Logo in Background** toggle in RADIO SETTINGS and RADIO MINI SETTINGS (off by default), available on both widgets.

- **0.9.239** — The RADIO station logo is now a large, dimmed **background layer behind the controls** (instead of a small inline icon), so it can be much bigger without disturbing the layout. The **Hero Logo Size** slider now scales that background from 1× up to 3× the tile.

- **0.9.238** — Two radio-image improvements: (1) a **Hero Logo Size** control in RADIO SETTINGS and RADIO MINI SETTINGS scales the station logo; (2) the Station Images folder now understands optional subfolders — preset buttons load from a `Full` / `Center` / `Left` subfolder matching the preset style (falling back to the root when a subfolder is missing), while the hero logo always loads from the root folder.

- **0.9.237** — Added **Sync Presets Across Profiles** (RADIO SETTINGS): turn it on and all four drivers share the same radio presets — FM1/FM2/FM3 stations, the station-image folder and the preset count — so you configure the stations once instead of re-doing them per profile. Off keeps each driver's own stations.

- **0.9.236** — Now Playing widget NWD takeover: a new **Control NWD Radio** toggle in NOW PLAYING SETTINGS (shown only when the NWD tuner is enabled) makes the widget's RADIO tab drive the head-unit tuner directly — live frequency, station name, band strip, and seek/step chevrons — instead of the older media-session radio mirror.

- **0.9.235** — Full RADIO widget rework: bigger hero text and station logo (the logo now appears on narrower tiles), bigger seek/step/hybrid chevrons, and new font-size controls (**Hero Size / Frequency Size / RDS Text Size**) in RADIO SETTINGS.

- **0.9.234** — RADIO MINI deep customization: a **SIZE PRESETS** section lets you pick any footprint (1×1 … 3×3) and set each zone to **Auto / On / Off** for exactly that size (with a per-size reset), on top of the global toggles. Also added independent mini colours (Border / Hero / Frequency / Presets) and a Hero font picker.

- **0.9.233** — **RADIO MINI** is now a real modular widget (long-press → **RADIO MINI SETTINGS**): toggle each zone independently (Frequency, FM indicator, Hero name, Hero logo, Presets, Tune controls, Tune bar, RDS text), pick the tune-button style (Separate / Hybrid / Off), scale the Hero and Frequency text, and choose the preset logo style. Zones **auto-hide** when the tile is too small instead of clipping, and it shares the exact same presets / station images / hardware bank as the full RADIO widget.

- **0.9.232** — Laid the foundation for a second radio widget: a new **RADIO MINI** entry now appears in the widget library (gated by the same "Enable NWD Tuner" switch). It currently mirrors the full RADIO widget and shares the exact same presets, station images and hardware bank, ready to be sized from 1×1 up to 3×3. The radio sub-components were refactored to be shared between the two widgets (no visual change yet).

- **0.9.231** — Radio widget control polish: (1) the **Copy Screen** dialog is now a compact dropdown-based panel (From/To profile + screen dropdowns instead of the four chip grids) with a clear confirmation banner — copying never switches the active driver, and the banner confirms "still on <driver>"; (2) new **Hybrid Tune Buttons** toggle merges the step + seek chevrons into one pair — tap to fine-step, long-press to seek; (3) all step/seek/hybrid chevrons now shrink slightly when pressed (springy press feedback); (4) preset tiles flash a colour overlay ripple when tapped; (5) the active-profile chips are smaller (matched to the import/export selector); (6) the boot "connecting" scan animation runs at half speed.

- **0.9.230** — Fixed a boot-time image race: station logos and the wallpaper now auto-retry for a few seconds after startup, so they appear even when the SAF folder permission / storage isn't ready immediately after a restart.

- **0.9.229** — Added a tuner "connecting" state: while the tuner settles after boot the hero shows "Open Launcher Radio", the seek pin scans left↔right, the frequency reads "Wait", and the RDS line says "Please wait for radio tuner to get connected" — then the pin glides to the real frequency once data arrives.

- **0.9.228** — Visual polish: the frequency readout under the tuning pin sits lower (tick labels raised), the RDS station-name line is now always reserved (no control jump) and lowered 10 dp, and the hardware-synced preset dots are blue and larger.

- **0.9.227** — Presets are now stored **per FM band** (FM1/FM2/FM3 each keep their own list), so switching band shows that band's presets instead of FM1's. Reordering presets now mirrors the new order into the tuner's bank (steering wheel follows the launcher).

- **0.9.226** — Fixed the hardware-save path (Replace now also writes the tuner bank — previously only the launcher preset updated), replaced the band "loop" with a single reliable **BAND** cycle button, and fixed the AUDIO button so it always re-fires the source broadcast and clears its stale request state when another player takes over.

- **0.9.225** — Fixed FM band switching: the vendor service has no direct "set band" call, so the FM1/FM2/FM3 chips now cycle `changeBand()` until the requested band is reached (skipping AM). Preset saves now read the bank back to verify the write, and the bank is refreshed on connect.

- **0.9.224** — Hardware tuner integration (phase 1): the FM1/FM2/FM3 band chips are now tappable to switch bands, presets 1–6 are mirrored to the tuner's memory bank on save (and recalled from it), those slots show a dot (steering-wheel reachable), and the Diagnostics report now includes a full NWD tuner snapshot (band, station, preset bank, current slot).

- **0.9.223** — Added per-profile **Lock** (Settings → Profiles): a locked driver can't be edited or overwritten by screen copies/imports. Locked profiles show a padlock in the profile selector, and any blocked change raises a toast explaining how to unlock.

- **0.9.222** — Fixed the Reorder Presets list so it shows the resolved station names (folder-logo filename / manual name), not empty labels, and moved the entry to the end of RADIO SETTINGS under the preset editor.

- **0.9.221** — Added **Reorder Presets** to RADIO SETTINGS: a list of the current station presets with ▲▼ arrows, so favourites can be moved into the first slots (which will later sync to the hardware bank for steering-wheel control).

- **0.9.220** — Compacted the "Head-Unit Radio (NWD)" settings to a single row (detection status now sits in one line under "Enable NWD Tuner", and the separate "Unit Detected" row is gone). Also shortened the "Export / Import Profile" description so it no longer wraps and inflates the row height on narrow screens.

- **0.9.219** — The volume widget now has a dedicated vertical layout for tall narrow tiles (1×2 / 1×3): the horizontal level bar is removed and the buttons stack vertically (UP / MUTE / DOWN) to fill the full height, with a compact percentage readout on top.

- **0.9.218** — Fixed a copy bug: copying a screen into a profile that had been used before wrote to the wrong store (it overwrote the live profile and skipped the target's snapshot), so the copy appeared to do nothing. Copies now always land in the target profile's own storage.

- **0.9.217** — Two new screen-management tools under Settings → Profiles: **Reorder Screens** (move Screen A/B/C/D up or down — shortcuts and auto-switch keep pointing at the same positions) and **Copy Screens** (copy one screen — or all four — from one driver profile to another, replacing only the target screen while leaving everything else intact).

- **0.9.216** — The bold frequency readout under the tuning pin is moved further down — as low as it fits on the ruler without clipping its digits (clear of the tick frequencies).

- **0.9.215** — (intermediate build, superseded by 0.9.216)

- **0.9.214** — Radio widget polish after field-testing on the G5: the station-name (PS) line sits lower (clear of the FM buttons), the radio-text (RT) bar sits higher with a gap from the presets equal to its own height, the frequency needle is longer and the bold frequency readout now sits below the ruler's tick frequencies, the seek/step chevrons are nudged to align with the ruler's horizontal line, and the DX/AUDIO/FM/ST indicators plus the genre (PTY) text are ~30% larger (genre now leaves a small gap from the ST chip).

- **0.9.213** — Added a third preset-logo style: **Left** (logo on the left at ~80% height, name/frequency text to its right). The three styles are now: **Full / Centre / Left** (RADIO SETTINGS → Preset Logo Style).

- **0.9.212** — Preset editor now shows the real preset values (name + frequency fields refresh correctly, and the image square shows the folder-matched logo). The **LIVE** button now populates the edit fields with the live station's name/frequency.

- **0.9.211** — Preset count is now a strict choice: **4 / 5 / 6** on one line, **8 / 10 / 12** on two lines (no in-between values, so no blank tiles).

- **0.9.210** — Reworked the RDS text handling and several fixes. **CLEAR** on a preset now also clears its image. **Screen-switch shortcuts** now jump to the target screen even from Settings/Apps. The **soft keyboard is hidden** when the launcher resumes. The **hero no longer falls back to RDS PS** (it shows only the preset/logo name, or the frequency). The **radio-text (RT) bar is always reserved** (fixed height, no more control-jump), has constant padding, and the broken edge-fade is removed. Added a separate **"Station Name (PS)" font picker** (Hero / PS / RT each have their own font). Long-press on any preset now always opens **Edit / Replace**. Added a first-run **audio retry + log** for the silent enable failure.

- **0.9.209** — The Android back button no longer causes a home-screen reload flicker: back still returns to the home screen from sub-screens, but on the home screen it is now consumed (does nothing) instead of letting the system re-launch the launcher.

- **0.9.208** — Fixed sidebar **screen-switch shortcuts**: tapping one now jumps to its screen instead of opening the "no app assigned" picker. Restored the chevron order to `« ‹ …ruler… › »` (seek at the edge, step just inside).

- **0.9.207** — (internal) chevron order / sidebar page-index migration.

- **0.9.206** — Step chevrons sit tight at the edges (smaller), giving the frequency bar more width. When the frequency bar is hidden, the frequency label is centred in its place.

- **0.9.205** — The ruler's frequency label now sits just below the bottom end of the pin (needle), so the pin reads like an arrow pointing at its value.

- **0.9.204** — The hero **name + logo are now centred as a group** (with a small gap) instead of snapping to the edges; when there's no logo the name/frequency is centred on its own.

- **0.9.203** — Radio widget (big batch). (1) **Long-press a set preset → Edit / Replace**; Edit opens the editor (now with a **frequency text entry** plus name & image), Replace saves the live station. (2) **Preset logo display option** — full-face cover or a centred 60% icon with text in the border. (3) **Hero is now `TEXT [Logo]` side by side**, huge bold name (frequency if no name). (4) **Presets split evenly** across two rows (8→4+4, 10→5+5, 12→6+6). (5) **RDS text** below the chevrons, smaller, selectable font, padded to the ruler width, faded at the edges. (6) The **RDS PS name ("LAUNCHER FM") moved under the FM1/FM2/FM3/ST strip**. (7) **Hero + RDS font selection** (Nova Square, Bungee, Changa One, Chango, Jockey One, Righteous, Roboto, Bitcount…). (8) **Preset text colour follows the hero colour**. (9) The **ruler frequency label follows the pin**, under the pin. (10) **Sidebar shortcuts can switch to a specific screen** (A/B/C/D). All the new fonts are also available in the general interface font picker.

- **0.9.202** — Moved the **genre (PTY) label right after the ST stereo indicator** in the top strip, and moved the **RDS radio text to a line below the chevrons** (between the tune row and the presets), at a larger size (font-choice option to come later).

- **0.9.201** — The tune-ruler pin is now all red: the vertical needle line is red and the ball on top is a darker red.

- **0.9.200** — **Renaming a preset now overrides the auto name** from the logo file name (previously the logo name always won). Also fixed the **preset-name text field**: typing no longer inserts characters after the cursor (the field now keeps its own cursor state).

- **0.9.199** — The hero now takes the station name from the **preset's logo** (or the preset name) when that station is tuned, matching the preset button — it previously fell back to the RDS name while the button showed the logo name.

- **0.9.198** — Radio widget. Added a **Preset Labels** toggle (RADIO SETTINGS): turn it off to show preset logos with no name/frequency overlay. The **seek/step chevrons are now real icons**, fixing their alignment (they were drifting to one side and were vertically uneven).

- **0.9.197** — Preset buttons now take their **name from the logo file name** when a logo is matched by frequency (e.g. `969 Rock FM.png` → "Rock FM"). The RDS-captured name is only used when there is no matched logo.

- **0.9.196** — Radio widget polish. The **station logo is now big and centred** (with the station name + frequency beneath it) when the tile is large enough; it no longer sits in a corner. The **seek/step arrows are about double the size and bolder** (SEEK double chevron « », STEP single ‹ ›). The **tune ruler's horizontal line is thicker**.

- **0.9.195** — Radio widget layout tuning. **Seek/step are now frameless arrows on the outer edges with the tune ruler between them** (SEEK = double chevron « », STEP = single ‹ ›), which frees a whole row of vertical space for the presets. **Preset rows are now always the same height** (the second row used to stretch on short tiles). The **station logo moved to the right of the hero text**, lost its rounded corners and grows to fit the hero height. The **tune ruler** shows fewer ticks (0.5/1 MHz), labels every 4 MHz (no more "MHz" suffix, and no first-label collision with 87.5), and caps the needle with a **red pin ball**.

- **0.9.194** — Radio widget overhaul. (1) **Station artwork matched by frequency in the file name**: choose a folder in RADIO SETTINGS → Station Images and any image whose name contains the preset frequency (e.g. `969 Rock FM.png`, `96.6 Pepper.png`, `8800 Μέντα.png`) is used for that preset and for the hero when tuned; the part of the file name *after* the number becomes the station name. The card now shows "N images · M of K tuned presets matched" so a wrong folder/name is obvious. (2) **Hero** is the bold station name (preset name → file name → RDS) with a small frequency beside it, plus the station logo when the tile is large. (3) **Presets** render up to 6 per row — 4/5/6 on one line, 8/10/12 on two lines — and grow taller when the tile has room. (4) The **tune ruler** moved above the seek/step row, gains a 2 MHz label grid, and is themed/scaled. (5) **Per-group colours**: RADIO SETTINGS → COLOURS lets you set the **Border**, **Station Name**, **Frequency** and **Presets** colours independently of the widget theme. (6) **Relocation fixed**: a widget whose id was missing from the active-widget list (the radio widget) silently ignored drag-moves; it now moves like every other widget.

- **0.9.193** — Volume Calibration / Volume Probe typography corrected to match the Settings pages. The 0.9.192 screen applied the app's scale twice, so its text/controls looked oversized; it now uses the same sizes as Settings (13 sp row labels, 11 sp sublabels, 14 sp page title, 10 sp monospace captions). Layout and behaviour are unchanged — same protocol cards, TEST / USE THIS, VOLUME PROBE and RECORD 30 s actions.

- **0.9.192** — Volume clean-up (no change to the working G5 route): the earlier direct Settings write returns as its own calibration option (**NWD settings write (legacy)**, id `nwd_legacy`) while the verified factory-service route keeps the existing `nwd_system` id, so saved settings and the working volume path are untouched. The volume diagnostics moved to where they belong: Volume Calibration keeps the protocol cards plus two submenu actions (**VOLUME PROBE**, **RECORD 30 s** for the session recorder), and **Volume Diagnostics** (knob sniffer + audio-layer dump) now lives in Diagnostics. All volume UI redone in the house style (scaled text sizes, bordered flat actions, card dialogs, no oversized headers), the probe dialog rebuilt to match the app's dialogs, and the widget range now follows `mcu_max_volume` live.

- **0.9.191** — Volume Probe uses the same compact button style as the other actions in Volume Calibration.

- **0.9.190** — Volume Calibration shows the active factory volume method on the G5 and tests it from the actual head-unit level. Volume Probe now lives inside Volume Calibration and follows its theme. The standalone recorder button was removed from Maintenance.

- **0.9.189** — The G5 volume widget sends volume and mute requests to the factory service, displays the reported volume range, and follows the unit’s confirmed level and mute status. Settings → Permissions reports Android’s write-access status.

- **0.9.188** — (diagnostics) VOLUME SESSION RECORDER captures volume changes during normal use and stops automatically.

  1. Start audio and turn on **Log Collector** in Settings → Maintenance.
  2. Press **RECORD VOLUME SESSION (30 s)**.
  3. Return home and use the physical knob and volume widget naturally.
  4. Return to Maintenance and choose **Export Debug Log**.

- **0.9.187** — (diagnostics) VOLUME PROBE in Settings → Maintenance shows volume and permission readouts on open or refresh, and compares them before and after a test command. Enable Log Collector to include these comparisons in the debug export.

- **0.9.186** — Fixed backup/profile-restore data loss (found by the Codex onboarding review): (1) restoring a backup **or switching driver profiles** no longer deletes the **RADIO widget** — the restore allowlist was missing `NWD_RADIO`, so the tile was silently dropped even on NWD hardware; device-gated widgets are now always kept in the saved layout and only hidden at runtime when unsupported; (2) pages 3–4 layouts are now validated on restore like pages 1–2, closing a crash path when importing an older (pre-0.9.183) backup that lacks newer layout fields. Docs corrected: the ambient particle layer is drawn in front of the dashboard (was described as "behind").
- **0.9.185** — (hidden/debug) **RADIO widget debug override** for interface inspection on non-NWD hardware (e.g. the emulator): tap the **"Head-Unit Radio (NWD)" section header 5×** in Settings → Launcher to reveal a hidden **Debug Mode** toggle. With Debug Mode on (and the master "Enable NWD Tuner" switch on), the RADIO widget appears in the widget library on any device and runs against a **simulated tuner** (95.20 MHz, stereo, RDS, DX/LOC, audio chip) — seek/step/tune/audio/DX-LOC all respond and mutate the simulation, so every widget zone, gesture and the RADIO SETTINGS dialog can be tested without hardware. Real hardware control is never touched (simulation is only used when no vendor radio service is bound).

- **0.9.184** — **Critical fix:** launching the app after upgrading from 0.9.182 or earlier crashed immediately (`NullPointerException` in `WidgetConfig.copy`, parameter `bgImageUri`). Cause: layouts saved by older versions don't contain the new `bgImageUri` field, and Gson (which bypasses Kotlin defaults) deserialized it as `null`, breaking the mandatory startup layout reconciliation. Fixed by making the field nullable and adding **Gson-migration sanitizers** applied at every JSON parse site (widget layouts for all 4 pages, per-page widget content, soundboard pads, radio presets, and the backup/profile-import path) — so fields added by any future version can no longer crash an upgrade.
- **0.9.183** — New **widget background image**: any widget (or all widgets at once) can now show an image across its whole face, behind all controls. Long-press a widget → BACKGROUND COLOR → **BACKGROUND IMAGE** (choose / change / clear, SAF picker, persisted permission) — the image fills the tile (crop) under a light scrim so controls stay legible. The edit-mode palette dialog ("ALL WIDGETS") gets the same option, applying one image to every active widget on all four pages. Per-widget images are stored with the layout, so each page can have different images. Restore point taken at `SIDEWORK/.restorepoint_pre_widget_bgimage/` (sources + v0.9.182 APK).
- **0.9.182** — G5 field-test polish on the RADIO widget: (1) the audio chip now works on the very first tap after boot (the enable broadcast no longer waits for the radio service to finish binding, and the chip latches optimistically instead of trusting only the MCU readback); (2) RDS radio text lives in a fixed-height slot so long/arriving text no longer shifts the controls; (3) step buttons are now always visible — the wide layout uses compact control rows and the stacked layout no longer collapses the second row to zero width, with a compact 4-button row on cramped square tiles; (4) preset tiles show name + frequency once set (slot numbers only on empty tiles); (5) RADIO SETTINGS gains a per-preset station image picker — tap the image square next to a preset name to assign any image from the station-image folder (tap a preset tile's image square, pick from the grid).
- **0.9.181** — New **RADIO** widget: full control of the head unit's built-in NWD tuner straight from the launcher. Status strip (FM1/FM2/FM3 band, stereo dot, DX/LOC seek-sensitivity chip, AUDIO routing chip — audio is only ever changed by the user, never tied to widget visibility), big live frequency with RDS station name/PTY/radio text, seek + fine-step buttons, a drag-to-tune bar, and an **own preset strip** (long-press a tile to save the live station; station images auto-assign from a folder you pick). Adaptive layout for every tile size; AM is intentionally not offered — if the radio is switched to AM the widget shows a **RETURN TO FM** state. Long-press the widget → **RADIO SETTINGS**: show/hide each zone (presets, tune bar, RDS, seek, step), preset count (3–12), station-image folder, and per-preset name editing with LIVE/CLEAR actions. The widget only appears in the library on NWD/Qualcomm units while the master switch is on.
- **0.9.180** — NWD radio groundwork: integrated the vendor tuner contract (AIDL service bindings, seek/tune/preset/return-to-FM commands) as an internal `launcher-module`, wired through a ViewModel-owned bridge with live tuner state (band, frequency, RDS, PTY, stereo, bounds, seek mode, audio source). Added the **Settings → Launcher → Head-Unit Radio (NWD)** master switch (off by default, device-gated — only meaningful when `com.nwd.radio.service` + `com.nwd.kernel` are present), persisted radio preferences (enabled, zone visibility, preset count, presets JSON, preset image folder) and a NWD-tuner detection line in the System Status report. Existing widgets are untouched.
- **0.9.179** — Weather animated icon now pauses when the app isn't in the foreground (screen off / another app on top) to cut idle CPU, and resumes automatically. System Status report now includes a full VOLUME/AUDIO section (resolved protocol, level/max, mute, `canWriteSettings`, `mcu_system_volume`, `mcu_mute_state`, `mcu_volume_max/min`, `av_volume`, `getParameters`, vendor packages) for G5 volume debugging.
- **0.9.178** — Stability: moved the weather fallback-gallery folder listing off the main thread (it was doing a synchronous storage query during composition, which could jank/ANR with large folders). Stress-tested on emulator (80+ swipes, relaunch) with no crash or launcher ANR.
- **0.9.177** — Weather: removed the false fallback-to-gallery that happened while online. The widget was treating "weather data older than 5 minutes" as offline, but the fetch interval is ~20 min, so it kept dropping to the gallery even with a live connection. Now offline = no data / failed fetch / device actually offline only.
- **0.9.176** — Spectrum: added Automatic Gain Control so the bars follow the audio level across quiet and loud sources (replaces the old fixed 3.5× boost). New "Auto Gain (AGC)" toggle + "AGC Target Level" slider in the Spectrum settings, per page.
- **0.9.175** — Fixed the Wi-Fi status icon: it now also checks whether the Wi-Fi radio is actually enabled, so it correctly shows "off" when Wi-Fi (and mobile data) are switched off, instead of lingering as "connected" (an emulator/head-unit quirk where the active network still reports a Wi-Fi transport).
- **0.9.174** — Weather recovery: while offline the app now retries the weather fetch every minute (instead of only every 20 min), so it switches back from the fallback gallery/offline placeholder to live weather within ~1 minute of the connection returning, even when the network callback misses the event.
- **0.9.173** — Spectrum fallback image now uses zoom-to-fill (crop) instead of letterboxed fit, so it fills the whole widget tile without stretching.
- **0.9.172** — Weather fallback gallery: when weather is offline (or no update for >5 min) the widget can now show a slideshow from a user-picked folder instead of the plain offline placeholder. New "Fallback Gallery" entry in the weather long-press menu with: enable, choose folder (SAF + persistable permission), time-per-image, transition duration, and transition effect (Crossfade/Slide/Zoom/Fade). If disabled or no images, the normal offline placeholder remains.
- **0.9.171** — Reserved the top ~15% of the home screen from the vertical "page-down" swipe, so reaching up for the Android notification shade/taskbar no longer flips pages. Horizontal and other vertical swipes are unchanged.
- **0.9.170** — Spectrum is now fully per-page (Rise Speed, Fall-off Speed and Peak/Low Contrast moved into the per-page content, alongside the already per-page bars/style/mirror/color/gain/fallback image). The weather "Hide Forecast Days" toggle is now per-page too. The spectrum engine reconfigures on page change.
- **0.9.169** — Verified per-page widget settings across all 4 pages. App-Shortcut icon size is now per-page too (was global), so each page's shortcuts, icon count AND icon size are fully independent. All other per-page widgets (clock, speedometer, vitals, OBD metrics, quick actions, soundboard, spectrum) already store their settings per page.
- **0.9.168** — Home pages expanded to a 2×2 grid: page 1 (top-left), 2 (top-right), 3 (bottom-left), 4 (bottom-right). Swipe left/right to move within a row, up/down to move within a column (no diagonals). Auto-switch by speed now switches columns (right = driving pages 2 & 4, left = parked 1 & 3) while preserving the row, with the same manual-override behavior.
- **0.9.167** — Driver profiles now have distinct default appearances so switching profiles visibly changes the look. Defaults pulled from `ref.json`: profile 1 (DRIVER 1) = purple accent + Cal Sans font + light mode; DRIVER 2 = teal + Commissioner + dark; DRIVER 3 = green + Fira + light; DRIVER 4 = amber + Play + dark. Widgets and screen layouts are untouched.
- **0.9.166** — Now Playing text/controls now always follow the tile background (the album-art "always white" override was removed), so a whitish tile produces dark text/controls even with artwork/logo present. The artwork veil is now adaptive too (darkens on dark tiles, lightens on light tiles) to keep text readable both ways.
- **0.9.165** — Settings → Launcher reordered to: Profiles, Sound on Tap, Gestures, Telegram Messages, Startup, Recovery, Backup & Restore, Permissions, Maintenance, About (renamed from Updates). "Gestures" is now hidden by default — tap the "Sound on Tap" header 5× to reveal it. Updates/Telegram/Maintenance are now correctly confined to the Launcher category.
- **0.9.164** — Logging is now opt-in: added a "Log Collector" toggle in Settings → Maintenance (off by default, so the app no longer writes log lines during normal use — zero I/O overhead). Enable it, reproduce the issue, then use "Export Debug Log".
- **0.9.163** — Three widget tweaks: (1) Now Playing text/controls (title, artist, RDS/radio info, time, prev/next) now derive their color from the tile's background so they're never white-on-white; (2) Spectrum "Response Curve" renamed to "Peak / Low Contrast" to make the peak-vs-low gap control obvious (Gain is overall sensitivity only); (3) App Shortcuts widget gained Small/Normal/Large icon-size options in its long-press menu.
- **0.9.162** — Now Playing PLAYER/RADIO tabs: rebuilt the color logic so the selected tab uses the accent color (with auto black/white label), and the inactive tab uses a neutral chip + label derived from the tile's own text color. The inactive chip no longer collapses to a full-black box with unreadable text on any theme; also made the radio deck chips follow the tile's light/dark content color.
- **0.9.161** — Now Playing artwork edge blend now detects the tile's own background color (light/dark/custom) and fades into it instead of always black; added an "Artwork Edge Blend" slider (0–100%, 0 = off) in the Now Playing settings for full control.
- **0.9.160** — Now Playing widget: album-art edges now fade softly to transparent (radial mask), so the artwork blends into the widget card instead of sitting as a hard rectangle.
- **0.9.159** — Fixed the "Hide Forecast Days" weather toggle: the new setting wasn't being written to/read from DataStore, so the change never stuck. It now persists and correctly hides/shows the forecast strip.
- **0.9.158** — Settings top block reorganized: the search field now sits as the third slot in the second category row (same width as a category button), so both category rows read 3-across; Open System Settings is now alone on its own row at half width.
- **0.9.157** — Weather widget: added a "Hide/Show Forecast Days" option in the long-press menu. Hiding the forecast removes the multi-day strip and enlarges the current conditions (bigger icon, temperature, location and stats) to fill the freed area, across all tile sizes (wide strip, tall, medium, large).
- **0.9.156** — Settings cleanup: removed the redundant "Widget Content" section (app-shortcut and soundboard counts are set from each widget's context menu), moved "Floating Panel" into the Dashboard category, removed the now-empty "Widgets" category, and stripped all dead code left behind by the widget-settings migration (no ghost elements).
- **0.9.155** — Map widget: added a ⚙ gear button (top-right, under the zoom controls) that opens the widget menu, because the map's own pan/zoom gestures swallow the long-press that normally opens it. The gear gives access to MAP SETTINGS, resize, remove, etc.
- **0.9.154** — Finished unifying widget settings under each widget's long-press context menu. Weather, Map, Spectrum, Now Playing and the OBD fallback image are now configured from the context menu (new unified settings dialogs), and those per-widget sections were removed from Settings. Restore point saved at `.restorepoint_pre_spectrum/`.
- **0.9.150** — Started unifying widget settings under the long-press context menu: removed the redundant ⚙ config buttons from the Quick-Actions and Vitals widget faces/edit mode (their settings are already in the context menu). Restore point saved at `.restorepoint_pre_unify/`.
- **0.9.149** — Map "Large" controls slightly smaller; OBD adapter "Choose" moved into the long-press context menu (off the widget face); App Library search got a clear ✕ button.
- **0.9.148** — OBD2 widget redesigned: pick which live values to show (long-press → Configure Metrics) and the selected gauges auto-arrange and scale to fill any tile size (bigger icons/values when there's room). All 8 values (RPM, speed, coolant, throttle, load, fuel, intake, battery) available.
- **0.9.147** — Altimeter redesigned to a clean altitude-only gauge (removed the meaningless roll/pitch "vehicle attitude" + ZERO); every text field now closes the keyboard via its Done key; weather offline/loading text no longer wraps vertically at large text scale.
- **0.9.146** — Text/UI scale sliders now go up to 200%; settings search dismisses the keyboard (Done / clear); map no longer flies across the screen on bad GPS fixes (jump guard, Google + OSM).
- **0.9.145** — NWD volume: added the `WRITE_SETTINGS` permission and a "Modify System Settings" grant in Settings → Permissions (required so the volume widget can actually *write* `mcu_system_volume`, not just read it).
- **0.9.144** — Added volume support for NWD / Qualcomm (Snapdragon) head units: the real channel is `Settings.System mcu_system_volume` (+ `mcu_mute_state`), now auto-detected when `com.nwd.*` is present, and the widget stays in sync with the physical knob.
- **0.9.143** — Startup smoothing: the first weather fetch is now deferred a couple of seconds after launch (shows "Connecting…" instead of flashing OFFLINE), so the heavier weather re-composition doesn't fight the first frame.
- **0.9.142** — Performance: split the giant `readSettings` loader into 8 small helpers (was a single ~14 MB JIT method at startup). No behavior change.
- **0.9.141** — Performance: split the giant HomeScreen composable into `HomeWidgetGrid` + `WidgetContent` to reduce runtime JIT method size on low-power units (no visual change).
- **0.9.139** — Performance/correctness: coalesced the startup weather fetch (no more redundant "fetch cancelled" churn at launch) and fixed the weather-fetch cancellation so a superseded request no longer marks the weather offline.
- **0.9.137** — Reworked the Volume widget layout to be flexible at every size: the volume bar now sits beside the number on the top level, and the controls are a single [DOWN][MUTE][UP] row with mute in the middle — so short 2×1 tiles no longer clip the buttons.
- **0.9.136** — Hid the experimental Light Glare option behind an easter egg: tap the "TILES" section header 5 times in Settings to reveal the glare toggle + strength (kept in the code but out of normal sight).
- **0.9.135** — Reworked the widget glare into a single "passing glint" light source: one diagonal band sweeps across the whole widget area (masked to the tiles only) at a random 25–60° angle, then hides for a few seconds. Fixes the old per-tile proportional-glare artifacts.
- **0.9.134** — Rewrote the constellation particle effect from scratch as the classic "particle network": dots drift in straight lines at size-dependent speeds and link with distance-faded lines. Removed gravity entirely (it caused collapse/swarm) — the field is now guaranteed calm, uniform and non-clumping.
- **0.9.133** — Rebalanced the constellation particle physics (superseded by 0.9.134).
- **0.9.132** — New "Light Glare" option (Settings → Tiles): a soft diagonal light sweep that periodically passes across the widget tiles, with a strength slider. Subtle by design — adapts to light/dark tiles and never intercepts touches.
- **0.9.131** — Reworked the constellation gravity wells into a one-shot "slingshot": a passing dot is grabbed hard and released immediately (cooldown), so the well only bends each dot's direction instead of swarming/orbiting them around it.
- **0.9.130** — Fixed the constellation particle effect freezing after a few seconds (gravity damping collapsed the dots onto their attractors); dots now keep drifting and orbit the gravity wells instead of stopping.
- **0.9.129** — Particle overhaul: snow now has two rarer large flake sizes that fall slower with more drift (and 12-point arms); rain was redesigned with three depth layers + a consistent wind slant + bottom splash ripples; stars gained rare large breathing/glowing stars and occasional meteorites with fading tails; constellation gained rare slow "gravity wells" that gently attract nearby dots.
- **0.9.128** — Expanded the settings search dictionary: added the missing "Maps" section keywords plus many more synonyms/aliases across every section, so menus are easier to find by common terms (e.g. "obd2", "equalizer", "google", "traffic", "default launcher", "font size", "wifi").
- **0.9.127** — Driver selection now follows Text/UI Scale: the export/import profile dropdown (trigger + menu items) and the Active Profile segmented selector scale with the same size rules as the rest of the app.
- **0.9.126** — Text Scale & UI Scale now apply to every dialog (app picker, font picker, widget library/resize/color, profile picker, quick-actions & vitals config, soundboard pad, OBD adapter, floating-slot, shortcut/icon menus and more). Long lists and preset grids wrap/scroll so nothing overflows at large scales.
- **0.9.125** — (internal) color-picker dialog scaled and rewrapped into a scrollable preset grid.
- **0.9.124** — Profile export/import redesigned into a single row: profile dropdown + EXPORT + IMPORT.
- **0.9.123** — Restyled confirmation dialogs (reset / restore / profile-import) to match the launcher's native dialog look instead of the default Android alert style.
- **0.9.122** — Per-profile export/import: pick one of the 4 slots, export its layout/colors/options to JSON, or import/overwrite a slot (hardware/shared settings preserved).
- **0.9.121** — Fixed Telegram message queue: rapid messages are now queued and each acknowledged in order (previously a single slot dropped + never-acked earlier messages; auto-dismiss also paused while a WARN is pinned).
- **0.9.120** — Telegram: `$1`/`$2`/`$3` priority markers (trimmed + 3 escalating alert sounds), `?`/`help` command list, and STATUS now reports network path + allowed senders.
- **0.9.119** — Security: moved the signing-keystore secret out of source into a git-ignored `keystore.properties`; added a private Google-detach runbook.
- **0.9.118** — TRACK updates now include a tappable Maps link with each position (same as the GPS reply).
- **0.9.117** — Driver Inbox polish: all quick replies show (wrap), allowed senders accept numeric IDs / @usernames / "@all", token & sender format examples, and a ✕ clear button on the Settings search field.
- **0.9.115** — Telegram "Driver Inbox": bot-based remote messages (setup page, allowed senders, look-back, auto-dismiss, receipts, quick replies, commands GPS/TRACK/CLEAR/STATUS/WARN, header indicator, test + log).
- **0.9.114** — Speedometer test boost tuned for real screens: triple-tap instead of 4 taps, and the boosted speed holds for 500 ms before dropping at 20 km/h/s.
- **0.9.113** — Hidden speedometer test mode: taps add +10 km/h that bleeds off at 20 km/h/s, in every speedometer mode.
- **0.9.112** — Speedometer "Animals" mode: 16-animal sprite (tree → peregrine falcon by speed range) with a small speed readout; selectable via the widget's long-press menu.
- **0.9.111** — Performance & safety hardening: sanitized search input, bounded route geometry, finite-coordinate guards, double-tap protection and defensive wrappers around all map/search/scroll-tracker code (no features removed).
- **0.9.110** — Section colour edges enlarged to full-height 7px strips on the left of each subcategory block (fixed to span the whole section).
- **0.9.108** — Settings navigation aids: colour-coded left-edge bar per section + sticky "current section" banner while scrolling.
- **0.9.107** — Map Control Size tuned to a gentle 30% enlargement (Large), down from 2×.
- **0.9.106** — Map Control Size setting (Normal / Large) for the map widget's chips, zoom buttons and search panel.
- **0.9.105** — Map widget search + navigation on free OSM services (Nominatim + Valhalla), online-only, offline auto-hide.
- **0.9.103** — Housekeeping build (widget registry cleanup).
- **0.9.102** — OSM map provider (osmdroid, offline tile cache) + OFFLINE badge, provider switch in Maps settings.
- **0.9.87** — Retro 80s LCD hidden theme (long-press version line), DSEG14 & IBM VGA fonts.
- **0.9.86** — Wi-Fi (hotspot SSID) automatic profile switching.
- **0.9.85** — Album-art rendering polish (exact-size decode, crossfade, popup filter quality).
- **0.9.84** — Unified app picker dialog (search + drawer filters) for sidebar, widget and floating-menu app choices.
- **0.9.83** — Profile rename, profile picker from the vehicle name.
