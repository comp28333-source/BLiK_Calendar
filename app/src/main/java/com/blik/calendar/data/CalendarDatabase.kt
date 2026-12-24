package com.blik.calendar.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.blik.calendar.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CalendarDatabase(ctx: Context) : SQLiteOpenHelper(ctx, "blik_calendar.db", null, 1) {
    val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; encodeDefaults = true }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS kv_store (k TEXT PRIMARY KEY, v TEXT NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    @Synchronized fun getStr(key: String, def: String = ""): String {
        readableDatabase.rawQuery("SELECT v FROM kv_store WHERE k=?", arrayOf(key)).use { c ->
            return if (c.moveToFirst()) c.getString(0) else def
        }
    }
    @Synchronized fun putStr(key: String, value: String) {
        val cv = ContentValues().apply { put("k", key); put("v", value) }
        writableDatabase.insertWithOnConflict("kv_store", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
    fun loadDb(): CalendarDb = runCatching {
        val raw = getStr("calendar_db")
        if (raw.isBlank()) CalendarDb() else json.decodeFromString<CalendarDb>(raw)
    }.getOrDefault(CalendarDb())

    fun saveDb(db: CalendarDb) = putStr("calendar_db", json.encodeToString(db))

    fun loadCalCustomMap(): Map<String, CalendarSettings> = runCatching {
        val raw = getStr("cal_custom_settings")
        if (raw.isBlank()) emptyMap() else json.decodeFromString<Map<String, CalendarSettings>>(raw)
    }.getOrDefault(emptyMap())

    fun saveCalCustomMap(m: Map<String, CalendarSettings>) = putStr("cal_custom_settings", json.encodeToString(m))

    fun loadTableCustomMap(): Map<String, TableSettings> = runCatching {
        val raw = getStr("table_custom_settings")
        if (raw.isBlank()) emptyMap() else json.decodeFromString<Map<String, TableSettings>>(raw)
    }.getOrDefault(emptyMap())

    fun saveTableCustomMap(m: Map<String, TableSettings>) = putStr("table_custom_settings", json.encodeToString(m))

    fun loadStyle(): VisualStyle = runCatching {
        VisualStyle.valueOf(getStr("selected_style", VisualStyle.NEOMORPHISM.name))
    }.getOrDefault(VisualStyle.NEOMORPHISM)

    fun saveStyle(s: VisualStyle) = putStr("selected_style", s.name)
    fun loadIsDark(): Boolean = getStr("is_dark", "true") != "false"
    fun saveIsDark(dark: Boolean) = putStr("is_dark", dark.toString())
    fun loadSyncKey(): String = getStr("sync_key", "")
    fun saveSyncKey(k: String) = putStr("sync_key", k.trim())
    fun loadSyncUrl(): String = getStr("sync_url", "https://blik.lol/calendar_sync.php").ifBlank { "https://blik.lol/calendar_sync.php" }
    fun saveSyncUrl(u: String) = putStr("sync_url", u.trim())
}
