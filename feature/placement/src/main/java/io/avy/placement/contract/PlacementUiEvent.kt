package io.avy.placement.contract

import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.InitialCost

sealed interface PlacementUiEvent {
    data class OnCreateAnimal(val name: String) : PlacementUiEvent
    data class OnSubmit(val batch: Batch, val costs: List<InitialCost>) : PlacementUiEvent
}
