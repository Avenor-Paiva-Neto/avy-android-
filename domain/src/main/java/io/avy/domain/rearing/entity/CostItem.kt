package io.avy.domain.rearing.entity

/** A "pílula": um custo que o produtor criou. */
data class CostItem(
    val id: String = "",
    val name: String,
    val sector: Sector,
    val nature: CostNature,
    val animalTypeId: String
)
