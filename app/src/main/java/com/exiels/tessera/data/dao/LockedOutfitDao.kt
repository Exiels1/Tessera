package com.exiels.tessera.data.dao

import androidx.room.*
import com.exiels.tessera.data.model.LockedOutfit
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedOutfitDao {
    @Query("SELECT * FROM locked_outfits ORDER BY date DESC")
    fun getAll(): Flow<List<LockedOutfit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(outfit: LockedOutfit)

    @Query("SELECT * FROM locked_outfits WHERE date >= :start AND date <= :end")
    fun getInRange(start: Long, end: Long): Flow<List<LockedOutfit>>
}
