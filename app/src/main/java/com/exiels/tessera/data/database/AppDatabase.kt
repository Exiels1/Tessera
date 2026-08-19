package com.exiels.tessera.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.SkincareProduct
import com.exiels.tessera.data.model.RoutineStep
import com.exiels.tessera.data.model.LockedOutfit
import com.exiels.tessera.data.dao.ClothesDao
import com.exiels.tessera.data.dao.SkincareDao
import com.exiels.tessera.data.dao.LockedOutfitDao

@Database(
    entities = [Clothes::class, SkincareProduct::class, RoutineStep::class, LockedOutfit::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clothesDao(): ClothesDao
    abstract fun skincareDao(): SkincareDao
    abstract fun lockedOutfitDao(): LockedOutfitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tessera_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
