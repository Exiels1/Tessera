package com.exiels.tessera.data.dao

import androidx.room.*
import com.exiels.tessera.data.model.Clothes
import kotlinx.coroutines.flow.Flow

@Dao
interface ClothesDao {
    @Query("SELECT * FROM clothes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Clothes>>

    @Query("SELECT * FROM clothes WHERE category = :category")
    fun getByCategory(category: String): Flow<List<Clothes>>

    @Query("SELECT * FROM clothes WHERE season = :season")
    fun getBySeason(season: String): Flow<List<Clothes>>

    @Query("SELECT * FROM clothes WHERE occasion = :occasion")
    fun getByOccasion(occasion: String): Flow<List<Clothes>>

    @Query("SELECT * FROM clothes WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<Clothes>>

    @Insert
    suspend fun insert(clothes: Clothes)

    @Update
    suspend fun update(clothes: Clothes)

    @Delete
    suspend fun delete(clothes: Clothes)

    @Query("DELETE FROM clothes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM clothes")
    suspend fun getCount(): Int
}
