package io.avy.domain.rearing.usecase

import io.avy.domain.rearing.port.RearingRepositoryPort
import io.avy.domain.rearing.entity.CostItem
import kotlinx.coroutines.flow.Flow

class ObserveCostItemsUseCase(private val repository: RearingRepositoryPort) {
    operator fun invoke(animalTypeId: String): Flow<List<CostItem>> = repository.observeItems(animalTypeId)
}
