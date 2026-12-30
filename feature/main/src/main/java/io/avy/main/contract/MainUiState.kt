package io.avy.main.contract

sealed interface MainUiState {

    data object Loading : MainUiState

    /** Uma lista vazia em [batches] representa o estado "sem lotes". */
    data class Content(
        val userInitials: String,
        val activeCount: Int,
        val daysToEnd: Int?,
        val filterCounts: Map<BatchFilter, Int>,
        val selectedFilter: BatchFilter,
        val batches: List<BatchUiModel>
    ) : MainUiState

    data class Error(val message: String) : MainUiState
}