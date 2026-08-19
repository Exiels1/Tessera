package com.exiels.tessera.di

import com.exiels.tessera.data.remote.GroqFashionBrain
import com.exiels.tessera.logic.FashionBrain
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FashionBrainModule {

    @Binds
    @Singleton
    abstract fun bindFashionBrain(
        groqFashionBrain: GroqFashionBrain
    ): FashionBrain
}
