package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.CostEntry

class EditCostUseCase(private val registerCost: RegisterCostUseCase) {
    /** Cria um novo lançamento que substitui o antigo. */
    suspend operator fun invoke(old: CostEntry, new: CostEntry): Result<Unit> =
        registerCost(new.copy(id = "", replacesId = old.id))
}
