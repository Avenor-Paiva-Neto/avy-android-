package io.avy.data.placement.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.placement.PlacementRepositoryImpl
import io.avy.domain.placement.port.BatchRepositoryPort
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlacementDataModule {
    @Binds
    @Singleton
    abstract fun bind(impl: PlacementRepositoryImpl): BatchRepositoryPort
}
