package com.example.nurpath.presentation.qibla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla
import com.example.nurpath.data.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class QiblaViewModel @Inject constructor(
    settingsManager: SettingsManager
) : ViewModel() {

    // Автоматически пересчитывает направление при смене города в настройках
    val qiblaDirection: StateFlow<Float> = settingsManager.userLocationFlow
        .map { location ->
            val coordinates = Coordinates(location.latitude, location.longitude)
            Qibla(coordinates).direction.toFloat()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0f
        )
}