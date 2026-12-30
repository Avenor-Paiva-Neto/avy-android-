package io.avy.data.rearing

import io.avy.data.rearing.mapper.toDomain
import io.avy.data.rearing.mapper.toDto
import io.avy.data.rearing.mapper.toLedger
import io.avy.data.rearing.model.CostItemDto
import io.avy.data.rearing.model.EntryDto
import io.avy.domain.rearing.entity.Arrival
import io.avy.domain.rearing.entity.BatchLedger
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.ExtraIncome
import io.avy.domain.rearing.entity.Loss
import io.avy.domain.rearing.port.RearingRepositoryPort
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface RearingRemoteDataSource {
    fun observeItems(animalTypeId: String): Flow<List<CostItemDto>>
    fun observeEntries(batchId: String): Flow<List<EntryDto>>
    fun createItem(item: CostItemDto): CostItemDto
    fun saveEntry(batchId: String, entry: EntryDto)
}

class RearingRepositoryImpl @Inject constructor(
    private val remote: RearingRemoteDataSource
) : RearingRepositoryPort {

    override fun observeItems(animalTypeId: String): Flow<List<CostItem>> =
        remote.observeItems(animalTypeId).map { list -> list.map { it.toDomain() } }

    override fun observeLedger(batchId: String): Flow<BatchLedger> =
        remote.observeEntries(batchId).map { it.toLedger(batchId) }

    override suspend fun createItem(item: CostItem): Result<CostItem> =
        runCatching { remote.createItem(item.toDto()).toDomain() }

    override suspend fun saveEntry(entry: CostEntry) = save(entry.batchId, entry.toDto())
    override suspend fun saveLoss(loss: Loss) = save(loss.batchId, loss.toDto())
    override suspend fun saveArrival(arrival: Arrival) = save(arrival.batchId, arrival.toDto())
    override suspend fun saveIncome(income: ExtraIncome) = save(income.batchId, income.toDto())

    private fun save(batchId: String, dto: EntryDto): Result<Unit> =
        runCatching { remote.saveEntry(batchId, dto) }
}
