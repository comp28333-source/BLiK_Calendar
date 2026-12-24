package com.blik.calendar

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.blik.calendar.data.CalendarDatabase
import com.blik.calendar.theme.parseColorSafe
import com.blik.calendar.ui.CalendarController
import com.blik.calendar.ui.components.ToastOverlay
import com.blik.calendar.ui.modals.*
import com.blik.calendar.ui.screens.*

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val ctrl = CalendarController(CalendarDatabase(applicationContext))
        setContent {
            var showTable by remember { mutableStateOf(false) }
            var editNoteDate by remember { mutableStateOf<String?>(null) }
            var showSearch by remember { mutableStateOf(false) }
            var showYM by remember { mutableStateOf(false) }
            var showCalSet by remember { mutableStateOf(false) }
            var showTblSet by remember { mutableStateOf(false) }
            var showSyncKey by remember { mutableStateOf(false) }
            var showExport by remember { mutableStateOf(false) }
            var showImport by remember { mutableStateOf(false) }

            Box(Modifier.fillMaxSize()) {
                if (showTable) TableScreen(ctrl, { showTable = false }, { showTblSet = true })
                else CalendarScreen(ctrl, { editNoteDate = it }, { showSearch = true }, { showYM = true }, { showTable = true }, { showExport = true }, { showImport = true }, { showCalSet = true }, { showSyncKey = true })
                editNoteDate?.let { NoteEditorDialog(it, ctrl) { editNoteDate = null } }
                if (showSearch) SearchNotesDialog(ctrl, { showSearch = false }) { editNoteDate = it }
                if (showYM) YearMonthJumpDialog(ctrl) { showYM = false }
                if (showCalSet) CalendarSettingsDialog(ctrl) { showCalSet = false }
                if (showTblSet) TableSettingsDialog(ctrl) { showTblSet = false }
                if (showSyncKey) SyncKeyDialog(ctrl) { showSyncKey = false }
                if (showExport) ExportDialog(ctrl) { showExport = false }
                if (showImport) ImportDialog(ctrl) { showImport = false }
                ToastOverlay(ctrl.toastMsg, parseColorSafe(ctrl.calSettings.card_bg), parseColorSafe(ctrl.calSettings.day_font_color))
            }
        }
    }
}
