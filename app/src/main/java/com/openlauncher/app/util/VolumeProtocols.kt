package com.openlauncher.app.util

import android.content.Context
import android.content.Intent
import android.media.AudioManager

/**
 * A single way of commanding the head-unit volume. Each protocol is a probe: applying it
 * to a unit that does not listen is harmless (the broadcast has no receiver), while
 * applying it to the right unit changes the audible volume. That makes the calibration
 * wizard a safe "try them all and see which one sticks" detector.
 */
data class VolumeProtocol(
    val id: String,
    val name: String,
    val detail: String,
    val max: Int,
    val apply: (Context, Int) -> Unit
)

object VolumeProtocols {
    const val AUTO = "auto"

    /**
     * Current, device-verified NWD route: the factory settings service (broadcasts).
     * The id `nwd_system` is kept because users who calibrated on 0.9.189+ have it saved;
     * it must keep meaning the working factory route (migration-safe).
     */
    internal const val NWD_SYSTEM = "nwd_system"

    /** Legacy NWD route: direct Settings.System write (max 30). Kept as a probe. */
    internal const val NWD_LEGACY = "nwd_legacy"

    private const val NWD_SETTINGS_PACKAGE = "com.nwd.setting.service"

    internal fun isNwdRoute(id: String): Boolean = id == NWD_SYSTEM || id == NWD_LEGACY

    internal fun nwdMax(context: Context, fallback: Int): Int =
        android.provider.Settings.System.getInt(context.contentResolver, "mcu_max_volume", fallback)
            .takeIf { it > 0 } ?: fallback

    internal fun setNwdMute(context: Context, muted: Boolean) {
        context.sendBroadcast(Intent("com.nwd.action.ACTION_SET_MUTE")
            .setPackage(NWD_SETTINGS_PACKAGE).putExtra("extra_mute", muted))
    }

    /**
     * The well-known head-unit volume channels, ordered most-likely first:
     *  - stream      : standard Android STREAM_MUSIC (phones, emulators)
     *  - nwd_service : NWD/Qualcomm factory volume service (verified on the G5)
     *  - nwd_system  : NWD legacy Settings.System write (kept as a probe)
     *  - microntek / forfan / fyt / hct : Rockchip & friends broadcasts
     *  - av_volume / amp_volume / mcu_volume : Rockchip audio HAL parameters
     */
    val all: List<VolumeProtocol> = listOf(
        VolumeProtocol(
            id = "stream",
            name = "Standard Android (STREAM_MUSIC)",
            detail = "Normal Android audio stream. Typically works on emulators, phones and Qualcomm/Snapdragon units.",
            max = 100
        ) { ctx, v ->
            (ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0)
        },
        VolumeProtocol(
            id = NWD_SYSTEM,
            name = "NWD factory volume service",
            detail = "NWD / Qualcomm units — requests volume and mute through the factory settings service (verified on the G5).",
            max = 40
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.nwd.action.ACTION_REQUEST_SET_SYSTEM_VOLUME")
                .setPackage(NWD_SETTINGS_PACKAGE).putExtra("extra_volume", v))
        },
        VolumeProtocol(
            id = NWD_LEGACY,
            name = "NWD settings write (legacy)",
            detail = "NWD / Qualcomm units — direct Settings.System write. Rejected by newer firmware; kept as a fallback probe.",
            max = 30
        ) { ctx, v ->
            val cr = ctx.contentResolver
            android.provider.Settings.System.putInt(cr, "mcu_system_volume", v.coerceIn(0, 30))
            android.provider.Settings.System.putInt(cr, "mcu_mute_state", if (v == 0) 1 else 0)
        },
        VolumeProtocol(
            id = "microntek",
            name = "Microntek / MTC",
            detail = "Rockchip MTC units — broadcast com.microntek.volumechange (extra volume, 0-30).",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.microntek.volumechange").putExtra("volume", v))
        },
        VolumeProtocol(
            id = "forfan",
            name = "Junsun / forfan",
            detail = "Junsun & forfan units — broadcast forfan.intent.action.VOLUMESET (extra volume).",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("forfan.intent.action.VOLUMESET").putExtra("volume", v))
        },
        VolumeProtocol(
            id = "fyt",
            name = "FYT / Joying / SYU",
            detail = "FYT-based units — broadcast com.syu.volumechange (extra volume).",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.syu.volumechange").putExtra("volume", v))
        },
        VolumeProtocol(
            id = "hct",
            name = "HCT",
            detail = "HCT units — broadcast com.hct.volumechange (extra volume). Experimental.",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.hct.volumechange").putExtra("volume", v))
        },
        VolumeProtocol(
            id = "av_volume",
            name = "Rockchip av_volume",
            detail = "Rockchip audio HAL parameter AudioManager.setParameters(\"av_volume=N\"). Experimental.",
            max = 30
        ) { ctx, v ->
            (ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.setParameters("av_volume=$v")
        },
        VolumeProtocol(
            id = "microntek_alt",
            name = "Microntek (alt key \"vol\")",
            detail = "Same broadcast with the volume in an extra named \"vol\". Experimental.",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.microntek.volumechange").putExtra("vol", v))
        },
        VolumeProtocol(
            id = "amp_volume",
            name = "Rockchip amp_volume",
            detail = "Audio HAL parameter AudioManager.setParameters(\"amp_volume=N\"). Experimental.",
            max = 30
        ) { ctx, v ->
            (ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.setParameters("amp_volume=$v")
        },
        VolumeProtocol(
            id = "mcu_volume",
            name = "MCU volume parameter",
            detail = "Audio HAL parameter AudioManager.setParameters(\"mcu_volume=N\"). Experimental.",
            max = 30
        ) { ctx, v ->
            (ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.setParameters("mcu_volume=$v")
        },
        VolumeProtocol(
            id = "microntek_volset",
            name = "Microntek VOLUME_SET (0-30)",
            detail = "com.microntek.VOLUME_SET with extra volume 0-30 — the documented MTC control action.",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.microntek.VOLUME_SET").putExtra("volume", v.coerceIn(0, 30)))
        },
        VolumeProtocol(
            id = "microntek_volset100",
            name = "Microntek VOLUME_SET (0-100)",
            detail = "Same action but the extra is scaled to 0-100 (older firmware scale).",
            max = 30
        ) { ctx, v ->
            val scaled = (v.coerceIn(0, 30) * 100) / 30
            ctx.sendBroadcast(Intent("com.microntek.VOLUME_SET").putExtra("volume", scaled))
        },
        VolumeProtocol(
            id = "microntek_control",
            name = "Microntek control.volume",
            detail = "com.microntek.control.volume with extra volume 0-30. Experimental.",
            max = 30
        ) { ctx, v ->
            ctx.sendBroadcast(Intent("com.microntek.control.volume").putExtra("volume", v.coerceIn(0, 30)))
        }
    )

    fun byId(id: String): VolumeProtocol = all.firstOrNull { it.id == id } ?: all.first()

    fun isKnown(id: String): Boolean = id == AUTO || all.any { it.id == id }
}
