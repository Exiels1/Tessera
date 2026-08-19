package com.exiels.tessera.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.LockedOutfit
import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather
import com.exiels.tessera.data.repository.ClothesRepository
import com.exiels.tessera.data.repository.WeatherRepository
import com.exiels.tessera.domain.GetTodaysOutfitUseCase
import com.exiels.tessera.logic.FashionBrainDecision
import com.exiels.tessera.logic.OutfitEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val clothesRepository: ClothesRepository,
    private val weatherRepository: WeatherRepository,
    private val getTodaysOutfitUseCase: GetTodaysOutfitUseCase
) : ViewModel() {

    data class HomeUiState(
        val weather: Weather = Weather(),
        val vibeSelector: VibeSelectorState = VibeSelectorState(),
        val currentOutfit: OutfitSuggestion? = null,
        val reasoning: String = "",
        val theme: String? = null,
        val isLoading: Boolean = false,
        val streakCount: Int = 0,
        val outfitSuggestions: List<OutfitSuggestion> = emptyList(),
        val selectedGarmentToSwap: Clothes? = null,
        val swapOptions: List<Clothes> = emptyList()
    )

    data class VibeSelectorState(
        val vibes: List<Vibe> = listOf(
            Vibe("drippy", "Drippy ⚡", true),
            Vibe("attractive", "Attractive 🔥", false),
            Vibe("serious", "Serious 🎯", false),
            Vibe("normal", "Normal ☁️", false)
        )
    )

    data class Vibe(
        val id: String,
        val label: String,
        val isSelected: Boolean
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val weather = _uiState.map { it.weather }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Weather())
    val vibeSelector = _uiState.map { it.vibeSelector }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VibeSelectorState())
    val currentOutfit = _uiState.map { it.currentOutfit }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val reasoning = _uiState.map { it.reasoning }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val theme = _uiState.map { it.theme }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val isLoading = _uiState.map { it.isLoading }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val streakCount = _uiState.map { it.streakCount }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val outfitSuggestions = _uiState.map { it.outfitSuggestions }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val swapOptions = _uiState.map { it.swapOptions }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val clothes = clothesRepository.getAllClothes().firstOrNull() ?: emptyList()
            val selectedVibe = _uiState.value.vibeSelector.vibes.find { it.isSelected }?.id ?: "drippy"

            val weatherData = weatherRepository.getCurrentWeather()

            // Use the UseCase which triggers both Engine and Fashion Brain
            val decision = getTodaysOutfitUseCase(
                wardrobe = clothes,
                weather = weatherData,
                mood = selectedVibe,
                occasion = "Casual" // Default occasion
            )

            _uiState.update { state ->
                state.copy(
                    outfitSuggestions = listOf(decision.outfit),
                    currentOutfit = decision.outfit,
                    reasoning = decision.reasoning,
                    theme = decision.theme,
                    isLoading = false,
                    streakCount = clothesRepository.getStreakCount(),
                    weather = weatherData
                )
            }
        }
    }

    fun selectVibe(vibeId: String) {
        viewModelScope.launch {
            val updatedVibes = _uiState.value.vibeSelector.vibes.map { vibe ->
                vibe.copy(isSelected = vibe.id == vibeId)
            }
            _uiState.update { state ->
                state.copy(
                    vibeSelector = state.vibeSelector.copy(vibes = updatedVibes)
                )
            }
            loadHomeData()
        }
    }

    fun prepareSwap(garment: Clothes) {
        viewModelScope.launch {
            val options = clothesRepository.getAllClothes().firstOrNull()?.filter { 
                it.category == garment.category && it.id != garment.id 
            } ?: emptyList()
            
            _uiState.update { it.copy(selectedGarmentToSwap = garment, swapOptions = options) }
        }
    }

    fun executeSwap(newGarment: Clothes) {
        val current = _uiState.value.currentOutfit ?: return
        val oldGarment = _uiState.value.selectedGarmentToSwap ?: return
        
        val updatedGarments = current.garments.map { 
            if (it.id == oldGarment.id) newGarment else it 
        }
        
        _uiState.update { state ->
            state.copy(
                currentOutfit = current.copy(garments = updatedGarments, id = "swapped_" + System.currentTimeMillis()),
                selectedGarmentToSwap = null,
                swapOptions = emptyList()
            )
        }
    }

    fun lockInOutfit() {
        viewModelScope.launch {
            val outfit = _uiState.value.currentOutfit ?: return@launch
            val selectedVibe = _uiState.value.vibeSelector.vibes.find { it.isSelected }?.label ?: "Normal"
            
            val locked = LockedOutfit(
                vibe = selectedVibe,
                garmentIds = outfit.garments.joinToString(",") { it.id },
                imageUrl = outfit.imageUrl,
                hairStyling = "Half up, low and loose" // From design spec placeholder
            )
            
            clothesRepository.saveLockedOutfit(locked)
            loadHomeData()
        }
    }
}
