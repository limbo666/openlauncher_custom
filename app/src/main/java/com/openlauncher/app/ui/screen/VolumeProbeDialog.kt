package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.openlauncher.app.util.FileLog
import com.openlauncher.app.util.TapSound
import com.openlauncher.app.util.VolumeController
import com.openlauncher.app.util.readVolumeProbe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Volume diagnostics dialog, styled like the launcher's other dialogs (raw dialog-scale
 * typography; the app-wide scale is applied globally via LocalDensity in MainActivity).
 * Diagnostics only — never saves or changes the configured protocol.
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun VolumeProbeDialog(accent: Color, isDayMode: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current

    val dialogBg     = if (isDayMode) Color(0xFFFFFFFF) else Color(0xFF111111)
    val dialogBorder = if (isDayMode) Color(0xFFDDE1E5) else Color(0xFF222222)
    val textColor    = if (isDayMode) Color(0xFF111111) else Color(0xFFEEEEEE)
    val subColor     = if (isDayMode) Color(0xFF666666) else Color(0xFF888888)

    var readback by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var commandSummary by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<String?>("REFRESH") }

    LaunchedEffect(pendingAction) {
        val action = pendingAction ?: return@LaunchedEffect
        val before = withContext(Dispatchers.IO) { readVolumeProbe(context) }
        if (action == "REFRESH") {
            commandSummary = null
            readback = before
        } else {
            val level = VolumeController.level.value ?: 0
            val requested = when (action) {
                "PROBE +1" -> level + 1
                "PROBE -1" -> level - 1
                else -> 5
            }
            val protocol = VolumeController.vendor.value
            val target = requested.coerceIn(0, VolumeController.max.value)
            VolumeController.set(context, target)
            val after = withContext(Dispatchers.IO) { readVolumeProbe(context) }
            val changes = before.mapValues { (key, value) -> "$value -> ${after[key]}" }
            commandSummary = "$action · protocol=$protocol · sent=$target"
            readback = changes
            FileLog.log("VolumeProbe", "$commandSummary · ${changes.entries.joinToString { "${it.key}=${it.value}" }}")
        }
        pendingAction = null
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(dialogBg)
                .border(1.dp, dialogBorder, RoundedCornerShape(8.dp))
                .padding(16.dp)
                .widthIn(min = 320.dp, max = 440.dp)
                .heightIn(max = 520.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "VOLUME PROBE",
                        color = textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        "Live MCU readouts · commands are sent, never saved",
                        color = subColor,
                        fontSize = 9.sp
                    )
                }
                IconButton(onClick = { TapSound.play(); onDismiss() }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, null, tint = subColor, modifier = Modifier.size(15.dp))
                }
            }

            commandSummary?.let {
                Text(
                    it,
                    color = textColor,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                if (readback.isEmpty()) {
                    Text("Reading volume…", color = subColor, fontSize = 10.sp)
                }
                for ((key, value) in readback) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(key, color = subColor, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            value,
                            color = textColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (action in listOf("REFRESH", "PROBE +1", "PROBE -1", "SET 5")) {
                    ProbeAction(label = action, enabled = pendingAction == null, accent = accent, subColor = subColor) {
                        pendingAction = action
                    }
                }
            }

            Spacer(Modifier.padding(top = 10.dp))
            val doneText = if (luma(accent) > 0.5f) Color.Black else Color.White
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                        .clickable { TapSound.play(); onDismiss() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        "DONE",
                        color = doneText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

private fun luma(c: Color): Float = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue

@Composable
private fun ProbeAction(
    label: String,
    enabled: Boolean,
    accent: Color,
    subColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, if (enabled) accent.copy(alpha = 0.6f) else subColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .clickable(enabled = enabled) { TapSound.play(); onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            color = if (enabled) accent else subColor.copy(alpha = 0.5f),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
