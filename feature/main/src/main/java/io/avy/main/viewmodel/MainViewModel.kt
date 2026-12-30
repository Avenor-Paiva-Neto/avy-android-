package io.avy.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.domain.auth.entity.AuthStatus
import io.avy.domain.auth.usecase.ObserveAuthStatusUseCase
import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.usecase.ObserveBatchesUseCase
import io.avy.domain.rearing.entity.BatchTotals
import io.avy.domain.rearing.usecase.ObserveBatchTotalsUseCase
import io.avy.main.contract.BatchFilter
import io.avy.main.contract.BatchStatus
import io.avy.main.contract.BatchUiModel
import io.avy.main.contract.MainUiEffect
import io.avy.main.contract.MainUiEvent
import io.avy.main.contract.MainUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

/** Filtra os lotes, monta o resumo e publica o estado da tela principal. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
    private val observeBatches: ObserveBatchesUseCase,
    private val observeTotals: ObserveBatchTotalsUseCase
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(BatchFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val reload = MutableStateFlow(0)

    val uiState: StateFlow<MainUiState> = reload
        .flatMapLatest {
            combine(
                observeAuthStatusUseCase(),
                observeCards(),
                selectedFilter,
                searchQuery
            ) { status, cards, filter, query -> buildContent(status, cards, filter, query) }
                .catch<MainUiState> {
                    emit(MainUiState.Error("Não foi possível carregar os lotes."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    private val _uiEffect = Channel<MainUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onEvent(event: MainUiEvent) {
        when (event) {
            is MainUiEvent.OnFilterSelected -> selectedFilter.value = event.filter
            is MainUiEvent.OnSearchChanged -> searchQuery.value = event.query
            is MainUiEvent.OnBatchClick -> showComingSoon("Detalhes do lote em breve.")
            MainUiEvent.OnAddClick -> showComingSoon("Cadastro de lote em breve.")
            MainUiEvent.OnNotificationsClick -> showComingSoon("Notificações em breve.")
            MainUiEvent.OnRetry -> reload.update { it + 1 }
        }
    }

    /** Junta cada lote com os totais dos seus lançamentos. */
    private fun observeCards() = observeBatches().flatMapLatest { batches ->
        if (batches.isEmpty()) {
            flowOf(emptyList<BatchUiModel>())
        } else {
            combine(
                batches.sortedByDescending { it.startDate }.map { batch ->
                    observeTotals(batch.id, batch.initialQuantity).map { batch.toUi(it) }
                }
            ) { it.toList() }
        }
    }

    private fun Batch.toUi(totals: BatchTotals) = BatchUiModel(
        id = id,
        name = name,
        typeCode = animalType.name.take(2).uppercase(),
        typeName = animalType.name,
        startDate = SimpleDateFormat("dd/MM", Locale.forLanguageTag("pt-BR")).format(Date(startDate)),
        currentDay = (localDay(System.currentTimeMillis()) - localDay(startDate) + 1)
            .toInt().coerceAtLeast(0),
        totalDays = expectedDays,
        aliveBirds = totals.alive,
        viabilityPercent = totals.viabilityPercent,
        costsInCents = totals.costCents,
        status = BatchStatus.valueOf(status.name)
    )

    private fun localDay(millis: Long): Long =
        (millis + TimeZone.getDefault().getOffset(millis)) / 86_400_000

    private fun showComingSoon(message: String) {
        viewModelScope.launch { _uiEffect.send(MainUiEffect.ShowSnackbar(message)) }
    }

    private fun buildContent(
        status: AuthStatus,
        all: List<BatchUiModel>,
        filter: BatchFilter,
        query: String
    ): MainUiState {
        val active = all.filter { it.status == BatchStatus.ACTIVE }
        val term = query.trim()

        return MainUiState.Content(
            userInitials = initialsOf(status),
            activeCount = active.size,
            daysToEnd = active.minOfOrNull { it.remainingDays },
            filterCounts = BatchFilter.entries.associateWith { option ->
                all.count { it.matches(option) }
            },
            selectedFilter = filter,
            batches = all.filter {
                it.matches(filter) && it.name.contains(term, ignoreCase = true)
            }
        )
    }

    private fun BatchUiModel.matches(filter: BatchFilter): Boolean = when (filter) {
        BatchFilter.ALL -> true
        BatchFilter.ACTIVE -> status == BatchStatus.ACTIVE
        BatchFilter.FINISHED -> status == BatchStatus.FINISHED
    }

    private fun initialsOf(status: AuthStatus): String {
        val email = (status as? AuthStatus.Authenticated)?.user?.email.orEmpty()
        return email.take(2).uppercase()
    }
}
