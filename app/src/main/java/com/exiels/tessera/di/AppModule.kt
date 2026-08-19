package com.exiels.tessera.di

import com.exiels.tessera.logic.OutfitEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOutfitEngine(): OutfitEngine {
        return OutfitEngine()
    }
}
