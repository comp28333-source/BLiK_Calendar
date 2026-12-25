package com.blik.calendar.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint as NativePaint
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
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
    cornerPercent: Float = 36f, pressed: Boolean = false, depthPct: Float = 45f,
    shadowPct: Float = 50f, inset: Boolean = false
): Modifier = drawWithCache {
    val shF = ((if (pressed || inset) shadowPct * 0.2f else shadowPct) / 100f).coerceIn(0f, 1f)
    val dpF = ((if (pressed) depthPct * 0.3f else depthPct) / 100f).coerceIn(0f, 1f)
    val cF = (cornerPercent / 100f).coerceIn(0f, 1f)
    val shOff = (shF * 6.5f).dp.toPx(); val blurPx = (shF * 13f).dp.toPx()
    val shDark = if (isDark) Color.Black.copy(0.62f) else Color(0xFF8FA1B8).copy(0.55f)
    val shLight = if (isDark) Color.White.copy(0.06f) else Color.White.copy(0.85f)
    val pDark = NativePaint().apply { isAntiAlias = true; color = shDark.toArgb(); if (blurPx > 0.5f) maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL) }
    val pLight = NativePaint().apply { isAntiAlias = true; color = shLight.toArgb(); if (blurPx > 0.5f) maskFilter = BlurMaskFilter(blurPx * 0.85f, BlurMaskFilter.Blur.NORMAL) }
    val pNeon = NativePaint().apply { isAntiAlias = true; color = accentColor.copy(0.45f).toArgb(); if (blurPx > 0.5f) maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL) }
    onDrawBehind {
        val radPx = minOf(size.width, size.height) * 0.5f * cF; val r = CornerRadius(radPx, radPx)
        val w = size.width; val h = size.height
        if (inset) {
            drawRoundRect(bgColor, Offset.Zero, size, r)
            drawRoundRect(Brush.verticalGradient(listOf(Color.Black.copy(if (isDark) 0.38f else 0.14f), Color.Transparent, Color.White.copy(if (isDark) 0.05f else 0.45f))), Offset.Zero, size, r)
            drawRoundRect(Color.Black.copy(if (isDark) 0.45f else 0.15f), Offset.Zero, size, r, style = Stroke(1.dp.toPx()))
            return@onDrawBehind
        }
        when (style) {
            VisualStyle.NEOMORPHISM, VisualStyle.RELIEF_3D -> {
                val mult = if (style == VisualStyle.RELIEF_3D) 1.25f else 1f
                if (shF > 0.01f) drawIntoCanvas { c -> val nc = c.nativeCanvas
                    nc.drawRoundRect(shOff * mult, shOff * mult, w + shOff * mult, h + shOff * mult, radPx, radPx, pDark)
                    nc.drawRoundRect(-shOff * 0.6f, -shOff * 0.6f, w - shOff * 0.6f, h - shOff * 0.6f, radPx, radPx, pLight)
                }
                drawRoundRect(bgColor, Offset.Zero, size, r)
                if (dpF > 0.02f) {
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy((if (isDark) 0.07f else 0.35f) * dpF), Color.Transparent, Color.Black.copy(0.22f * dpF))), Offset.Zero, size, r)
                    val ins = 1.dp.toPx()
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy((if (isDark) 0.10f else 0.65f) * dpF), Color.Transparent)), Offset(ins, ins), Size((w - ins * 2f).coerceAtLeast(1f), (h - ins * 2f).coerceAtLeast(1f)), CornerRadius((radPx - ins).coerceAtLeast(0f)), style = Stroke(1.dp.toPx()))
                }
                drawRoundRect(Color.Black.copy(if (isDark) 0.42f else 0.14f), Offset.Zero, size, r, style = Stroke(0.9.dp.toPx()))
            }
            VisualStyle.AERO -> {
                if (shF > 0.01f) drawIntoCanvas { it.nativeCanvas.drawRoundRect(0f, shOff * 0.8f, w, h + shOff * 0.8f, radPx, radPx, pDark) }
                drawRoundRect(Brush.verticalGradient(listOf(bgColor, bgColor.copy(0.88f))), Offset.Zero, size, r)
                if (dpF > 0.02f) drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy((if (isDark) 0.22f else 0.68f) * dpF), Color.Transparent), 0f, h * 0.52f), Offset.Zero, Size(w, h * 0.52f), r)
                drawRoundRect(accentColor.copy(0.45f), Offset.Zero, size, r, style = Stroke(1.dp.toPx()))
            }
            VisualStyle.GLASS -> {
                if (shF > 0.01f) drawIntoCanvas { it.nativeCanvas.drawRoundRect(0f, shOff * 0.6f, w, h + shOff * 0.6f, radPx, radPx, pDark) }
                drawRoundRect(bgColor.copy(if (isDark) 0.62f else 0.72f), Offset.Zero, size, r)
                if (dpF > 0.02f) drawRoundRect(Brush.linearGradient(listOf(Color.White.copy((if (isDark) 0.18f else 0.55f) * dpF), Color.Transparent, Color.Black.copy(0.08f * dpF))), Offset.Zero, size, r)
                drawRoundRect(Color.White.copy(if (isDark) 0.24f else 0.78f), Offset.Zero, size, r, style = Stroke(0.9.dp.toPx()))
            }
            VisualStyle.FLAT -> {
                if (shF > 0.01f) drawIntoCanvas { it.nativeCanvas.drawRoundRect(0f, shOff * 0.45f, w, h + shOff * 0.45f, radPx, radPx, pDark) }
                drawRoundRect(bgColor, Offset.Zero, size, r); drawRoundRect((if (isDark) Color.White else Color.Black).copy(0.08f), Offset.Zero, size, r, style = Stroke(0.8.dp.toPx()))
            }
            VisualStyle.CYBER_NEON -> {
                if (shF > 0.01f) drawIntoCanvas { it.nativeCanvas.drawRoundRect(-1f, -1f, w + 1f, h + 1f, radPx, radPx, pNeon) }
                drawRoundRect(bgColor, Offset.Zero, size, r)
                if (dpF > 0.02f) drawRoundRect(Brush.linearGradient(listOf(accentColor.copy(0.18f * dpF), Color.Transparent)), Offset.Zero, size, r)
                drawRoundRect(accentColor.copy(0.85f), Offset.Zero, size, r, style = Stroke(1.1.dp.toPx()))
            }
            VisualStyle.PAPER -> {
                if (shF > 0.01f) drawRoundRect((if (isDark) Color.Black else Color(0xFF4A3D31)).copy(0.35f), Offset(shOff * 0.65f, shOff * 0.65f), size, r)
                drawRoundRect(bgColor, Offset.Zero, size, r); drawRoundRect((if (isDark) Color(0xFFA89B8C) else Color(0xFF4A3D31)).copy(0.55f), Offset.Zero, size, r, style = Stroke(1.1.dp.toPx()))
            }
        }
    }
}

fun copyCalLayoutOnly(src: CalendarSettings, dst: CalendarSettings) = dst.copy(
    header_title_size = src.header_title_size, month_font_size = src.month_font_size,
    month_font_weight = src.month_font_weight, weekday_font_size = src.weekday_font_size,
    weekday_font_weight = src.weekday_font_weight, day_font_size = src.day_font_size,
    day_font_weight = src.day_font_weight, today_font_size = src.today_font_size,
    today_font_weight = src.today_font_weight, other_day_font_size = src.other_day_font_size,
    other_day_font_weight = src.other_day_font_weight, action_btn_font_size = src.action_btn_font_size,
    corner_radius = src.corner_radius, corner_percent = src.corner_percent,
    depth_percent = src.depth_percent, shadow_percent = src.shadow_percent,
    dot_size = src.dot_size, dot_3d_style = src.dot_3d_style,
    note_display_mode = src.note_display_mode, note_font_size = src.note_font_size
)

fun copyTableLayoutOnly(src: TableSettings, dst: TableSettings) = dst.copy(
    year_header_font_size = src.year_header_font_size, year_header_font_weight = src.year_header_font_weight,
    calc_title_font_size = src.calc_title_font_size, calc_field_font_size = src.calc_field_font_size,
    calc_result_font_size = src.calc_result_font_size, table_header_font_size = src.table_header_font_size,
    table_header_font_weight = src.table_header_font_weight, table_month_font_size = src.table_month_font_size,
    table_month_font_weight = src.table_month_font_weight, table_cell_font_size = src.table_cell_font_size,
    table_cell_font_weight = src.table_cell_font_weight, table_result_font_size = src.table_result_font_size,
    table_result_font_weight = src.table_result_font_weight, table_total_font_size = src.table_total_font_size,
    table_total_font_weight = src.table_total_font_weight, table_alltime_font_size = src.table_alltime_font_size,
    table_alltime_font_weight = src.table_alltime_font_weight, table_highlight_row_alpha = src.table_highlight_row_alpha,
    table_highlight_border_alpha = src.table_highlight_border_alpha, table_highlight_border_width = src.table_highlight_border_width,
    table_highlight_font_size = src.table_highlight_font_size, table_highlight_font_weight = src.table_highlight_font_weight,
    table_cells_3d_raised = src.table_cells_3d_raised, gap_year_calc_px = src.gap_year_calc_px,
    gap_calc_table_px = src.gap_calc_table_px, gap_tbl_head_px = src.gap_tbl_head_px,
    gap_tbl_rows_px = src.gap_tbl_rows_px, gap_tbl_totals_px = src.gap_tbl_totals_px,
    gap_totals_between_px = src.gap_totals_between_px
)
