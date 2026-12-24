package com.blik.calendar.ui.modals

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.blik.calendar.theme.parseColorSafe
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.*
import kotlinx.coroutines.*

@Composable
fun SyncKeyDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    val cs = ctrl.calSettings; val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color)
    val inp = parseColorSafe(cs.other_cell_color); val acc = parseColorSafe(cs.accent_color)
    var key by remember { mutableStateOf(ctrl.syncKey) }
    var url by remember { mutableStateOf(ctrl.syncUrl) }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.45f), RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🔑 СИНХРОНИЗАЦИЯ КАЛЕНДАРЯ", color = txt, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            Text("Личный ключ (от 4 символов). По нему данные отправляются и загружаются отдельно.", color = txt.copy(0.7f), fontSize = 11.sp)
            Text("КЛЮЧ СИНХРОНИЗАЦИИ:", color = txt.copy(0.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            CompactInput(key, { key = it }, inp, txt, Modifier.fillMaxWidth(), hint = "Введите личный ключ...")
            Text("URL СЕРВЕРА:", color = txt.copy(0.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            CompactInput(url, { url = it }, inp, txt, Modifier.fillMaxWidth(), hint = "https://blik.lol/calendar_sync.php")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyledButton("СОХРАНИТЬ", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.weight(1f)) {
                    if (key.trim().length < 4) ctrl.showToast("Ключ должен быть не короче 4 символов")
                    else { ctrl.saveSyncConfig(key, url); onDismiss() }
                }
                StyledButton("ОТМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.weight(1f)) { onDismiss() }
            }
        }
    }
}

@Composable
fun ExportDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    val ctx = LocalContext.current; val cs = ctrl.calSettings; val scope = rememberCoroutineScope()
    val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color); val acc = parseColorSafe(cs.accent_color)
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) scope.launch(Dispatchers.IO) {
            runCatching { ctx.contentResolver.openOutputStream(uri)?.use { it.write(ctrl.buildExportJson().toByteArray(Charsets.UTF_8)) } }
                .onSuccess { withContext(Dispatchers.Main) { ctrl.showToast("Файл сохранён"); onDismiss() } }
                .onFailure { withContext(Dispatchers.Main) { ctrl.showToast("Ошибка записи файла") } }
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.45f), RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ЭКСПОРТ ДАННЫХ", color = txt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            StyledButton("СКАЧАТЬ ФАЙЛ JSON", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth(), 13) { saveLauncher.launch("calendar_backup_${ctrl.calYear}.json") }
            StyledButton("КОПИРОВАТЬ В БУФЕР ОБМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth(), 13) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("calendar_json", ctrl.buildExportJson()))
                ctrl.showToast("Скопировано в буфер обмена"); onDismiss()
            }
            StyledButton("ЗАКРЫТЬ", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth()) { onDismiss() }
        }
    }
}

@Composable
fun ImportDialog(ctrl: CalendarController, onDismiss: () -> Unit) {
    val ctx = LocalContext.current; val cs = ctrl.calSettings; val scope = rememberCoroutineScope()
    val card = parseColorSafe(cs.card_bg); val txt = parseColorSafe(cs.day_font_color)
    val inp = parseColorSafe(cs.other_cell_color); val acc = parseColorSafe(cs.accent_color)
    var jsonText by remember { mutableStateOf("") }
    var fileLabel by remember { mutableStateOf<String?>(null) }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch(Dispatchers.IO) {
            val raw = runCatching { ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } }.getOrNull()
            withContext(Dispatchers.Main) {
                if (raw != null) { fileLabel = "Файл выбран (${raw.length} симв.)"; ctrl.importFromJson(raw) { if (it) onDismiss() } }
                else ctrl.showToast("Не удалось прочитать файл")
            }
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(card).border(1.dp, acc.copy(0.45f), RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("ИМПОРТ ДАННЫХ", color = txt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            StyledButton("📁 ВЫБРАТЬ ФАЙЛ .JSON", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.fillMaxWidth(), 13) { openLauncher.launch(arrayOf("application/json", "*/*")) }
            if (fileLabel != null) Text(fileLabel!!, color = acc, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Или вставьте JSON ниже:", color = txt.copy(0.7f), fontSize = 11.sp)
            CompactInput(jsonText, { jsonText = it }, inp, txt, Modifier.fillMaxWidth().height(100.dp), hint = "{\"calendar_db\": ...}", singleLine = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyledButton("ЗАГРУЗИТЬ", ctrl.visualStyle, Color(0xFF66BB6A), Color(0xFF0B2410), acc, ctrl.isDark, Modifier.weight(1f)) { ctrl.importFromJson(jsonText) { if (it) onDismiss() } }
                StyledButton("ОТМЕНА", ctrl.visualStyle, card, txt, acc, ctrl.isDark, Modifier.weight(1f)) { onDismiss() }
            }
        }
    }
}
