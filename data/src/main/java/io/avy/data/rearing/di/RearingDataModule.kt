package io.avy.data.rearing.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.avy.data.rearing.RearingRepositoryImpl
import io.avy.domain.rearing.port.RearingRepositoryPort
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RearingDataModule {
    @Binds
    @Singleton
    abstract fun bind(impl: RearingRepositoryImpl): RearingRepositoryPort
}
