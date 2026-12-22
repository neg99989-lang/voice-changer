package com.voicechanger.app

import android.content.Intent
import android.database.Cursor
import android.provider.OpenableColumns
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VoiceChangerApp()
        }
    }
}

private val Background = Color(0xFF050B19)
private val Panel = Color(0xFF101D35)
private val Cyan = Color(0xFF00D9FF)
private val Blue = Color(0xFF167BFF)

@Composable
fun VoiceChangerApp() {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedEffect by remember { mutableStateOf("Обычный голос") }

    val customFiles = remember { mutableStateListOf<String>() }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            var fileName = "Аудиофайл"

            val cursor: Cursor? = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    fileName = it.getString(0) ?: fileName
                }
            }

            customFiles.add(fileName)
        }
    }

    val transition = rememberInfiniteTransition(label = "gradient")

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 6500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientProgress"
    )

    val middleColor = lerp(
        Color(0xFF071638),
        Color(0xFF124A9B),
        progress
    )

    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00CFFF),
            middleColor,
            Color(0xFF0752D5),
            Color(0xFF071638)
        )
    )

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = Cyan,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        "VOICE CHANGER",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Измени звучание своего голоса",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        selectedEffect = selectedEffect,
                        onOpenEffects = { selectedTab = 1 }
                    )

                    1 -> EffectsScreen(
                        selectedEffect = selectedEffect,
                        onSelect = { selectedEffect = it }
                    )

                    2 -> FilesScreen(
                        files = customFiles,
                        onImport = {
                            filePicker.launch(arrayOf("audio/*"))
                        }
                    )

                    3 -> IntegrationsScreen()

                    4 -> SettingsScreen()
                }
            }

            NavigationBar(
                containerColor = Color(0xFF071020),
                contentColor = Color.White
            ) {
                val items = listOf(
                    Triple("Главная", Icons.Default.Home, 0),
                    Triple("Эффекты", Icons.Default.GraphicEq, 1),
                    Triple("Мои звуки", Icons.Default.FolderOpen, 2),
                    Triple("Приложения", Icons.Default.Apps, 3),
                    Triple("Настройки", Icons.Default.Settings, 4)
                )

                items.forEach { item ->
                    NavigationBarItem(
                        selected = selectedTab == item.third,
                        onClick = { selectedTab = item.third },
                        icon = {
                            Icon(item.second, contentDescription = item.first)
                        },
                        label = {
                            Text(item.first, fontSize = 9.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan,
                            selectedTextColor = Cyan,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFF183A66)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    selectedEffect: String,
    onOpenEffects: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Привет!",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Твой голос — твои правила.",
            color = Color.White.copy(alpha = 0.7f)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Panel.copy(alpha = 0.9f)
            ),
            border = BorderStroke(1.dp, Cyan.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = Cyan,
                    modifier = Modifier.size(65.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Текущий эффект",
                    color = Color.LightGray
                )

                Text(
                    selectedEffect,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onOpenEffects,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Выбрать эффект")
                }
            }
        }

        InfoCard(
            title = "Аудиодвижок",
            description = "Сейчас создаётся основа обработки звука. Реальные голосовые эффекты добавим следующим этапом."
        )

        InfoCard(
            title = "Свои аудиофайлы",
            description = "Ты сможешь импортировать собственные звуки и использовать их в приложении."
        )
    }
}

@Composable
fun EffectsScreen(
    selectedEffect: String,
    onSelect: (String) -> Unit
) {
    val effects = listOf(
        "Обычный голос",
        "Высокий голос",
        "Низкий голос",
        "Робот",
        "Эхо",
        "Мультяшный голос"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Эффекты голоса",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Выбери эффект для будущей обработки.",
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        effects.forEach { effect ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onSelect(effect) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedEffect == effect)
                        Color(0xFF123E70)
                    else
                        Panel
                ),
                border = BorderStroke(
                    1.dp,
                    if (selectedEffect == effect) Cyan
                    else Color.White.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = Cyan
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        effect,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    if (selectedEffect == effect) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Cyan
                        )
                    }
                }
            }
        }

        Text(
            "Пока это выбор режима в интерфейсе. Обработка звука будет добавлена отдельно.",
            color = Color.LightGray,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FilesScreen(
    files: List<String>,
    onImport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Мои звуки",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            "Добавляй собственные аудиофайлы.",
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onImport,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Blue
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Импортировать аудио")
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (files.isEmpty()) {
            InfoCard(
                title = "Пока здесь пусто",
                description = "Нажми кнопку выше и выбери аудиофайл на телефоне."
            )
        } else {
            files.forEach { file ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Panel
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AudioFile,
                            contentDescription = null,
                            tint = Cyan
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            file,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IntegrationsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Подключение приложений",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(18.dp))

        InfoCard(
            title = "WhatsApp",
            description = "Поддержка изменения голоса во время звонков пока не реализована."
        )

        InfoCard(
            title = "Minecraft / Zalith Launcher",
            description = "Нужно отдельно изучить способ передачи обработанного звука в Minecraft Voice Mod."
        )

        InfoCard(
            title = "Другие приложения",
            description = "Обычное Android-приложение не может просто так заменить микрофон для всех остальных приложений."
        )
    }
}

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Настройки",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(18.dp))

        InfoCard(
            title = "Оформление",
            description = "Анимированный голубой и синий градиент."
        )

        InfoCard(
            title = "Версия",
            description = "Voice Changer 1.0 — первая сборка."
        )

        InfoCard(
            title = "Аудио",
            description = "Настройки микрофона и обработки добавим после создания аудиодвижка."
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel.copy(alpha = 0.92f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                title,
                color = Cyan,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                description,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp
            )
        }
    }
}
