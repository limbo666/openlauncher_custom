package com.openlauncher.app.ui.widget

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.openlauncher.app.data.PresetImageMode
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Station artwork resolution by FREQUENCY PATTERN.
 *
 * The old behaviour assigned folder images to presets purely by listing order, which
 * meant adding/renaming a file silently reshuffled every station logo. Now an image is
 * matched to a frequency by looking for that frequency inside the FILE NAME, so the
 * mapping is stable and self-explanatory for the user:
 *
 *   969 Rock FM.png     -> 96.9 MHz  (token "969")   station name "Rock FM"
 *   96.6 Pepper.png     -> 96.6 MHz  (token "96.6")  station name "Pepper"
 *   8800 Μέντα.png      -> 88.00 MHz (token "8800")  station name "Μέντα"
 *   92.90 Cool.png      -> 92.90 MHz (token "92.90") station name "Cool"
 *
 * Accepted forms for a frequency (firmware units, e.g. 9290 = 92.90 MHz):
 *   - "92.90", "92.9", "92,90"       (with a decimal separator)
 *   - "9290", "929"                  (digits, trailing zeros of the fraction dropped)
 *   - "88", "8800", "880" for 88.00  (whole-number frequencies)
 */
internal data class RadioArtwork(val uri: String, val fileName: String)

/** One resolved station image + optional name extracted from the file name. */
internal data class ArtworkMatch(val uri: String, val stationName: String)

private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")

/** Lists image files (URI + display name) inside one SAF directory, sorted by name. */
private fun listImages(context: Context, treeUri: Uri, parentDocId: String): List<RadioArtwork> {
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
    val result = mutableListOf<RadioArtwork>()
    context.contentResolver.query(
        childrenUri,
        arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        ),
        null, null, null
    )?.use { cursor ->
        val idIdx   = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        while (cursor.moveToNext()) {
            val docId = (if (idIdx >= 0) cursor.getString(idIdx) else null) ?: continue
            val mime  = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
            val name  = (if (nameIdx >= 0) cursor.getString(nameIdx) else null) ?: continue
            if (mime != DocumentsContract.Document.MIME_TYPE_DIR &&
                name.substringAfterLast('.', "").lowercase() in IMAGE_EXTENSIONS
            ) {
                result.add(
                    RadioArtwork(
                        uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId).toString(),
                        fileName = name
                    )
                )
            }
        }
    }
    return result.sortedBy { it.fileName.lowercase(Locale.ROOT) }
}

/** Lists image files (URI + display name) in the ROOT of a SAF tree, sorted by name. */
internal fun loadRadioArtwork(context: Context, directoryUri: String): List<RadioArtwork> =
    runCatching {
        if (directoryUri.isEmpty()) return emptyList()
        val treeUri = Uri.parse(directoryUri)
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        listImages(context, treeUri, treeDocId)
    }.getOrDefault(emptyList())

/** Lists image files inside a child subfolder of the tree (e.g. "Full", "Center", "Left"). */
internal fun loadRadioArtworkFromSubfolder(context: Context, directoryUri: String, subfolder: String): List<RadioArtwork> =
    runCatching {
        if (directoryUri.isEmpty() || subfolder.isBlank()) return emptyList()
        val treeUri = Uri.parse(directoryUri)
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        listImages(context, treeUri, "$treeDocId/$subfolder")
    }.getOrDefault(emptyList())

/** The subfolder that holds preset-button artwork for a preset image style. */
internal fun radioImageSubfolder(mode: PresetImageMode): String = when (mode) {
    PresetImageMode.FULL_FACE -> "Full"
    PresetImageMode.CENTER_INSET -> "Center"
    PresetImageMode.LEFT_THUMB -> "Left"
}

/**
 * Loads a station-image directory with the same boot-time retry the widgets used
 * to do inline (SAF permission / storage may not be ready for a moment). Pass a
 * [subfolder] to load a child directory instead of the tree root.
 */
internal suspend fun loadRadioArtworkWithRetry(context: Context, directoryUri: String, subfolder: String? = null): List<RadioArtwork> {
    if (directoryUri.isEmpty()) return emptyList()
    var result = emptyList<RadioArtwork>()
    for (attempt in 0 until 4) {
        result = withContext(Dispatchers.IO) {
            if (subfolder.isNullOrBlank()) loadRadioArtwork(context, directoryUri)
            else loadRadioArtworkFromSubfolder(context, directoryUri, subfolder)
        }
        if (result.isNotEmpty()) break
        delay(1200)
    }
    return result
}

/**
 * Accepted numeric spellings of one frequency, longest (most specific) first.
 * Example 9290 (92.90 MHz) -> ["92.90", "9290", "92.9", "929"]
 * Example 8800 (88.00 MHz) -> ["88.00", "8800", "88.0", "880", "88"]
 */
internal fun frequencyTokens(firmwareFrequency: Int): List<String> {
    if (firmwareFrequency <= 0) return emptyList()
    val mhz = firmwareFrequency / 100.0
    val twoDecimals = String.format(Locale.ROOT, "%.2f", mhz)      // 92.90 / 88.00
    val oneDecimal  = String.format(Locale.ROOT, "%.1f", mhz)      // 92.9  / 88.0
    val digits      = firmwareFrequency.toString()                 // 9290  / 8800
    val tokens = linkedSetOf<String>()
    tokens += twoDecimals
    tokens += digits
    tokens += oneDecimal
    // Compact forms: drop the decimal separator and trailing fraction zeros.
    val compactTrimmed = digits.trimEnd('0').ifEmpty { digits }    // 9290 -> 929 ; 8800 -> 88
    if (compactTrimmed != digits) tokens += compactTrimmed
    if (firmwareFrequency % 100 == 0) {
        tokens += (firmwareFrequency / 100).toString()             // 88
        tokens += (firmwareFrequency / 10).toString()              // 880
    }
    // Longest first so "8800" wins over "880"/"88" for name extraction.
    return tokens.filter { it.isNotBlank() }.sortedByDescending { it.length }
}

private fun nameWithoutExtension(fileName: String): String =
    fileName.substringBeforeLast('.').trim()

/**
 * Finds the image whose file name contains the frequency, and derives the station name
 * from the remainder of the file name. Null when nothing matches.
 */
internal fun matchArtwork(artwork: List<RadioArtwork>, firmwareFrequency: Int): ArtworkMatch? {
    if (firmwareFrequency <= 0 || artwork.isEmpty()) return null
    val tokens = frequencyTokens(firmwareFrequency)
    if (tokens.isEmpty()) return null
    for (token in tokens) {
        // Word-boundary-ish match so "88" does not match inside "1880" — AND so a
        // short token like "107" cannot match the "107" inside "107.3" (which used
        // to leak the ".3" / "3" into the station name). A decimal point counts as
        // part of the number for the boundary in both directions.
        val regex = Regex("(?<![0-9.])" + Regex.escape(token) + "(?![0-9.])")
        val hit = artwork.firstOrNull { regex.containsMatchIn(it.fileName) } ?: continue
        val base = nameWithoutExtension(hit.fileName)
        val match = regex.find(base)
        val name = if (match != null) {
            // Station name = the part after the frequency token (fallback: before it).
            val after = base.substring(match.range.last + 1)
            after.trim().trim('-', '_', '.', '·', '|', ',').trim()
                .ifBlank { base.substring(0, match.range.first).trim().trim('-', '_', '.', '·', '|', ',').trim() }
        } else base
        return ArtworkMatch(uri = hit.uri, stationName = name)
    }
    return null
}

/**
 * Resolves the artwork for a preset: a manually picked image always wins, otherwise the
 * folder image matching the preset's frequency, otherwise nothing.
 */
internal fun presetArtwork(
    artwork: List<RadioArtwork>,
    manualImageUri: String?,
    firmwareFrequency: Int,
    manualName: String?,
    nameIsManual: Boolean = false
): ArtworkMatch? {
    val match = matchArtwork(artwork, firmwareFrequency)
    val uri = manualImageUri?.takeIf { it.isNotBlank() } ?: match?.uri ?: return null
    // Name precedence:
    //  1. A manually renamed preset (the user typed it) always wins.
    //  2. A folder-matched image takes its name from the FILE NAME.
    //  3. A manually picked per-preset image uses the stored name.
    val name = when {
        nameIsManual -> manualName?.takeIf { it.isNotBlank() }.orEmpty()
        manualImageUri.isNullOrBlank() -> match?.stationName.orEmpty()
        else -> manualName?.takeIf { it.isNotBlank() } ?: match?.stationName.orEmpty()
    }
    return ArtworkMatch(uri = uri, stationName = name)
}
