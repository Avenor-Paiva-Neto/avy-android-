package io.avy.rearing.contract

import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.CostNature
import io.avy.domain.rearing.entity.Sector

sealed interface RearingUiEvent {
    /** [item] nulo significa que é um custo novo. */
    data class OnSaveCost(
        val sector: Sector,
        val item: CostItem?,
        val name: String,
        val nature: CostNature,
        val amountCents: Long,
        val quantity: Double?,
        val unit: String?,
        val product: String?,
        val occurredAt: Long,
        val editing: CostEntry? = null
    ) : RearingUiEvent

    data class OnSaveMovement(
        val kind: MovementKind,
        val quantity: Int,
        val weightGrams: Int,
        val amountCents: Long,
        val text: String
    ) : RearingUiEvent

    data object OnDeleteBatch : RearingUiEvent
    data object OnExportReport : RearingUiEvent
}

enum class MovementKind(val label: String) {
    LOSS("Perdas"), ARRIVAL("Entradas de animais"), INCOME("Entrada irregular")
}