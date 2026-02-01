package com.example.nurpath.presentation.quran.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.nurpath.data.QuranRepository
import com.example.nurpath.data.SettingsManager
import com.example.nurpath.data.UserSettings
import com.example.nurpath.domain.model.Ayah
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// Цвета для Корана (адаптивные для светлой/темной темы)
@Composable
fun quranGoldColor() = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
    Color(0xFFD4AF37) // Приглушенный золотой для светлой темы
} else {
    Color(0xFFFFD700) // Яркий золотой для темной темы
}

@Composable
fun quranTealColor() = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
    Color(0xFF00897B) // Более насыщенный бирюзовый для светлой темы
} else {
    Color(0xFF1DE9B6) // Яркий бирюзовый для темной темы
}

// Для совместимости с остальным кодом
val QuranGold = Color(0xFFFFD700)
val QuranTeal = Color(0xFF1DE9B6)

// Функция для определения яркости цвета
fun Color.luminance(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahListScreen(
    surahId: Int,
    initialScrollIndex: Int = 0,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember { QuranRepository(context) }
    val settingsManager = remember { SettingsManager(context) }

    val settings by settingsManager.settingsFlow.collectAsState(initial = null)
    val surah = remember(surahId) { repository.getSurahById(surahId) }
    val ayahs = remember(surahId) { repository.getAyahsForSurah(surahId) }

    val listState = rememberLazyListState()
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    // --- СОСТОЯНИЕ ПЛЕЕРА ---
    var playingAyahIndex by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) } // <--- НОВОЕ: Идет ли загрузка?
    var isBismillahPlaying by remember { mutableStateOf(false) }
    var isContinuousMode by remember { mutableStateOf(false) }

    var showSettings by remember { mutableStateOf(false) }
    var showTransliteration by remember { mutableStateOf(true) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }
    var translationFontSize by remember { mutableFloatStateOf(16f) }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(Unit) {
        if (initialScrollIndex > 0) {
            listState.scrollToItem(initialScrollIndex)
        }
    }

    fun shareAyah(ayah: Ayah) {
        val shareText = buildString {
            append(ayah.text)
            append("\n\n")
            append(ayah.transliteration)
            append("\n\n")
            append(ayah.translation)
            append("\n\n")
            append("(Коран, Сура $surahId, Аят ${ayah.id})")
            append("\n\n🌙 Отправлено из приложения Nur Path")
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Поделиться аятом"))
    }

    // --- ЛОГИКА ЗАПУСКА АУДИО ---
    fun playAudioAtIndex(index: Int, continuous: Boolean) {
        isBismillahPlaying = false

        if (index < 0 || index >= ayahs.size) {
            playingAyahIndex = -1
            isPlaying = false
            isBuffering = false
            exoPlayer.stop()
            return
        }

        playingAyahIndex = index
        isContinuousMode = continuous
        // Сразу показываем, что началась загрузка
        isBuffering = true
        isPlaying = false // Пока не играем, а грузим

        val ayah = ayahs[index]
        val reciterId = settings?.reciterId ?: "Alafasy_128kbps"
        val surahStr = surahId.toString().padStart(3, '0')
        val ayahStr = ayah.id.toString().padStart(3, '0')
        val url = "https://mirrors.quranicaudio.com/everyayah/$reciterId/$surahStr$ayahStr.mp3"

        try {
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true // Автостарт после загрузки
        } catch (e: Exception) {
            e.printStackTrace()
            isBuffering = false
            android.widget.Toast.makeText(context, "Ошибка аудио", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun playBismillah() {
        if (isBismillahPlaying) {
            exoPlayer.stop()
            isBismillahPlaying = false
            isPlaying = false
            return
        }

        playingAyahIndex = -1
        isBismillahPlaying = true
        isBuffering = true // Показываем загрузку

        val reciterId = settings?.reciterId ?: "Alafasy_128kbps"
        val url = "https://mirrors.quranicaudio.com/everyayah/$reciterId/001001.mp3"

        try {
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } catch (e: Exception) {
            e.printStackTrace()
            isBuffering = false
        }
    }

    // --- СЛУШАТЕЛЬ СОБЫТИЙ ПЛЕЕРА ---
    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_BUFFERING -> {
                        isBuffering = true
                    }
                    Player.STATE_READY -> {
                        isBuffering = false
                        isPlaying = exoPlayer.isPlaying
                    }
                    Player.STATE_ENDED -> {
                        isBuffering = false
                        if (isBismillahPlaying) {
                            isBismillahPlaying = false
                        } else if (isContinuousMode && playingAyahIndex != -1) {
                            playAudioAtIndex(playingAyahIndex + 1, true)
                        } else {
                            isPlaying = false
                            playingAyahIndex = -1
                            exoPlayer.stop()
                        }
                    }
                    Player.STATE_IDLE -> {
                        isBuffering = false
                        isPlaying = false
                    }
                }
            }

            // Обработка ошибок (например, нет интернета)
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                isBuffering = false
                isPlaying = false
                isBismillahPlaying = false
                android.widget.Toast.makeText(context, "Ошибка воспроизведения. Проверьте интернет.", android.widget.Toast.LENGTH_SHORT).show()
            }

            override fun onIsPlayingChanged(isPlayingState: Boolean) {
                isPlaying = isPlayingState
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(playingAyahIndex) {
        if (playingAyahIndex != -1) {
            listState.animateScrollToItem(index = playingAyahIndex)
        }
    }

    fun toggleSurahPlay() {
        if (isPlaying) {
            exoPlayer.pause()
        } else {
            if (playingAyahIndex == -1) {
                playAudioAtIndex(0, true)
            } else {
                isContinuousMode = true
                exoPlayer.play()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            surah?.transliteration ?: "Сура $surahId",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            surah?.translation ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            color = quranTealColor()
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                actions = {
                    val isBookmarked = settings?.bookmarkSurahId == surahId
                    val scale by animateFloatAsState(
                        targetValue = if (isBookmarked) 1.2f else 1f,
                        label = "bookmark_scale"
                    )

                    IconButton(
                        onClick = {
                            scope.launch {
                                if (isBookmarked) {
                                    settingsManager.clearBookmark()
                                } else {
                                    val indexToSave = if (listState.firstVisibleItemIndex > 0)
                                        listState.firstVisibleItemIndex else 0
                                    settingsManager.saveBookmark(
                                        surahId = surahId,
                                        ayahIndex = indexToSave,
                                        surahName = surah?.transliteration ?: "Сура $surahId"
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Закладка",
                            tint = if (isBookmarked) quranGoldColor() else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.scale(scale)
                        )
                    }

                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.FormatSize, contentDescription = "Настройки")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            // Передаем состояние буферизации в FAB
            EnhancedPlayFAB(
                isPlaying = isPlaying,
                isBuffering = isBuffering && playingAyahIndex == -1 && !isBismillahPlaying, // Крутим FAB только если общий плейлист грузится
                onClick = { toggleSurahPlay() }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            QuranReadingBackground()

            LazyColumn(
                state = listState,
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(bottom = 100.dp, top = 16.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (surahId != 1 && surahId != 9) {
                    item {
                        AnimatedBismillah(
                            isPlaying = isBismillahPlaying,
                            isBuffering = isBismillahPlaying && isBuffering, // Передаем буферизацию
                            onClick = { playBismillah() }
                        )
                    }
                }

                itemsIndexed(ayahs) { index, ayah ->
                    val isCurrentAyahActive = (index == playingAyahIndex)

                    EnhancedAyahItem(
                        ayah = ayah,
                        isPlaying = isCurrentAyahActive && isPlaying,
                        isBuffering = isCurrentAyahActive && isBuffering, // <--- Передаем состояние загрузки
                        showTransliteration = showTransliteration,
                        arabicSize = arabicFontSize,
                        transSize = translationFontSize,
                        onPlayClick = {
                            if (isCurrentAyahActive && isPlaying) {
                                exoPlayer.pause()
                            } else if (isCurrentAyahActive && !isPlaying && !isBuffering) {
                                exoPlayer.play()
                            } else {
                                playAudioAtIndex(index, continuous = false)
                            }
                        },
                        onShareClick = { shareAyah(ayah) }
                    )
                }
            }

            if (showSettings && settings != null) {
                EnhancedSettingsSheet(
                    onDismiss = { showSettings = false },
                    settings = settings!!,
                    showTransliteration = showTransliteration,
                    onTransliterationChange = { showTransliteration = it },
                    arabicFontSize = arabicFontSize,
                    onArabicSizeChange = { arabicFontSize = it },
                    translationFontSize = translationFontSize,
                    onTranslationSizeChange = { translationFontSize = it },
                    onReciterChange = { reciterId ->
                        scope.launch { settingsManager.saveReciter(reciterId) }
                    }
                )
            }
        }
    }
}

// Декоративный фон для чтения
@Composable
fun QuranReadingBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.03f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        for (i in 0..10) {
            val y = size.height / 10 * i
            path.moveTo(0f, y)

            var x = 0f
            while (x < size.width) {
                path.lineTo(x, y + sin(x / 50f) * 10f)
                x += 10f
            }
        }

        drawPath(
            path,
            color = QuranTeal.copy(alpha = alpha),
            style = Stroke(width = 1f)
        )
    }
}

// Анимированный Бисмиллях
// Замени функцию AnimatedBismillah на эту:
@Composable
fun AnimatedBismillah(
    isPlaying: Boolean,
    isBuffering: Boolean,// <--- Принимаем состояние
    onClick: () -> Unit // <--- Принимаем клик
) {
    // Анимация мерцания (золотое дыхание)
    val infiniteTransition = rememberInfiniteTransition(label = "bismillah")

    // Если играет - мерцает быстрее и ярче, если нет - спокойно
    val shimmer by infiniteTransition.animateFloat(
        initialValue = if (isPlaying) 0.5f else 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 800 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    // Анимация фона при нажатии (подсветка)
    val backgroundColor by animateColorAsState(
        targetValue = if (isPlaying) QuranGold.copy(alpha = 0.1f) else Color.Transparent,
        label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            // Делаем кликабельным с красивой формой
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable { onClick() } // <--- Обработка нажатия
            .padding(vertical = 12.dp), // Внутренний отступ
        contentAlignment = Alignment.Center
    ) {
        // Золотое свечение (фон)
        Box(
            modifier = Modifier
                .size(200.dp, 80.dp)
                .alpha(shimmer * 0.3f)
                .background(QuranGold, RoundedCornerShape(50))
                .blur(40.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp).padding(bottom = 8.dp),
                    color = QuranGold,
                    strokeWidth = 2.dp
                )
            }

            Text(
                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                textAlign = TextAlign.Center,
                fontSize = 28.sp,
                color = QuranGold.copy(alpha = shimmer),
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                QuranGold.copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun EnhancedAyahItem(
    ayah: Ayah,
    isPlaying: Boolean,
    isBuffering: Boolean, // <--- Новый параметр
    showTransliteration: Boolean,
    arabicSize: Float,
    transSize: Float,
    onPlayClick: () -> Unit,
    onShareClick: () -> Unit
) {
    // Анимация фона: если играет или грузится - подсвечиваем
    val backgroundColor by animateColorAsState(
        targetValue = if (isPlaying || isBuffering) quranGoldColor().copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        animationSpec = tween(300),
        label = "bgColor"
    )

    val elevation by animateDpAsState(
        targetValue = if (isPlaying || isBuffering) 8.dp else 2.dp,
        label = "elevation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlayClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(elevation),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (isPlaying || isBuffering) quranGoldColor().copy(alpha = 0.3f) else MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            )
                    ) {
                        // Если грузится - показываем крутилку
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = quranGoldColor(),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "${ayah.id}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPlaying) quranGoldColor() else MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Поделиться",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Иконка справа: Эквалайзер (если играет) или Песочные часы (если грузится)
                if (isPlaying) {
                    PulsingPlayIcon()
                } else if (isBuffering) {
                    // Можно ничего не показывать, так как крутилка уже есть слева,
                    // или показать маленькую иконку загрузки
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = ayah.text,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontSize = arabicSize.sp,
                lineHeight = (arabicSize * 1.8).sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (showTransliteration) {
                Text(
                    text = ayah.transliteration,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = (transSize * 0.9).sp,
                    lineHeight = (transSize * 1.4).sp,
                    color = quranTealColor(),
                    textAlign = TextAlign.Start,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            Text(
                text = ayah.translation,
                modifier = Modifier.fillMaxWidth(),
                fontSize = transSize.sp,
                lineHeight = (transSize * 1.5).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
}

// Пульсирующая иконка воспроизведения
@Composable
fun PulsingPlayIcon() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val goldColor = quranGoldColor()

    Icon(
        Icons.Default.GraphicEq,
        contentDescription = "Playing",
        tint = goldColor,
        modifier = Modifier
            .size(32.dp)
            .scale(scale)
    )
}

// Улучшенная FAB кнопка
@Composable
fun EnhancedPlayFAB(isPlaying: Boolean, isBuffering: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "fab")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box {
        // Пульсирующее свечение
        Box(
            modifier = Modifier
                .size(70.dp)
                .scale(scale)
                .background(
                    if (isPlaying) QuranGold.copy(alpha = 0.3f) else QuranTeal.copy(alpha = 0.3f),
                    CircleShape
                )
                .blur(20.dp)
        )

        FloatingActionButton(
            onClick = onClick,
            containerColor = if (isPlaying) QuranGold else QuranTeal,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
            else{
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                modifier = Modifier.size(28.dp)
            )
                }
        }
    }
}

// Улучшенный BottomSheet настроек
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedSettingsSheet(
    onDismiss: () -> Unit,
    settings: UserSettings,
    showTransliteration: Boolean,
    onTransliterationChange: (Boolean) -> Unit,
    arabicFontSize: Float,
    onArabicSizeChange: (Float) -> Unit,
    translationFontSize: Float,
    onTranslationSizeChange: (Float) -> Unit,
    onReciterChange: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = null,
                    tint = QuranTeal,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Настройки чтения",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Чтец
            Text("Чтец:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            ReciterOption(
                "Мишари Рашид",
                settings.reciterId == "Alafasy_128kbps"
            ) { onReciterChange("Alafasy_128kbps") }

            ReciterOption(
                "Ясир ад-Даусари",
                settings.reciterId == "Yasser_Ad-Dussary_128kbps"
            ) { onReciterChange("Yasser_Ad-Dussary_128kbps") }

            HorizontalDivider(Modifier.padding(vertical = 20.dp))

            // Транслитерация
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Показывать транскрипцию", fontWeight = FontWeight.Bold)
                Switch(
                    checked = showTransliteration,
                    onCheckedChange = onTransliterationChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = QuranGold,
                        checkedTrackColor = QuranGold.copy(alpha = 0.5f)
                    )
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 20.dp))

            // Размеры шрифтов
            Text("Размер арабского текста: ${arabicFontSize.toInt()}", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = arabicFontSize,
                onValueChange = onArabicSizeChange,
                valueRange = 18f..60f,
                colors = SliderDefaults.colors(
                    thumbColor = QuranTeal,
                    activeTrackColor = QuranTeal
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Размер перевода: ${translationFontSize.toInt()}", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = translationFontSize,
                onValueChange = onTranslationSizeChange,
                valueRange = 12f..30f,
                colors = SliderDefaults.colors(
                    thumbColor = QuranTeal,
                    activeTrackColor = QuranTeal
                )
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ReciterOption(name: String, selected: Boolean, onClick: () -> Unit) {
    val tealColor = quranTealColor()

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                tealColor.copy(alpha = 0.2f)
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = tealColor
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = name,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}