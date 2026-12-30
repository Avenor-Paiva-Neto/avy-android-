package io.avy.gerp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import io.avy.domain.placement.port.BatchRepositoryPort
import io.avy.domain.placement.usecase.CreateAnimalTypeUseCase
import io.avy.domain.placement.usecase.CreateBatchUseCase
import io.avy.domain.placement.usecase.ObserveAnimalTypesUseCase
import io.avy.domain.placement.usecase.ObserveBatchesUseCase
import io.avy.domain.placement.usecase.DeleteBatchUseCase

@Module
@InstallIn(ViewModelComponent::class)
object AppPlacementUseCaseModule {
    @Provides fun deleteBatch(r: BatchRepositoryPort) = DeleteBatchUseCase(r)
    @Provides fun createBatch(r: BatchRepositoryPort) = CreateBatchUseCase(r)
    @Provides fun observeBatches(r: BatchRepositoryPort) = ObserveBatchesUseCase(r)
    @Provides fun observeAnimalTypes(r: BatchRepositoryPort) = ObserveAnimalTypesUseCase(r)
    @Provides fun createAnimalType(r: BatchRepositoryPort) = CreateAnimalTypeUseCase(r)
}