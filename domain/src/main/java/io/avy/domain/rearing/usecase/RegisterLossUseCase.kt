package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.Loss
import kotlinx.coroutines.flow.first

class RegisterLossUseCase(private val repository: RearingRepositoryPort) {
    suspend operator fun invoke(loss: Loss, initialQuantity: Int): Result<Unit> {
        val alive = repository.observeLedger(loss.batchId).first().totals(initialQuantity).alive
        if (loss.quantity !in 1..alive) {
            return Result.failure(IllegalArgumentException("A perda deve ser entre 1 e $alive."))
        }
        return repository.saveLoss(loss)
    }
}
