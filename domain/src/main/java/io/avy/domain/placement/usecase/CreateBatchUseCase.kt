package io.avy.domain.placement.usecase

import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.InitialCost
import io.avy.domain.placement.port.BatchRepositoryPort

class CreateBatchUseCase(private val repository: BatchRepositoryPort) {
    suspend operator fun invoke(batch: Batch, initialCosts: List<InitialCost>): Result<String> {
        val error = when {
            batch.name.isBlank() -> "Informe o nome do lote."
            batch.animalType.name.isBlank() -> "Escolha o animal."
            batch.initialQuantity <= 0 -> "A quantidade deve ser maior que zero."
            batch.initialWeightGrams < 0 -> "Peso inválido."
            batch.expectedDays <= 0 -> "Informe os dias até a venda."
            batch.initialAgeDays < 0 -> "Idade inválida."
            initialCosts.any { it.amountCents < 0 } -> "Os custos não podem ser negativos."
            else -> null
        }
        if (error != null) return Result.failure(IllegalArgumentException(error))
        return repository.create(
            batch.copy(name = batch.name.trim()),
            initialCosts.filter { it.amountCents > 0 }
        )
    }
}