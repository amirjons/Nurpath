package com.example.nurpath.presentation.quran.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.example.nurpath.data.QuranRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuranPagerScreen(
    initialSurahId: Int, // С какой суры начинаем
    initialAyahIndex: Int = 0, // На каком аяте (для закладки)
    navController: NavController
) {
    // В Коране 114 сур. Pager работает с индексами 0..113.
    // Поэтому index = surahId - 1.
    val pagerState = rememberPagerState(
        initialPage = initialSurahId - 1,
        pageCount = { 114 }
    )

    // Pager (Свайп влево-вправо)
    HorizontalPager(state = pagerState) { page ->
        val currentSurahId = page + 1 // Превращаем индекс страницы обратно в ID суры

        // Если это та самая сура, с которой начали - передаем индекс аята. Иначе - 0.
        val scrollIndex = if (currentSurahId == initialSurahId) initialAyahIndex else 0

        AyahListScreen(
            surahId = currentSurahId,
            initialScrollIndex = scrollIndex,
            onBackClick = { navController.popBackStack() }
        )
    }
}