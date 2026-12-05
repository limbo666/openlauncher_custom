package org.nwdradio.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.nwd.radio.service.RadioCallback
import com.nwd.radio.service.RadioFeature
import com.nwd.radio.service.data.Frequency
import com.nwd.radio.service.data.RadioPoint
import java.util.concurrent.Executors

class NwdRadioController(
    context: Context,
    private val log: (String) -> Unit = {},
    private val onState: (RadioState) -> Unit = {},
) {
    private val context = context.applicationContext
    private var closed = false

    val state: RadioState
        get() = RadioState(
            bound, ready, connectionState, station?.band?.toInt(), station?.frequency,
            station?.ps, pty?.toInt(), stereo, rt, region, europeVerified, source, nearMode,
            switchingBand, requestedNear != null, canReleaseSource, presets, presetPosition,
        )

    private fun render() = onState(state)

    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private var connection: ServiceConnection? = null
    @Volatile private var session: Session? = null
    private var sourceRequested = false
    private var switchingBand = false
    @Volatile private var syncingBank = false
    private var rebindAttempts = 0

    private var connectionState = "Disconnected"
    private var station: Frequency? = null
    private var nearMode: Boolean? = null
    private var requestedNear: Boolean? = null
    private var pty: Byte? = null
    private var stereo: Boolean? = null
    private var rt: String? = null
    private var region: Int? = null
    private var fm: RadioPoint? = null
    private var am: RadioPoint? = null
    private var source: Int? = null
    private var presets: List<Int?> = emptyList()
    private var presetPosition: Int? = null
    private val bound get() = connection != null
    private val ready get() = session != null
    private val canReleaseSource get() = sourceRequested
    // FM tuning is enabled when the FM bounds are Europe (87.5–108.0, 0.05 step).
    // We must NOT require an exact AM point match: a missing/unmarshalled AM point
    // previously disabled ALL FM commands. AM is a separate band.
    private val europeVerified get() =
        fm?.let { it.minimum == EUROPE_FM.minimum && it.maximum == EUROPE_FM.maximum && it.step == EUROPE_FM.step } == true
        && (region == null || region == 0)

    private inner class Session(val radio: RadioFeature) {
        fun receive(message: String, update: () -> Unit = {}) {
            main.post {
                if (session === this) {
                    log("RX $message")
                    update()
                    render()
                }
            }
        }

        val callback = object : RadioCallback.Stub() {
            override fun notifyState(b: Byte) = receive("state=$b")
            override fun notifyCurrentFrequency(b: Byte, i: Int, str: String?, i2: Int) =
                receive("frequency band=$b value=$i ps=$str preset=$i2") {
                    station = Frequency(b, str, i)
                    presetPosition = i2.takeIf { it in 1..6 }
                    if (b in 0..2) switchingBand = false
                }
            override fun notifyNearOn(z: Boolean) = receive("near=$z") {
                nearMode = z
                if (requestedNear == z) requestedNear = null
            }
            override fun notifyStereo(z: Boolean) = receive("stereo signal=$z") { stereo = z }
            override fun notifyStereoOn(z: Boolean) = receive("stereo enabled=$z")
            override fun notifyRDSStateChange() = receive("RDS state changed")
            override fun notifyCurrentPTYType(b: Byte) = receive("PTY=$b") { pty = b }
            override fun notifyPrefabFrequency(frequencyArr: Array<out Frequency?>?) =
                receive("presets=${frequencyArr?.contentToString()}") {
                    presets = frequencyArr?.map { it?.frequency } ?: emptyList()
                }
            override fun notifyPrefabPTYType(b: Byte) = receive("preset PTY=$b")
            override fun notifyRadioPoint(radioPointArr: Array<out RadioPoint?>?) =
                receive("bounds=${radioPointArr?.contentToString()}") { updateBounds(radioPointArr) }
            override fun notifyCurrentIsTA(z: Boolean) = receive("TA=$z")
            override fun notifyRdsShowState(z: Boolean) = receive("RDS display=$z")
            override fun notifyRtMessage(str: String?) = receive("RT=$str") { rt = str }
            override fun notifyRadioScanState(i: Int) = receive("scan=$i")
        }
    }

    fun bind() {
        if (closed || bound) return
        val candidate = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                if (connection !== this) return
                rebindAttempts = 0
                val link = Session(RadioFeature.Stub.asInterface(binder))
                session = link
                connectionState = "Connected"
                log("RX connected $name")
                command("registCallback") { it.registCallback(link.callback) }
                command("sendRadioCommand(-1, -1)") { it.sendRadioCommand(-1, -1) }
                refresh()
                main.postDelayed({ if (session === link) refresh() }, 1000)
            }

            override fun onServiceDisconnected(name: ComponentName) {
                if (connection !== this) return
                // Release the connection so a future bind() can run; then try to
                // recover automatically (the service may have been restarted).
                connection = null
                clearSession("Disconnected")
                scheduleRebind()
            }

            override fun onBindingDied(name: ComponentName) {
                if (connection !== this) return
                unbind()
                connectionState = "Binding died. Tap Bind to retry."
                render()
            }

            override fun onNullBinding(name: ComponentName) {
                if (connection !== this) return
                unbind()
                connectionState = "Service returned no Binder"
                render()
            }
        }
        connection = candidate
        connectionState = "Connecting"
        val intent = Intent(RADIO_ACTION).setComponent(ComponentName(RADIO_PACKAGE, "$RADIO_PACKAGE.RadioService"))
        log("TX bindService ${intent.component} action=$RADIO_ACTION")
        try {
            if (!context.bindService(intent, candidate, Context.BIND_AUTO_CREATE)) {
                connection = null
                clearSession("Bind rejected")
            }
        } catch (e: Exception) {
            connection = null
            clearSession("Bind failed")
            logFailure("bindService", e)
        }
        render()
    }

    fun unbind() {
        val oldConnection = connection ?: return
        val previous = session
        connection = null
        clearSession("Disconnected")
        worker.execute {
            if (previous != null) {
                runLogged("unRegistCallback") { previous.radio.unRegistCallback(previous.callback) }
            }
            runLogged("unbindService") { context.unbindService(oldConnection) }
        }
    }

    fun close() {
        if (closed) return
        closed = true
        if (sourceRequested) setAudioSource(false)
        unbind()
        main.removeCallbacksAndMessages(null)
        worker.shutdown()
    }

    private fun clearSession(state: String) {
        session = null
        switchingBand = false
        syncingBank = false
        connectionState = state
        station = null
        pty = null
        stereo = null
        rt = null
        nearMode = null
        requestedNear = null
        fm = null
        am = null
        presets = emptyList()
        presetPosition = null
        log("RX $state")
        render()
    }

    /** Bounded auto-rebind after an unexpected disconnect. */
    private fun scheduleRebind() {
        if (closed) return
        if (rebindAttempts >= 3) {
            log("RX auto-rebind attempts exhausted")
            return
        }
        rebindAttempts++
        val attempt = rebindAttempts
        main.postDelayed({
            if (!closed && !bound) {
                log("RX auto-rebind attempt $attempt")
                bind()
            }
        }, 2000)
    }

    fun refresh() {
        if (closed) return
        readSettings()
        val link = session ?: return
        worker.execute {
            if (session !== link) return@execute
            runLogged("getCurrentFrequency") {
                val value = link.radio.getCurrentFrequency()
                link.receive("currentFrequency=$value") { station = value }
            }
            runLogged("getRadioPoint") {
                val value = link.radio.getRadioPoint()
                link.receive("radioPoint=${value?.contentToString()}") { updateBounds(value) }
            }
            readSeekMode(link)
            runLogged("getPTYType") {
                val value = link.radio.getPTYType()
                link.receive("currentPTY=$value") { pty = value }
            }
            runLogged("getPrefabFrequency") {
                val value = link.radio.getPrefabFrequency()
                link.receive("bank=${value?.contentToString()}") {
                    presets = value?.map { it?.frequency } ?: emptyList()
                }
            }
        }
        render()
    }

    private fun updateBounds(values: Array<out RadioPoint?>?) {
        fm = values?.getOrNull(0)
        am = values?.getOrNull(1)
    }

    private fun readSettings() {
        region = readSetting("mcu_radio_area_current")
        source = readSetting("mcu_current_source")
        // Reconcile our "requested audio" belief: if the MCU now reports a source
        // other than radio, the user (or another app) switched away externally, so
        // we must not keep claiming the radio source — otherwise the AUDIO button
        // shows the wrong state and the next tap re-requests the wrong direction.
        if (sourceRequested && source != 4) {
            sourceRequested = false
            log("RX audio source changed externally to $source — releasing request")
        }
    }

    private fun readSetting(key: String): Int? {
        return try {
            val value = Settings.System.getString(context.contentResolver, key)?.toIntOrNull()
            log("RX Settings.System $key=${value ?: "unavailable"}")
            value
        } catch (e: Exception) {
            logFailure(key, e)
            null
        }
    }

    fun setLocalSeek(local: Boolean) {
        val link = session ?: return
        if (!state.canTuneFm || nearMode == local) return
        requestedNear = local
        render()
        command("setNearOn($local)") { it.setNearOn(local) }
        main.postDelayed({
            if (session !== link || requestedNear != local) return@postDelayed
            worker.execute {
                runLogged("isNearOn") {
                    val actual = link.radio.isNearOn()
                    link.receive("seek mode=$actual") {
                        if (requestedNear == local) {
                            nearMode = actual
                            if (actual != local) log("WARN seek mode request not confirmed")
                        }
                    }
                }
                link.receive("seek mode verification finished") {
                    if (requestedNear == local) requestedNear = null
                }
            }
        }, 1000)
    }

    private fun readSeekMode(link: Session) {
        runLogged("isNearOn") {
            val actual = link.radio.isNearOn()
            link.receive("seek mode=$actual") { if (requestedNear == null) nearMode = actual }
        }
    }

    fun seekUp() = fmCommand("search(true)") { it.search(true) }
    fun seekDown() = fmCommand("search(false)") { it.search(false) }
    fun stepUp() = fmCommand("seek(true)") { it.seek(true) }
    fun stepDown() = fmCommand("seek(false)") { it.seek(false) }
    fun nextPreset() = fmCommand("prefeb(true)") { it.prefeb(true) }
    fun prevPreset() = fmCommand("prefeb(false)") { it.prefeb(false) }

    fun returnToFm() {
        val link = session ?: return
        if (switchingBand || !state.isAm) return
        switchingBand = true
        render()
        command("sendRadioCommand(12, 1) [return to FM]") { it.sendRadioCommand(12, 1) }
        main.postDelayed({
            if (session !== link || !switchingBand) return@postDelayed
            worker.execute {
                runLogged("getCurrentFrequency [FM recovery]") {
                    val actual = link.radio.getCurrentFrequency()
                    link.receive("FM recovery readback=$actual") {
                        if (switchingBand && actual != null) station = actual
                    }
                }
                link.receive("FM recovery verification finished") {
                    if (switchingBand && !state.isFm) log("WARN return to FM not confirmed")
                    switchingBand = false
                }
            }
        }, 2500)
    }

    fun tune(frequency: Int) {
        val band = station?.band ?: return
        if (!state.canTuneFm) return
        val bounds = EUROPE_FM
        if (frequency !in bounds.minimum..bounds.maximum || (frequency - bounds.minimum) % bounds.step != 0) return
        command("setCurrentFrequency($frequency, $band, 0)") { it.setCurrentFrequency(frequency, band, 0) }
    }

    // ── Hardware memory bank + band control ──────────────────────────────────

    /** Stores the current station into hardware preset [slot] (1..6, 0-based on the wire). */
    fun savePreset(slot: Int) {
        val link = session ?: return
        val band = station?.band ?: return
        if (!state.canTuneFm) return
        val zeroBased = (slot.coerceIn(1, 6) - 1).toByte()
        val expectedFreq = station?.frequency
        command("saveCurrentFrequency($zeroBased) [band=$band]") { it.saveCurrentFrequency(zeroBased) }
        // Read the bank back after the MCU writes it, so a silent failure is visible
        // in the log (and the widget's bank view reflects the real hardware).
        main.postDelayed({
            if (session !== link) return@postDelayed
            worker.execute {
                runLogged("getPrefabFrequency [verify save slot=$slot]") {
                    val arr = link.radio.getPrefabFrequency()
                    link.receive("verify bank=${arr?.contentToString()}") {
                        presets = arr?.map { it?.frequency } ?: emptyList()
                        val saved = arr?.getOrNull(zeroBased.toInt())?.frequency
                        log(if (saved == expectedFreq)
                            "savePreset($slot) verified — bank[$zeroBased]=$saved"
                        else
                            "WARN savePreset($slot) NOT verified — bank[$zeroBased]=$saved expected=$expectedFreq")
                    }
                }
            }
        }, 700)
    }

    /** Recalls hardware preset [slot] (1..6). When the bank slot is empty,
     *  [fallbackFreq] (the launcher's own preset frequency) is tuned instead. */
    fun recallPreset(slot: Int, fallbackFreq: Int? = null) {
        val band = station?.band ?: return
        val s = slot.coerceIn(1, 6)
        val freq = presets.getOrNull(s - 1) ?: fallbackFreq ?: run {
            log("WARN recallPreset($slot) skipped — empty slot and no fallback")
            return
        }
        if (!state.canTuneFm) return
        command("setCurrentFrequency($freq, $band, $s) [recall]") { it.setCurrentFrequency(freq, band, s) }
    }

    /** Cycles the band (FM1→FM2→FM3→AM…, backend-defined). */
    fun changeBand() {
        val link = session ?: return
        if (!state.connected) return
        command("changeBand()") { it.changeBand() }
        // Re-read the current frequency and the new band's hardware bank shortly
        // after, so the widget's band view and the steering-wheel recall stay in
        // lock-step with the band the tuner actually landed on.
        main.postDelayed({
            if (session !== link) return@postDelayed
            worker.execute {
                runLogged("getCurrentFrequency [after band change]") {
                    val value = link.radio.getCurrentFrequency()
                    link.receive("band readback=$value") { if (value != null) station = value }
                }
                runLogged("getPrefabFrequency [after band change]") {
                    val value = link.radio.getPrefabFrequency()
                    link.receive("bank readback=${value?.contentToString()}") {
                        presets = value?.map { it?.frequency } ?: emptyList()
                    }
                }
            }
        }, 800)
    }

    /**
     * Writes the launcher's preset frequencies (up to 6) into the CURRENT band's
     * hardware bank, slot by slot. The vendor interface only offers "save the
     * currently-tuned station to slot N", so each entry is tuned then saved.
     * Runs sequentially so the tuner has time to settle between writes.
     */
    fun syncBankToHardware(presets: List<Int>) {
        val band = station?.band ?: return
        if (!state.canTuneFm) return
        if (syncingBank) { log("WARN syncBankToHardware skipped — already in progress"); return }
        // Preserve each slot's original index: filtering empties would otherwise
        // shift later presets into the wrong hardware slots.
        val entries = presets.take(6).mapIndexedNotNull { slot, freq ->
            if (freq > 0) slot to freq else null
        }
        if (entries.isEmpty()) return
        syncingBank = true
        log("TX syncBankToHardware band=$band freqs=${entries.joinToString { it.second.toString() }}")
        var i = 0
        fun step() {
            if (i >= entries.size) {
                syncingBank = false
                log("RX bank sync complete (${entries.size} slots)")
                return
            }
            val (slot, freq) = entries[i]
            command("setCurrentFrequency($freq, $band, 0) [sync]") { it.setCurrentFrequency(freq, band, 0) }
            main.postDelayed({
                command("saveCurrentFrequency($slot) [sync]") { it.saveCurrentFrequency(slot.toByte()) }
                i++
                main.postDelayed({ step() }, 600)
            }, 600)
        }
        step()
    }

    private fun fmCommand(name: String, invoke: (RadioFeature) -> Unit) {
        if (state.canTuneFm) command(name, invoke)
    }


    fun setAudioSource(enable: Boolean) {
        // Always fire the broadcast — the MCU source can change behind our back
        // (another player), so a stale "already requested" belief must not swallow
        // a real re-request. The enable broadcast needs no radio session either.
        try {
            val intent = if (enable) {
                log("TX radio source app=8 operation=1 event=0")
                Intent("com.nwd.action.ACTION_APP_IN_OUT")
                    .putExtra("extra_app_id", 8)
                    .putExtra("extra_app_operation", 1)
                    .putExtra("extra_app_event", 0)
            } else {
                log("TX direct Android source=0")
                Intent("com.nwd.action.ACTION_REQUEST_CHANGE_SOURCE")
                    .putExtra("extra_source_id", 0.toByte())
            }
            context.sendBroadcast(intent.setPackage("com.nwd.kernel"))
            sourceRequested = enable
            // Re-read the MCU source shortly after so the button reflects reality and
            // an external switch clears our stale request state (no auto-retry — that
            // could toggle the source back off).
            main.postDelayed({ readSettings(); render() }, 900)
        } catch (e: Exception) {
            logFailure("audio source enable=$enable", e)
        }
        render()
    }

    private fun command(name: String, invoke: (RadioFeature) -> Unit) {
        val link = session ?: return
        worker.execute {
            if (session === link) runLogged(name) { invoke(link.radio) }
        }
    }

    private fun runLogged(name: String, invoke: () -> Unit) {
        main.post { log("TX $name") }
        try {
            invoke()
        } catch (e: Exception) {
            main.post { logFailure(name, e) }
        }
    }

    private fun logFailure(name: String, e: Exception) = log("ERR $name ${e.javaClass.simpleName}: ${e.message}")

    companion object {
        private const val RADIO_PACKAGE = "com.nwd.radio.service"
        private const val RADIO_ACTION = "com.nwd.radio.service.ACTION_RADIO_SERVICE"
        private val EUROPE_FM = RadioPoint(8750, 10800, 5)
        private val EUROPE_AM = RadioPoint(522, 1620, 9)
    }
}





