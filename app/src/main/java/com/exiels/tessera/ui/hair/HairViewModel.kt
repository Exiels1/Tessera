package com.exiels.tessera.ui.hair

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HairStyle(
    val id: String,
    val name: String,
    val imageUrl: String = "",
    val badge: String? = null,
    val isFavourite: Boolean = false
)

@HiltViewModel
class HairViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val headShape = preferencesRepository.headShape

    private val _previouslyBarbered = MutableStateFlow<List<HairStyle>>(emptyList())
    val previouslyBarbered: StateFlow<List<HairStyle>> = _previouslyBarbered.asStateFlow()

    private val _favourites = MutableStateFlow<List<HairStyle>>(emptyList())
    val favourites: StateFlow<List<HairStyle>> = _favourites.asStateFlow()

    private val _recommendations = MutableStateFlow<List<HairStyle>>(emptyList())
    val recommendations: StateFlow<List<HairStyle>> = _recommendations.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _previouslyBarbered.value = listOf(
            HairStyle("1", "Textured Fringe", badge = "Active"),
            HairStyle("2", "Low Taper Fade", badge = "JUL 2024"),
            HairStyle("3", "Buzz Cut", badge = "MAY 2024")
        )

        _favourites.value = listOf(
            HairStyle("4", "Crop Top", isFavourite = true),
            HairStyle("5", "Modern Mullet", isFavourite = true),
            HairStyle("6", "French Crop", isFavourite = true)
        )

        _recommendations.value = listOf(
            HairStyle("7", "Classic Side Part"),
            HairStyle("8", "Slicked Back"),
            HairStyle("9", "Pompadour"),
            HairStyle("10", "Faux Hawk")
        )
    }

    fun saveHeadShape(shape: String) {
        viewModelScope.launch {
            preferencesRepository.saveHeadShape(shape)
        }
    }
}
