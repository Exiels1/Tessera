package com.exiels.tessera.ui.skincare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.model.RoutineStep
import com.exiels.tessera.data.model.SkincareProduct
import com.exiels.tessera.data.repository.SkincareRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SkincareViewModel @Inject constructor(
    private val repository: SkincareRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    private val _today = MutableStateFlow(dateFormat.format(Date()))
    val today: StateFlow<String> = _today.asStateFlow()

    // Simulated design metrics from Kester's design
    val hydrationLevel = MutableStateFlow(86)
    val uvIndex = MutableStateFlow(4)
    val barrierStatus = MutableStateFlow("Optimal")

    val products: StateFlow<List<SkincareProduct>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val todaySteps: StateFlow<List<RoutineStep>> = _today.flatMapLatest { date ->
        repository.getStepsForDate(date)
    }.onEach { steps ->
        if (steps.isEmpty() && products.value.isNotEmpty()) {
            generateStepsForToday()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streak: StateFlow<Int> = repository.getCompletionDates()
        .map { calculateStreak(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private fun generateStepsForToday() {
        viewModelScope.launch {
            val dateStr = _today.value
            val allProducts = products.value
            if (allProducts.isEmpty()) return@launch

            val steps = mutableListOf<RoutineStep>()
            
            // Morning Ritual Categories (Design uses 3 steps)
            val morningOrder = listOf("Cleanser", "Serum", "Sunscreen")
            morningOrder.forEachIndexed { index, cat ->
                allProducts.find { it.category == cat }?.let { prod ->
                    steps.add(createStep(prod, "Morning", index, dateStr))
                }
            }

            // Evening Ritual Categories
            val eveningOrder = listOf("Cleanser", "Treatment", "Moisturizer")
            eveningOrder.forEachIndexed { index, cat ->
                allProducts.find { it.category == cat }?.let { prod ->
                    steps.add(createStep(prod, "Evening", index, dateStr))
                }
            }

            if (steps.isNotEmpty()) {
                repository.saveSteps(steps)
            }
        }
    }

    private fun createStep(product: SkincareProduct, time: String, order: Int, date: String): RoutineStep {
        return RoutineStep(
            productId = product.id,
            productName = product.name,
            productCategory = product.category,
            productImageUri = product.imageUri,
            timeOfDay = time,
            stepOrder = order,
            date = date
        )
    }

    fun toggleStepCompletion(stepId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleStep(stepId, isCompleted)
        }
    }

    fun addProduct(name: String, category: String, imageUri: String?) {
        viewModelScope.launch {
            repository.addProduct(SkincareProduct(name = name, category = category, imageUri = imageUri))
        }
    }

    fun deleteProduct(product: SkincareProduct) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun resetToday() {
        viewModelScope.launch {
            repository.resetStepsForDate(_today.value)
            generateStepsForToday()
        }
    }

    private fun calculateStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        val sortedDates = dates.distinct().sortedDescending()
        
        var currentStreak = 0
        val cal = Calendar.getInstance()
        
        val todayStr = dateFormat.format(cal.time)
        var checkDateStr = if (sortedDates.contains(todayStr)) todayStr else {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            dateFormat.format(cal.time)
        }

        for (date in sortedDates) {
            if (date == checkDateStr) {
                currentStreak++
                val parsedDate = dateFormat.parse(date) ?: break
                val tempCal = Calendar.getInstance()
                tempCal.time = parsedDate
                tempCal.add(Calendar.DAY_OF_YEAR, -1)
                checkDateStr = dateFormat.format(tempCal.time)
            } else if (date < checkDateStr) {
                break
            }
        }
        return currentStreak
    }
}
