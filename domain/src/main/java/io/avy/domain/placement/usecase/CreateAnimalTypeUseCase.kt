package io.avy.domain.placement.usecase

import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.port.BatchRepositoryPort
import io.avy.domain.rearing.entity.asTerm
import kotlinx.coroutines.flow.first

class CreateAnimalTypeUseCase(private val repository: BatchRepositoryPort) {
    suspend operator fun invoke(name: String): Result<AnimalType> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Informe o nome do animal."))
        // Se o animal já existe, devolve o existente em vez de duplicar
        val all = ObserveAnimalTypesUseCase(repository)().first()
        val existing = all.firstOrNull { it.name.asTerm() == name.asTerm() }
        return existing?.let { Result.success(it) } ?: repository.createAnimalType(name.trim())
    }
}