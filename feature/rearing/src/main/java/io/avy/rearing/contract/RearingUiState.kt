package io.avy.rearing.contract

import io.avy.domain.placement.entity.Batch
import io.avy.domain.rearing.entity.BatchLedger
import io.avy.domain.rearing.entity.CostItem

data class RearingUiState(
    val batch: Batch? = null,
    val items: List<CostItem> = emptyList(),
    val ledger: BatchLedger = BatchLedger()
)
