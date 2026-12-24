package com.blik.calendar.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.blik.calendar.model.*
import com.blik.calendar.theme.*

@Composable
fun StyledButton(
    text: String, style: VisualStyle, bg: Color, textColor: Color,
    accent: Color, isDark: Boolean, modifier: Modifier = Modifier,
    fontSize: Int = 12, cornerPct: Float = 36f, depthPct: Float = 45f, shadowPct: Float = 50f, onClick: () -> Unit
) {
    val shape = RoundedCornerShape(percent = (cornerPct * 0.5f).toInt().coerceIn(0, 50))
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .styledSurface(style, bg, accent, isDark, cornerPct, false, depthPct, shadowPct)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Text(text, color = textColor, fontSize = fontSize.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
@Composable
fun CompactInput(
    value: String, onValueChange: (String) -> Unit, bg: Color, textColor: Color,
    modifier: Modifier = Modifier, hint: String = "", fontSize: Int = 13,
    isNumber: Boolean = false, center: Boolean = false, singleLine: Boolean = true, showBorder: Boolean = true
) {
    BasicTextField(
        value = value, onValueChange = onValueChange, singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = if (isNumber) KeyboardType.Number else KeyboardType.Text),
        textStyle = TextStyle(color = textColor, fontSize = fontSize.sp, fontWeight = FontWeight.SemiBold, textAlign = if (center) TextAlign.Center else TextAlign.Start),
        cursorBrush = SolidColor(textColor),
        modifier = modifier.clip(RoundedCornerShape(8.dp)).background(bg).then(if (showBorder) Modifier.border(1.dp, textColor.copy(0.15f), RoundedCornerShape(8.dp)) else Modifier).padding(horizontal = 8.dp, vertical = 6.dp),
        decorationBox = { inner ->
            Box(contentAlignment = if (center) Alignment.Center else Alignment.CenterStart) {
                if (value.isEmpty() && hint.isNotEmpty()) Text(hint, color = textColor.copy(0.45f), fontSize = fontSize.sp)
                inner()
            }
        }
    )
}

@Composable
fun ColorPickerField(label: String, hex: String, onHexChange: (String) -> Unit, textColor: Color, inputBg: Color, accent: Color) {
    var showPick by remember { mutableStateOf(false) }
    val curColor = parseColorSafe(hex)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label.isNotEmpty()) Text(label, color = textColor, fontSize = 11.sp)
        Box(Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)).background(curColor).border(1.dp, textColor.copy(0.4f), RoundedCornerShape(6.dp)).clickable { showPick = true })
        CompactInput(hex, onHexChange, inputBg, textColor, Modifier.width(84.dp), fontSize = 11)
    }
    if (showPick) ColorPalettePopup(curColor, inputBg, textColor, accent, { onHexChange(colorToHex(it)); showPick = false }, { showPick = false })
}
@Composable
fun ColorPalettePopup(initColor: Color, bg: Color, txt: Color, acc: Color, onPick: (Color) -> Unit, onDismiss: () -> Unit) {
    var r by remember { mutableFloatStateOf(initColor.red) }
    var g by remember { mutableFloatStateOf(initColor.green) }
    var b by remember { mutableFloatStateOf(initColor.blue) }
    val cur = Color(r, g, b)
    val quick = listOf("#181C23","#202630","#262D39","#191E26","#EEF2F7","#8D99AB","#E5EBF2","#FFFFFF","#007AFF","#29B6F6","#00E676","#EF5350","#FF9800","#FFEE58","#AB47BC","#FC8181","#3B2020","#FFE3E3")
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.clip(RoundedCornerShape(14.dp)).background(bg).border(1.dp, acc.copy(0.5f), RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(cur).border(1.dp, txt.copy(0.4f), RoundedCornerShape(8.dp)))
                Text("ВЫБОР ЦВЕТА: ${colorToHex(cur)}", color = txt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            for (row in quick.chunked(6)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { h ->
                        val c = parseColorSafe(h)
                        Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(5.dp)).background(c).border(1.dp, txt.copy(0.3f), RoundedCornerShape(5.dp)).clickable { r = c.red; g = c.green; b = c.blue })
                    }
                }
            }
            Text("R: ${(r*255).toInt()}  G: ${(g*255).toInt()}  B: ${(b*255).toInt()}", color = txt, fontSize = 11.sp)
            Slider(value = r, onValueChange = { r = it }); Slider(value = g, onValueChange = { g = it }); Slider(value = b, onValueChange = { b = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPick(cur) }, Modifier.weight(1f)) { Text("ОК", fontSize = 12.sp) }
                OutlinedButton(onClick = onDismiss, Modifier.weight(1f)) { Text("ОТМЕНА", fontSize = 12.sp) }
            }
        }
    }
}
@Composable
fun SettingCard(title: String, cardBg: Color, txt: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(cardBg.copy(0.85f)).border(1.dp, txt.copy(0.12f), RoundedCornerShape(10.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = txt, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        content()
    }
}

@Composable
fun IntField(value: Int, onValue: (Int) -> Unit, inpBg: Color, txt: Color, modifier: Modifier = Modifier.width(52.dp), min: Int = 4, max: Int = 99) {
    var raw by remember { mutableStateOf(value.toString()) }
    var lastExt by remember { mutableIntStateOf(value) }
    if (value != lastExt) {
        lastExt = value
        if (raw.toIntOrNull() != value) raw = value.toString()
    }
    CompactInput(raw, { s ->
        val d = s.filter(Char::isDigit).take(3)
        raw = d
        d.toIntOrNull()?.let { if (it in min..max) onValue(it) }
    }, inpBg, txt, modifier, isNumber = true, center = true, fontSize = 11)
}


@Composable
fun IntInput(
    value: Int, onValue: (Int) -> Unit, bg: Color, txt: Color,
    modifier: Modifier = Modifier, minVal: Int = 0, maxVal: Int = 99, fontSize: Int = 11
) {
    var raw by remember { mutableStateOf(value.toString()) }
    var lastSent by remember { mutableIntStateOf(value) }
    LaunchedEffect(value) { if (value != lastSent) { raw = value.toString(); lastSent = value } }
    CompactInput(raw, { s ->
        val clean = s.filter(Char::isDigit).take(3); raw = clean
        val parsed = if (clean.isEmpty()) minVal else (clean.toIntOrNull() ?: minVal).coerceIn(minVal, maxVal)
        lastSent = parsed; onValue(parsed)
    }, bg, txt, modifier, fontSize = fontSize, isNumber = true, center = true)
}

@Composable
fun SizeAndBoldRow(size: Int, onSize: (Int) -> Unit, bold: Boolean, onBold: (Boolean) -> Unit, txt: Color, inpBg: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Размер:", color = txt, fontSize = 11.sp)
        IntField(size, onSize, inpBg, txt)
        Text("Жирный:", color = txt, fontSize = 11.sp)
        Checkbox(checked = bold, onCheckedChange = onBold, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun AlphaSliderRow(label: String, alpha: Float, onAlpha: (Float) -> Unit, txt: Color) {
    Column {
        Text("$label: ${(alpha * 100).toInt()}%", color = txt, fontSize = 11.sp)
        Slider(value = alpha, onValueChange = onAlpha, valueRange = 0f..1f)
    }
}

@Composable
fun ToastOverlay(msg: String?, bg: Color, txt: Color) {
    if (msg == null) return
    Box(Modifier.fillMaxSize().padding(bottom = 24.dp), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.clip(RoundedCornerShape(50)).background(bg).border(1.dp, txt.copy(0.2f), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 9.dp)) {
            Text(msg, color = txt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
