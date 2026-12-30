package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.asTerm
import kotlinx.coroutines.flow.first

class CreateCostItemUseCase(private val repository: RearingRepositoryPort) {
    suspend operator fun invoke(item: CostItem): Result<CostItem> {
        val exists = repository.observeItems(item.animalTypeId).first()
            .any { it.name.asTerm() == item.name.asTerm() }
        return if (item.name.isBlank()) Result.failure(IllegalArgumentException("Informe o nome do custo."))
        else if (exists) Result.failure(IllegalStateException("Esse custo já existe."))
        else repository.createItem(item.copy(name = item.name.trim()))
    }
}