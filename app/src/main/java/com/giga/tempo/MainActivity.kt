package com.giga.tempo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Background = Color(0xFF101116)
private val Surface = Color(0xFF1B1D25)
private val Muted = Color(0xFF9295A3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TempoApp() }
    }
}

@Composable
fun TempoApp() {
    val context = LocalContext.current
    val settings = remember { ThemeSettings(context) }
    val usageRepository = remember { UsageRepository(context) }
    val scope = rememberCoroutineScope()
    val palette by settings.palette.collectAsState(initial = AccentPalette.BLUE_VIOLET)
    var selectedTab by remember { mutableStateOf(0) }
    var hasPermission by remember { mutableStateOf(usageRepository.hasPermission()) }
    var usage by remember { mutableStateOf(usageRepository.todayUsage()) }

    fun refresh() {
        hasPermission = usageRepository.hasPermission()
        usage = usageRepository.todayUsage()
    }

    LaunchedEffect(Unit) { refresh() }

    val accent = Color(palette.hex)
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF101116),
            background = Background,
            surface = Surface,
            onBackground = Color(0xFFF4F4F7),
            onSurface = Color(0xFFF4F4F7)
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Scaffold(
                containerColor = Background,
                bottomBar = {
                    NavigationBar(containerColor = Surface) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Rounded.Timer, null) },
                            label = { Text("Обзор") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Rounded.Apps, null) },
                            label = { Text("Приложения") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Rounded.Analytics, null) },
                            label = { Text("Аналитика") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Rounded.Settings, null) },
                            label = { Text("Настройки") }
                        )
                    }
                }
            ) { padding ->
                when (selectedTab) {
                    0 -> OverviewScreen(usage, hasPermission, accent, Modifier.padding(padding),
                        onGrant = { usageRepository.openPermissionSettings() }, onRefresh = ::refresh)
                    1 -> AppsScreen(usage, hasPermission, accent, Modifier.padding(padding),
                        onGrant = { usageRepository.openPermissionSettings() })
                    2 -> AnalyticsScreen(usage, hasPermission, accent, Modifier.padding(padding),
                        onGrant = { usageRepository.openPermissionSettings() })
                    else -> SettingsScreen(palette, accent, Modifier.padding(padding)) {
                        scope.launch { settings.setPalette(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun PermissionCard(accent: Color, onGrant: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Нужен доступ к статистике", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(
                "Android не разрешает приложениям читать экранное время без отдельного разрешения. Включи доступ для TEMPO в системных настройках.",
                color = Muted, fontSize = 13.sp, lineHeight = 19.sp
            )
            Button(onClick = onGrant, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                Text("Открыть настройки доступа")
            }
        }
    }
}

@Composable
private fun OverviewScreen(
    usage: List<AppUsage>, permission: Boolean, accent: Color, modifier: Modifier,
    onGrant: () -> Unit, onRefresh: () -> Unit
) {
    val total = usage.sumOf { it.minutes }
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp)) {
        PageTitle("Твой день", "Экранное время сегодня")
        Spacer(Modifier.height(22.dp))
        if (!permission) {
            PermissionCard(accent, onGrant)
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ОБЩЕЕ ВРЕМЯ", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                    Text(formatDuration(total), fontSize = 38.sp, fontWeight = FontWeight.Bold, color = accent)
                    Text("${usage.size} приложений использовано", color = Muted, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Чаще всего", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Обновить", color = accent, modifier = Modifier.clickable { onRefresh() })
            }
            Spacer(Modifier.height(10.dp))
            usage.take(5).forEach { AppUsageRow(it, accent, total) }
        }
    }
}

@Composable
private fun AppsScreen(usage: List<AppUsage>, permission: Boolean, accent: Color, modifier: Modifier, onGrant: () -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp)) {
        PageTitle("Приложения", "Распределение экранного времени")
        Spacer(Modifier.height(20.dp))
        if (!permission) PermissionCard(accent, onGrant)
        else if (usage.isEmpty()) Text("Пока нет данных за сегодня.", color = Muted)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(usage) { AppUsageRow(it, accent, usage.sumOf { app -> app.minutes }) }
        }
    }
}

@Composable
private fun AnalyticsScreen(usage: List<AppUsage>, permission: Boolean, accent: Color, modifier: Modifier, onGrant: () -> Unit) {
    val total = usage.sumOf { it.minutes }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageTitle("Аналитика", "Сводка за текущий день")
        if (!permission) PermissionCard(accent, onGrant)
        else {
            Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Всего сегодня", color = Muted)
                    Text(formatDuration(total), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Самое используемое: ${usage.firstOrNull()?.appName ?: "—"}", color = Muted)
                }
            }
            Text("Топ приложений", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            usage.take(8).forEach { AppUsageRow(it, accent, total) }
            Text("История по дням и почасовой график будут добавлены следующим этапом.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AppUsageRow(item: AppUsage, accent: Color, total: Long) {
    val fraction = if (total > 0) item.minutes.toFloat() / total else 0f
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Surface), contentAlignment = Alignment.Center) {
                Text(item.appName.take(1).uppercase(), color = accent, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.appName, fontWeight = FontWeight.Medium)
                Text(item.packageName, color = Muted, fontSize = 10.sp, maxLines = 1)
            }
            Text(formatDuration(item.minutes), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Surface)) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(accent))
        }
    }
}

@Composable
private fun SettingsScreen(
    selected: AccentPalette, accent: Color, modifier: Modifier,
    onPaletteSelected: (AccentPalette) -> Unit
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        PageTitle("Настройки", "Настрой TEMPO под себя")
        Text("Цветовая палитра", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text("Выбор применяется ко всему интерфейсу и сохраняется автоматически.", color = Muted, fontSize = 13.sp)
        AccentPalette.entries.forEach { palette ->
            val color = Color(palette.hex)
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onPaletteSelected(palette) },
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(14.dp))
                    Text(palette.title, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    RadioButton(selected == palette, onClick = { onPaletteSelected(palette) }, colors = RadioButtonDefaults.colors(selectedColor = accent))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("О приложении", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text("TEMPO • версия 1.0. Данные экранного времени читаются локально с устройства.", color = Muted, fontSize = 13.sp)
    }
}

private fun formatDuration(minutes: Long): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) "$hours ч $mins мин" else "$mins мин"
}
