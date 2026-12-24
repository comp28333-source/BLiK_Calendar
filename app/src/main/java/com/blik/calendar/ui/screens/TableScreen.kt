package com.blik.calendar.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.blik.calendar.data.DateMath
import com.blik.calendar.model.*
import com.blik.calendar.theme.*
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.*
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun TableScreen(ctrl: CalendarController, onClose: () -> Unit, onOpenTableSettings: () -> Unit) {
    val ts = ctrl.tableSettings; val cs = ctrl.calSettings
    val bgMain = parseColorSafe(cs.bg_main); val acc = parseColorSafe(cs.accent_color); val cPct = ctrl.calSettings.corner_percent; val dPct = ctrl.calSettings.depth_percent; val sPct = ctrl.calSettings.shadow_percent
    var pickerTarget by remember { mutableStateOf<Boolean?>(null) }
    var askClearYear by remember { mutableStateOf(false) }
    val d = LocalDensity.current; fun px(v: Int) = with(d) { v.coerceIn(0, 80).toDp() }
    Column(Modifier.fillMaxSize().background(bgMain).statusBarsPadding().navigationBarsPadding().padding(10.dp)) {
        Row(Modifier.fillMaxWidth().styledSurface(ctrl.visualStyle, parseColorSafe(ts.year_header_bg), acc, ctrl.isDark, ctrl.calSettings.corner_percent * 0.55f, false, ctrl.calSettings.depth_percent, ctrl.calSettings.shadow_percent).padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StyledButton("💾", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.size(36.dp), 15) { ctrl.showToast("Таблица сохранена"); onClose() }
                StyledButton("✕", ctrl.visualStyle, Color(0xFFEF5350), Color(0xFF2E0808), acc, ctrl.isDark, Modifier.size(36.dp), 15) { onClose() }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StyledButton("<", ctrl.visualStyle, parseColorSafe(ts.year_header_bg), parseColorSafe(ts.year_header_font_color), acc, ctrl.isDark, Modifier.size(32.dp), 14) { ctrl.calYear-- }
                Text("${ctrl.calYear} ГОД", color = parseColorSafe(ts.year_header_font_color), fontSize = ts.year_header_font_size.sp, fontWeight = if (ts.year_header_font_weight) FontWeight.ExtraBold else FontWeight.Normal)
                StyledButton(">", ctrl.visualStyle, parseColorSafe(ts.year_header_bg), parseColorSafe(ts.year_header_font_color), acc, ctrl.isDark, Modifier.size(32.dp), 14) { ctrl.calYear++ }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StyledButton("🗑", ctrl.visualStyle, parseColorSafe(ts.year_header_bg), Color(0xFFEF4444), acc, ctrl.isDark, Modifier.size(36.dp), 14) { askClearYear = true }
                StyledButton("⚙", ctrl.visualStyle, parseColorSafe(ts.year_header_bg), parseColorSafe(ts.year_header_font_color), acc, ctrl.isDark, Modifier.size(36.dp), 15) { onOpenTableSettings() }
            }
        }
        Spacer(Modifier.height(px(ts.gap_year_calc_px)))
        PeriodCalcCard(ctrl, ts, acc) { pickerTarget = it }
        Spacer(Modifier.height(px(ts.gap_calc_table_px)))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).styledSurface(ctrl.visualStyle, parseColorSafe(ts.table_bg), acc, ctrl.isDark, ctrl.calSettings.corner_percent * 0.55f, false, ctrl.calSettings.depth_percent, ctrl.calSettings.shadow_percent).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            TableContent(ctrl, ts)
        }
    }
    pickerTarget?.let { isStart -> RangeCalendarPickerDialog(ctrl, isStart) { pickerTarget = null } }
    if (askClearYear) AlertDialog(onDismissRequest = { askClearYear = false }, title = { Text("Очистить ${ctrl.calYear} год?") }, text = { Text("Удалить диапазоны за ${ctrl.calYear} год?") },
        confirmButton = { TextButton({ askClearYear = false; ctrl.clearTableYear(ctrl.calYear) }) { Text("УДАЛИТЬ", color = Color(0xFFEF4444)) } },
        dismissButton = { TextButton({ askClearYear = false }) { Text("ОТМЕНА") } })
}

@Composable
private fun PeriodCalcCard(ctrl: CalendarController, ts: TableSettings, acc: Color, onPick: (Boolean) -> Unit) {
    val p = ctrl.calDb.custom_range_period
    val startTxt = p?.start?.takeIf { it.contains("-") }?.split("-")?.let { "${it[2]}.${it[1]}.${it[0].takeLast(2)}" } ?: "дд.мм.гг"
    val endTxt = p?.end?.takeIf { it.contains("-") }?.split("-")?.let { "${it[2]}.${it[1]}.${it[0].takeLast(2)}" } ?: "дд.мм.гг"
    val diff = if (p != null) DateMath.calcPeriodDays(p.start, p.end) else null
    val resStr = when { diff == null -> "0"; diff >= 1 -> diff.toString(); else -> "ОШБ" }
    Column(Modifier.fillMaxWidth().styledSurface(ctrl.visualStyle, parseColorSafe(ts.calc_box_bg), acc, ctrl.isDark, ctrl.calSettings.corner_percent * 0.55f, false, ctrl.calSettings.depth_percent, ctrl.calSettings.shadow_percent).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ПОДСЧЕТ КОЛ-ВА ДНЕЙ ЗА ПЕРИОД:", color = parseColorSafe(ts.calc_title_color), fontSize = ts.calc_title_font_size.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("С-", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_field_bg)).clickable { onPick(true) }.padding(vertical = 7.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                Text("📅 $startTxt", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text("ПО-", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_field_bg)).clickable { onPick(false) }.padding(vertical = 7.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                Text("📅 $endTxt", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_result_bg)).padding(horizontal = 12.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text("ДНЕЙ: $resStr", color = if (diff != null && diff < 1) Color(0xFFEF4444) else parseColorSafe(ts.calc_result_color), fontSize = ts.calc_result_font_size.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
            StyledButton("✕", ctrl.visualStyle, parseColorSafe(ts.calc_field_bg), Color(0xFFEF4444), acc, ctrl.isDark, Modifier.size(36.dp), 13) { ctrl.clearPeriod() }
        }
    }
}

@Composable
private fun TableContent(ctrl: CalendarController, ts: TableSettings) {
    val cs = ctrl.calSettings; val acc = parseColorSafe(cs.accent_color)
    val cPct = cs.corner_percent; val dPct = cs.depth_percent; val sPct = cs.shadow_percent
    val cols = listOf("МЕСЯЦ" to 1.45f, "С -" to 0.8f, "- ПО" to 0.8f, "С -" to 0.8f, "- ПО" to 0.8f, "ДНЕЙ" to 0.9f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        cols.forEach { (title, w) ->
            Box(Modifier.weight(w).styledSurface(ctrl.visualStyle, parseColorSafe(ts.table_header_bg), acc, ctrl.isDark, cPct * 0.7f, false, dPct, sPct).padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(title, color = parseColorSafe(ts.table_header_font_color), fontSize = ts.table_header_font_size.sp, fontWeight = if (ts.table_header_font_weight) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
    val d = LocalDensity.current; fun px(v: Int) = with(d) { v.coerceIn(0, 80).toDp() }
    Spacer(Modifier.height(px(ts.gap_tbl_head_px)))
    val now = LocalDate.now(); val targetM = if (ctrl.calYear == now.year) now.monthValue else ctrl.calMonth
    val yMap = ctrl.calDb.table_ranges[ctrl.calYear.toString()] ?: emptyMap()
    for (m in 1..12) {
        val r = yMap[m.toString()] ?: MonthRange(); val hl = (m == targetM); val sum = DateMath.calcMonthDays(ctrl.calYear, m, r)
        val rowBg = if (hl) parseColorSafe(ts.table_highlight_row_bg).copy(ts.table_highlight_row_alpha) else Color.Transparent
        val rowBdr = if (hl && ts.table_highlight_border_width > 0) Modifier.border(ts.table_highlight_border_width.dp, parseColorSafe(ts.table_highlight_border_color).copy(ts.table_highlight_border_alpha), RoundedCornerShape(10.dp)) else Modifier
        val cTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_cell_font_color)
        val cSz = if (hl) ts.table_highlight_font_size else ts.table_cell_font_size
        val cellBg = if (hl) Color.Transparent else parseColorSafe(ts.table_cell_bg)
        val insetInp = !hl && !ts.table_cells_3d_raised
        val inpMod: @Composable (String, (String) -> Unit, Modifier) -> Unit = { valStr, onChg, mdf ->
            Box(mdf.then(if (hl) Modifier else Modifier.styledSurface(ctrl.visualStyle, cellBg, acc, ctrl.isDark, cPct * 0.7f, false, dPct, sPct * 0.75f, inset = insetInp))) {
                CompactInput(valStr, onChg, Color.Transparent, cTxtCol, Modifier.fillMaxWidth(), fontSize = cSz, isNumber = true, center = true, showBorder = false)
            }
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(rowBg).then(rowBdr).padding(vertical = 2.dp, horizontal = 2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1.45f).then(if (hl) Modifier else Modifier.styledSurface(ctrl.visualStyle, parseColorSafe(ts.table_month_cell_bg), acc, ctrl.isDark, cPct * 0.7f, false, dPct, sPct * 0.8f)).padding(horizontal = 8.dp, vertical = 8.dp)) {
                Text(CalendarConstants.MONTHS[m - 1], color = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_month_font_color), fontSize = (if (hl) ts.table_highlight_font_size else ts.table_month_font_size).sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_month_font_weight) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
            }
            inpMod(r.from1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from1 = it.filter(Char::isDigit).take(2))) }, Modifier.weight(0.8f))
            inpMod(r.to1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to1 = it.filter(Char::isDigit).take(2))) }, Modifier.weight(0.8f))
            inpMod(r.from2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from2 = it.filter(Char::isDigit).take(2))) }, Modifier.weight(0.8f))
            inpMod(r.to2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to2 = it.filter(Char::isDigit).take(2))) }, Modifier.weight(0.8f))
            Box(Modifier.weight(0.9f).then(if (hl) Modifier else Modifier.styledSurface(ctrl.visualStyle, parseColorSafe(ts.table_result_cell_bg), acc, ctrl.isDark, cPct * 0.7f, false, dPct, sPct * 0.8f)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text("$sum", color = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_result_font_color), fontSize = (if (hl) ts.table_highlight_font_size else ts.table_result_font_size).sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_result_font_weight) FontWeight.ExtraBold else FontWeight.Normal)
            }
        }
    }
        if (m < 12) Spacer(Modifier.height(px(ts.gap_tbl_rows_px)))
    Spacer(Modifier.height(px(ts.gap_tbl_totals_px)))
    TotalRow(ctrl, "ГОД:", "${DateMath.calcYearDays(ctrl.calYear, ctrl.calDb.table_ranges)}", ts.table_total_cell_bg, ts.table_total_font_color, ts.table_total_font_size, ts.table_total_font_weight)
    Spacer(Modifier.height(px(ts.gap_totals_between_px)))
    TotalRow(ctrl, "ВСЕ ВРЕМЯ:", "${DateMath.calcAllTimeDays(ctrl.calDb.table_ranges)}", ts.table_alltime_cell_bg, ts.table_alltime_font_color, ts.table_alltime_font_size, ts.table_alltime_font_weight)
}

@Composable
private fun TotalRow(ctrl: CalendarController, label: String, value: String, bg: String, col: String, sz: Int, bold: Boolean) {
    val cs = ctrl.calSettings; val fw = if (bold) FontWeight.ExtraBold else FontWeight.Normal; val c = parseColorSafe(col)
    val acc = parseColorSafe(cs.accent_color); val bgC = parseColorSafe(bg)
    Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.weight(1.45f).styledSurface(ctrl.visualStyle, bgC, acc, ctrl.isDark, cs.corner_percent * 0.7f, false, cs.depth_percent, cs.shadow_percent * 0.8f).padding(horizontal = 8.dp, vertical = 8.dp)) { Text(label, color = c, fontSize = sz.sp, fontWeight = fw, maxLines = 1) }
        Box(Modifier.weight(4.1f).styledSurface(ctrl.visualStyle, bgC, acc, ctrl.isDark, cs.corner_percent * 0.7f, false, cs.depth_percent, cs.shadow_percent * 0.8f).padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) { Text(value, color = c, fontSize = sz.sp, fontWeight = fw) }
    }
}

@Composable
private fun RangeCalendarPickerDialog(ctrl: CalendarController, isStart: Boolean, onDismiss: () -> Unit) {
    val cs = ctrl.calSettings; val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color); val acc = parseColorSafe(cs.accent_color)
    val d = LocalDensity.current; fun px(v: Int) = with(d) { v.coerceIn(0, 80).toDp() }
    Spacer(Modifier.height(px(ts.gap_tbl_head_px)))
    val now = LocalDate.now(); val selIso = if (isStart) ctrl.calDb.custom_range_period?.start else ctrl.calDb.custom_range_period?.end
    var pYear by remember { mutableIntStateOf(ctrl.calYear) }; var pMonth by remember { mutableIntStateOf(ctrl.calMonth) }
    val firstDow = LocalDate.of(pYear, pMonth, 1).dayOfWeek.value - 1; val totalDays = YearMonth.of(pYear, pMonth).lengthOfMonth()
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.4f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isStart) "ВЫБЕРИТЕ ДАТУ «С»" else "ВЫБЕРИТЕ ДАТУ «ПО»", color = txt, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StyledButton("<", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.size(34.dp)) { if (pMonth <= 1) { pMonth = 12; pYear-- } else pMonth-- }
                Text("${CalendarConstants.MONTHS[pMonth - 1]} $pYear", color = txt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                StyledButton(">", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.size(34.dp)) { if (pMonth >= 12) { pMonth = 1; pYear++ } else pMonth++ }
            }
            for (r in 0 until 6) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (c in 0 until 7) {
                    val d = r * 7 + c - firstDow + 1
                    if (d in 1..totalDays) {
                        val iso = String.format("%04d-%02d-%02d", pYear, pMonth, d)
                        val isToday = pYear == now.year && pMonth == now.monthValue && d == now.dayOfMonth
                        val isSel = iso == selIso
                        val bgC = parseColorSafe(when { isToday -> cs.today_cell_color; c >= 5 -> cs.weekend_cell_color; else -> cs.day_cell_color })
                        val fgC = parseColorSafe(when { isToday -> cs.today_font_color; c >= 5 -> cs.weekend_font_color; else -> cs.day_font_color })
                        Box(Modifier.weight(1f).height(34.dp).styledSurface(ctrl.visualStyle, bgC, acc, ctrl.isDark, cs.corner_percent, false, cs.depth_percent, cs.shadow_percent * 0.7f)
                            .then(if (isSel) Modifier.border(2.dp, acc, RoundedCornerShape(8.dp)) else Modifier).clickable { ctrl.setPeriodDate(isStart, iso); onDismiss() }, contentAlignment = Alignment.Center) {
                            Text("$d", color = fgC, fontSize = 12.sp, fontWeight = if (isToday || isSel) FontWeight.Black else FontWeight.Bold)
                        }
                    } else Spacer(Modifier.weight(1f).height(34.dp))
                }
            }
            StyledButton("ОТМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth()) { onDismiss() }
        }
    }
}
