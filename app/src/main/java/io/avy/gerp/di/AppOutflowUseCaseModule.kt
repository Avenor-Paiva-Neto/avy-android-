package io.avy.gerp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import io.avy.domain.outflow.port.OutflowRepositoryPort
import io.avy.domain.outflow.usecase.FinishBatchUseCase

@Module
@InstallIn(ViewModelComponent::class)
object AppOutflowUseCaseModule {
    @Provides fun finishBatch(r: OutflowRepositoryPort) = FinishBatchUseCase(r)
}