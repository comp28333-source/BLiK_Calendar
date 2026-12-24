package com.blik.calendar.data

import com.blik.calendar.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object JsonCodec {
    val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; encodeDefaults = true; prettyPrint = true }

    fun encodeExport(p: ExportPayload): String = json.encodeToString(p)

    fun parseImport(raw: String): ExportPayload {
        val root = json.parseToJsonElement(raw.trim()).jsonObject
        val dbObj = root["calendar_db"]?.jsonObject ?: root
        val rawNotes = dbObj["notes"]?.jsonObject ?: JsonObject(emptyMap())
        val normNotes = buildJsonObject {
            for ((k, v) in rawNotes) {
                if (v is JsonPrimitive) put(k, buildJsonObject { put("text", v.content); put("color", "#00E676") })
                else put(k, v)
            }
        }
        val fixedDb = buildJsonObject {
            for ((k, v) in dbObj) put(k, if (k == "notes") normNotes else v)
        }
        val db = json.decodeFromJsonElement<CalendarDb>(fixedDb)
        val cs = root["calendar_settings"]?.let { runCatching { json.decodeFromJsonElement<CalendarSettings>(it) }.getOrNull() }
        val ts = root["table_settings"]?.let { runCatching { json.decodeFromJsonElement<TableSettings>(it) }.getOrNull() }
        return ExportPayload(db, cs, ts)
    }
}

@Serializable
data class SyncResponse(
    val ok: Boolean = false,
    val error: String? = null,
    val notes_count: Int = 0,
    val payload: JsonElement? = null
)

object SyncClient {
    suspend fun push(urlStr: String, key: String, payload: ExportPayload): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyObj = buildJsonObject {
                put("action", "push")
                put("sync_key", key)
                put("payload", JsonCodec.json.encodeToJsonElement(payload))
            }
            val resp = postJson(urlStr, JsonCodec.json.encodeToString(bodyObj))
            if (!resp.ok) error(resp.error ?: "Ошибка сервера")
            resp.notes_count
        }
    }

    suspend fun pull(urlStr: String, key: String): Result<Pair<ExportPayload, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyObj = buildJsonObject { put("action", "pull"); put("sync_key", key) }
            val resp = postJson(urlStr, JsonCodec.json.encodeToString(bodyObj))
            if (!resp.ok) error(resp.error ?: "Ошибка сервера")
            val payloadStr = resp.payload?.toString() ?: "{}"
            JsonCodec.parseImport(payloadStr) to resp.notes_count
        }
    }
    private fun postJson(urlStr: String, jsonBody: String): SyncResponse {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        try {
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            return JsonCodec.json.decodeFromString<SyncResponse>(text)
        } finally { conn.disconnect() }
    }
}

object DateMath {
    fun calcMonthDays(y: Int, m: Int, r: MonthRange?): Int {
        if (r == null) return 0
        var sum = 0
        sum += rangeDays(y, m, r.from1, r.to1)
        sum += rangeDays(y, m, r.from2, r.to2)
        return sum
    }
    private fun rangeDays(y: Int, m: Int, f: String, t: String): Int {
        val d1 = f.trim().toIntOrNull() ?: return 0
        val d2 = t.trim().toIntOrNull() ?: return 0
        return runCatching {
            val a = LocalDate.of(y, m, d1); val b = LocalDate.of(y, m, d2)
            if (!a.isAfter(b)) ChronoUnit.DAYS.between(a, b).toInt() + 1 else 0
        }.getOrDefault(0)
    }
    fun calcYearDays(y: Int, all: Map<String, Map<String, MonthRange>>): Int =
        (1..12).sumOf { m -> calcMonthDays(y, m, all[y.toString()]?.get(m.toString())) }
    fun calcAllTimeDays(all: Map<String, Map<String, MonthRange>>): Int =
        all.entries.sumOf { (yStr, mMap) -> val y = yStr.toIntOrNull() ?: 0; mMap.entries.sumOf { (mStr, r) -> calcMonthDays(y, mStr.toIntOrNull() ?: 1, r) } }
    fun calcPeriodDays(startIso: String, endIso: String): Int? = runCatching {
        if (startIso.isBlank() || endIso.isBlank()) return null
        val a = LocalDate.parse(startIso); val b = LocalDate.parse(endIso)
        ChronoUnit.DAYS.between(a, b).toInt() + 1
    }.getOrNull()
}
