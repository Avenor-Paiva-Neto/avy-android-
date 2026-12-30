package io.avy.main.contract

sealed interface MainUiEvent {
    data class OnFilterSelected(val filter: BatchFilter) : MainUiEvent
    data class OnSearchChanged(val query: String) : MainUiEvent
    data class OnBatchClick(val batchId: String) : MainUiEvent
    data object OnAddClick : MainUiEvent
    data object OnNotificationsClick : MainUiEvent
    data object OnRetry : MainUiEvent
}