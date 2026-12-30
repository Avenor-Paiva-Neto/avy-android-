package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.BatchTotals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveBatchTotalsUseCase(private val repository: RearingRepositoryPort) {
    operator fun invoke(batchId: String, initialQuantity: Int): Flow<BatchTotals> =
        repository.observeLedger(batchId).map { it.totals(initialQuantity) }
}
