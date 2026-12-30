package io.avy.domain.outflow.usecase

import io.avy.domain.outflow.entity.Sale
import io.avy.domain.outflow.port.OutflowRepositoryPort

class FinishBatchUseCase(private val repository: OutflowRepositoryPort) {
    suspend operator fun invoke(batchId: String, sale: Sale, alive: Int): Result<Unit> = when {
        sale.quantity !in 0..alive ->
            Result.failure(IllegalArgumentException("A quantidade deve ser no máximo $alive."))
        sale.amountCents < 0 -> Result.failure(IllegalArgumentException("Valor inválido."))
        else -> repository.finish(batchId, sale)
    }
}