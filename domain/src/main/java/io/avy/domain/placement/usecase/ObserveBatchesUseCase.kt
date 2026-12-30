package io.avy.domain.placement.usecase

import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.port.BatchRepositoryPort
import kotlinx.coroutines.flow.Flow

class ObserveBatchesUseCase(private val repository: BatchRepositoryPort) {
    operator fun invoke(): Flow<List<Batch>> = repository.observeBatches()
}
