package io.avy.outflow.contract

import io.avy.domain.placement.entity.Batch
import io.avy.domain.rearing.entity.BatchTotals

data class OutflowUiState(val batch: Batch? = null, val totals: BatchTotals? = null)

sealed interface OutflowUiEvent {
    data class OnFinish(val quantity: Int, val amountCents: Long) : OutflowUiEvent
}

sealed interface OutflowUiEffect {
    data class ShowSnackbar(val message: String) : OutflowUiEffect
}