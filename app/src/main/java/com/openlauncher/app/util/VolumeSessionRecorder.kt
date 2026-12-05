package com.openlauncher.app.util

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.provider.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private val volumeProbeKeys = listOf(
    "mcu_system_volume", "mcu_mute_state", "av_volume", "mcu_volume_min", "mcu_volume_max", "mcu_max_volume"
)

internal fun readVolumeProbe(context: Context): Map<String, String> = buildMap {
    fun read(label: String, value: () -> Any?) {
        put(label, runCatching(value).getOrNull()?.toString() ?: "unavailable")
    }
    for (key in volumeProbeKeys) {
        read(key) { Settings.System.getString(context.contentResolver, key) }
    }
    val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    read("STREAM_MUSIC current") { audio?.getStreamVolume(AudioManager.STREAM_MUSIC) }
    read("STREAM_MUSIC max") { audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) }
    read("Settings.System.canWrite") { Settings.System.canWrite(context) }
}

/** Process-scoped so sampling continues while the driver returns to the home widget. */
internal object VolumeSessionRecorder {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val active = MutableStateFlow(false)
    val recording = active.asStateFlow()

    fun start(context: Context) {
        if (!FileLog.enabled || !active.compareAndSet(false, true)) return
        val app = context.applicationContext
        scope.launch {
            try {
                var previous = readVolumeProbe(app)
                val canWrite = previous.getValue("Settings.System.canWrite")
                FileLog.log(
                    "VolumeSession",
                    "VolumeSession START protocol=${VolumeController.vendor.value} " +
                        "level=${VolumeController.level.value} max=${VolumeController.max.value} canWrite=$canWrite"
                )
                FileLog.log("VolumeSession", "BASELINE ${previous.entries.joinToString()}")

                val start = SystemClock.elapsedRealtime()
                for (elapsed in 500L..30_000L step 500L) {
                    delay((start + elapsed - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
                    val current = readVolumeProbe(app)
                    val changes = current.filter { (key, value) -> previous[key] != value }
                    if (changes.isNotEmpty()) {
                        val details = changes.entries.joinToString { (key, value) ->
                            "$key=${previous[key]} → $value"
                        }
                        FileLog.log("VolumeSession", "CHANGE $details")
                    }
                    previous = current
                }
            } finally {
                FileLog.log("VolumeSession", "VolumeSession END level=${VolumeController.level.value}")
                active.value = false
            }
        }
    }
}
