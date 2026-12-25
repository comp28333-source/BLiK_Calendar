package com.blik.calendar.ui

import androidx.compose.runtime.*
import com.blik.calendar.data.*
import com.blik.calendar.model.*
import com.blik.calendar.theme.*
import kotlinx.coroutines.*
import java.time.LocalDate

class CalendarController(private val db: CalendarDatabase) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var toastJob: Job? = null
    private val now = LocalDate.now()

    var calYear by mutableIntStateOf(now.year)
    var calMonth by mutableIntStateOf(now.monthValue)
    var calDb by mutableStateOf(db.loadDb())
    var visualStyle by mutableStateOf(db.loadStyle())
    var isDark by mutableStateOf(db.loadIsDark())
    private var calCustomMap = db.loadCalCustomMap().toMutableMap()
    private var tableCustomMap = db.loadTableCustomMap().toMutableMap()
    var calSettings by mutableStateOf(resolveCalSettings())
    var tableSettings by mutableStateOf(resolveTableSettings())
    var syncKey by mutableStateOf(db.loadSyncKey())
    var syncUrl by mutableStateOf(db.loadSyncUrl())
    var isBusy by mutableStateOf(false)
    var toastMsg by mutableStateOf<String?>(null)

    private fun bucketKey() = "${visualStyle.name}_${if (isDark) "dark" else "light"}"
    private fun resolveCalSettings(): CalendarSettings {
        val base = calCustomMap[bucketKey()] ?: buildCalendarPreset(visualStyle, isDark)
        return (calCustomMap["_GLOBAL_LAYOUT_"] ?: calCustomMap.values.firstOrNull())?.let { copyCalLayoutOnly(it, base) } ?: base
    }
    private fun resolveTableSettings(): TableSettings {
        val base = tableCustomMap[bucketKey()] ?: buildTablePreset(visualStyle, isDark)
        return (tableCustomMap["_GLOBAL_LAYOUT_"] ?: tableCustomMap.values.firstOrNull())?.let { copyTableLayoutOnly(it, base) } ?: base
    }
    fun showToast(msg: String) {
        toastJob?.cancel()
        toastMsg = msg
        toastJob = scope.launch { delay(2200); toastMsg = null }
    }
    fun prevMonth() { if (calMonth <= 1) { calMonth = 12; calYear-- } else calMonth-- }
    fun nextMonth() { if (calMonth >= 12) { calMonth = 1; calYear++ } else calMonth++ }
    fun goToday() { val d = LocalDate.now(); calYear = d.year; calMonth = d.monthValue }
    fun jumpTo(y: Int, m: Int) { calYear = y; calMonth = m }

    fun saveNote(dateStr: String, text: String, color: String) {
        val m = calDb.notes.toMutableMap()
        if (text.trim().isNotEmpty()) {
            m[dateStr] = NoteEntry(text.trim(), color)
            showToast("Заметка сохранена")
        } else { m.remove(dateStr); showToast("Заметка удалена") }
        calDb = calDb.copy(notes = m)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
    }
    fun deleteNote(dateStr: String) {
        val m = calDb.notes.toMutableMap(); m.remove(dateStr)
        calDb = calDb.copy(notes = m)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
        showToast("Заметка удалена")
    }
    fun clearMonthNotes() {
        val prefix = String.format("%04d-%02d-", calYear, calMonth)
        calDb = calDb.copy(notes = calDb.notes.filterKeys { !it.startsWith(prefix) })
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
        showToast("Заметки месяца очищены")
    }
    fun updateMonthRange(year: Int, month: Int, range: MonthRange) {
        val yKey = year.toString(); val mKey = month.toString()
        val all = calDb.table_ranges.toMutableMap()
        val yMap = (all[yKey] ?: emptyMap()).toMutableMap()
        if (range.from1.isBlank() && range.to1.isBlank() && range.from2.isBlank() && range.to2.isBlank()) {
            yMap.remove(mKey)
        } else yMap[mKey] = range
        if (yMap.isEmpty()) all.remove(yKey) else all[yKey] = yMap
        calDb = calDb.copy(table_ranges = all)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
    }
    fun clearTableYear(year: Int) {
        val all = calDb.table_ranges.toMutableMap(); all.remove(year.toString())
        calDb = calDb.copy(table_ranges = all)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
        showToast("Таблица за $year год очищена")
    }
    fun setPeriodDate(isStart: Boolean, iso: String) {
        val cur = calDb.custom_range_period ?: RangePeriod()
        val next = if (isStart) {
            cur.copy(start = iso, end = if (cur.end.isNotBlank() && iso > cur.end) "" else cur.end)
        } else cur.copy(end = iso)
        calDb = calDb.copy(custom_range_period = next)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
    }
    fun clearPeriod() {
        calDb = calDb.copy(custom_range_period = null)
        scope.launch(Dispatchers.IO) { db.saveDb(calDb) }
    }
    fun toggleDarkLight() {
        isDark = !isDark; db.saveIsDark(isDark)
        calSettings = resolveCalSettings(); tableSettings = resolveTableSettings()
    }
    fun selectStyle(style: VisualStyle) {
        visualStyle = style; db.saveStyle(style)
        calSettings = resolveCalSettings(); tableSettings = resolveTableSettings()
    }
    fun saveCalSettings(s: CalendarSettings) {
        calCustomMap[bucketKey()] = s; calCustomMap["_GLOBAL_LAYOUT_"] = s; db.saveCalCustomMap(calCustomMap)
        calSettings = s; showToast("Настройки календаря сохранены")
    }
    fun resetCalSettings() {
        calCustomMap.remove(bucketKey()); calCustomMap.remove("_GLOBAL_LAYOUT_"); db.saveCalCustomMap(calCustomMap)
        calSettings = resolveCalSettings(); showToast("Сброшено под тему")
    }
    fun saveTableSettings(s: TableSettings) {
        tableCustomMap[bucketKey()] = s; tableCustomMap["_GLOBAL_LAYOUT_"] = s; db.saveTableCustomMap(tableCustomMap)
        tableSettings = s; showToast("Настройки таблицы сохранены")
    }
    fun resetTableSettings() {
        tableCustomMap.remove(bucketKey()); tableCustomMap.remove("_GLOBAL_LAYOUT_"); db.saveTableCustomMap(tableCustomMap)
        tableSettings = resolveTableSettings(); showToast("Сброшено под тему")
    }
    fun buildExportJson(): String = JsonCodec.encodeExport(ExportPayload(calDb, calSettings, tableSettings))
    fun importFromJson(raw: String, onDone: (Boolean) -> Unit = {}) {
        scope.launch {
            val res = withContext(Dispatchers.IO) { runCatching { JsonCodec.parseImport(raw) } }
            res.onSuccess { p -> applyImported(p); showToast("Импорт выполнен"); onDone(true) }
                .onFailure { showToast("Ошибка: некорректный JSON"); onDone(false) }
        }
    }
    private fun applyImported(p: ExportPayload) {
        calDb = p.calendar_db; db.saveDb(calDb)
        p.calendar_settings?.let { calCustomMap[bucketKey()] = it; calCustomMap["_GLOBAL_LAYOUT_"] = it; db.saveCalCustomMap(calCustomMap); calSettings = it }
        p.table_settings?.let { tableCustomMap[bucketKey()] = it; tableCustomMap["_GLOBAL_LAYOUT_"] = it; db.saveTableCustomMap(tableCustomMap); tableSettings = it }
    }
    fun saveSyncConfig(key: String, url: String) {
        syncKey = key.trim(); syncUrl = url.trim().ifBlank { "https://blik.lol/calendar_sync.php" }
        db.saveSyncKey(syncKey); db.saveSyncUrl(syncUrl)
        showToast("Ключ синхронизации сохранён")
    }
    fun pushToServer() {
        if (syncKey.length < 4) return
        isBusy = true; showToast("Отправка на сервер...")
        scope.launch {
            val r = SyncClient.push(syncUrl, syncKey, ExportPayload(calDb, calSettings, tableSettings))
            isBusy = false
            r.onSuccess { showToast("На сервер отправлено: $it зам.") }
                .onFailure { showToast("Ошибка: ${it.message}") }
        }
    }
    fun pullFromServer() {
        if (syncKey.length < 4) return
        isBusy = true; showToast("Загрузка с сервера...")
        scope.launch {
            val r = SyncClient.pull(syncUrl, syncKey)
            isBusy = false
            r.onSuccess { (p, cnt) -> applyImported(p); showToast("С сервера загружено: $cnt зам.") }
                .onFailure { showToast("Ошибка: ${it.message}") }
        }
    }
}
