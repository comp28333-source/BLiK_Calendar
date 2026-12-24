package com.blik.calendar.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.blik.calendar.model.CalendarSettings
import com.blik.calendar.model.TableSettings
import com.blik.calendar.model.VisualStyle

fun parseColorSafe(hex: String, fallback: Color = Color(0xFF202630)): Color = runCatching {
    val clean = hex.trim().removePrefix("#")
    when (clean.length) {
        6 -> Color(("FF$clean").toLong(16))
        8 -> Color(clean.toLong(16))
        else -> fallback
    }
}.getOrDefault(fallback)

fun colorToHex(c: Color): String = String.format("#%06X", 0xFFFFFF and c.toArgb())

private data class Pal(
    val bg: String, val surf: String, val alt: String, val inp: String,
    val txt: String, val mut: String, val acc: String, val accC: String,
    val wkBg: String, val wkTxt: String, val tot: String, val rad: Int
)
private fun palFor(style: VisualStyle, dark: Boolean): Pal = when (style) {
    VisualStyle.NEOMORPHISM -> if (dark)
        Pal("#181C23","#202630","#262D39","#191E26","#EEF2F7","#8D99AB","#007AFF","#FFFFFF","#3B2020","#FC8181","#FC8181",14)
    else
        Pal("#E5EBF2","#E8EDF4","#DFE6EF","#DDE4ED","#283344","#68778C","#007AFF","#FFFFFF","#FFE3E3","#B91C1C","#DC2626",14)
    VisualStyle.AERO -> if (dark)
        Pal("#0C1926","#14283D","#1B3652","#0F2031","#E6F4FF","#8AB4D8","#29B6F6","#07131D","#3B1D26","#FF8A9E","#FF758F",10)
    else
        Pal("#D8ECFA","#EAF5FD","#CFE6F7","#E2F1FC","#14314A","#4A6E8C","#0288D1","#FFFFFF","#FFE0E6","#B01E3A","#C62828",10)
    VisualStyle.GLASS -> if (dark)
        Pal("#101522","#1E273B","#28344E","#172032","#F0F5FF","#95A6C4","#64B5F6","#0B192C","#3E2030","#FF8DA1","#FF8095",16)
    else
        Pal("#DFE9F5","#F3F8FE","#E1ECFA","#E9F2FC","#1D2A3F","#5E7290","#1E88E5","#FFFFFF","#FFE2E8","#B82240","#D32F2F",16)
    VisualStyle.RELIEF_3D -> if (dark)
        Pal("#1C1F26","#272B34","#313642","#1E222A","#F3F5F8","#9AA2B1","#FF9800","#1A1205","#3F2222","#FF8A80","#FF7043",12)
    else
        Pal("#DCE1E8","#EDF0F5","#D3D9E2","#E2E6ED","#242A35","#5F6A7D","#E65100","#FFFFFF","#FFE4E1","#B71C1C","#D84315",12)
    VisualStyle.FLAT -> if (dark)
        Pal("#121212","#1E1E1E","#2A2A2A","#171717","#F5F5F5","#9E9E9E","#3B82F6","#FFFFFF","#381E22","#F87171","#EF4444",10)
    else
        Pal("#F5F7FA","#FFFFFF","#ECEFF4","#F0F3F8","#1F2937","#6B7280","#2563EB","#FFFFFF","#FEE2E2","#B91C1C","#DC2626",10)
    VisualStyle.CYBER_NEON -> if (dark)
        Pal("#090B12","#111524","#181F36","#0D101B","#E0FCFF","#7A8FB5","#00F5D4","#041B18","#2E1226","#FF4D8D","#FF4D8D",8)
    else
        Pal("#EEF2FF","#FFFFFF","#E0E7FF","#F5F7FF","#1E1B4B","#6366F1","#7C3AED","#FFFFFF","#FCE7F3","#BE185D","#E11D48",8)
    VisualStyle.PAPER -> if (dark)
        Pal("#1F1C18","#2A2520","#352F28","#231F1A","#F2E9DC","#A89B8C","#E07A5F","#1D120D","#3B2320","#F28482","#E76F51",6)
    else
        Pal("#F4EFE6","#FBF8F1","#EAE1D0","#EFE8DA","#2F261E","#786A5B","#B54935","#FFFFFF","#F9DFDC","#9E2A2B","#B54935",6)
}
fun buildCalendarPreset(style: VisualStyle, dark: Boolean): CalendarSettings {
    val p = palFor(style, dark)
    return CalendarSettings(
        bg_main = p.bg, card_bg = p.surf, accent_color = p.acc, header_title_color = p.txt,
        month_cell_color = p.surf, month_font_color = p.txt,
        weekday_cell_color = p.alt, weekday_font_color = p.mut,
        day_cell_color = p.surf, day_font_color = p.txt,
        today_cell_color = p.acc, today_font_color = p.accC,
        other_cell_color = p.inp, other_day_font_color = p.mut,
        weekend_cell_color = p.wkBg, weekend_font_color = p.wkTxt,
        action_btn_bg = p.surf, action_btn_text_color = p.txt, corner_radius = p.rad
    )
}
fun buildTablePreset(style: VisualStyle, dark: Boolean): TableSettings {
    val p = palFor(style, dark)
    return TableSettings(
        table_bg = p.inp, year_header_bg = p.surf, year_header_font_color = p.txt,
        calc_box_bg = p.surf, calc_title_color = p.acc, calc_field_bg = p.inp, calc_field_text_color = p.txt,
        calc_result_bg = p.inp, calc_result_color = p.acc,
        table_header_bg = p.alt, table_header_font_color = p.mut,
        table_month_cell_bg = p.surf, table_month_font_color = p.txt,
        table_cell_bg = p.surf, table_cell_font_color = p.txt,
        table_result_cell_bg = p.inp, table_result_font_color = p.acc,
        table_total_cell_bg = p.alt, table_total_font_color = p.tot,
        table_alltime_cell_bg = p.alt, table_alltime_font_color = p.acc,
        table_highlight_row_bg = p.acc, table_highlight_border_color = p.acc,
        table_highlight_font_color = p.txt
    )
}
fun Modifier.styledSurface(
    style: VisualStyle, bgColor: Color, accentColor: Color, isDark: Boolean,
    cornerDp: Dp = 12.dp, pressed: Boolean = false, depthDp: Float = 3f, shadowDp: Float = 4f
): Modifier = drawWithCache {
    val r = CornerRadius(cornerDp.toPx(), cornerDp.toPx())
    val shPx = (if (pressed) shadowDp * 0.25f else shadowDp).coerceAtLeast(0f).dp.toPx()
    val dpPx = (if (pressed) depthDp * 0.3f else depthDp).coerceAtLeast(0f).dp.toPx()
    val dAlpha = (depthDp / 12f).coerceIn(0f, 1f)
    val shDark = if (isDark) Color.Black.copy(0.58f) else Color(0xFF9AA8BC).copy(0.5f)
    val shLight = if (isDark) Color.White.copy(0.10f + 0.14f * dAlpha) else Color.White.copy(0.75f + 0.2f * dAlpha)
    onDrawBehind {
        when (style) {
            VisualStyle.NEOMORPHISM -> {
                if (shPx > 0.5f) {
                    drawRoundRect(shDark.copy(0.35f), Offset(shPx, shPx), size, r)
                    drawRoundRect(shDark.copy(0.22f), Offset(shPx * 0.55f, shPx * 0.55f), size, r)
                    drawRoundRect(shLight.copy(0.45f), Offset(-shPx * 0.7f, -shPx * 0.7f), size, r)
                }
                drawRoundRect(bgColor, Offset.Zero, size, r)
                if (dpPx > 0.5f) {
                    drawRoundRect(Brush.verticalGradient(listOf(shLight.copy(0.22f * dAlpha), Color.Transparent, shDark.copy(0.2f * dAlpha))), Offset.Zero, size, r)
                    drawRoundRect(shLight.copy(0.3f), Offset.Zero, size, r, style = Stroke((0.5f + depthDp * 0.18f).dp.toPx()))
                }
            }
            VisualStyle.AERO -> {
                if (shPx > 0.5f) drawRoundRect(shDark.copy(0.45f), Offset(0f, shPx * 0.65f), size, r)
                drawRoundRect(Brush.verticalGradient(listOf(bgColor, bgColor.copy(0.84f))), Offset.Zero, size, r)
                if (dpPx > 0.5f) drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy((if (isDark) 0.12f else 0.45f) + 0.3f * dAlpha), Color.Transparent), 0f, size.height * 0.55f), Offset.Zero, Size(size.width, size.height * 0.55f), r)
                drawRoundRect(accentColor.copy(0.45f), Offset.Zero, size, r, style = Stroke((0.8f + depthDp * 0.12f).dp.toPx()))
            }
            VisualStyle.GLASS -> {
                if (shPx > 0.5f) drawRoundRect(shDark.copy(0.3f), Offset(0f, shPx * 0.5f), size, r)
                drawRoundRect(bgColor.copy(if (isDark) 0.66f else 0.74f), Offset.Zero, size, r)
                if (dpPx > 0.5f) drawRoundRect(Brush.linearGradient(listOf(Color.White.copy((if (isDark) 0.1f else 0.35f) + 0.3f * dAlpha), Color.Transparent)), Offset.Zero, size, r)
                drawRoundRect(Color.White.copy(if (isDark) 0.22f else 0.75f), Offset.Zero, size, r, style = Stroke((0.7f + depthDp * 0.14f).dp.toPx()))
            }
            VisualStyle.RELIEF_3D -> {
                if (shPx > 0.5f) {
                    drawRoundRect(shDark.copy(0.28f), Offset(shPx, shPx * 1.15f), size, r)
                    drawRoundRect(shDark.copy(0.5f), Offset(shPx * 0.55f, shPx * 0.65f), size, r)
                }
                drawRoundRect(Brush.verticalGradient(listOf(bgColor, bgColor.copy((0.96f - 0.18f * dAlpha).coerceIn(0.7f, 1f)))), Offset.Zero, size, r)
                if (dpPx > 0.5f) {
                    drawRoundRect(Brush.verticalGradient(listOf(shLight.copy(0.35f * dAlpha), Color.Transparent), 0f, size.height * 0.45f), Offset.Zero, Size(size.width, size.height * 0.45f), r)
                    drawRoundRect(shLight.copy(0.55f), Offset(0.5f, 0.5f), size, r, style = Stroke((0.8f + depthDp * 0.28f).dp.toPx()))
                }
            }
            VisualStyle.FLAT -> {
                if (shPx > 0.5f) drawRoundRect(shDark.copy(0.2f), Offset(0f, shPx * 0.35f), size, r)
                drawRoundRect(bgColor, Offset.Zero, size, r)
                drawRoundRect((if (isDark) Color.White else Color.Black).copy(0.08f), Offset.Zero, size, r, style = Stroke(1.dp.toPx()))
            }
            VisualStyle.CYBER_NEON -> {
                if (shPx > 0.5f) drawRoundRect(accentColor.copy(0.2f), Offset.Zero, size, r, style = Stroke((1f + shadowDp * 0.6f).dp.toPx()))
                drawRoundRect(bgColor, Offset.Zero, size, r)
                drawRoundRect(accentColor.copy(0.85f), Offset.Zero, size, r, style = Stroke((0.8f + depthDp * 0.15f).dp.toPx()))
            }
            VisualStyle.PAPER -> {
                if (shPx > 0.5f) drawRoundRect((if (isDark) Color.Black else Color(0xFF4A3D31)).copy(0.35f), Offset(shPx * 0.65f, shPx * 0.65f), size, r)
                drawRoundRect(bgColor, Offset.Zero, size, r)
                drawRoundRect((if (isDark) Color(0xFFA89B8C) else Color(0xFF4A3D31)).copy(0.55f), Offset.Zero, size, r, style = Stroke((0.8f + depthDp * 0.14f).dp.toPx()))
            }
        }
    }
}
