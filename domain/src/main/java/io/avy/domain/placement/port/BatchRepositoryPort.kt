package io.avy.domain.placement.port

import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.InitialCost
import kotlinx.coroutines.flow.Flow

interface BatchRepositoryPort {
    fun observeBatches(): Flow<List<Batch>>
    /** Grava o lote e os custos iniciais de uma só vez. Devolve o id do lote. */
    suspend fun create(batch: Batch, initialCosts: List<InitialCost>): Result<String>
    /** Apaga o lote e todos os lançamentos dele. */
    suspend fun delete(batchId: String): Result<Unit>
    fun observeCustomAnimalTypes(): Flow<List<AnimalType>>
    suspend fun createAnimalType(name: String): Result<AnimalType>
}