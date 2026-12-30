package io.avy.placement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.domain.placement.usecase.CreateAnimalTypeUseCase
import io.avy.domain.placement.usecase.CreateBatchUseCase
import io.avy.domain.placement.usecase.ObserveAnimalTypesUseCase
import io.avy.placement.contract.PlacementUiEffect
import io.avy.placement.contract.PlacementUiEvent
import io.avy.placement.contract.PlacementUiState
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PlacementViewModel @Inject constructor(
    private val createBatch: CreateBatchUseCase,
    private val createAnimalType: CreateAnimalTypeUseCase,
    observeAnimalTypes: ObserveAnimalTypesUseCase
) : ViewModel() {

    private val saving = MutableStateFlow(false)

    val uiState = combine(
        observeAnimalTypes().catch { emit(emptyList()) }, saving
    ) { types, isSaving -> PlacementUiState(types, isSaving) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlacementUiState())

    private val _uiEffect = Channel<PlacementUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onEvent(event: PlacementUiEvent) {
        viewModelScope.launch {
            when (event) {
                is PlacementUiEvent.OnCreateAnimal -> createAnimalType(event.name)
                    .onSuccess { _uiEffect.send(PlacementUiEffect.AnimalCreated(it)) }
                    .onFailure { showError(it) }

                is PlacementUiEvent.OnSubmit -> {
                    if (saving.value) return@launch
                    saving.value = true
                    createBatch(event.batch, event.costs)
                        .onSuccess { _uiEffect.send(PlacementUiEffect.BatchCreated) }
                        .onFailure {
                            saving.value = false
                            showError(it)
                        }
                }
            }
        }
    }

    private suspend fun showError(error: Throwable) {
        _uiEffect.send(PlacementUiEffect.ShowSnackbar(error.message ?: "Não foi possível salvar."))
    }
}
