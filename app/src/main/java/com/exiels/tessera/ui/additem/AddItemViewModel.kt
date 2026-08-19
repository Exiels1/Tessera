package com.exiels.tessera.ui.additem

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.ClothingAnalysisResult
import com.exiels.tessera.data.remote.VisionAnalyzer
import com.exiels.tessera.data.repository.ClothesRepository
import com.exiels.tessera.utils.ImageHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddItemViewModel @Inject constructor(
    private val repository: ClothesRepository,
    private val visionAnalyzer: VisionAnalyzer,
    @ApplicationContext private val context: Context
) : ViewModel() {

    data class AddItemUiState(
        val capturedImageUri: Uri? = null,
        val processingStep: Int = 0, // 0: Start, 1: BG Removed, 2: Analyzing, 3: Tags Generated
        val isProcessing: Boolean = false,
        val error: String? = null,
        val name: String = "Untitled Piece",
        val category: String = "Top",
        val subcategory: String = "",
        val color: String = "Other",
        val material: String = "Other",
        val style: String = "Normal",
        val season: String = "All",
        val formality: String = "Casual",
        val confidence: Float = 0f,
        val isSaved: Boolean = false
    )

    private val _uiState = MutableStateFlow(AddItemUiState())
    val uiState: StateFlow<AddItemUiState> = _uiState.asStateFlow()

    fun onImageCaptured(uri: Uri) {
        _uiState.update { it.copy(capturedImageUri = uri, error = null) }
    }

    fun startProcessing() {
        val uri = _uiState.value.capturedImageUri ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, processingStep = 1, error = null) }
            
            // Stage 1: Preprocessing (Simulating BG removal as requested to be separate, but doing compression here)
            val compressedUri = ImageHelper.compressImageForVision(context, uri)
            if (compressedUri == null) {
                _uiState.update { it.copy(isProcessing = false, error = "Failed to process image") }
                return@launch
            }
            
            delay(800) // Visual buffer for "BG Removed" stage
            _uiState.update { it.copy(processingStep = 2) }

            // Stage 2: Vision Analysis
            val result = visionAnalyzer.analyzeGarment(compressedUri)
            
            result.onSuccess { analysis ->
                _uiState.update { it.copy(processingStep = 3) }
                delay(500) // Visual buffer for "Tags Generated" stage
                
                _uiState.update { state ->
                    state.copy(
                        isProcessing = false,
                        category = analysis.category,
                        subcategory = analysis.subcategory,
                        color = analysis.dominantColor,
                        material = analysis.material,
                        style = analysis.styleVibe,
                        season = analysis.seasonSuitability,
                        formality = analysis.formality,
                        confidence = analysis.confidence,
                        name = "New ${analysis.subcategory.ifBlank { analysis.category }}"
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isProcessing = false, error = "AI Analysis failed: ${e.message}") }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun updateStyle(style: String) {
        _uiState.update { it.copy(style = style) }
    }

    fun saveItem() {
        viewModelScope.launch {
            val state = _uiState.value
            val item = Clothes(
                name = state.name,
                category = state.category,
                style = state.style,
                imageUri = state.capturedImageUri.toString(),
                color = state.color,
                material = state.material,
                season = state.season,
                occasion = state.formality // Mapping formality to occasion for now
            )
            repository.insertClothes(item)
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
