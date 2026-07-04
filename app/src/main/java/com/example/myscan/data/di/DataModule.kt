package com.example.myscan.data.di

import com.example.myscan.data.repository.ScannedItemRepositoryImpl
import com.example.myscan.domain.repository.ScannedItemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindScannedItemRepository(
        impl: ScannedItemRepositoryImpl
    ): ScannedItemRepository
}