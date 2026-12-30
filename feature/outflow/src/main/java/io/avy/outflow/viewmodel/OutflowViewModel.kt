package io.avy.outflow.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.domain.outflow.entity.Sale
import io.avy.domain.outflow.usecase.FinishBatchUseCase
import io.avy.domain.placement.usecase.ObserveBatchesUseCase
import io.avy.domain.rearing.usecase.ObserveBatchLedgerUseCase
import io.avy.outflow.contract.OutflowUiEffect
import io.avy.outflow.contract.OutflowUiEvent
import io.avy.outflow.contract.OutflowUiState
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class OutflowViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBatches: ObserveBatchesUseCase,
    observeLedger: ObserveBatchLedgerUseCase,
    private val finishBatch: FinishBatchUseCase
) : ViewModel() {

    private val batchId: String = checkNotNull(savedStateHandle["batchId"])
    private val _uiEffect = Channel<OutflowUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    val uiState = combine(observeBatches(), observeLedger(batchId)) { batches, ledger ->
        val batch = batches.firstOrNull { it.id == batchId }
        OutflowUiState(batch, batch?.let { ledger.totals(it.initialQuantity) })
    }
        .catch { _uiEffect.send(OutflowUiEffect.ShowSnackbar("Não foi possível carregar o lote.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OutflowUiState())

    fun onEvent(event: OutflowUiEvent) {
        when (event) {
            is OutflowUiEvent.OnFinish -> viewModelScope.launch {
                val alive = uiState.value.totals?.alive ?: return@launch
                val sale = Sale(event.quantity, event.amountCents, System.currentTimeMillis())
                finishBatch(batchId, sale, alive).onFailure {
                    _uiEffect.send(OutflowUiEffect.ShowSnackbar(it.message ?: "Não foi possível finalizar."))
                }
            }
        }
    }
}