package com.exiels.tessera.data.repository

import com.exiels.tessera.data.dao.SkincareDao
import com.exiels.tessera.data.model.RoutineStep
import com.exiels.tessera.data.model.SkincareProduct
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkincareRepository @Inject constructor(
    private val skincareDao: SkincareDao
) {
    val allProducts: Flow<List<SkincareProduct>> = skincareDao.getAllProducts()

    suspend fun addProduct(product: SkincareProduct) {
        skincareDao.insertProduct(product)
    }

    suspend fun deleteProduct(product: SkincareProduct) {
        skincareDao.deleteProduct(product)
    }

    fun getStepsForDate(date: String): Flow<List<RoutineStep>> {
        return skincareDao.getStepsByDate(date)
    }

    suspend fun saveSteps(steps: List<RoutineStep>) {
        skincareDao.insertSteps(steps)
    }

    suspend fun toggleStep(stepId: String, completed: Boolean) {
        skincareDao.updateStepCompletion(stepId, completed)
    }

    suspend fun resetStepsForDate(date: String) {
        skincareDao.deleteStepsByDate(date)
    }
    
    fun getCompletionDates(): Flow<List<String>> = skincareDao.getCompletionDates()
}
