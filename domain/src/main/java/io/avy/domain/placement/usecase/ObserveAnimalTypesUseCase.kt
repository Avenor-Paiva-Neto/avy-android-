package io.avy.domain.placement.usecase

import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.port.BatchRepositoryPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveAnimalTypesUseCase(private val repository: BatchRepositoryPort) {
    private val defaults = listOf("Frango", "Boi", "Porco", "Peixe", "Peru")
        .map { AnimalType(id = it.lowercase(), name = it) }

    operator fun invoke(): Flow<List<AnimalType>> =
        repository.observeCustomAnimalTypes().map { defaults + it }
}
