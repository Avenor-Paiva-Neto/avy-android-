package io.avy.domain.rearing.port

import io.avy.domain.rearing.entity.Arrival
import io.avy.domain.rearing.entity.BatchLedger
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.ExtraIncome
import io.avy.domain.rearing.entity.Loss
import kotlinx.coroutines.flow.Flow

interface RearingRepositoryPort {
    fun observeItems(animalTypeId: String): Flow<List<CostItem>>
    fun observeLedger(batchId: String): Flow<BatchLedger>
    suspend fun createItem(item: CostItem): Result<CostItem>
    suspend fun saveEntry(entry: CostEntry): Result<Unit>
    suspend fun saveLoss(loss: Loss): Result<Unit>
    suspend fun saveArrival(arrival: Arrival): Result<Unit>
    suspend fun saveIncome(income: ExtraIncome): Result<Unit>
}
