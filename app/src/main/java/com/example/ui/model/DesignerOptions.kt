package com.example.ui.model

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import com.example.ui.theme.TajawalFontFamily

enum class DesignerFont(
    val id: String,
    @param:StringRes val labelRes: Int,
    @param:FontRes val fontRes: Int,
    val fontFamily: FontFamily
) {
    AMIRI("amiri", R.string.designer_font_amiri, R.font.amiri, AmiriFontFamily),
    CAIRO("cairo", R.string.designer_font_cairo, R.font.cairo, CairoFontFamily),
    TAJAWAL("tajawal", R.string.designer_font_tajawal, R.font.tajawal, TajawalFontFamily),
    REEM_KUFI("kufi", R.string.designer_font_kufi, R.font.reem_kufi, ReemKufiFontFamily),
    NASKH("naskh", R.string.designer_font_naskh, R.font.noto_naskh_arabic, NotoNaskhFontFamily)
}

enum class DesignerBackground(
    val id: String,
    @param:StringRes val labelRes: Int,
    val colors: List<Color>,
    @param:DrawableRes val imageRes: Int? = null,
    val overlayAlpha: Float = 0.42f,
    val defaultTextColor: Color = Color(0xFFF7F4FC)
) {
    COSMOS(
        id = "cosmos",
        labelRes = R.string.designer_bg_cosmos,
        colors = listOf(Color(0xFF0A0810), Color(0xFF3B126E), Color(0xFF140D24)),
        imageRes = R.drawable.img_hero_cosmos,
        overlayAlpha = 0.36f
    ),
    MIDNIGHT_ARCH(
        id = "arch",
        labelRes = R.string.designer_bg_arch,
        colors = listOf(Color(0xFF0F0B1A), Color(0xFF3A1862), Color(0xFF090710)),
        imageRes = R.drawable.img_bg_midnight_arch,
        overlayAlpha = 0.30f
    ),
    PURPLE_SILK(
        id = "silk",
        labelRes = R.string.designer_bg_silk,
        colors = listOf(Color(0xFF160B29), Color(0xFF581C87), Color(0xFF0B0714)),
        imageRes = R.drawable.img_bg_purple_silk,
        overlayAlpha = 0.38f
    ),
    DESERT_DUSK(
        id = "desert",
        labelRes = R.string.designer_bg_desert,
        colors = listOf(Color(0xFF0E0E1A), Color(0xFF4C3366), Color(0xFF130E1D)),
        imageRes = R.drawable.img_bg_desert_dusk,
        overlayAlpha = 0.28f
    ),
    OBSIDIAN(
        id = "obsidian",
        labelRes = R.string.designer_bg_obsidian,
        colors = listOf(Color(0xFF09070F), Color(0xFF1F1336), Color(0xFF09070F))
    ),
    ROYAL_PLUM(
        id = "plum",
        labelRes = R.string.designer_bg_plum,
        colors = listOf(Color(0xFF2E1065), Color(0xFF6D28D9), Color(0xFF16092B))
    ),
    MIDNIGHT_BLUE(
        id = "midnight",
        labelRes = R.string.designer_bg_midnight,
        colors = listOf(Color(0xFF0B132B), Color(0xFF1E1B4B), Color(0xFF311B5C))
    ),
    DEEP_EMERALD(
        id = "emerald",
        labelRes = R.string.designer_bg_emerald,
        colors = listOf(Color(0xFF082026), Color(0xFF134E4A), Color(0xFF120E1F))
    ),
    IVORY_DUSK(
        id = "ivory",
        labelRes = R.string.designer_bg_champagne,
        colors = listOf(Color(0xFFF6F0FA), Color(0xFFE9D8FD), Color(0xFFFBF7FF)),
        defaultTextColor = Color(0xFF1E1233)
    )
}

enum class DesignerAlign(
    val textAlign: TextAlign,
    val androidAlign: android.text.Layout.Alignment,
    @param:StringRes val labelRes: Int
) {
    CENTER(TextAlign.Center, android.text.Layout.Alignment.ALIGN_CENTER, R.string.designer_align_center),
    RIGHT(TextAlign.Right, android.text.Layout.Alignment.ALIGN_NORMAL, R.string.designer_align_right),
    LEFT(TextAlign.Left, android.text.Layout.Alignment.ALIGN_OPPOSITE, R.string.designer_align_left)
}

object DesignerPalette {
    val textColors: List<Color> = listOf(
        Color(0xFFF7F4FC), // Pearl White
        Color(0xFFF3D8A8), // Champagne Gold
        Color(0xFFE9D5FF), // Soft Lavender
        Color(0xFFC084FC), // Orchid Purple
        Color(0xFFF9A8D4), // Rose Quartz
        Color(0xFF93C5FD), // Mist Blue
        Color(0xFF6EE7B7), // Soft Mint
        Color(0xFF1E1233)  // Deep Obsidian Ink
    )
}
