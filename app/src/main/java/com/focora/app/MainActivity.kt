package com.focora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val accents = listOf(
    Color(0xFF8B7CFF),
    Color(0xFF55A8FF),
    Color(0xFF38BFA0),
    Color(0xFFFF9B71),
    Color(0xFFE77DB5),
    Color(0xFFB2A47A)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("focora", MODE_PRIVATE)

        setContent {

            var onboarded by remember {
                mutableStateOf(prefs.getBoolean("onboarded", false))
            }

            var theme by remember {
                mutableStateOf(prefs.getString("theme", "system") ?: "system")
            }

            var accent by remember {
                mutableIntStateOf(prefs.getInt("accent", 0))
            }

            val dark = when (theme) {
                "dark" -> true
                "light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            MaterialTheme(
                colorScheme = if (dark) {
                    darkColorScheme(primary = accents[accent])
                } else {
                    lightColorScheme(primary = accents[accent])
                }
            ) {

                if (!onboarded) {

                    OnboardingScreen(
                        onFinish = {
                            prefs.edit()
                                .putBoolean("onboarded", true)
                                .apply()

                            onboarded = true
                        }
                    )

                } else {

                    FocoraApp(
                        theme = theme,
                        accent = accent,
                        onThemeChange = {
                            theme = it
                            prefs.edit().putString("theme", it).apply()
                        },
                        onAccentChange = {
                            accent = it
                            prefs.edit().putInt("accent", it).apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {

    var page by remember { mutableIntStateOf(0) }

    var goal by remember {
        mutableStateOf("Меньше отвлекаться")
    }

    val titles = listOf(
        "Верни себе\nвремя.",
        "Меньше шума.\nБольше важного.",
        "С чего начнём?"
    )

    val descriptions = listOf(
        "FOCORA помогает контролировать использование телефона.",
        "Создавай периоды концентрации и уделяй внимание важным вещам.",
        "Выбери главную цель использования приложения."
    )

    Column(
        Modifier
            .fillMaxSize()
            .padding(26.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                Modifier
                    .size(12.dp)
                    .background(Color(0xFF8B7CFF), CircleShape)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                "FOCORA",
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.weight(1f))

            Text("${page + 1}/3")
        }

        Column {

            Text(
                titles[page],
                fontSize = 38.sp,
                lineHeight = 43.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(18.dp))

            Text(
                descriptions[page],
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (page == 2) {

                Spacer(Modifier.height(20.dp))

                listOf(
                    "Меньше отвлекаться",
                    "Лучше учиться",
                    "Повысить продуктивность",
                    "Контролировать экранное время"
                ).forEach {

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .background(
                                if (goal == it)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { goal = it }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(it, Modifier.weight(1f))

                        RadioButton(
                            selected = goal == it,
                            onClick = { goal = it }
                        )
                    }
                }
            }
        }

        Column {

            Button(
                onClick = {
                    if (page < 2) page++ else onFinish()
                },
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {

                Text(
                    if (page == 2) "Начать пользоваться"
                    else "Продолжить"
                )
            }

            if (page > 0) {

                TextButton(
                    onClick = { page-- },
                    Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Назад")
                }
            }
        }
    }
}

@Composable
fun FocoraApp(
    theme: String,
    accent: Int,
    onThemeChange: (String) -> Unit,
    onAccentChange: (Int) -> Unit
) {

    var selected by remember { mutableIntStateOf(0) }

    Scaffold(

        bottomBar = {

            NavigationBar {

                val items = listOf(
                    "Главная",
                    "Фокус",
                    "Статистика",
                    "Профиль"
                )

                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.CenterFocusStrong,
                    Icons.Default.BarChart,
                    Icons.Default.Person
                )

                items.forEachIndexed { index, item ->

                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = {
                            Icon(icons[index], contentDescription = item)
                        },
                        label = { Text(item) }
                    )
                }
            }
        }

    ) { padding ->

        when (selected) {

            0 -> HomeScreen(padding) {
                selected = 1
            }

            1 -> FocusScreen(padding)

            2 -> StatsScreen(padding)

            3 -> SettingsScreen(
                padding,
                theme,
                accent,
                onThemeChange,
                onAccentChange
            )
        }
    }
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    onFocus: () -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(22.dp)
    ) {

        Text(
            "FOCORA",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(30.dp))

        Text(
            "Твоё время —\nтвой выбор.",
            fontSize = 34.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Card(
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(Modifier.padding(22.dp)) {

                Text("ГОТОВ К ФОКУСУ")

                Spacer(Modifier.height(12.dp))

                Text(
                    "Один шаг за раз.",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text("Выдели время для главного.")

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onFocus,
                    Modifier.fillMaxWidth()
                ) {
                    Text("Начать фокус-сессию")
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "ТВОИ ИНСТРУМЕНТЫ",
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        InfoCard(
            "Концентрация",
            "Время для важных задач",
            Icons.Default.Timer
        )

        InfoCard(
            "Привычки",
            "Следи за своим прогрессом",
            Icons.Default.Insights
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    subtitle: String,
    icon: ImageVector
) {

    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp)
    ) {

        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(15.dp))

            Column {

                Text(title, fontWeight = FontWeight.SemiBold)

                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun FocusScreen(padding: PaddingValues) {

    var minutes by remember { mutableIntStateOf(25) }

    var seconds by remember {
        mutableIntStateOf(25 * 60)
    }

    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {

        while (running && seconds > 0) {

            delay(1000)

            seconds--
        }

        if (seconds == 0) {
            running = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(22.dp)
    ) {

        Text(
            "Фокус",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text("Выдели время для одной задачи.")

        Spacer(Modifier.height(35.dp))

        Box(
            Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            Surface(
                Modifier.size(220.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        "%02d:%02d".format(seconds / 60, seconds % 60),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("ВРЕМЯ ФОКУСА")
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            listOf(15, 25, 45, 60).forEach {

                FilterChip(
                    selected = minutes == it,
                    onClick = {
                        if (!running) {
                            minutes = it
                            seconds = it * 60
                        }
                    },
                    label = { Text("$it мин") }
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = {

                if (running) {
                    running = false
                } else {
                    if (seconds == 0) seconds = minutes * 60
                    running = true
                }

            },
            Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {

            Text(
                if (running) "Приостановить"
                else if (seconds == 0) "Начать заново"
                else "Начать фокус"
            )
        }

        TextButton(
            onClick = {
                running = false
                seconds = minutes * 60
            },
            Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Сбросить")
        }
    }
}

@Composable
fun StatsScreen(padding: PaddingValues) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(22.dp)
    ) {

        Text(
            "Статистика",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(15.dp))

        Text("Твой прогресс будет отображаться здесь.")

        Spacer(Modifier.height(20.dp))

        InfoCard(
            "Фокус-сессии",
            "История концентрации",
            Icons.Default.Timer
        )

        InfoCard(
            "Экранное время",
            "Время использования приложений",
            Icons.Default.PhoneAndroid
        )

        InfoCard(
            "Привычки",
            "Твоя динамика по дням",
            Icons.Default.TrendingUp
        )
    }
}

@Composable
fun SettingsScreen(
    padding: PaddingValues,
    theme: String,
    accent: Int,
    onThemeChange: (String) -> Unit,
    onAccentChange: (Int) -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(22.dp)
    ) {

        Text(
            "Настройки",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text("ТЕМА ОФОРМЛЕНИЯ", fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(12.dp))

        listOf(
            "system" to "Системная",
            "light" to "Светлая",
            "dark" to "Тёмная"
        ).forEach { (value, label) ->

            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onThemeChange(value) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(label, Modifier.weight(1f))

                RadioButton(
                    selected = theme == value,
                    onClick = { onThemeChange(value) }
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        Text("АКЦЕНТНЫЙ ЦВЕТ", fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(15.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            accents.forEachIndexed { index, color ->

                Box(
                    Modifier
                        .size(36.dp)
                        .background(color, CircleShape)
                        .clickable { onAccentChange(index) }
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        InfoCard(
            "FOCORA 0.1.0",
            "Первая версия приложения",
            Icons.Default.Info
        )

        Text(
            "Все настройки сохраняются на устройстве.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
