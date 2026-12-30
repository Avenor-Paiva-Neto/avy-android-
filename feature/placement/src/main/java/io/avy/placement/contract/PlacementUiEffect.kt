package io.avy.placement.contract

import io.avy.domain.placement.entity.AnimalType

sealed interface PlacementUiEffect {
    data object BatchCreated : PlacementUiEffect
    data class AnimalCreated(val animal: AnimalType) : PlacementUiEffect
    data class ShowSnackbar(val message: String) : PlacementUiEffect
}
