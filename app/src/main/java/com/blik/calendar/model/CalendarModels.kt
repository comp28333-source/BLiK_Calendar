package com.blik.calendar.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class NoteEntry(
    val text: String = "",
    val color: String = "#00E676"
)
@Immutable
@Serializable
data class MonthRange(
    val from1: String = "",
    val to1: String = "",
    val from2: String = "",
    val to2: String = ""
)
@Immutable
@Serializable
data class RangePeriod(val start: String = "", val end: String = "")
@Immutable
@Serializable
data class CalendarDb(
    val notes: Map<String, NoteEntry> = emptyMap(),
    val table_ranges: Map<String, Map<String, MonthRange>> = emptyMap(),
    val custom_range_period: RangePeriod? = null
)

enum class VisualStyle(val title: String) {
    NEOMORPHISM("Неоморфизм"),
    AERO("Aero"),
    GLASS("Glass"),
    RELIEF_3D("3D рельеф"),
    FLAT("Material Flat"),
    CYBER_NEON("Кибер-неон"),
    PAPER("Бумага / Ретро")
}

@Immutable
@Serializable
data class CalendarSettings(
    val bg_main: String = "#181C23",
    val card_bg: String = "#202630",
    val accent_color: String = "#007AFF",
    val header_title_color: String = "#EEF2F7",
    val header_title_size: Int = 18,
    val month_cell_color: String = "#202630",
    val month_font_size: Int = 18,
    val month_font_color: String = "#EEF2F7",
    val month_font_weight: Boolean = true,
    val weekday_cell_color: String = "#262D39",
    val weekday_font_size: Int = 13,
    val weekday_font_color: String = "#8D99AB",
    val weekday_font_weight: Boolean = true,
    val day_cell_color: String = "#202630",
    val day_font_size: Int = 16,
    val day_font_color: String = "#EEF2F7",
    val day_font_weight: Boolean = true,
    val today_cell_color: String = "#007AFF",
    val today_font_size: Int = 16,
    val today_font_color: String = "#FFFFFF",
    val today_font_weight: Boolean = true,
    val other_cell_color: String = "#191E26",
    val other_day_font_size: Int = 14,
    val other_day_font_color: String = "#8D99AB",
    val other_day_font_weight: Boolean = true,
    val weekend_cell_color: String = "#3B2020",
    val weekend_font_color: String = "#FC8181",
    val action_btn_bg: String = "#202630",
    val action_btn_text_color: String = "#EEF2F7",
    val action_btn_font_size: Int = 12,
    val corner_radius: Int = 12,
    val corner_percent: Float = 36f,
    val depth_percent: Float = 45f,
    val shadow_percent: Float = 50f,
    val dot_size: Int = 11,
    val dot_3d_style: String = "Сфера с бликом",
    val note_display_mode: String = "Цветные точки",
    val note_font_size: Int = 10
)

@Immutable
@Serializable
data class TableSettings(
    val table_bg: String = "#191E26",
    val year_header_bg: String = "#202630",
    val year_header_font_size: Int = 16,
    val year_header_font_color: String = "#EEF2F7",
    val year_header_font_weight: Boolean = true,
    val calc_box_bg: String = "#202630",
    val calc_title_font_size: Int = 13,
    val calc_title_color: String = "#007AFF",
    val calc_field_bg: String = "#191E26",
    val calc_field_text_color: String = "#EEF2F7",
    val calc_field_font_size: Int = 14,
    val calc_result_bg: String = "#191E26",
    val calc_result_color: String = "#007AFF",
    val calc_result_font_size: Int = 18,
    val table_header_bg: String = "#262D39",
    val table_header_font_size: Int = 12,
    val table_header_font_color: String = "#8D99AB",
    val table_header_font_weight: Boolean = true,
    val table_month_cell_bg: String = "#202630",
    val table_month_font_size: Int = 12,
    val table_month_font_color: String = "#EEF2F7",
    val table_month_font_weight: Boolean = true,
    val table_cell_bg: String = "#202630",
    val table_cell_font_size: Int = 13,
    val table_cell_font_color: String = "#EEF2F7",
    val table_cell_font_weight: Boolean = true,
    val table_result_cell_bg: String = "#191E26",
    val table_result_font_size: Int = 13,
    val table_result_font_color: String = "#007AFF",
    val table_result_font_weight: Boolean = true,
    val table_total_cell_bg: String = "#262D39",
    val table_total_font_size: Int = 13,
    val table_total_font_color: String = "#FC8181",
    val table_total_font_weight: Boolean = true,
    val table_alltime_cell_bg: String = "#262D39",
    val table_alltime_font_size: Int = 13,
    val table_alltime_font_color: String = "#007AFF",
    val table_alltime_font_weight: Boolean = true,
    val table_highlight_row_bg: String = "#007AFF",
    val table_highlight_row_alpha: Float = 0.24f,
    val table_highlight_border_color: String = "#007AFF",
    val table_highlight_border_alpha: Float = 0.85f,
    val table_highlight_border_width: Int = 2,
    val table_highlight_font_size: Int = 13,
    val table_highlight_font_color: String = "#FFFFFF",
    val table_highlight_font_weight: Boolean = true,
    val table_cells_3d_raised: Boolean = true,
    val gap_year_calc_px: Int = 14,
    val gap_calc_table_px: Int = 14,
    val gap_tbl_head_px: Int = 12,
    val gap_tbl_rows_px: Int = 10,
    val gap_tbl_totals_px: Int = 12,
    val gap_totals_between_px: Int = 10
)
@Immutable
@Serializable
data class ExportPayload(
    val calendar_db: CalendarDb = CalendarDb(),
    val calendar_settings: CalendarSettings? = null,
    val table_settings: TableSettings? = null
)
object CalendarConstants {
    val MONTHS = listOf("ЯНВАРЬ","ФЕВРАЛЬ","МАРТ","АПРЕЛЬ","МАЙ","ИЮНЬ","ИЮЛЬ","АВГУСТ","СЕНТЯБРЬ","ОКТЯБРЬ","НОЯБРЬ","ДЕКАБРЬ")
    val WEEKDAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val DOT_COLORS = listOf("#00E676","#29B6F6","#EF5350","#FFEE58","#AB47BC","#FFA726","#26A69A","#EC407A","#8D6E63","#78909C","#FF7043","#66BB6A","#42A5F5","#E57373","#FFF176","#BA68C8","#FFB74D","#4DB6AC","#F06292","#A1887F","#90A4AE","#FF8A65")
}
