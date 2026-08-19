package com.exiels.tessera.ui.wardrobe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.repository.ClothesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WardrobeViewModel @Inject constructor(
    private val repository: ClothesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val clothes: StateFlow<List<Clothes>> = combine(
        repository.getAllClothes(),
        _searchQuery,
        _selectedCategory
    ) { allClothes, query, category ->
        allClothes.filter { item ->
            val matchesSearch = item.name.contains(query, ignoreCase = true)
            val matchesCategory = category == null || item.category.equals(category, ignoreCase = true)
            matchesSearch && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val counts: StateFlow<Map<String, Int>> = repository.getAllClothes()
        .map { all ->
            val map = mutableMapOf<String, Int>()
            map["All"] = all.size
            listOf("Top", "Bottom", "Shoes", "Outerwear", "Accessory").forEach { cat ->
                map[cat] = all.count { it.category.equals(cat, ignoreCase = true) }
            }
            map
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = if (category == "All") null else category
    }

    fun toggleFavorite(item: Clothes) {
        viewModelScope.launch {
            repository.updateClothes(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun addClothes(clothes: Clothes) {
        viewModelScope.launch {
            repository.insertClothes(clothes)
        }
    }

    fun updateClothes(clothes: Clothes) {
        viewModelScope.launch {
            repository.updateClothes(clothes)
        }
    }

    fun deleteItem(item: Clothes) {
        viewModelScope.launch {
            repository.deleteClothes(item)
        }
    }
}
