package com.exiels.tessera

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.*

class SkincareStreakTest {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private fun calculateStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        val sortedDates = dates.distinct().sortedDescending()
        
        var currentStreak = 0
        val cal = Calendar.getInstance()
        
        // Check if today is completed
        val todayStr = dateFormat.format(cal.time)
        var checkDateStr = if (sortedDates.contains(todayStr)) todayStr else {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            dateFormat.format(cal.time)
        }

        for (date in sortedDates) {
            if (date == checkDateStr) {
                currentStreak++
                // Move to previous day
                val tempCal = Calendar.getInstance()
                val parsedDate = dateFormat.parse(date) ?: break
                tempCal.time = parsedDate
                tempCal.add(Calendar.DAY_OF_YEAR, -1)
                checkDateStr = dateFormat.format(tempCal.time)
            } else if (date < checkDateStr) {
                break
            }
        }
        return currentStreak
    }

    @Test
    fun testEmptyDates() {
        assertEquals(0, calculateStreak(emptyList()))
    }

    @Test
    fun testTodayCompleted() {
        val today = Calendar.getInstance()
        val dates = listOf(dateFormat.format(today.time))
        assertEquals(1, calculateStreak(dates))
    }

    @Test
    fun testYesterdayCompletedButNotToday() {
        val yesterday = Calendar.getInstance()
        yesterday.add(Calendar.DAY_OF_YEAR, -1)
        val dates = listOf(dateFormat.format(yesterday.time))
        assertEquals(1, calculateStreak(dates))
    }

    @Test
    fun testGapInStreak() {
        val today = Calendar.getInstance()
        val dates = mutableListOf(dateFormat.format(today.time))
        
        val twoDaysAgo = Calendar.getInstance()
        twoDaysAgo.add(Calendar.DAY_OF_YEAR, -2)
        dates.add(dateFormat.format(twoDaysAgo.time))
        
        assertEquals(1, calculateStreak(dates))
    }

    @Test
    fun testMultipleDaysStreak() {
        val cal = Calendar.getInstance()
        val dates = mutableListOf<String>()
        
        // Today and 2 previous days
        dates.add(dateFormat.format(cal.time))
        cal.add(Calendar.DAY_OF_YEAR, -1)
        dates.add(dateFormat.format(cal.time))
        cal.add(Calendar.DAY_OF_YEAR, -1)
        dates.add(dateFormat.format(cal.time))
        
        assertEquals(3, calculateStreak(dates))
    }
}
