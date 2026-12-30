package io.avy.rearing.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.domain.placement.usecase.DeleteBatchUseCase
import io.avy.domain.placement.usecase.ObserveBatchesUseCase
import io.avy.domain.rearing.entity.Arrival
import io.avy.domain.rearing.entity.ExtraIncome
import io.avy.domain.rearing.entity.Loss
import io.avy.domain.rearing.usecase.EditCostUseCase
import io.avy.domain.rearing.usecase.RegisterArrivalUseCase
import io.avy.domain.rearing.usecase.RegisterExtraIncomeUseCase
import io.avy.domain.rearing.usecase.RegisterLossUseCase
import io.avy.rearing.contract.MovementKind
import io.avy.domain.yield.usecase.GenerateBatchReportUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.usecase.CreateCostItemUseCase
import io.avy.domain.rearing.usecase.ObserveBatchLedgerUseCase
import io.avy.domain.rearing.usecase.ObserveCostItemsUseCase
import io.avy.domain.rearing.usecase.RegisterCostUseCase
import io.avy.rearing.contract.RearingUiEffect
import io.avy.rearing.contract.RearingUiEvent
import io.avy.rearing.contract.RearingUiState
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RearingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBatches: ObserveBatchesUseCase,
    observeItems: ObserveCostItemsUseCase,
    observeLedger: ObserveBatchLedgerUseCase,
    private val createItem: CreateCostItemUseCase,
    private val registerCost: RegisterCostUseCase,
    private val editCost: EditCostUseCase,
    private val registerLoss: RegisterLossUseCase,
    private val registerArrival: RegisterArrivalUseCase,
    private val registerIncome: RegisterExtraIncomeUseCase,
    private val deleteBatch: DeleteBatchUseCase,
    private val generateReport: GenerateBatchReportUseCase
) : ViewModel() {

    private val batchId: String = checkNotNull(savedStateHandle["batchId"])

    private val _uiEffect = Channel<RearingUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    val uiState = observeBatches()
        .map { list -> list.firstOrNull { it.id == batchId } }
        .flatMapLatest { batch ->
            if (batch == null) flowOf(RearingUiState())
            else combine(observeItems(batch.animalType.id), observeLedger(batchId)) { items, ledger ->
                RearingUiState(batch, items, ledger)
            }
        }
        .catch { _uiEffect.send(RearingUiEffect.ShowSnackbar("Não foi possível carregar o lote.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RearingUiState())

    fun onEvent(event: RearingUiEvent) {
        when (event) {
            is RearingUiEvent.OnSaveCost -> save(event)
            is RearingUiEvent.OnSaveMovement -> saveMovement(event)
            RearingUiEvent.OnExportReport -> exportReport()
            RearingUiEvent.OnDeleteBatch -> viewModelScope.launch {
                deleteBatch(batchId)
                    .onSuccess { _uiEffect.send(RearingUiEffect.BatchDeleted) }
                    .onFailure { showError(it) }
            }
        }
    }

    private fun save(event: RearingUiEvent.OnSaveCost) {
        val batch = uiState.value.batch ?: return
        viewModelScope.launch {
            val item = event.item?.let { Result.success(it) } ?: createItem(
                CostItem(
                    name = event.name, sector = event.sector,
                    nature = event.nature, animalTypeId = batch.animalType.id
                )
            )
            item.mapCatching {
                val entry = CostEntry(
                    batchId = batchId, itemId = it.id, amountCents = event.amountCents,
                    occurredAt = event.occurredAt, quantity = event.quantity,
                    unit = event.unit, product = event.product
                )
                val old = event.editing
                if (old == null) registerCost(entry).getOrThrow()
                else editCost(old, entry.copy(durationMonths = old.durationMonths)).getOrThrow()
            }.onFailure { showError(it) }
        }
    }

    private fun saveMovement(event: RearingUiEvent.OnSaveMovement) {
        val batch = uiState.value.batch ?: return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            when (event.kind) {
                MovementKind.LOSS -> registerLoss(
                    Loss(batchId = batchId, quantity = event.quantity, reason = event.text, occurredAt = now),
                    batch.initialQuantity
                )
                MovementKind.ARRIVAL -> registerArrival(
                    Arrival("", batchId, event.quantity, event.weightGrams, event.amountCents, now)
                )
                MovementKind.INCOME -> registerIncome(
                    ExtraIncome("", batchId, event.text, event.amountCents, now)
                )
            }.onFailure { showError(it) }
        }
    }

    private fun exportReport() {
        val state = uiState.value
        val batch = state.batch ?: return
        viewModelScope.launch {
            withContext(Dispatchers.Default) { generateReport(batch, state.items, state.ledger) }
                .onSuccess {
                    val name = "Relatorio ${batch.name}.pdf".replace("/", "-")
                    _uiEffect.send(RearingUiEffect.SaveReport(name, it))
                }
                .onFailure { showError(it) }
        }
    }

    private suspend fun showError(error: Throwable) {
        _uiEffect.send(RearingUiEffect.ShowSnackbar(error.message ?: "Não foi possível salvar."))
    }
}