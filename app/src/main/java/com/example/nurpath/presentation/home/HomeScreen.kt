package com.example.nurpath.presentation.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.nurpath.data.SettingsManager
import com.example.nurpath.domain.prayer.PrayerTimeHelper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.random.Random

// --- КОНСТАНТЫ ЦВЕТОВ ---
val TealAccent = Color(0xFF00FFA3)
val TealGlow = Color(0xFF1DE9B6)
val DeepDark = Color(0xFF0A0E14)

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToLearning: () -> Unit,
    onNavigateToTasbih: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToNames: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToDua: () -> Unit,
    onNavigateToHalal: () -> Unit,
    onNavigateToTracker: () -> Unit,
    onNavigateToMood: () -> Unit,
    onNavigateToChat: () -> Unit// <-- НОВЫЙ ПАРАМЕТР
) {
    // --- ДАННЫЕ ---
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    // Определение темы
    val isSystemDark = isSystemInDarkTheme()
    val isAppDark = settings?.isDarkTheme ?: isSystemDark

    // Состояния UI
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeDrawerContent(
                isAppDark = isAppDark,
                onNavigateToQuran = onNavigateToQuran,
                onNavigateToLearning = onNavigateToLearning,
                onNavigateToHalal = onNavigateToHalal,
                onNavigateToQibla = onNavigateToQibla,
                onNavigateToTasbih = onNavigateToTasbih,
                onNavigateToDua = onNavigateToDua,
                onNavigateToNames = onNavigateToNames,
                onNavigateToCalendar = onNavigateToCalendar,
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToTracker = onNavigateToTracker,
                onNavigateToMood = onNavigateToMood,
                onNavigateToChat = onNavigateToChat,// <-- ПЕРЕДАЕМ В МЕНЮ
                closeDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                HomeTopBar(
                    isAppDark = isAppDark,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenSettings = onNavigateToSettings
                )
            },
            floatingActionButton = {
                AnimatedEntrance(visibleState, delay = 500) {
                    EnhancedFAB(onNavigateToTracker)
                }
            },
            containerColor = if (isAppDark) Color.Transparent else Color(0xFFF5F5F5)
        ) { innerPadding ->

            // Основной контейнер с фоном
            Box(modifier = Modifier.fillMaxSize()) {
                if (isAppDark) {
                    AnimatedBackground()
                    FloatingParticles()
                }

                // Контент экрана
                HomeContent(
                    padding = innerPadding,
                    isAppDark = isAppDark,
                    visibleState = visibleState
                )
            }
        }
    }
}

// --- КОМПОНЕНТЫ ЭКРАНА ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    isAppDark: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = "Меню",
                    tint = if (isAppDark) TealAccent else MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Настройки",
                    tint = if (isAppDark) TealAccent else MaterialTheme.colorScheme.primary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
fun HomeDrawerContent(
    isAppDark: Boolean,
    onNavigateToQuran: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToHalal: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbih: () -> Unit,
    onNavigateToDua: () -> Unit,
    onNavigateToNames: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTracker: () -> Unit,
    onNavigateToMood: () -> Unit,
    onNavigateToChat: () -> Unit,// <-- НОВЫЙ ПАРАМЕТР
    closeDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = if (isAppDark) Color(0xFF161B22) else Color.White,
        drawerContentColor = if (isAppDark) Color.White else Color.Black
    ) {
        // Шапка
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isAppDark) Color(0xFF0D1117) else MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "Nur Path",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAppDark) TealAccent else MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Меню приложения",
                    fontSize = 14.sp,
                    color = if (isAppDark) Color.Gray else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        // Список пунктов
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            DrawerItem("Коран", Icons.Default.MenuBook, onNavigateToQuran, closeDrawer)
            DrawerItem("Обучение", Icons.Default.School, onNavigateToLearning, closeDrawer)
            DrawerItem("Халяль Гид", Icons.Default.Restaurant, onNavigateToHalal, closeDrawer)

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Новый пункт в меню
            DrawerItem("Аптечка для души", Icons.Default.Favorite, onNavigateToMood, closeDrawer)

            DrawerItem("Кибла", Icons.Default.Explore, onNavigateToQibla, closeDrawer)
            DrawerItem("Тасбих", Icons.Default.Refresh, onNavigateToTasbih, closeDrawer)
            DrawerItem("Крепость (Дуа)", Icons.Default.Book, onNavigateToDua, closeDrawer) // Поменял иконку Дуа на Книгу, чтобы отличалась
            DrawerItem("99 Имен", Icons.Default.Star, onNavigateToNames, closeDrawer)
            DrawerItem("Календарь", Icons.Default.DateRange, onNavigateToCalendar, closeDrawer)
            DrawerItem("Nur Guide (AI)", Icons.Default.AutoAwesome, onNavigateToChat, closeDrawer)
        }
    }
}

@Composable
fun DrawerItem(text: String, icon: ImageVector, onClick: () -> Unit, closeDrawer: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(text, fontWeight = FontWeight.Medium) },
        icon = { Icon(icon, null) },
        selected = false,
        onClick = {
            closeDrawer()
            onClick()
        },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun HomeContent(
    padding: PaddingValues,
    isAppDark: Boolean,
    visibleState: MutableTransitionState<Boolean>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Приветствие
        AnimatedEntrance(visibleState, delay = 100) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 24.dp)
            ) {
                Text(
                    text = "Ассаляму алейкум!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isAppDark) Color.White else Color.Black,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Путь к укреплению Имана",
                    color = if (isAppDark) TealAccent.copy(alpha = 0.8f) else Color.Gray,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Карточка Намаза
        AnimatedEntrance(visibleState, delay = 200) {
            EnhancedPrayerTimesCard(isAppDark)
        }
    }
}

// --- КАРТОЧКА ВРЕМЕНИ НАМАЗА ---

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun EnhancedPrayerTimesCard(isAppDark: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    val latitude = settings?.lat ?: 55.7558
    val longitude = settings?.lon ?: 37.6173
    val locationName = settings?.cityName ?: "Загрузка..."
    val isHanafi = settings?.isHanafi ?: false

    var nextPrayerName by remember { mutableStateOf<String?>("...") }
    var countdown by remember { mutableStateOf("00:00:00") }

    val prayerTimesList = remember(latitude, longitude, isHanafi) {
        PrayerTimeHelper.getPrayerTimes(latitude, longitude, isHanafi)
    }

    LaunchedEffect(key1 = prayerTimesList) {
        while (true) {
            val (nextPrayer, timeString) = PrayerTimeHelper.calculateCountdown(prayerTimesList)
            nextPrayerName = nextPrayer?.name
            countdown = timeString
            delay(1000)
        }
    }

    val scheduler = remember { com.example.nurpath.presentation.prayer.PrayerAlarmScheduler(context) }
    LaunchedEffect(latitude, longitude, isHanafi) {
        scheduler.schedulePrayers(latitude, longitude, isHanafi)
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            try {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            scope.launch {
                                settingsManager.saveLocation("Мое местоположение", location.latitude, location.longitude)
                            }
                        }
                    }
            } catch (e: Exception) { }
        }
    }

    LaunchedEffect(Unit) {
        if (settings?.cityName == "Москва (Авто)" || settings?.cityName == null) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val prayersForDisplay = prayerTimesList.map { Pair(it.name, formatter.format(it.time)) }

    // Стили
    val cardContentColor = if (isAppDark) Color.White else Color.Black
    val subColor = if (isAppDark) Color.Gray else Color.DarkGray
    val gradientColors = if (isAppDark) listOf(Color(0xFF1E2936), Color(0xFF151C26)) else listOf(Color.White, Color(0xFFF0F0F0))
    val infiniteTransition = rememberInfiniteTransition(label = "timer")
    val timerGlow by infiniteTransition.animateFloat(0.6f, 1f, infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "glow")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.background(Brush.verticalGradient(gradientColors)).padding(24.dp)) {
            if (isAppDark) {
                Box(modifier = Modifier.align(Alignment.TopCenter).size(200.dp, 100.dp).background(TealAccent.copy(alpha = 0.1f), CircleShape).blur(60.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (nextPrayerName != null) {
                    Text(
                        "До ${nextPrayerName!!.uppercase()} осталось",
                        style = MaterialTheme.typography.labelLarge,
                        color = if(isAppDark) TealAccent.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            countdown,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = cardContentColor,
                            letterSpacing = 3.sp,
                            modifier = Modifier.alpha(if(isAppDark) timerGlow else 1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.3f).height(2.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, if(isAppDark) TealAccent.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.3f), Color.Transparent))))
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Время намаза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = cardContentColor, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = if(isAppDark) TealGlow else MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(locationName, style = MaterialTheme.typography.bodySmall, color = subColor, fontSize = 13.sp)
                        }
                    }
                    // Кнопка обновления локации
                    IconButton(onClick = { permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }) {
                        Icon(Icons.Default.Refresh, "Обновить", tint = if(isAppDark) TealAccent else MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    prayersForDisplay.forEach {
                        EnhancedPrayerItem(it.first, it.second, cardContentColor, if(isAppDark) TealGlow else MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun EnhancedPrayerItem(name: String, time: String, textColor: Color, subColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
        Text(time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(name, style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = subColor.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
    }
}

// --- ВИЗУАЛЬНЫЕ ЭФФЕКТЫ ---

@Composable
fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition("bg")
    val offset by infiniteTransition.animateFloat(0f, 1f, infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse), "offset")
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(DeepDark, Color(0xFF1A1F2E), Color(0xFF0F1419)), startY = offset * 1000, endY = offset * 2000 + 1000)))
}

@Composable
fun FloatingParticles() {
    val particles = remember { List(15) { ParticleData(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 3f + 1f, Random.nextFloat() * 0.5f + 0.2f) } }
    Box(modifier = Modifier.fillMaxSize()) { particles.forEach { FloatingParticle(it) } }
}

data class ParticleData(val x: Float, val y: Float, val size: Float, val speed: Float)

@Composable
fun FloatingParticle(particle: ParticleData) {
    val infiniteTransition = rememberInfiniteTransition("particle")
    val offsetY by infiniteTransition.animateFloat(0f, 100f, infiniteRepeatable(tween((10000 / particle.speed).toInt(), easing = LinearEasing), RepeatMode.Reverse), "y")
    val alpha by infiniteTransition.animateFloat(0.1f, 0.4f, infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "alpha")
    Box(modifier = Modifier.offset(x = (particle.x * 400).dp, y = (particle.y * 800 + offsetY).dp).size(particle.size.dp).alpha(alpha).background(TealGlow, CircleShape).blur(4.dp))
}

@Composable
fun EnhancedFAB(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition("fab")
    val scale by infiniteTransition.animateFloat(1f, 1.08f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), "scale")
    Box {
        Box(modifier = Modifier.size(80.dp).scale(scale).background(TealAccent.copy(alpha = 0.3f), CircleShape).blur(20.dp))
        ExtendedFloatingActionButton(onClick = onClick, containerColor = TealAccent, contentColor = DeepDark, elevation = FloatingActionButtonDefaults.elevation(8.dp), modifier = Modifier.scale(1f)) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Трекер", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

@Composable
fun AnimatedEntrance(visibleState: MutableTransitionState<Boolean>, delay: Int, content: @Composable () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(visibleState.targetState) { if (visibleState.targetState) { delay(delay.toLong()); isVisible = true } }
    AnimatedVisibility(visible = isVisible, enter = slideInVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), initialOffsetY = { it / 2 }) + fadeIn(animationSpec = tween(600)), modifier = Modifier.fillMaxWidth()) { content() }
}