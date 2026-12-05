package org.nwdradio.launcher

data class RadioState(
    val bound: Boolean,
    val connected: Boolean,
    val connectionMessage: String,
    val band: Int?,
    val frequency: Int?,
    val rdsProgramService: String?,
    val pty: Int?,
    val stereo: Boolean?,
    val rt: String?,
    val regionId: Int?,
    val europeBoundsMatch: Boolean,
    val audioSource: Int?,
    val localSeek: Boolean?,
    val returningToFm: Boolean,
    val changingSeekMode: Boolean,
    val canReleaseAudioSource: Boolean,
    // Hardware memory bank: the current bank's preset frequencies (slot 0..5,
    // null = empty slot), as reported by the tuner via notifyPrefabFrequency.
    val presets: List<Int?> = emptyList(),
    // Current preset position reported by the tuner (1..6), or null when the
    // station is not a recalled preset (ordinary tune / seek).
    val presetPosition: Int? = null,
) {
    val isFm: Boolean get() = (band ?: -1) in 0..2
    val isAm: Boolean get() = (band ?: -1) in 3..4
    val canTuneFm: Boolean
        get() = connected && isFm && europeBoundsMatch && !returningToFm && !changingSeekMode

    /** Short band label for the reported band byte (0=FM1 … 4=AM2). */
    val bandLabel: String get() = when (band) {
        0 -> "FM1"; 1 -> "FM2"; 2 -> "FM3"; 3 -> "AM1"; 4 -> "AM2"; else -> "—"
    }
}
