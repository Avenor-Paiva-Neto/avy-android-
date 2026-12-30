package io.avy.domain.placement.usecase

import io.avy.domain.placement.port.BatchRepositoryPort

class DeleteBatchUseCase(private val repository: BatchRepositoryPort) {
    suspend operator fun invoke(batchId: String): Result<Unit> = repository.delete(batchId)
}