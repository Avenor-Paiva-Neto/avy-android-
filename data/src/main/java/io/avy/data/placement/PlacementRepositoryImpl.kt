package io.avy.data.placement

import io.avy.data.placement.mapper.toDomain
import io.avy.data.placement.mapper.toDto
import io.avy.data.placement.model.AnimalTypeDto
import io.avy.data.placement.model.BatchDto
import io.avy.data.rearing.model.CostItemDto
import io.avy.data.rearing.model.EntryDto
import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.InitialCost
import io.avy.domain.placement.port.BatchRepositoryPort
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PlacementRemoteDataSource {
    fun observeBatches(): Flow<List<BatchDto>>
    fun createBatch(batch: BatchDto, items: List<CostItemDto>, entries: List<EntryDto>): String
    fun deleteBatch(batchId: String)
    fun observeAnimalTypes(): Flow<List<AnimalTypeDto>>
    fun createAnimalType(name: String): AnimalTypeDto
}

class PlacementRepositoryImpl @Inject constructor(
    private val remote: PlacementRemoteDataSource
) : BatchRepositoryPort {

    override fun observeBatches(): Flow<List<Batch>> =
        remote.observeBatches().map { list -> list.map { it.toDomain() } }

    override suspend fun create(batch: Batch, initialCosts: List<InitialCost>): Result<String> =
        runCatching {
            val items = initialCosts.map {
                val id = "${batch.animalType.id}_${it.sector.name}_${it.name}".replace("/", "-")
                CostItemDto(id, it.name, it.sector.name, it.nature.name, batch.animalType.id)
            }
            val entries = initialCosts.zip(items).map { (cost, item) ->
                EntryDto(
                    type = "COST", itemId = item.id, amountCents = cost.amountCents,
                    occurredAt = batch.startDate, createdAt = System.currentTimeMillis(),
                    durationMonths = cost.durationMonths
                )
            }
            remote.createBatch(batch.toDto(), items, entries)
        }

    override suspend fun delete(batchId: String): Result<Unit> =
        runCatching { remote.deleteBatch(batchId) }

    override fun observeCustomAnimalTypes(): Flow<List<AnimalType>> =
        remote.observeAnimalTypes().map { list -> list.map { it.toDomain() } }

    override suspend fun createAnimalType(name: String): Result<AnimalType> =
        runCatching { remote.createAnimalType(name).toDomain() }
}