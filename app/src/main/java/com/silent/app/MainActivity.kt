package com.silent.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import java.time.LocalDate

private val Bg = Color(0xFF100D0E)
private val Panel = Color(0xFF1B1517)
private val Red = Color(0xFF9E343B)
private val Glow = Color(0xFFE36A68)
private val Paper = Color(0xFFD8C3B9)
private val Muted = Color(0xFF927E7A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SilentApp() }
    }
}

@Composable
private fun SilentApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("CUES") }
    val prefs = remember { context.getSharedPreferences("silent", Context.MODE_PRIVATE) }
    var strange by remember {
        mutableIntStateOf(
            if (prefs.getString("strange_day", "") == LocalDate.now().toString())
                prefs.getInt("strange_count", 0) else 0
        )
    }
    var note by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(listOf<String>()) }
    var dayEnabled by remember { mutableStateOf(true) }
    var nightEnabled by remember { mutableStateOf(false) }
    var wildInterval by remember { mutableIntStateOf(30) }
    var wildCount by remember { mutableIntStateOf(20) }
    var signal by remember { mutableStateOf(true) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Glow,
        onBackground = Paper, onSurface = Paper
    )) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◉", color = Glow, fontSize = 25.sp)
                    Spacer(Modifier.width(12.dp))
                    Text("SILENT", color = Paper, fontSize = 28.sp,
                        fontFamily = FontFamily.Serif, letterSpacing = 4.sp)
                    Spacer(Modifier.weight(1f))
                    Text("0.01", color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text("Осознанность начинается с внимания.", color = Muted, fontSize = 12.sp)
            }
            HorizontalDivider(color = Red.copy(alpha = .8f), thickness = 1.dp)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("CUES", "WILD", "STRANGE", "NOTES", "LOOK").forEach { item ->
                    Column(
                        Modifier.clickable { page = item }.padding(horizontal = 5.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(item, color = if (page == item) Glow else Muted,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.width(30.dp).height(2.dp)
                            .background(if (page == item) Red else Color.Transparent))
                    }
                }
            }
            HorizontalDivider(color = Red.copy(alpha = .35f))
            AnimatedContent(
                targetState = page,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "page"
            ) { selected ->
                LazyColumn(
                    Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        when (selected) {
                            "CUES" -> {
                                SectionTitle("ДНЕВНЫЕ ПОДСКАЗКИ")
                                SettingSwitch("Включить дневные подсказки", dayEnabled) { dayEnabled = it }
                                SettingLine("Время начала", "09:00")
                                SettingLine("Время окончания", "21:00")
                                SettingLine("Количество в день", "8")
                                SettingLine("Звук", "Системный")
                                SettingLine("Вибрация", "Средняя")
                                Spacer(Modifier.height(14.dp))
                                SectionTitle("НОЧНЫЕ ПОДСКАЗКИ")
                                SettingSwitch("Включить ночные подсказки", nightEnabled) { nightEnabled = it }
                                SettingLine("Время начала", "23:00")
                                SettingLine("Время окончания", "07:00")
                                SettingLine("Количество за ночь", "4")
                                SettingLine("Звук", "Системный")
                                SettingLine("Вибрация", "Слабая")
                                Spacer(Modifier.height(10.dp))
                                OutlineAction("ПРОВЕРИТЬ СЕЙЧАС")
                            }
                            "WILD" -> {
                                SectionTitle("WILD INDUCER")
                                SettingLine("Интервал между вибрациями", "$wildInterval сек.")
                                Slider(wildInterval.toFloat(), { wildInterval = it.toInt() }, valueRange = 5f..120f)
                                SettingLine("Количество вибраций", "$wildCount")
                                Slider(wildCount.toFloat(), { wildCount = it.toInt() }, valueRange = 1f..60f)
                                SettingLine("Задержка перед началом", "60 сек.")
                                SettingLine("Интенсивность", "Средняя")
                                OutlineAction("ТЕСТ")
                                SolidAction("▶  ЗАПУСТИТЬ")
                                Text("Прототип: управление вибрацией будет подключено в следующей сборке.",
                                    color = Muted, fontSize = 11.sp)
                            }
                            "STRANGE" -> {
                                SectionTitle("STRANGE")
                                Spacer(Modifier.height(30.dp))
                                Text("△  ◉  △", color = Glow, fontSize = 34.sp,
                                    modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                Text("$strange", color = Paper, fontSize = 64.sp,
                                    fontFamily = FontFamily.Serif,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                Spacer(Modifier.height(12.dp))
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Box(
                                        Modifier.size(112.dp).border(1.dp, Glow, RoundedCornerShape(60.dp))
                                            .background(Red.copy(alpha = .18f), RoundedCornerShape(60.dp))
                                            .clickable {
                                                strange += 1
                                                prefs.edit().putString("strange_day", LocalDate.now().toString())
                                                    .putInt("strange_count", strange).apply()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) { Text("+1", color = Paper, fontSize = 32.sp, fontFamily = FontFamily.Serif) }
                                }
                                Spacer(Modifier.height(16.dp))
                                Text("Счётчик сбрасывается в полночь.",
                                    color = Muted, fontSize = 12.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                            "NOTES" -> {
                                SectionTitle("NOTES  ·  140")
                                OutlinedTextField(
                                    value = note, onValueChange = { if (it.length <= 140) note = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Короткая мысль…", color = Muted) },
                                    supportingText = { Text("${note.length} / 140", color = Muted) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Glow, unfocusedBorderColor = Red.copy(alpha = .5f),
                                        focusedTextColor = Paper, unfocusedTextColor = Paper
                                    )
                                )
                                SolidAction("СОХРАНИТЬ ЗАПИСКУ") { if (note.isNotBlank()) { notes = listOf(note) + notes; note = "" } }
                                notes.forEach { Text("—  $it", color = Paper, fontSize = 14.sp) }
                                if (notes.isEmpty()) Text("Пока здесь тихо.", color = Muted, fontSize = 12.sp)
                            }
                            else -> {
                                SectionTitle("APPEARANCE")
                                Text("Сигнал искажения", color = Paper)
                                SettingSwitch("Случайные помехи", signal) { signal = it }
                                SettingLine("Интенсивность", "Средняя")
                                Spacer(Modifier.height(10.dp))
                                SectionTitle("ТЕМЫ")
                                listOf("WORLD OF HORROR", "SILENT HILL", "OCCULT").forEach {
                                    OutlineAction(it)
                                }
                                Text("Выбор тем будет подключён в следующем этапе.", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun SectionTitle(value: String) {
    Text(value, color = Glow, fontSize = 14.sp, letterSpacing = 2.sp,
        fontFamily = FontFamily.Serif, modifier = Modifier.padding(vertical = 8.dp))
    HorizontalDivider(color = Red.copy(alpha = .55f))
}
@Composable private fun SettingLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Paper, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = Glow, fontSize = 13.sp)
    }
}
@Composable private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Paper, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked, onChange)
    }
}
@Composable private fun OutlineAction(label: String) {
    Box(Modifier.fillMaxWidth().border(1.dp, Red, RoundedCornerShape(3.dp))
        .clickable { }.padding(14.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Paper, fontSize = 13.sp, letterSpacing = 1.sp)
    }
}
@Composable private fun SolidAction(label: String, onClick: () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().background(Red.copy(alpha = .55f), RoundedCornerShape(3.dp))
        .clickable { onClick() }.padding(14.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Paper, fontSize = 13.sp, letterSpacing = 1.sp)
    }
}
