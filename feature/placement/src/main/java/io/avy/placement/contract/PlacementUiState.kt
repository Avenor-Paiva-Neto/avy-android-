package io.avy.placement.contract

import io.avy.domain.placement.entity.AnimalType

data class PlacementUiState(
    val animalTypes: List<AnimalType> = emptyList(),
    val isSaving: Boolean = false
)
