package com.exiels.tessera.data.dao

import androidx.room.*
import com.exiels.tessera.data.model.RoutineStep
import com.exiels.tessera.data.model.SkincareProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface SkincareDao {
    @Query("SELECT * FROM skincare_products")
    fun getAllProducts(): Flow<List<SkincareProduct>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: SkincareProduct)

    @Delete
    suspend fun deleteProduct(product: SkincareProduct)

    @Query("SELECT * FROM routine_steps WHERE date = :date ORDER BY stepOrder ASC")
    fun getStepsByDate(date: String): Flow<List<RoutineStep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RoutineStep>)

    @Query("UPDATE routine_steps SET isCompleted = :completed WHERE id = :stepId")
    suspend fun updateStepCompletion(stepId: String, completed: Boolean)

    @Query("DELETE FROM routine_steps WHERE date = :date")
    suspend fun deleteStepsByDate(date: String)
    
    @Query("SELECT DISTINCT date FROM routine_steps WHERE isCompleted = 1")
    fun getCompletionDates(): Flow<List<String>>

    @Query("SELECT * FROM routine_steps WHERE isCompleted = 1 GROUP BY date")
    fun getCompletedDays(): Flow<List<RoutineStep>>
}
