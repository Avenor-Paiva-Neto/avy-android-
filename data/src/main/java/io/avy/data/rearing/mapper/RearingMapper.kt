package io.avy.data.rearing.mapper

import io.avy.data.rearing.model.CostItemDto
import io.avy.data.rearing.model.EntryDto
import io.avy.domain.rearing.entity.Arrival
import io.avy.domain.rearing.entity.BatchLedger
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.CostNature
import io.avy.domain.rearing.entity.ExtraIncome
import io.avy.domain.rearing.entity.Loss
import io.avy.domain.rearing.entity.Sector

fun CostItemDto.toDomain() = CostItem(
    id, name,
    runCatching { Sector.valueOf(sector) }.getOrDefault(Sector.OTHER),
    runCatching { CostNature.valueOf(nature) }.getOrDefault(CostNature.VARIABLE),
    animalTypeId
)

fun CostItem.toDto() = CostItemDto(id, name, sector.name, nature.name, animalTypeId)

fun CostEntry.toDto() = EntryDto(
    id = id, type = "COST", itemId = itemId, amountCents = amountCents, occurredAt = occurredAt,
    createdAt = createdAt, quantity = quantity, unit = unit, product = product,
    durationMonths = durationMonths, replacesId = replacesId
)

fun Loss.toDto() = EntryDto(
    id = id, type = "LOSS", quantity = quantity.toDouble(), text = reason, occurredAt = occurredAt
)

fun Arrival.toDto() = EntryDto(
    id = id, type = "ARRIVAL", quantity = quantity.toDouble(), weightGrams = weightGrams,
    amountCents = amountCents, occurredAt = occurredAt
)

fun ExtraIncome.toDto() = EntryDto(
    id = id, type = "INCOME", text = description, amountCents = amountCents, occurredAt = occurredAt
)

fun List<EntryDto>.toLedger(batchId: String) = BatchLedger(
    entries = filter { it.type == "COST" }.map {
        CostEntry(
            it.id, batchId, it.itemId, it.amountCents, it.occurredAt, it.createdAt,
            it.quantity, it.unit, it.product, it.durationMonths, it.replacesId
        )
    },
    losses = filter { it.type == "LOSS" }.map {
        Loss(it.id, batchId, it.quantity?.toInt() ?: 0, it.text, it.occurredAt)
    },
    arrivals = filter { it.type == "ARRIVAL" }.map {
        Arrival(it.id, batchId, it.quantity?.toInt() ?: 0, it.weightGrams, it.amountCents, it.occurredAt)
    },
    incomes = filter { it.type == "INCOME" }.map {
        ExtraIncome(it.id, batchId, it.text, it.amountCents, it.occurredAt)
    }
)
