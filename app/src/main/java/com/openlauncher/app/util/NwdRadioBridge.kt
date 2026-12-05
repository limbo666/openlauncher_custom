package com.openlauncher.app.util

import android.content.Context
import android.os.Build
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.nwdradio.launcher.NwdRadioController
import org.nwdradio.launcher.RadioState

/** True on NWD/Qualcomm units (SDK 33+ and both NWD packages present). */
fun isNwdRadioSupported(context: Context): Boolean =
    Build.VERSION.SDK_INT >= 33 && runCatching {
        val pm = context.packageManager
        listOf("com.nwd.radio.service", "com.nwd.kernel").all { pkg ->
            pm.getPackageInfo(pkg, 0) != null
        }
    }.getOrDefault(false)

/**
 * Owns the NWD tuner connection. Device-gated: only ever binds on SDK 33+ units
 * where the `com.nwd.radio.service` / `com.nwd.kernel` packages exist, and only
 * while the user has enabled the integration in Settings → Launcher. All calls
 * are created/used on the main thread (the controller requires it); the state
 * callback also runs on the main thread.
 *
 * DEBUG OVERRIDE ([setDebugEnabled]): when the vendor hardware is absent (e.g.
 * the emulator) and the hidden debug flag is on, the bridge exposes a SIMULATED
 * tuner state instead of binding, and every action mutates that simulation. That
 * makes the whole RADIO widget interface render and respond for UI inspection
 * without any radio service. It never touches real hardware.
 */
class NwdRadioBridge {

    private val _state = MutableStateFlow<RadioState?>(null)
    val state: StateFlow<RadioState?> = _state

    private var controller: NwdRadioController? = null

    var supported: Boolean = false
        private set

    /** Simulated-tuner override — set from settings, main thread only. */
    var debugEnabled: Boolean = false
        private set

    private var demo: RadioState? = null

    /** True on NWD/Qualcomm units (SDK 33+ and both NWD packages present). */
    fun detect(context: Context): Boolean {
        supported = isNwdRadioSupported(context)
        return supported
    }

    /**
     * Toggles the hidden debug override. When enabled on a unit without the NWD
     * service, a simulated tuner state becomes the live state; when disabled the
     * simulation is discarded.
     */
    fun setDebugEnabled(enabled: Boolean) {
        if (debugEnabled == enabled) return
        debugEnabled = enabled
        if (enabled) {
            if (controller == null) {
                demo = demoState()
                _state.value = demo
            }
        } else {
            demo = null
            if (controller == null) _state.value = null
        }
        FileLog.log("NwdRadio", "debugEnabled=$enabled supported=$supported")
    }

    /** Binds to the radio service (no-op unless [supported] and not already started). */
    fun start(context: Context) {
        if (controller != null) return
        if (!supported) {
            // Debug override on a unit without the vendor service: expose the
            // simulated tuner so the widget interface can be inspected.
            if (debugEnabled) {
                if (demo == null) demo = demoState()
                _state.value = demo
                FileLog.log("NwdRadio", "bridge start (simulated, unsupported device)")
            }
            return
        }
        val c = NwdRadioController(
            context = context,
            log = { msg -> FileLog.log("NwdRadio", msg) },
            onState = { s -> _state.value = s }
        )
        controller = c
        c.bind()
        FileLog.log("NwdRadio", "bridge start supported=$supported")
    }

    /** Unbinds and closes the controller. Safe to call repeatedly. */
    fun stop() {
        controller?.close()
        controller = null
        _state.value = if (debugEnabled) (demo ?: demoState().also { demo = it }) else null
    }

    // ── Actions: real controller when bound, simulated tuner in debug mode ────

    private fun simulated(): Boolean = debugEnabled && controller == null

    fun seekUp() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) + 25)) } else controller?.seekUp()
    fun seekDown() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) - 25)) } else controller?.seekDown()
    fun stepUp() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) + 5)) } else controller?.stepUp()
    fun stepDown() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) - 5)) } else controller?.stepDown()
    fun nextPreset() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) + 100)) } else controller?.nextPreset()
    fun prevPreset() = if (simulated()) updateDemo { it.copy(frequency = demoFreq((it.frequency ?: 9520) - 100)) } else controller?.prevPreset()
    fun tune(frequency: Int) = if (simulated()) updateDemo { it.copy(frequency = demoFreq(frequency)) } else controller?.tune(frequency)
    fun setLocalSeek(local: Boolean) = if (simulated()) updateDemo { it.copy(localSeek = local) } else controller?.setLocalSeek(local)
    fun returnToFm() = if (simulated()) updateDemo { it.copy(band = 0, returningToFm = false) } else controller?.returnToFm()
    fun setAudioSource(enable: Boolean) = if (simulated()) {
        updateDemo { it.copy(audioSource = if (enable) 4 else 0, canReleaseAudioSource = enable) }
    } else controller?.setAudioSource(enable)

    // ── Hardware memory bank + band control ──────────────────────────────────
    //
    // Simulator note: the debug tuner has no NVM, so its bank starts from the fixed
    // demo seed in demoState(). On real hardware the tuner's bank is authoritative
    // (and the launcher keeps it in step through savePreset / syncBankToHardware),
    // so a recall must never be overridden here. The simulator has no such sync, so
    // every bank write below also mirrors the launcher's frequency into the
    // simulated slot — otherwise a recall jumps to the stale demo seed instead of
    // the frequency the driver just tapped.
    fun savePreset(slot: Int) = if (simulated()) {
        updateDemo { it.copy(presets = it.presets.withBankSlot(slot, it.frequency)) }
    } else controller?.savePreset(slot)

    fun recallPreset(slot: Int, fallbackFreq: Int? = null) = if (simulated()) {
        updateDemo { s ->
            val target = slot.coerceIn(1, 6)
            // Prefer the launcher's own preset frequency: it is what the tile shows.
            val f = fallbackFreq?.takeIf { it > 0 } ?: s.presets.getOrNull(target - 1)
            if (f == null) s
            else s.copy(
                frequency = f,
                presetPosition = target,
                presets = s.presets.withBankSlot(target, f)
            )
        }
    } else controller?.recallPreset(slot, fallbackFreq)

    /** Pads/records one hardware-bank slot, keeping the six-slot shape. */
    private fun List<Int?>.withBankSlot(slot: Int, frequency: Int?): List<Int?> =
        toMutableList().also { bank ->
            while (bank.size < 6) bank.add(null)
            bank[slot.coerceIn(1, 6) - 1] = frequency
        }

    fun syncBankToHardware(presets: List<Int>) = if (simulated()) {
        updateDemo { it.copy(presets = (presets + List(6) { null }).take(6)) }
    } else controller?.syncBankToHardware(presets)

    fun changeBand() = if (simulated()) {
        updateDemo { it.copy(band = ((it.band ?: 0) + 1).coerceIn(0, 2), presetPosition = null) }
    } else controller?.changeBand()

    // ── Simulated tuner state ─────────────────────────────────────────────────

    private fun updateDemo(transform: (RadioState) -> RadioState) {
        val base = demo ?: demoState()
        val next = transform(base).let { s ->
            // Keep the radio-text line informative while simulating.
            val freq = s.frequency
            if (freq != null) s.copy(rt = "SIMULATED — ${formatDemoFrequency(freq)} MHz") else s
        }
        demo = next
        _state.value = next
    }

    private fun formatDemoFrequency(frequency: Int): String =
        String.format(Locale.ROOT, "%.2f", frequency / 100.0)

    /** Snap to a valid Europe FM step (87.50–108.00 MHz, 0.05 MHz steps). */
    private fun demoFreq(frequency: Int): Int {
        val clamped = frequency.coerceIn(8750, 10800)
        return ((clamped - 8750) / 5) * 5 + 8750
    }

    private fun demoState(): RadioState = RadioState(
        bound = true,
        connected = true,
        connectionMessage = "Connected (simulated — hidden debug mode)",
        band = 0,                               // FM1
        frequency = 9520,                       // 95.20 MHz
        rdsProgramService = "LAUNCHER FM",
        pty = 10,                               // Pop music
        stereo = true,
        rt = "SIMULATED TUNER — interface preview (debug mode)",
        regionId = 0,
        europeBoundsMatch = true,
        audioSource = 4,                        // radio audio routed
        localSeek = false,                      // DX
        returningToFm = false,
        changingSeekMode = false,
        canReleaseAudioSource = true,
        presets = listOf(8750, 9220, 9520, 9830, 10150, 10380),
        presetPosition = null
    )
}
