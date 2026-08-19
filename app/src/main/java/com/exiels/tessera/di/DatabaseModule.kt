package com.exiels.tessera.di

import android.content.Context
import com.exiels.tessera.data.dao.ClothesDao
import com.exiels.tessera.data.dao.SkincareDao
import com.exiels.tessera.data.dao.LockedOutfitDao
import com.exiels.tessera.data.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    fun provideClothesDao(database: AppDatabase): ClothesDao {
        return database.clothesDao()
    }

    @Provides
    fun provideSkincareDao(database: AppDatabase): SkincareDao {
        return database.skincareDao()
    }

    @Provides
    fun provideLockedOutfitDao(database: AppDatabase): LockedOutfitDao {
        return database.lockedOutfitDao()
    }
}
