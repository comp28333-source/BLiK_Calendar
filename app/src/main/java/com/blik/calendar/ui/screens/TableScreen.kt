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
    val bgMain = parseColorSafe(cs.bg_main); val acc = parseColorSafe(cs.accent_color)
    var pickerTarget by remember { mutableStateOf<Boolean?>(null) }
    var askClearYear by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(bgMain).statusBarsPadding().navigationBarsPadding().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().styledSurface(ctrl.visualStyle, parseColorSafe(ts.year_header_bg), acc, ctrl.isDark, 12.dp).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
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
        PeriodCalcCard(ctrl, ts, acc) { pickerTarget = it }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).styledSurface(ctrl.visualStyle, parseColorSafe(ts.table_bg), acc, ctrl.isDark, 12.dp).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            TableContent(ctrl, ts, acc)
        }
    }
    pickerTarget?.let { isStart -> RangeCalendarPickerDialog(ctrl, isStart, { pickerTarget = null }) }
    if (askClearYear) AlertDialog(
        onDismissRequest = { askClearYear = false },
        title = { Text("Очистить ${ctrl.calYear} год?") },
        text = { Text("Удалить все диапазоны в таблице за ${ctrl.calYear} год?") },
        confirmButton = { TextButton({ askClearYear = false; ctrl.clearTableYear(ctrl.calYear) }) { Text("УДАЛИТЬ", color = Color(0xFFEF4444)) } },
        dismissButton = { TextButton({ askClearYear = false }) { Text("ОТМЕНА") } }
    )
}
@Composable
private fun PeriodCalcCard(ctrl: CalendarController, ts: TableSettings, acc: Color, onPick: (Boolean) -> Unit) {
    val p = ctrl.calDb.custom_range_period
    fun fmt(iso: String?): String = if (iso.isNullOrBlank()) "дд.мм.гг" else runCatching {
        val a = iso.split("-"); "${a[2]}.${a[1]}.${a[0].takeLast(2)}"
    }.getOrDefault("дд.мм.гг")
    val diff = if (p != null) DateMath.calcPeriodDays(p.start, p.end) else null
    val resStr = when { diff == null -> "0"; diff >= 1 -> diff.toString(); else -> "ОШБ" }
    Column(Modifier.fillMaxWidth().styledSurface(ctrl.visualStyle, parseColorSafe(ts.calc_box_bg), acc, ctrl.isDark, 12.dp).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ПОДСЧЕТ КОЛ-ВА ДНЕЙ ЗА ПЕРИОД:", color = parseColorSafe(ts.calc_title_color), fontSize = ts.calc_title_font_size.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("С-", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_field_bg)).clickable { onPick(true) }.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(fmt(p?.start), color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            }
            Text("ПО-", color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_field_bg)).clickable { onPick(false) }.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(fmt(p?.end), color = parseColorSafe(ts.calc_field_text_color), fontSize = ts.calc_field_font_size.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(parseColorSafe(ts.calc_result_bg)).padding(horizontal = 8.dp, vertical = 7.dp)) {
                Text("ДН: $resStr", color = if (diff != null && diff < 1) Color(0xFFEF4444) else parseColorSafe(ts.calc_result_color), fontSize = ts.calc_result_font_size.sp, fontWeight = FontWeight.ExtraBold)
            }
            StyledButton("✕", ctrl.visualStyle, parseColorSafe(ts.calc_field_bg), Color(0xFFEF4444), acc, ctrl.isDark, Modifier.size(32.dp), 12) { ctrl.clearPeriod() }
        }
    }
}
@Composable
private fun TableContent(ctrl: CalendarController, ts: TableSettings, acc: Color) {
    val cols = listOf("МЕСЯЦ" to 1.45f, "С -" to 0.8f, "- ПО" to 0.8f, "С -" to 0.8f, "- ПО" to 0.8f, "ДНЕЙ" to 0.9f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        cols.forEach { (title, w) ->
            Box(Modifier.weight(w).clip(RoundedCornerShape(7.dp)).background(parseColorSafe(ts.table_header_bg)).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                Text(title, color = parseColorSafe(ts.table_header_font_color), fontSize = ts.table_header_font_size.sp, fontWeight = if (ts.table_header_font_weight) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
    val now = LocalDate.now(); val targetM = if (ctrl.calYear == now.year) now.monthValue else ctrl.calMonth
    val yMap = ctrl.calDb.table_ranges[ctrl.calYear.toString()] ?: emptyMap()
    for (m in 1..12) {
        val r = yMap[m.toString()] ?: MonthRange(); val hl = (m == targetM)
        val sum = DateMath.calcMonthDays(ctrl.calYear, m, r)
        val rowBg = if (hl) parseColorSafe(ts.table_highlight_row_bg).copy(ts.table_highlight_row_alpha) else Color.Transparent
        val rowBorder = if (hl && ts.table_highlight_border_width > 0) Modifier.border(ts.table_highlight_border_width.dp, parseColorSafe(ts.table_highlight_border_color).copy(ts.table_highlight_border_alpha), RoundedCornerShape(8.dp)) else Modifier
        val mTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_month_font_color)
        val cTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_cell_font_color)
        val rTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_result_font_color)
        val mSz = if (hl) ts.table_highlight_font_size else ts.table_month_font_size
        val cSz = if (hl) ts.table_highlight_font_size else ts.table_cell_font_size
        val rSz = if (hl) ts.table_highlight_font_size else ts.table_result_font_size
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(rowBg).then(rowBorder).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1.45f).clip(RoundedCornerShape(6.dp)).background(if (hl) Color.Transparent else parseColorSafe(ts.table_month_cell_bg)).padding(horizontal = 6.dp, vertical = 7.dp)) {
                Text(CalendarConstants.MONTHS[m - 1], color = mTxtCol, fontSize = mSz.sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_month_font_weight) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
            }
            val cellBg = if (hl) Color.White.copy(0.08f) else parseColorSafe(ts.table_cell_bg)
            CompactInput(r.from1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from1 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.to1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to1 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.from2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from2 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.to2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to2 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            Box(Modifier.weight(0.9f).clip(RoundedCornerShape(6.dp)).background(if (hl) Color.Transparent else parseColorSafe(ts.table_result_cell_bg)).padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text("$sum", color = rTxtCol, fontSize = rSz.sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_result_font_weight) FontWeight.ExtraBold else FontWeight.Normal)
            }
        }
    }
@Composable
private fun TableContent(ctrl: CalendarController, ts: TableSettings, acc: Color) {
    val cols = listOf("МЕСЯЦ" to 1.45f, "С -" to 0.8f, "- ПО" to 0.8f, "С -" to 0.8f, "- ПО" to 0.8f, "ДНЕЙ" to 0.9f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        cols.forEach { (title, w) ->
            Box(Modifier.weight(w).clip(RoundedCornerShape(7.dp)).background(parseColorSafe(ts.table_header_bg)).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                Text(title, color = parseColorSafe(ts.table_header_font_color), fontSize = ts.table_header_font_size.sp, fontWeight = if (ts.table_header_font_weight) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
    val now = LocalDate.now(); val targetM = if (ctrl.calYear == now.year) now.monthValue else ctrl.calMonth
    val yMap = ctrl.calDb.table_ranges[ctrl.calYear.toString()] ?: emptyMap()
    for (m in 1..12) {
        val r = yMap[m.toString()] ?: MonthRange(); val hl = (m == targetM)
        val sum = DateMath.calcMonthDays(ctrl.calYear, m, r)
        val rowBg = if (hl) parseColorSafe(ts.table_highlight_row_bg).copy(ts.table_highlight_row_alpha) else Color.Transparent
        val rowBorder = if (hl && ts.table_highlight_border_width > 0) Modifier.border(ts.table_highlight_border_width.dp, parseColorSafe(ts.table_highlight_border_color).copy(ts.table_highlight_border_alpha), RoundedCornerShape(8.dp)) else Modifier
        val mTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_month_font_color)
        val cTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_cell_font_color)
        val rTxtCol = parseColorSafe(if (hl) ts.table_highlight_font_color else ts.table_result_font_color)
        val mSz = if (hl) ts.table_highlight_font_size else ts.table_month_font_size
        val cSz = if (hl) ts.table_highlight_font_size else ts.table_cell_font_size
        val rSz = if (hl) ts.table_highlight_font_size else ts.table_result_font_size
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(rowBg).then(rowBorder).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1.45f).clip(RoundedCornerShape(6.dp)).background(if (hl) Color.Transparent else parseColorSafe(ts.table_month_cell_bg)).padding(horizontal = 6.dp, vertical = 7.dp)) {
                Text(CalendarConstants.MONTHS[m - 1], color = mTxtCol, fontSize = mSz.sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_month_font_weight) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
            }
            val cellBg = if (hl) Color.White.copy(0.08f) else parseColorSafe(ts.table_cell_bg)
            CompactInput(r.from1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from1 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.to1, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to1 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.from2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(from2 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            CompactInput(r.to2, { ctrl.updateMonthRange(ctrl.calYear, m, r.copy(to2 = it.filter(Char::isDigit).take(2))) }, cellBg, cTxtCol, Modifier.weight(0.8f), fontSize = cSz, isNumber = true, center = true)
            Box(Modifier.weight(0.9f).clip(RoundedCornerShape(6.dp)).background(if (hl) Color.Transparent else parseColorSafe(ts.table_result_cell_bg)).padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text("$sum", color = rTxtCol, fontSize = rSz.sp, fontWeight = if (if (hl) ts.table_highlight_font_weight else ts.table_result_font_weight) FontWeight.ExtraBold else FontWeight.Normal)
            }
        }
    }
    val yTotal = DateMath.calcYearDays(ctrl.calYear, ctrl.calDb.table_ranges)
    val aTotal = DateMath.calcAllTimeDays(ctrl.calDb.table_ranges)
    TotalRow("ГОД:", "$yTotal", ts.table_total_cell_bg, ts.table_total_font_color, ts.table_total_font_size, ts.table_total_font_weight)
    TotalRow("ВСЕ ВРЕМЯ:", "$aTotal", ts.table_alltime_cell_bg, ts.table_alltime_font_color, ts.table_alltime_font_size, ts.table_alltime_font_weight)
}

}

@Composable
private fun TotalRow(label: String, value: String, bg: String, col: String, sz: Int, bold: Boolean) {
    val fw = if (bold) FontWeight.ExtraBold else FontWeight.Normal; val c = parseColorSafe(col)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(parseColorSafe(bg)).padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = c, fontSize = sz.sp, fontWeight = fw)
        Text(value, color = c, fontSize = sz.sp, fontWeight = fw)
    }
}

@Composable
private fun RangeCalendarPickerDialog(ctrl: CalendarController, isStart: Boolean, onDismiss: () -> Unit) {
    val cs = ctrl.calSettings; val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color); val acc = parseColorSafe(cs.accent_color)
    var pYear by remember { mutableIntStateOf(ctrl.calYear) }; var pMonth by remember { mutableIntStateOf(ctrl.calMonth) }
    val firstDow = LocalDate.of(pYear, pMonth, 1).dayOfWeek.value - 1
    val totalDays = YearMonth.of(pYear, pMonth).lengthOfMonth()
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.4f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isStart) "ВЫБЕРИТЕ ДАТУ «С»" else "ВЫБЕРИТЕ ДАТУ «ПО»", color = txt, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StyledButton("<", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.size(34.dp)) { if (pMonth <= 1) { pMonth = 12; pYear-- } else pMonth-- }
                Text("${CalendarConstants.MONTHS[pMonth - 1]} $pYear", color = txt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                StyledButton(">", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.size(34.dp)) { if (pMonth >= 12) { pMonth = 1; pYear++ } else pMonth++ }
            }
            for (r in 0 until 6) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 0 until 7) {
                    val d = r * 7 + c - firstDow + 1
                    if (d in 1..totalDays) {
                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(7.dp)).background(parseColorSafe(if (c >= 5) cs.weekend_cell_color else cs.day_cell_color))
                            .clickable { ctrl.setPeriodDate(isStart, String.format("%04d-%02d-%02d", pYear, pMonth, d)); onDismiss() }, contentAlignment = Alignment.Center) {
                            Text("$d", color = parseColorSafe(if (c >= 5) cs.weekend_font_color else cs.day_font_color), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else Spacer(Modifier.weight(1f).height(34.dp))
                }
            }
            StyledButton("ОТМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth()) { onDismiss() }
        }
    }
}
