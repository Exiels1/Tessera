package com.exiels.tessera.ui.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiels.tessera.data.model.LockedOutfit
import com.exiels.tessera.data.repository.ClothesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val repository: ClothesRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance())
    val selectedMonth: StateFlow<Calendar> = _selectedMonth.asStateFlow()

    data class ArchiveUiState(
        val items: List<ArchiveItem> = emptyList(),
        val isLoading: Boolean = false
    )

    sealed class ArchiveItem {
        data class Outfit(val outfit: LockedOutfit, val dateStr: String) : ArchiveItem()
        data class Missed(val date: Long, val dateStr: String) : ArchiveItem()
    }

    val uiState: StateFlow<ArchiveUiState> = combine(
        repository.getAllLockedOutfits(),
        _selectedMonth
    ) { outfits, month ->
        val items = mutableListOf<ArchiveItem>()
        val calendar = month.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        val lastDay = calendar.get(Calendar.DAY_OF_MONTH)
        
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val outfitsByDay = outfits.associateBy { 
            dayFormat.format(Date(it.date))
        }

        // Generate items for each day of the month from last to first
        for (day in lastDay downTo 1) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            val dayKey = dayFormat.format(calendar.time)
            val dateStr = if (isToday(calendar)) "Today" 
                         else if (isYesterday(calendar)) "Yesterday"
                         else dateFormat.format(calendar.time)

            val outfit = outfitsByDay[dayKey]
            if (outfit != null) {
                items.add(ArchiveItem.Outfit(outfit, dateStr))
            } else if (calendar.timeInMillis <= System.currentTimeMillis()) {
                items.add(ArchiveItem.Missed(calendar.timeInMillis, dateStr))
            }
        }
        ArchiveUiState(items = items)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArchiveUiState(isLoading = true))

    fun nextMonth() {
        val next = _selectedMonth.value.clone() as Calendar
        next.add(Calendar.MONTH, 1)
        _selectedMonth.value = next
    }

    fun prevMonth() {
        val prev = _selectedMonth.value.clone() as Calendar
        prev.add(Calendar.MONTH, -1)
        _selectedMonth.value = prev
    }

    private fun isToday(cal: Calendar): Boolean {
        val today = Calendar.getInstance()
        return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
               cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(cal: Calendar): Boolean {
        val yesterday = Calendar.getInstance()
        yesterday.add(Calendar.DAY_OF_YEAR, -1)
        return cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
               cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)
    }
}
