package io.avy.domain.placement.entity

import io.avy.domain.outflow.entity.Sale

enum class BatchStatus { ACTIVE, FINISHED }

data class Batch(
    val id: String = "",
    val name: String,
    val animalType: AnimalType,
    val initialQuantity: Int,
    val initialWeightGrams: Int,
    val startDate: Long,
    val expectedDays: Int,
    val status: BatchStatus = BatchStatus.ACTIVE,
    val initialAgeDays: Int = 0,
    val expectedPriceCentsPerUnit: Long = 0,
    val sale: Sale? = null
)