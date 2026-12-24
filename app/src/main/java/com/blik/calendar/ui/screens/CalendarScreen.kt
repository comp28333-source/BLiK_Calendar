package com.blik.calendar.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.blik.calendar.model.*
import com.blik.calendar.theme.*
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.StyledButton
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    ctrl: CalendarController, onOpenNote: (String) -> Unit, onOpenSearch: () -> Unit,
    onOpenYM: () -> Unit, onOpenTable: () -> Unit, onOpenExport: () -> Unit,
    onOpenImport: () -> Unit, onOpenCalSettings: () -> Unit, onOpenSyncKey: () -> Unit
) {
    val cs = ctrl.calSettings
    val bgMain = parseColorSafe(cs.bg_main); val cardBg = parseColorSafe(cs.card_bg)
    val acc = parseColorSafe(cs.accent_color); val cPct = cs.corner_percent; val dPct = cs.depth_percent; val sPct = cs.shadow_percent; val cellSh = RoundedCornerShape(percent = (cPct * 0.5f).toInt().coerceIn(0, 50))
    val actBg = parseColorSafe(cs.action_btn_bg); val actTxt = parseColorSafe(cs.action_btn_text_color)
    var askClearMonth by remember { mutableStateOf(false) }
    var askPullConfirm by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(bgMain).statusBarsPadding().navigationBarsPadding().padding(10.dp)
            .styledSurface(ctrl.visualStyle, bgMain, acc, ctrl.isDark, cPct * 0.45f, false, dPct, sPct).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Text("ДЕЖУРСТВО", color = parseColorSafe(cs.header_title_color), fontSize = cs.header_title_size.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(ctrl.visualStyle.title, color = acc, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).border(1.dp, acc.copy(0.45f), RoundedCornerShape(6.dp)).clickable {
                    val all = VisualStyle.entries; ctrl.selectStyle(all[(all.indexOf(ctrl.visualStyle) + 1) % all.size])
                }.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RoundIconBtn(Icons.Filled.Search, ctrl.visualStyle, cardBg, actTxt, acc, ctrl.isDark, dPct, sPct, onOpenSearch)
                RoundIconBtn(if (ctrl.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode, ctrl.visualStyle, cardBg, actTxt, acc, ctrl.isDark, dPct, sPct) { ctrl.toggleDarkLight() }
                RoundIconBtn(Icons.Filled.Settings, ctrl.visualStyle, cardBg, actTxt, acc, ctrl.isDark, dPct, sPct, onOpenCalSettings)
            }
        }
        Row(
            Modifier.fillMaxWidth().styledSurface(ctrl.visualStyle, parseColorSafe(cs.month_cell_color), acc, ctrl.isDark, cPct * 0.65f, false, dPct, sPct).padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            StyledButton("<", ctrl.visualStyle, cardBg, parseColorSafe(cs.month_font_color), acc, ctrl.isDark, Modifier.size(38.dp), 16, cPct, dPct, sPct) { ctrl.prevMonth() }
            Text("${CalendarConstants.MONTHS[ctrl.calMonth - 1]} ${ctrl.calYear}", color = parseColorSafe(cs.month_font_color),
                fontSize = cs.month_font_size.sp, fontWeight = if (cs.month_font_weight) FontWeight.ExtraBold else FontWeight.Normal,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenYM).padding(horizontal = 10.dp, vertical = 4.dp))
            StyledButton(">", ctrl.visualStyle, cardBg, parseColorSafe(cs.month_font_color), acc, ctrl.isDark, Modifier.size(38.dp), 16, cPct, dPct, sPct) { ctrl.nextMonth() }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CalendarConstants.WEEKDAYS.forEach { d ->
                Box(Modifier.weight(1f).styledSurface(ctrl.visualStyle, parseColorSafe(cs.weekday_cell_color), acc, ctrl.isDark, cPct * 0.75f, false, dPct, sPct).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(d, color = parseColorSafe(cs.weekday_font_color), fontSize = cs.weekday_font_size.sp, fontWeight = if (cs.weekday_font_weight) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        CalendarGrid(ctrl, Modifier.weight(1f), onOpenNote)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StyledButton("ТАБЛ.", ctrl.visualStyle, actBg, actTxt, acc, ctrl.isDark, Modifier.weight(1f), cs.action_btn_font_size, cPct, dPct, sPct) { onOpenTable() }
            StyledButton("ЭКСП.", ctrl.visualStyle, actBg, actTxt, acc, ctrl.isDark, Modifier.weight(1f), cs.action_btn_font_size, cPct, dPct, sPct) { onOpenExport() }
            StyledButton("ИМП.", ctrl.visualStyle, actBg, actTxt, acc, ctrl.isDark, Modifier.weight(1f), cs.action_btn_font_size, cPct, dPct, sPct) { onOpenImport() }
            StyledButton("ЧИСТ.", ctrl.visualStyle, actBg, Color(0xFFEF4444), acc, ctrl.isDark, Modifier.weight(1f), cs.action_btn_font_size, cPct, dPct, sPct) { askClearMonth = true }
            StyledButton("⚙", ctrl.visualStyle, actBg, actTxt, acc, ctrl.isDark, Modifier.weight(0.8f), cs.action_btn_font_size + 2, cPct, dPct, sPct) { onOpenCalSettings() }
        }
        val keyOk = ctrl.syncKey.length >= 4
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StyledButton(if (keyOk) "🔑 ОК" else "🔑 КЛЮЧ", ctrl.visualStyle, actBg, if (keyOk) Color(0xFF4ADE80) else actTxt, acc, ctrl.isDark, Modifier.weight(0.9f), cs.action_btn_font_size, cPct, dPct, sPct) { onOpenSyncKey() }
            StyledButton("☁ НА СЕРВЕР", ctrl.visualStyle, actBg, acc, acc, ctrl.isDark, Modifier.weight(1.2f), cs.action_btn_font_size, cPct, dPct, sPct) {
                if (!keyOk) onOpenSyncKey() else ctrl.pushToServer()
            }
            StyledButton("⬇ С СЕРВЕРА", ctrl.visualStyle, actBg, Color(0xFF4ADE80), acc, ctrl.isDark, Modifier.weight(1.2f), cs.action_btn_font_size, cPct, dPct, sPct) {
                if (!keyOk) onOpenSyncKey() else askPullConfirm = true
            }
        }
    }
    if (askClearMonth) AlertDialog(
        onDismissRequest = { askClearMonth = false },
        title = { Text("Очистить месяц?") },
        text = { Text("Удалить все заметки за ${CalendarConstants.MONTHS[ctrl.calMonth - 1]} ${ctrl.calYear}?") },
        confirmButton = { TextButton({ askClearMonth = false; ctrl.clearMonthNotes() }) { Text("УДАЛИТЬ", color = Color(0xFFEF4444)) } },
        dismissButton = { TextButton({ askClearMonth = false }) { Text("ОТМЕНА") } }
    )
    if (askPullConfirm) AlertDialog(
        onDismissRequest = { askPullConfirm = false },
        title = { Text("Загрузить с сервера?") },
        text = { Text("Текущие локальные данные будут заменены данными с сервера по вашему ключу.") },
        confirmButton = { TextButton({ askPullConfirm = false; ctrl.pullFromServer() }) { Text("ЗАГРУЗИТЬ") } },
        dismissButton = { TextButton({ askPullConfirm = false }) { Text("ОТМЕНА") } }
    )
}

@Composable
private fun RoundIconBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, style: VisualStyle, bg: Color, tint: Color, acc: Color, isDark: Boolean, d: Float = 3f, sh: Float = 4f, onClick: () -> Unit) {
    Box(Modifier.size(38.dp).styledSurface(style, bg, acc, isDark, 100f, false, d, sh).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun CalendarGrid(ctrl: CalendarController, modifier: Modifier, onOpenNote: (String) -> Unit) {
    val cs = ctrl.calSettings; val acc = parseColorSafe(cs.accent_color); val cPct = cs.corner_percent; val dPct = cs.depth_percent; val sPct = cs.shadow_percent; val cellSh = RoundedCornerShape(percent = (cPct * 0.5f).toInt().coerceIn(0, 50))
    val firstDow = (LocalDate.of(ctrl.calYear, ctrl.calMonth, 1).dayOfWeek.value - 1)
    val totalDays = YearMonth.of(ctrl.calYear, ctrl.calMonth).lengthOfMonth()
    val prevYm = YearMonth.of(ctrl.calYear, ctrl.calMonth).minusMonths(1); val nextYm = YearMonth.of(ctrl.calYear, ctrl.calMonth).plusMonths(1)
    val now = LocalDate.now()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 0 until 6) Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (col in 0 until 7) {
                val idx = row * 7 + col; val isWk = col >= 5
                val (y, m, d, isOther) = when {
                    idx < firstDow -> listOf(prevYm.year, prevYm.monthValue, prevYm.lengthOfMonth() - (firstDow - 1 - idx), 1)
                    idx < firstDow + totalDays -> listOf(ctrl.calYear, ctrl.calMonth, idx - firstDow + 1, 0)
                    else -> listOf(nextYm.year, nextYm.monthValue, idx - (firstDow + totalDays) + 1, 1)
                }
                val other = isOther == 1; val isToday = !other && y == now.year && m == now.monthValue && d == now.dayOfMonth
                val dateStr = String.format("%04d-%02d-%02d", y, m, d); val note = ctrl.calDb.notes[dateStr]
                val cellBg = parseColorSafe(when { other -> cs.other_cell_color; isToday -> cs.today_cell_color; isWk -> cs.weekend_cell_color; else -> cs.day_cell_color })
                val txtCol = parseColorSafe(when { other -> cs.other_day_font_color; isToday -> cs.today_font_color; isWk -> cs.weekend_font_color; else -> cs.day_font_color })
                val fSz = when { other -> cs.other_day_font_size; isToday -> cs.today_font_size; else -> cs.day_font_size }
                val bold = when { other -> cs.other_day_font_weight; isToday -> cs.today_font_weight; else -> cs.day_font_weight }
                Box(Modifier.weight(1f).fillMaxHeight().alpha(if (other) 0.72f else 1f).styledSurface(ctrl.visualStyle, cellBg, acc, ctrl.isDark, cPct, false, dPct, sPct).clip(cellSh).clickable { onOpenNote(dateStr) }.padding(2.dp), contentAlignment = Alignment.Center) {
                    if (cs.note_display_mode == "Текст заметки" && !other && note != null && note.text.isNotBlank()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$d", color = txtCol, fontSize = fSz.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
                            Text(note.text, color = parseColorSafe(note.color), fontSize = cs.note_font_size.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    } else {
                        Text("$d", color = txtCol, fontSize = fSz.sp, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Normal)
                        if (note != null && note.text.isNotBlank() && cs.note_display_mode == "Цветные точки") {
                            val dotC = parseColorSafe(note.color); val dSz = cs.dot_size.dp
                            Canvas(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp).size(dSz)) {
                                drawCircle(dotC)
                                drawCircle(Color.Black.copy(0.25f), style = Stroke(1.dp.toPx()))
                                if (cs.dot_3d_style == "Сфера с бликом") drawCircle(Color.White.copy(0.85f), size.minDimension / 6f, Offset(size.width * 0.34f, size.height * 0.34f))
                            }
                        }
                    }
                }
            }
        }
    }
}
