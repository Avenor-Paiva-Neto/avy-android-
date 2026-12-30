package io.avy.data.outflow.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import io.avy.data.outflow.OutflowRepositoryImpl
import io.avy.domain.outflow.port.OutflowRepositoryPort

@Module
@InstallIn(SingletonComponent::class)
abstract class OutflowDataModule {
    @Binds @Singleton
    abstract fun bind(impl: OutflowRepositoryImpl): OutflowRepositoryPort
}