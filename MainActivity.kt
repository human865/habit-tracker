package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.ui.theme.HabitTrackerTheme

// --- Модель данных (Задание 6) ---
data class Habit(
    val id: Int,
    val name: String,
    val minutes: Int,
    val category: String,
    val required: Boolean = false,
    val daily: Boolean = false,
    val difficulty: Int = 1,
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                HabitScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(modifier: Modifier = Modifier) {
    // --- Состояния (Задание 6, 9, 10) ---
    val habits = remember {
        mutableStateListOf(
            Habit(1, "Чтение", 30, "Образование"),
            Habit(2, "Программирование", 60, "Работа"),
            Habit(3, "Английский", 20, "Образование"),
            Habit(4, "Тренировка", 40, "Здоровье"),
            Habit(5, "Медитация", 10, "Отдых")
        )
    }
    var nextId by remember { mutableIntStateOf(6) }
    var showForm by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("Все") }

    // --- Состояния формы (Задание 5) ---
    var nameInput by remember { mutableStateOf("") }
    var minutesInput by remember { mutableStateOf("") }
    var isRequired by remember { mutableStateOf(false) }
    var isDaily by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("Здоровье") }
    var difficulty by remember { mutableFloatStateOf(1f) }

    // --- Подсчет статистики (Задание 7) ---
    val completedCount = habits.count { it.done }
    val totalCount = habits.size
    val percent = if (totalCount == 0) 0 else (completedCount * 100) / totalCount

    // Фильтрация списка
    val displayedHabits = when (filter) {
        "Выполненные" -> habits.filter { it.done }
        "Невыполненные" -> habits.filter { !it.done }
        else -> habits
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            // --- FAB (Задание 9) ---
            FloatingActionButton(onClick = { showForm = !showForm }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить привычку")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 80.dp) // Чтобы FAB не перекрывал список
        ) {
            // --- Заголовок и Статистика ---
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Трекер привычек",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Выполнено сегодня: $completedCount из $totalCount")

                // Блок с процентами
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text("Прогресс", modifier = Modifier.align(Alignment.TopStart))
                    Text(
                        "$percent%",
                        modifier = Modifier.align(Alignment.Center),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // --- Форма ввода (Задание 5) ---
            if (showForm) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Новая привычка", style = MaterialTheme.typography.titleLarge)

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Название") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = minutesInput,
                                onValueChange = { minutesInput = it },
                                label = { Text("Время (мин)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Чекбокс и Свитч
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isRequired, onCheckedChange = { isRequired = it })
                                Text("Обязательная")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = isDaily, onCheckedChange = { isDaily = it })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ежедневно")
                            }

                            // Радиокнопки категорий
                            Text("Категория:")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Здоровье", "Образование", "Работа", "Отдых").forEach { cat ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = category == cat,
                                            onClick = { category = cat }
                                        )
                                        Text(cat, fontSize = 12.sp)
                                    }
                                }
                            }

                            // Слайдер сложности
                            Text("Сложность: ${difficulty.toInt()}")
                            Slider(
                                value = difficulty,
                                onValueChange = { difficulty = it },
                                valueRange = 1f..5f,
                                steps = 3
                            )

                            // Кнопки формы
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(onClick = {
                                    nameInput = ""
                                    minutesInput = ""
                                    isRequired = false
                                    isDaily = false
                                    category = "Здоровье"
                                    difficulty = 1f
                                }) {
                                    Text("Очистить")
                                }

                                Button(
                                    onClick = {
                                        val mins = minutesInput.toIntOrNull()
                                        if (nameInput.trim().isNotEmpty() && mins != null && mins > 0) {
                                            habits.add(
                                                Habit(
                                                    id = nextId++,
                                                    name = nameInput.trim(),
                                                    minutes = mins,
                                                    category = category,
                                                    required = isRequired,
                                                    daily = isDaily,
                                                    difficulty = difficulty.toInt()
                                                )
                                            )
                                            // Очистка после добавления
                                            nameInput = ""
                                            minutesInput = ""
                                            showForm = false
                                        }
                                    },
                                    enabled = nameInput.trim().isNotEmpty() && (minutesInput.toIntOrNull() ?: 0) > 0
                                ) {
                                    Text("Добавить")
                                }
                            }
                        }
                    }
                }
            }

            // --- Фильтры (Задание 10) ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Все", "Выполненные", "Невыполненные").forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option) }
                        )
                    }
                }
            }

            // --- Список привычек (Задания 6, 7, 8) ---
            if (displayedHabits.isEmpty()) {
                item {
                    Text(
                        "Список пуст",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                items(displayedHabits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        onToggle = {
                            val index = habits.indexOfFirst { it.id == habit.id }
                            if (index >= 0) {
                                habits[index] = habits[index].copy(done = !habits[index].done)
                            }
                        },
                        onDelete = {
                            habits.remove(habit)
                        }
                    )
                }
            }

            // Кнопка сброса статистики
            item {
                TextButton(
                    onClick = {
                        // Снимаем все галочки
                        for (i in habits.indices) {
                            habits[i] = habits[i].copy(done = false)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Сбросить статистику")
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

// --- Компонент карточки (Задания 7, 8) ---
@Composable
fun HabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (habit.done) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Чекбокс выполнения
            Checkbox(
                checked = habit.done,
                onCheckedChange = { onToggle() }
            )

            // Текст названия
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = habit.name,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (habit.done) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    "${habit.category} • ${habit.difficulty} ур.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Время
            Text("${habit.minutes} мин.")

            // Кнопка удаления
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}