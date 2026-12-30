package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.BatchLedger
import kotlinx.coroutines.flow.Flow

class ObserveBatchLedgerUseCase(private val repository: RearingRepositoryPort) {
    operator fun invoke(batchId: String): Flow<BatchLedger> = repository.observeLedger(batchId)
}
