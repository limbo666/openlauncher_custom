package com.openlauncher.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openlauncher.app.R
import com.openlauncher.app.data.AppFont

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_light,   FontWeight.Light),
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_bold,    FontWeight.Medium),
    Font(R.font.jetbrains_mono_bold,    FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_bold,    FontWeight.Bold),
)

val SourceCodePro = FontFamily(
    Font(R.font.source_code_pro_regular, FontWeight.Normal),
    Font(R.font.source_code_pro_bold,    FontWeight.Medium),
    Font(R.font.source_code_pro_bold,    FontWeight.SemiBold),
    Font(R.font.source_code_pro_bold,    FontWeight.Bold),
)

val CalSans = FontFamily(
    Font(R.font.calsans_regular, FontWeight.Normal),
    Font(R.font.calsans_regular, FontWeight.Medium),
    Font(R.font.calsans_regular, FontWeight.SemiBold),
    Font(R.font.calsans_regular, FontWeight.Bold)
)

val FugazOne = FontFamily(
    Font(R.font.fugazone_regular, FontWeight.Normal),
    Font(R.font.fugazone_regular, FontWeight.Medium),
    Font(R.font.fugazone_regular, FontWeight.SemiBold),
    Font(R.font.fugazone_regular, FontWeight.Bold)
)

val Geom = FontFamily(
    Font(R.font.geom_variable, FontWeight.Normal),
    Font(R.font.geom_variable, FontWeight.Medium),
    Font(R.font.geom_variable, FontWeight.SemiBold),
    Font(R.font.geom_variable, FontWeight.Bold)
)

val NotoSansDisplay = FontFamily(
    Font(R.font.notosansdisplay_regular,  FontWeight.Normal),
    Font(R.font.notosansdisplay_semibold, FontWeight.Medium),
    Font(R.font.notosansdisplay_semibold, FontWeight.SemiBold),
    Font(R.font.notosansdisplay_semibold, FontWeight.Bold)
)

val Roboto = FontFamily(
    Font(R.font.roboto_bold,  FontWeight.Normal),
    Font(R.font.roboto_bold,  FontWeight.Medium),
    Font(R.font.roboto_bold,  FontWeight.SemiBold),
    Font(R.font.roboto_bold,  FontWeight.Bold),
    Font(R.font.roboto_black, FontWeight.Black)
)

// VFD-style 14-segment display font — big numeric readouts
val Dseg14Classic = FontFamily(
    Font(R.font.dseg14_classic_regular, FontWeight.Normal),
    Font(R.font.dseg14_classic_regular, FontWeight.Medium),
    Font(R.font.dseg14_classic_regular, FontWeight.SemiBold),
    Font(R.font.dseg14_classic_regular, FontWeight.Bold)
)

// IBM VGA 9x16 bitmap font — 1980s terminal look for general text
val IbmVga9x16 = FontFamily(
    Font(R.font.ibm_vga_9x16, FontWeight.Normal),
    Font(R.font.ibm_vga_9x16, FontWeight.Medium),
    Font(R.font.ibm_vga_9x16, FontWeight.SemiBold),
    Font(R.font.ibm_vga_9x16, FontWeight.Bold)
)

// User-supplied single-weight families (each face serves every weight)
private fun singleWeight(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Normal),
    Font(resId, FontWeight.Medium),
    Font(resId, FontWeight.SemiBold),
    Font(resId, FontWeight.Bold)
)

val Commissioner = singleWeight(R.font.commissioner)
val Didact       = singleWeight(R.font.didact)
val Fira         = singleWeight(R.font.fira)
val Handjet      = singleWeight(R.font.handjet)
val Neohellenic  = singleWeight(R.font.neohellenic)
val Play         = singleWeight(R.font.play)
val Playpen      = singleWeight(R.font.playpen)
val Sansation    = singleWeight(R.font.sansation)
val Tektur       = singleWeight(R.font.tektur)
val Ubuntu       = singleWeight(R.font.ubuntu)

// New user-supplied faces (added with the radio font work)
val Bitcount      = singleWeight(R.font.bitcount_regular)
val BitcountSingle = singleWeight(R.font.bitcount_single_regular)
val Bungee        = singleWeight(R.font.bungee_regular)
val ChangaOne     = singleWeight(R.font.changa_one_regular)
val Chango        = singleWeight(R.font.chango_regular)
val JockeyOne     = singleWeight(R.font.jockey_one_regular)
val NovaSquare    = singleWeight(R.font.nova_square_regular)
val Righteous     = singleWeight(R.font.righteous_regular)

val FontAwesomeRegular = FontFamily(
    Font(R.font.fa_regular_400, FontWeight.Normal)
)

val FontAwesomeSolid = FontFamily(
    Font(R.font.fa_solid_900, FontWeight.Normal),
    Font(R.font.fa_solid_900, FontWeight.Bold)
)

fun AppFont.toFontFamily(): FontFamily = when (this) {
    AppFont.SYSTEM            -> FontFamily.Default
    AppFont.JETBRAINS_MONO    -> JetBrainsMono
    AppFont.SOURCE_CODE_PRO   -> SourceCodePro
    AppFont.CAL_SANS          -> CalSans
    AppFont.FUGAZ_ONE         -> FugazOne
    AppFont.GEOM              -> Geom
    AppFont.NOTO_SANS_DISPLAY -> NotoSansDisplay
    AppFont.ROBOTO            -> Roboto
    AppFont.DSEG14_CLASSIC    -> Dseg14Classic
    AppFont.IBM_VGA_9X16      -> IbmVga9x16
    AppFont.COMMISSIONER      -> Commissioner
    AppFont.DIDACT            -> Didact
    AppFont.FIRA              -> Fira
    AppFont.HANDJET           -> Handjet
    AppFont.NEOHELLENIC       -> Neohellenic
    AppFont.PLAY              -> Play
    AppFont.PLAYPEN           -> Playpen
    AppFont.SANSATION         -> Sansation
    AppFont.TEKTUR            -> Tektur
    AppFont.UBUNTU            -> Ubuntu
    AppFont.BITCOUNT          -> Bitcount
    AppFont.BITCOUNT_SINGLE   -> BitcountSingle
    AppFont.BUNGEE            -> Bungee
    AppFont.CHANGA_ONE        -> ChangaOne
    AppFont.CHANGO            -> Chango
    AppFont.JOCKEY_ONE        -> JockeyOne
    AppFont.NOVA_SQUARE       -> NovaSquare
    AppFont.RIGHTEOUS         -> Righteous
}

fun launcherTypography(bold: Boolean, scale: Float, fontFamily: FontFamily = FontFamily.Default): Typography {
    val weight = if (bold) FontWeight.Bold else FontWeight.Normal
    return Typography(
        displayLarge   = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Light,  fontSize = (57 * scale).sp),
        displayMedium  = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Light,  fontSize = (45 * scale).sp),
        headlineLarge  = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (32 * scale).sp),
        headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (28 * scale).sp),
        headlineSmall  = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (24 * scale).sp),
        titleLarge     = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (22 * scale).sp),
        titleMedium    = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (16 * scale).sp),
        titleSmall     = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (14 * scale).sp),
        bodyLarge      = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (16 * scale).sp),
        bodyMedium     = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (14 * scale).sp),
        bodySmall      = TextStyle(fontFamily = fontFamily, fontWeight = weight,            fontSize = (12 * scale).sp),
        labelLarge     = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (14 * scale).sp),
        labelMedium    = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (12 * scale).sp),
        labelSmall     = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (11 * scale).sp),
    )
}
