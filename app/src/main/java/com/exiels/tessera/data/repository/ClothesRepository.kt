package com.exiels.tessera.data.repository

import com.exiels.tessera.data.dao.ClothesDao
import com.exiels.tessera.data.dao.LockedOutfitDao
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.LockedOutfit
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClothesRepository @Inject constructor(
    private val clothesDao: ClothesDao,
    private val lockedOutfitDao: LockedOutfitDao
) {

    fun getAllClothes(): Flow<List<Clothes>> = clothesDao.getAll()

    suspend fun insertClothes(clothes: Clothes) {
        clothesDao.insert(clothes)
    }

    suspend fun updateClothes(clothes: Clothes) {
        clothesDao.update(clothes)
    }

    suspend fun deleteClothes(clothes: Clothes) {
        clothesDao.delete(clothes)
    }

    suspend fun deleteClothesById(id: String) {
        clothesDao.deleteById(id)
    }

    suspend fun getStreakCount(): Int {
        return clothesDao.getCount()
    }

    fun getAllLockedOutfits(): Flow<List<LockedOutfit>> = lockedOutfitDao.getAll()

    suspend fun saveLockedOutfit(outfit: LockedOutfit) {
        lockedOutfitDao.insert(outfit)
    }
}
