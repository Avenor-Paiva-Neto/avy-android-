package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.CostEntry

class RegisterCostUseCase(
    private val repository: RearingRepositoryPort,
    private val now: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(entry: CostEntry): Result<Unit> =
        if (entry.amountCents <= 0) Result.failure(IllegalArgumentException("Informe o valor."))
        else repository.saveEntry(entry.copy(createdAt = now()))
}
