package com.blik.calendar.ui.modals

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.blik.calendar.model.*
import com.blik.calendar.theme.*
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.*

@Composable
fun CalendarSettingsDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    var st by remember(ctrl.visualStyle, ctrl.isDark, ctrl.calSettings) { mutableStateOf(ctrl.calSettings) }
    val card = parseColorSafe(st.card_bg); val txt = parseColorSafe(st.day_font_color)
    val inp = parseColorSafe(st.other_cell_color); val acc = parseColorSafe(st.accent_color)
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.45f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("НАСТРОЙКИ КАЛЕНДАРЯ", color = txt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingCard("Тема оформления и режим", inp, txt) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (ctrl.isDark) "Тёмная тема" else "Светлая тема", color = txt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Switch(checked = ctrl.isDark, onCheckedChange = { ctrl.toggleDarkLight() })
                    }
                    VisualStyle.entries.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { vs ->
                                val sel = vs == ctrl.visualStyle
                                StyledButton(vs.title, vs, if (sel) acc.copy(0.28f) else card, if (sel) acc else txt, acc, ctrl.isDark, Modifier.weight(1f), 11) { ctrl.selectStyle(vs) }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                SettingCard("Общие цвета и геометрия", inp, txt) {
                    ColorPickerField("Фон экрана:", st.bg_main, { st = st.copy(bg_main = it) }, txt, card, acc)
                    ColorPickerField("Фон панелей:", st.card_bg, { st = st.copy(card_bg = it) }, txt, card, acc)
                    ColorPickerField("Акцент:", st.accent_color, { st = st.copy(accent_color = it) }, txt, card, acc)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(parseColorSafe(st.bg_main)).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(48.dp).styledSurface(ctrl.visualStyle, parseColorSafe(st.day_cell_color), acc, ctrl.isDark, st.corner_percent, false, st.depth_percent, st.shadow_percent), contentAlignment = Alignment.Center) {
                                    Text("15", color = parseColorSafe(st.day_font_color), fontSize = st.day_font_size.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(Modifier.size(48.dp).styledSurface(ctrl.visualStyle, parseColorSafe(st.today_cell_color), acc, ctrl.isDark, st.corner_percent, false, st.depth_percent, st.shadow_percent), contentAlignment = Alignment.Center) {
                                    Text("24", color = parseColorSafe(st.today_font_color), fontSize = st.today_font_size.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text("Скругление краёв: ${st.corner_percent.toInt()}%", color = txt, fontSize = 11.sp)
                        Slider(value = st.corner_percent, onValueChange = { st = st.copy(corner_percent = it) }, valueRange = 0f..100f)
                        Text("3D Объём: ${st.depth_percent.toInt()}%", color = txt, fontSize = 11.sp)
                        Slider(value = st.depth_percent, onValueChange = { st = st.copy(depth_percent = it) }, valueRange = 0f..100f)
                        Text("3D Тень: ${st.shadow_percent.toInt()}%", color = txt, fontSize = 11.sp)
                        Slider(value = st.shadow_percent, onValueChange = { st = st.copy(shadow_percent = it) }, valueRange = 0f..100f)
                    }
                }
                SettingCard("Заголовок «ДЕЖУРСТВО» и нижние кнопки", inp, txt) {
                    SizeAndBoldRow(st.header_title_size, { st = st.copy(header_title_size = it) }, true, {}, txt, card)
                    ColorPickerField("Цвет заголовка:", st.header_title_color, { st = st.copy(header_title_color = it) }, txt, card, acc)
                    ColorPickerField("Фон кнопок:", st.action_btn_bg, { st = st.copy(action_btn_bg = it) }, txt, card, acc)
                    ColorPickerField("Текст кнопок:", st.action_btn_text_color, { st = st.copy(action_btn_text_color = it) }, txt, card, acc)
                }
                SettingCard("Панель месяца", inp, txt) {
                    SizeAndBoldRow(st.month_font_size, { st = st.copy(month_font_size = it) }, st.month_font_weight, { st = st.copy(month_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт:", st.month_font_color, { st = st.copy(month_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", st.month_cell_color, { st = st.copy(month_cell_color = it) }, txt, card, acc)
                }
                SettingCard("Дни недели", inp, txt) {
                    SizeAndBoldRow(st.weekday_font_size, { st = st.copy(weekday_font_size = it) }, st.weekday_font_weight, { st = st.copy(weekday_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт:", st.weekday_font_color, { st = st.copy(weekday_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", st.weekday_cell_color, { st = st.copy(weekday_cell_color = it) }, txt, card, acc)
                }
                SettingCard("Числа месяца", inp, txt) {
                    SizeAndBoldRow(st.day_font_size, { st = st.copy(day_font_size = it) }, st.day_font_weight, { st = st.copy(day_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт:", st.day_font_color, { st = st.copy(day_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", st.day_cell_color, { st = st.copy(day_cell_color = it) }, txt, card, acc)
                }
                SettingCard("Текущий день", inp, txt) {
                    SizeAndBoldRow(st.today_font_size, { st = st.copy(today_font_size = it) }, st.today_font_weight, { st = st.copy(today_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт:", st.today_font_color, { st = st.copy(today_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", st.today_cell_color, { st = st.copy(today_cell_color = it) }, txt, card, acc)
                }
                SettingCard("Чужие дни и Выходные", inp, txt) {
                    SizeAndBoldRow(st.other_day_font_size, { st = st.copy(other_day_font_size = it) }, st.other_day_font_weight, { st = st.copy(other_day_font_weight = it) }, txt, card)
                    ColorPickerField("Чужие текст:", st.other_day_font_color, { st = st.copy(other_day_font_color = it) }, txt, card, acc)
                    ColorPickerField("Чужие фон:", st.other_cell_color, { st = st.copy(other_cell_color = it) }, txt, card, acc)
                    ColorPickerField("Выходные текст:", st.weekend_font_color, { st = st.copy(weekend_font_color = it) }, txt, card, acc)
                    ColorPickerField("Выходные фон:", st.weekend_cell_color, { st = st.copy(weekend_cell_color = it) }, txt, card, acc)
                }
                SettingCard("Заметки и точки", inp, txt) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Цветные точки", "Текст заметки").forEach { m ->
                            StyledButton(m, ctrl.visualStyle, if (st.note_display_mode == m) acc.copy(0.25f) else card, if (st.note_display_mode == m) acc else txt, acc, ctrl.isDark, Modifier.weight(1f), 11) { st = st.copy(note_display_mode = m) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Сфера с бликом", "Плоская точка").forEach { s ->
                            StyledButton(s, ctrl.visualStyle, if (st.dot_3d_style == s) acc.copy(0.25f) else card, if (st.dot_3d_style == s) acc else txt, acc, ctrl.isDark, Modifier.weight(1f), 11) { st = st.copy(dot_3d_style = s) }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Точка:", color = txt, fontSize = 11.sp); IntField(st.dot_size, { st = st.copy(dot_size = it) }, card, txt, Modifier.width(48.dp), 2, 40)
                        Text("Текст:", color = txt, fontSize = 11.sp); IntField(st.note_font_size, { st = st.copy(note_font_size = it) }, card, txt, Modifier.width(48.dp))
                    }
                }
            }
            StyledButton("СОХРАНИТЬ", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.fillMaxWidth()) { ctrl.saveCalSettings(st); onDismiss() }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyledButton("СБРОСИТЬ", ctrl.visualStyle, Color(0xFF42A5F5), Color(0xFF0A1D36), acc, ctrl.isDark, Modifier.weight(1f)) { ctrl.resetCalSettings(); onDismiss() }
                StyledButton("ОТМЕНА", ctrl.visualStyle, Color(0xFFEF5350), Color(0xFF2E0808), acc, ctrl.isDark, Modifier.weight(1f)) { onDismiss() }
            }
        }
    }
}

@Composable
fun TableSettingsDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    var ts by remember(ctrl.visualStyle, ctrl.isDark, ctrl.tableSettings) { mutableStateOf(ctrl.tableSettings) }
    val cs = ctrl.calSettings; val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color)
    val inp = parseColorSafe(cs.other_cell_color); val acc = parseColorSafe(cs.accent_color)
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.45f), RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("НАСТРОЙКИ ТАБЛИЦЫ", color = txt, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingCard("Интервалы (px)", inp, txt) {
                    @Composable fun GapFld(lbl: String, v: Int, set: (Int) -> Unit, m: Modifier) = Row(m, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(lbl, color = txt, fontSize = 10.sp, maxLines = 1)
                        CompactInput("$v", { x -> x.toIntOrNull()?.let { set(it.coerceIn(0, 80)) } }, card, txt, Modifier.width(42.dp), isNumber = true, center = true, fontSize = 11)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GapFld("Год↔Подсчёт:", ts.gap_year_calc_px, { ts = ts.copy(gap_year_calc_px = it) }, Modifier.weight(1f))
                        GapFld("Подсч.↔Табл.:", ts.gap_calc_table_px, { ts = ts.copy(gap_calc_table_px = it) }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GapFld("Шапка↔Стр.:", ts.gap_tbl_head_px, { ts = ts.copy(gap_tbl_head_px = it) }, Modifier.weight(1f))
                        GapFld("Строки табл.:", ts.gap_tbl_rows_px, { ts = ts.copy(gap_tbl_rows_px = it) }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GapFld("Табл.↔ГОД:", ts.gap_tbl_totals_px, { ts = ts.copy(gap_tbl_totals_px = it) }, Modifier.weight(1f))
                        GapFld("ГОД↔Все вр.:", ts.gap_totals_between_px, { ts = ts.copy(gap_totals_between_px = it) }, Modifier.weight(1f))
                    }
                }
                SettingCard("1. Год (шапка)", inp, txt) {
                    SizeAndBoldRow(ts.year_header_font_size, { ts = ts.copy(year_header_font_size = it) }, ts.year_header_font_weight, { ts = ts.copy(year_header_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт:", ts.year_header_font_color, { ts = ts.copy(year_header_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.year_header_bg, { ts = ts.copy(year_header_bg = it) }, txt, card, acc)
                }
                SettingCard("2. Подсчёт дней", inp, txt) {
                    ColorPickerField("Фон блока:", ts.calc_box_bg, { ts = ts.copy(calc_box_bg = it) }, txt, card, acc)
                    ColorPickerField("Заголовок:", ts.calc_title_color, { ts = ts.copy(calc_title_color = it) }, txt, card, acc)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Р-р загол.:", color = txt, fontSize = 11.sp); IntField(ts.calc_title_font_size, { ts = ts.copy(calc_title_font_size = it) }, card, txt, Modifier.width(48.dp))
                        Text("Полей:", color = txt, fontSize = 11.sp); IntField(ts.calc_field_font_size, { ts = ts.copy(calc_field_font_size = it) }, card, txt, Modifier.width(48.dp))
                    }
                    ColorPickerField("Фон полей С/ПО:", ts.calc_field_bg, { ts = ts.copy(calc_field_bg = it) }, txt, card, acc)
                    ColorPickerField("Текст полей:", ts.calc_field_text_color, { ts = ts.copy(calc_field_text_color = it) }, txt, card, acc)
                    ColorPickerField("Фон ДНЕЙ:", ts.calc_result_bg, { ts = ts.copy(calc_result_bg = it) }, txt, card, acc)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Р-р ДНЕЙ:", color = txt, fontSize = 11.sp)
                        IntField(ts.calc_result_font_size, { ts = ts.copy(calc_result_font_size = it) }, card, txt, Modifier.width(52.dp))
                    }
                    ColorPickerField("Цвет ДНЕЙ:", ts.calc_result_color, { ts = ts.copy(calc_result_color = it) }, txt, card, acc)
                }
                SettingCard("3. Таблица и шапка", inp, txt) {
                    ColorPickerField("Фон таблицы:", ts.table_bg, { ts = ts.copy(table_bg = it) }, txt, card, acc)
                    SizeAndBoldRow(ts.table_header_font_size, { ts = ts.copy(table_header_font_size = it) }, ts.table_header_font_weight, { ts = ts.copy(table_header_font_weight = it) }, txt, card)
                    ColorPickerField("Шапка текст:", ts.table_header_font_color, { ts = ts.copy(table_header_font_color = it) }, txt, card, acc)
                    ColorPickerField("Шапка фон:", ts.table_header_bg, { ts = ts.copy(table_header_bg = it) }, txt, card, acc)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("3D выпуклые ячейки (выкл=вдавл.)", color = txt, fontSize = 11.sp); Switch(checked = ts.table_cells_3d_raised, onCheckedChange = { ts = ts.copy(table_cells_3d_raised = it) }) }
                }
                SettingCard("4. Столбец МЕСЯЦ", inp, txt) {
                    SizeAndBoldRow(ts.table_month_font_size, { ts = ts.copy(table_month_font_size = it) }, ts.table_month_font_weight, { ts = ts.copy(table_month_font_weight = it) }, txt, card)
                    ColorPickerField("Текст:", ts.table_month_font_color, { ts = ts.copy(table_month_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.table_month_cell_bg, { ts = ts.copy(table_month_cell_bg = it) }, txt, card, acc)
                }
                SettingCard("5. Ячейки С- / -ПО", inp, txt) {
                    SizeAndBoldRow(ts.table_cell_font_size, { ts = ts.copy(table_cell_font_size = it) }, ts.table_cell_font_weight, { ts = ts.copy(table_cell_font_weight = it) }, txt, card)
                    ColorPickerField("Текст:", ts.table_cell_font_color, { ts = ts.copy(table_cell_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.table_cell_bg, { ts = ts.copy(table_cell_bg = it) }, txt, card, acc)
                }
                SettingCard("6. Столбец ДНЕЙ", inp, txt) {
                    SizeAndBoldRow(ts.table_result_font_size, { ts = ts.copy(table_result_font_size = it) }, ts.table_result_font_weight, { ts = ts.copy(table_result_font_weight = it) }, txt, card)
                    ColorPickerField("Текст:", ts.table_result_font_color, { ts = ts.copy(table_result_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.table_result_cell_bg, { ts = ts.copy(table_result_cell_bg = it) }, txt, card, acc)
                }
                SettingCard("7. Текущий месяц (полоса)", inp, txt) {
                    SizeAndBoldRow(ts.table_highlight_font_size, { ts = ts.copy(table_highlight_font_size = it) }, ts.table_highlight_font_weight, { ts = ts.copy(table_highlight_font_weight = it) }, txt, card)
                    ColorPickerField("Шрифт полосы:", ts.table_highlight_font_color, { ts = ts.copy(table_highlight_font_color = it) }, txt, card, acc)
                    ColorPickerField("Цвет полосы:", ts.table_highlight_row_bg, { ts = ts.copy(table_highlight_row_bg = it) }, txt, card, acc)
                    AlphaSliderRow("Прозр. полосы", ts.table_highlight_row_alpha, { ts = ts.copy(table_highlight_row_alpha = it) }, txt)
                    ColorPickerField("Цвет контура:", ts.table_highlight_border_color, { ts = ts.copy(table_highlight_border_color = it) }, txt, card, acc)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Контур (dp):", color = txt, fontSize = 11.sp)
                        IntField(ts.table_highlight_border_width, { ts = ts.copy(table_highlight_border_width = it) }, card, txt, Modifier.width(48.dp), 0, 12)
                    }
                    AlphaSliderRow("Прозр. контура", ts.table_highlight_border_alpha, { ts = ts.copy(table_highlight_border_alpha = it) }, txt)
                }
                SettingCard("8. Итого «ГОД»", inp, txt) {
                    SizeAndBoldRow(ts.table_total_font_size, { ts = ts.copy(table_total_font_size = it) }, ts.table_total_font_weight, { ts = ts.copy(table_total_font_weight = it) }, txt, card)
                    ColorPickerField("Текст:", ts.table_total_font_color, { ts = ts.copy(table_total_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.table_total_cell_bg, { ts = ts.copy(table_total_cell_bg = it) }, txt, card, acc)
                }
                SettingCard("9. Итого «ВСЕ ВРЕМЯ»", inp, txt) {
                    SizeAndBoldRow(ts.table_alltime_font_size, { ts = ts.copy(table_alltime_font_size = it) }, ts.table_alltime_font_weight, { ts = ts.copy(table_alltime_font_weight = it) }, txt, card)
                    ColorPickerField("Текст:", ts.table_alltime_font_color, { ts = ts.copy(table_alltime_font_color = it) }, txt, card, acc)
                    ColorPickerField("Фон:", ts.table_alltime_cell_bg, { ts = ts.copy(table_alltime_cell_bg = it) }, txt, card, acc)
                }
            }
            StyledButton("СОХРАНИТЬ", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.fillMaxWidth()) { ctrl.saveTableSettings(ts); onDismiss() }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyledButton("СБРОСИТЬ", ctrl.visualStyle, Color(0xFF42A5F5), Color(0xFF0A1D36), acc, ctrl.isDark, Modifier.weight(1f)) { ctrl.resetTableSettings(); onDismiss() }
                StyledButton("ОТМЕНА", ctrl.visualStyle, Color(0xFFEF5350), Color(0xFF2E0808), acc, ctrl.isDark, Modifier.weight(1f)) { onDismiss() }
            }
        }
    }
}
