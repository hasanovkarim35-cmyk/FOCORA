package com.focora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
                mutableIntStateOf(prefs.getInt("accent", 0).coerceIn(0, 5))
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
                AnimatedContent(
                    targetState = onboarded,
                    transitionSpec = {
                        fadeIn(tween(500)) togetherWith fadeOut(tween(250))
                    },
                    label = "main_transition"
                ) { finished ->

                    if (!finished) {
                        OnboardingScreen {
                            prefs.edit()
                                .putBoolean("onboarded", true)
                                .apply()
                            onboarded = true
                        }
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
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {

    var page by remember { mutableIntStateOf(0) }
    var goal by remember { mutableStateOf("Меньше отвлекаться") }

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
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                "FOCORA",
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.weight(1f))
            Text("${page + 1}/3")
        }

        AnimatedContent(
            targetState = page,
            transitionSpec = {
                (fadeIn(tween(350)) + slideInHorizontally { it / 5 }) togetherWith
                    (fadeOut(tween(200)) + slideOutHorizontally { -it / 5 })
            },
            label = "onboarding"
        ) { currentPage ->

            Column {
                Text(
                    titles[currentPage],
                    fontSize = 39.sp,
                    lineHeight = 45.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    descriptions[currentPage],
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (currentPage == 2) {
                    Spacer(Modifier.height(20.dp))

                    listOf(
                        "Меньше отвлекаться",
                        "Лучше учиться",
                        "Повысить продуктивность",
                        "Контролировать экранное время"
                    ).forEach { item ->

                        AnimatedChoice(
                            text = item,
                            selected = goal == item,
                            onClick = { goal = item }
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
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    if (page == 2) "Начать пользоваться" else "Продолжить"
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
fun AnimatedChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(250),
        label = "choice_color"
    )

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(color, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, Modifier.weight(1f))
        RadioButton(selected = selected, onClick = onClick)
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

    Scaffold(
        bottomBar = {
            NavigationBar {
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

        AnimatedContent(
            targetState = selected,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                fadeIn(tween(300)) +
                    slideInHorizontally(tween(300)) { it / 12 } togetherWith
                    fadeOut(tween(180))
            },
            label = "navigation"
        ) { screen ->

            when (screen) {
                0 -> HomeScreen(padding) { selected = 1 }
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
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        Text(
            "FOCORA",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(30.dp))

        Text(
            "Твоё время —\nтвой выбор.",
            fontSize = 36.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        AnimatedCard {
            Column(Modifier.padding(23.dp)) {

                Text(
                    "ГОТОВ К ФОКУСУ",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    "Один шаг за раз.",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Выдели время для главного.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onFocus,
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Начать фокус-сессию")
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            "ТВОИ ИНСТРУМЕНТЫ",
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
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
fun AnimatedCard(content: @Composable ColumnScope.() -> Unit) {

    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        appeared = true
    }

    val scale by animateFloatAsState(
        if (appeared) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 180f
        ),
        label = "card_scale"
    )

    Card(
        Modifier
            .fillMaxWidth()
            .scale(scale)
            .animateContentSize(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        content()
    }
}

@Composable
fun InfoCard(
    title: String,
    subtitle: String,
    icon: ImageVector
) {

    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400)) +
            slideInVertically(tween(400)) { it / 5 }
    ) {
        Card(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .animateContentSize(),
            shape = RoundedCornerShape(19.dp)
        ) {
            Row(
                Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        icon,
                        null,
                        Modifier.padding(11.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.width(15.dp))

                Column {
                    Text(title, fontWeight = FontWeight.SemiBold)
                    Text(
                        subtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FocusScreen(padding: PaddingValues) {

    var minutes by remember { mutableIntStateOf(25) }
    var seconds by remember { mutableIntStateOf(25 * 60) }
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

    val progress by animateFloatAsState(
        targetValue = seconds.toFloat() / (minutes * 60).coerceAtLeast(1),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "timer_progress"
    )

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Фокус",
            Modifier.fillMaxWidth(),
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Выдели время для одной задачи.",
            Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(35.dp))

        Box(
            Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {

            Canvas(Modifier.fillMaxSize()) {

                val stroke = 13.dp.toPx()

                drawArc(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )

                drawArc(
                    color = accents[0],
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }

            Surface(
                Modifier.size(225.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        "%02d:%02d".format(seconds / 60, seconds % 60),
                        fontSize = 43.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        if (running) "ИДЁТ ФОКУС" else "ВРЕМЯ ФОКУСА",
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                .height(56.dp),
            shape = RoundedCornerShape(17.dp)
        ) {
            Icon(
                if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                null
            )
            Spacer(Modifier.width(8.dp))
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
            }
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
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        Text(
            "Статистика",
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(15.dp))

        Text(
            "Твой прогресс будет отображаться здесь.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        Text(
            "Настройки",
            fontSize = 31.sp,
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

                val selected = accent == index

                val size by animateDpAsState(
                    if (selected) 43.dp else 36.dp,
                    animationSpec = spring(),
                    label = "accent_size"
                )

                Box(
                    Modifier
                        .size(45.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .size(size)
                            .background(color, CircleShape)
                            .clickable { onAccentChange(index) }
                    )

                    if (selected) {
                        Icon(
                            Icons.Default.Check,
                            null,
                            Modifier.size(18.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        InfoCard(
            "FOCORA 1.0",
            "Центр твоей концентрации",
            Icons.Default.Info
        )

        Text(
            "Настройки сохраняются на устройстве.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
