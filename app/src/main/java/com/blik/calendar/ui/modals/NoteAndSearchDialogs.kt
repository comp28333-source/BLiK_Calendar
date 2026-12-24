package com.blik.calendar.ui.modals

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.blik.calendar.model.*
import com.blik.calendar.theme.parseColorSafe
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.*

@Composable
fun NoteEditorDialog(dateStr: String, ctrl: CalendarController, onDismiss: () -> Unit) {
    val cs = ctrl.calSettings
    val existing = ctrl.calDb.notes[dateStr]
    var text by remember(dateStr) { mutableStateOf(existing?.text ?: "") }
    var col by remember(dateStr) { mutableStateOf(existing?.color ?: CalendarConstants.DOT_COLORS[0]) }
    val p = dateStr.split("-")
    val titleDate = if (p.size == 3) "${p[2]}.${p[1]}.${p[0]}" else dateStr
    val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color)
    val inp = parseColorSafe(cs.other_cell_color); val acc = parseColorSafe(cs.accent_color)
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.4f), RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ЗАМЕТКА НА $titleDate", color = txt, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            Text("ЦВЕТ ТОЧКИ:", color = txt.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CalendarConstants.DOT_COLORS.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { hex ->
                            val sel = hex.equals(col, true)
                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(6.dp)).background(parseColorSafe(hex))
                                .border(if (sel) 2.5.dp else 0.dp, if (sel) acc else Color.Transparent, RoundedCornerShape(6.dp)).clickable { col = hex })
                        }
                        repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            CompactInput(text, { text = it }, inp, txt, Modifier.fillMaxWidth().height(110.dp), hint = "Введите заметку...", fontSize = 14, singleLine = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyledButton("СОХРАНИТЬ", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.weight(1f)) {
                    ctrl.saveNote(dateStr, text, col); onDismiss()
                }
                if (existing != null && existing.text.isNotBlank()) {
                    StyledButton("УДАЛИТЬ", ctrl.visualStyle, card, Color(0xFFEF4444), acc, ctrl.isDark, Modifier.width(96.dp)) {
                        ctrl.deleteNote(dateStr); onDismiss()
                    }
                }
            }
            StyledButton("ОТМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth()) { onDismiss() }
        }
    }
}

@Composable
fun SearchNotesDialog(ctrl: CalendarController, onDismiss: () -> Unit, onOpenNote: (String) -> Unit) {
    val cs = ctrl.calSettings
    val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color)
    val inp = parseColorSafe(cs.other_cell_color); val acc = parseColorSafe(cs.accent_color)
    var query by remember { mutableStateOf("") }
    val matched = remember(query, ctrl.calDb.notes) {
        val q = query.trim().lowercase()
        ctrl.calDb.notes.entries.filter { (d, n) ->
            n.text.isNotBlank() && (q.isEmpty() || n.text.lowercase().contains(q) || d.contains(q))
        }.sortedByDescending { it.key }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.4f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ВСЕ ЗАМЕТКИ (${matched.size})", color = txt, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                StyledButton("✕", ctrl.visualStyle, card, Color(0xFFEF4444), acc, ctrl.isDark, Modifier.width(38.dp)) { onDismiss() }
            }
            CompactInput(query, { query = it }, inp, txt, Modifier.fillMaxWidth(), hint = "Поиск по тексту или дате (ГГГГ-ММ-ДД)...")
            LazyColumn(Modifier.weight(1f, false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (matched.isEmpty()) item { Text("Заметки не найдены", color = txt.copy(0.55f), fontSize = 12.sp, modifier = Modifier.padding(14.dp)) }
                items(matched, key = { it.key }) { (dateKey, note) ->
                    val p = dateKey.split("-"); val dStr = if (p.size == 3) "${p[2]}.${p[1]}.${p[0]}" else dateKey
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(inp).clickable {
                        if (p.size == 3) ctrl.jumpTo(p[0].toInt(), p[1].toInt())
                        onDismiss(); onOpenNote(dateKey)
                    }.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(dStr, color = acc, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Box(Modifier.size(10.dp).clip(CircleShape).background(parseColorSafe(note.color)))
                        }
                        Text(note.text, color = txt, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun YearMonthJumpDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    val cs = ctrl.calSettings
    val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color); val acc = parseColorSafe(cs.accent_color)
    var jumpY by remember { mutableIntStateOf(ctrl.calYear) }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.4f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StyledButton("<", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.width(42.dp)) { jumpY-- }
                Text("$jumpY", color = txt, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                StyledButton(">", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.width(42.dp)) { jumpY++ }
            }
            CalendarConstants.MONTHS.chunked(3).forEachIndexed { rIdx, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEachIndexed { cIdx, name ->
                        val m = rIdx * 3 + cIdx + 1
                        val active = jumpY == ctrl.calYear && m == ctrl.calMonth
                        StyledButton(name.take(3), ctrl.visualStyle, if (active) acc.copy(0.25f) else card, if (active) acc else txt, acc, ctrl.isDark, Modifier.weight(1f)) {
                            ctrl.jumpTo(jumpY, m); onDismiss()
                        }
                    }
                }
            }
            StyledButton("ЗАКРЫТЬ", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth()) { onDismiss() }
        }
    }
}
