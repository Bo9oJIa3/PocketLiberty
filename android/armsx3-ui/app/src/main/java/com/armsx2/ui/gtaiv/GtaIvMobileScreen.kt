package com.armsx2.ui.gtaiv

import android.widget.Toast
import android.app.ActivityManager
import android.view.InputDevice
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armsx2.ui.touch.TouchButtonId
import com.armsx2.ui.touch.TouchControls
import com.armsx2.navigation.AppRoute
import com.armsx2.navigation.SettingsCategory
import com.armsx2.navigation.UiNavigator
import com.armsx2.runtime.MainActivityRuntime
import com.armsx3.GtaIvMobileProfile
import com.armsx3.Rpcs3Bridge

private data class Tune(val name: String, val value: String, val group: String)

private val tuneList = listOf(
    Tune("Рендерер", "Vulkan", "Графика"),
    Tune("Масштаб разрешения", "50% · стартовый профиль", "Графика"),
    Tune("MSAA", "Выключено", "Графика"),
    Tune("Режим шейдеров", "Асинхронный", "Графика"),
    Tune("Frame Generation", "Выключено", "Графика"),
    Tune("Zero Frame Generation", "Выключено", "Графика"),
    Tune("Профиль Frame Generation", "Performance", "Графика"),
    Tune("Масштаб потока FG", "50%", "Графика"),
    Tune("Целевая частота FG", "Авто", "Графика"),
    Tune("Многопоточный RSX", "Включено", "Графика"),
    Tune("ZCULL", "Отключён для совместимости профиля", "Графика"),
    Tune("Relaxed ZCULL", "Включено", "Графика"),
    Tune("Масштабирование текстур GPU", "Включено", "Графика"),
    Tune("CPU blit", "Авто", "Графика"),
    Tune("Строгий рендеринг", "Выключено", "Графика"),
    Tune("Запись depth buffer", "Выключено", "Графика"),
    Tune("Чтение color buffer", "Выключено", "Графика"),
    Tune("Чтение depth buffer", "Выключено", "Графика"),
    Tune("Потоки компиляции шейдеров", "2", "Графика"),
    Tune("Texture LOD bias", "0", "Графика"),
    Tune("PPU decoder", "LLVM", "CPU / SPU"),
    Tune("SPU decoder", "LLVM", "CPU / SPU"),
    Tune("SPU block size", "Safe", "CPU / SPU"),
    Tune("Preferred SPU threads", "Авто", "CPU / SPU"),
    Tune("SPU loop detection", "Включено", "CPU / SPU"),
    Tune("Accurate SPU DMA", "Выключено", "CPU / SPU"),
    Tune("Max SPURS threads", "4", "CPU / SPU"),
    Tune("SPU cache", "Включён", "CPU / SPU"),
    Tune("LLVM precompilation", "Включено", "CPU / SPU"),
    Tune("Ограничитель кадров", "30 FPS", "Графика"),
)

private fun connectedGamepads(): List<String> = runCatching {
    InputDevice.getDeviceIds().asSequence().mapNotNull { id ->
        val device = InputDevice.getDevice(id) ?: return@mapNotNull null
        val isPad = device.supportsSource(InputDevice.SOURCE_GAMEPAD) ||
            device.supportsSource(InputDevice.SOURCE_JOYSTICK)
        if (!isPad || device.isVirtual) null else "${device.name} · ${if (device.supportsSource(InputDevice.SOURCE_JOYSTICK)) "стики" else "кнопки"}"
    }.distinct().toList()
}.getOrDefault(emptyList())

@Composable
fun GtaIvMobileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val accent = Color(0xFFFFB02E)
    var padRefresh by remember { mutableIntStateOf(0) }
    val gamepads = remember(padRefresh) { connectedGamepads() }
    val availableRamGb = remember(context) {
        runCatching {
            val manager = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as ActivityManager
            ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }.availMem / (1024.0 * 1024.0 * 1024.0)
        }.getOrDefault(0.0)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack) { Text("←") }
            Column(Modifier.weight(1f)) {
                Text("GTA IV MOBILE", fontSize = 12.sp, color = accent, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Liberty City на Android", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF171D28)),
        ) {
            Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF303C50), Color(0xFF151A24)))).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("IV", color = accent, fontSize = 54.sp, fontWeight = FontWeight.Black, lineHeight = 56.sp)
                    Text("Профиль Snapdragon 778G", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Настройки рассчитаны на первый тест запуска. 30 FPS — целевой лимит, а не гарантия скорости эмуляции.", color = Color.White.copy(alpha = .76f), fontSize = 13.sp)
                    Button(onClick = {
                        val result = GtaIvMobileProfile.apply()
                        Toast.makeText(context, "Профиль применён: ${result.accepted} параметров", Toast.LENGTH_LONG).show()
                    }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) {
                        Text("Применить профиль", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = {
                        val result = GtaIvMobileProfile.applyCompatibility()
                        Toast.makeText(context, "Режим совместимости: ${result.accepted} параметров", Toast.LENGTH_LONG).show()
                    }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) {
                        Text("Режим совместимости · меньше нагрузка", fontSize = 14.sp)
                    }
                    OutlinedButton(onClick = {
                        TouchControls.ensureLoaded()
                        val current = TouchControls.activeLayout.value
                        val enlarged = current.copy(buttons = current.buttons.map { cfg ->
                            val factor = when (cfg.id.kind) {
                                TouchButtonId.Kind.FACE -> 1.22f
                                TouchButtonId.Kind.SHOULDER -> 1.18f
                                TouchButtonId.Kind.MENU -> 1.20f
                                TouchButtonId.Kind.STICK, TouchButtonId.Kind.DPAD -> 1.08f
                                else -> 1.12f
                            }
                            cfg.copy(sizeDp = (cfg.sizeDp * factor).coerceAtMost(210f))
                        })
                        TouchControls.activeLayout.value = enlarged
                        TouchControls.saveLiveLayoutToActive()
                        Toast.makeText(context, "Сенсорные кнопки увеличены", Toast.LENGTH_LONG).show()
                    }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) {
                        Text("Увеличить сенсорные кнопки", fontSize = 15.sp)
                    }
                    OutlinedButton(onClick = { MainActivityRuntime.promptLaunchGame() }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) {
                        Text("Выбрать образ игры / EBOOT.BIN", fontSize = 15.sp)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction("🎮", "Управление", Modifier.weight(1f)) { UiNavigator.navigate(AppRoute.Settings(SettingsCategory.Controls)) }
            QuickAction("🖥️", "Графика", Modifier.weight(1f)) { UiNavigator.navigate(AppRoute.Settings(SettingsCategory.Graphics)) }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Проверка перед запуском", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(if (availableRamGb <= 0.0) "Свободная RAM: нет данных" else "Свободная RAM: ${String.format(java.util.Locale.US, "%.1f", availableRamGb)} ГБ", fontSize = 13.sp)
                Text(Rpcs3Bridge.unsupportedCpuMessage ?: if (availableRamGb in 0.01..2.49) "Мало свободной памяти. Закрой тяжёлые приложения перед запуском." else "Проверка CPU: ограничений ARMv8.1 не обнаружено.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Text("Проверка предупреждает о рисках, но не может перехватить сбой нативного ядра.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎮 Геймпад", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (gamepads.isEmpty()) "Контроллер не обнаружен. Подключи Bluetooth- или USB-геймпад и нажми «Проверить»." else "Обнаружено: ${gamepads.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                gamepads.forEach { Text("• $it", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                OutlinedButton(onClick = { padRefresh++ }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
                    Text("Проверить подключение", fontSize = 15.sp)
                }
                Text("Поддерживаются цифровые кнопки, D-pad и аналоговые стики. Сопоставление кнопок настраивается в разделе «Управление».", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }

        Text("30 параметров профиля", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Значения применяются к RPCS3 перед запуском распознанной версии GTA IV.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        varGroup("Графика", tuneList.filter { it.group == "Графика" }, accent)
        varGroup("CPU / SPU", tuneList.filter { it.group == "CPU / SPU" }, accent)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Поддерживаемые Title ID", fontWeight = FontWeight.Bold)
                Text("BLUS30682 · BLUS30127 · NPUB30702", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                Text("Нужны собственные игровые данные и установленная PS3 firmware. Они не входят в приложение.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun QuickAction(icon: String, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(104.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.Start) {
            Text(icon, fontSize = 22.sp)
            Text(title, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun varGroup(title: String, rows: List<Tune>, accent: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(title, color = accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            rows.forEachIndexed { index, row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(row.name, modifier = Modifier.weight(1f), fontSize = 13.sp)
                    Text(row.value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                if (index != rows.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f))
            }
        }
    }
}
