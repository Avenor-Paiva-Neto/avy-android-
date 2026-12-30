package io.avy.data.placement.mapper

import io.avy.data.placement.model.AnimalTypeDto
import io.avy.data.placement.model.BatchDto
import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.BatchStatus
import io.avy.domain.outflow.entity.Sale

fun BatchDto.toDomain() = Batch(
    id, name, AnimalType(animalTypeId, animalTypeName), initialQuantity, initialWeightGrams,
    startDate, expectedDays,
    runCatching { BatchStatus.valueOf(status) }.getOrDefault(BatchStatus.ACTIVE), initialAgeDays,
    expectedPriceCentsPerUnit,
    if (saleDate > 0) Sale(saleQuantity, saleAmountCents, saleDate) else null
)

fun Batch.toDto() = BatchDto(
    id, name, animalType.id, animalType.name, initialQuantity, initialWeightGrams,
    startDate, expectedDays, status.name, initialAgeDays,
    expectedPriceCentsPerUnit
)

fun AnimalTypeDto.toDomain() = AnimalType(id, name, isCustom = true)