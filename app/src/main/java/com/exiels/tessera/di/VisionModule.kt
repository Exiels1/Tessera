package com.exiels.tessera.di

import com.exiels.tessera.data.remote.GroqVisionAnalyzer
import com.exiels.tessera.data.remote.VisionAnalyzer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VisionModule {

    @Binds
    @Singleton
    abstract fun bindVisionAnalyzer(
        groqVisionAnalyzer: GroqVisionAnalyzer
    ): VisionAnalyzer
}
