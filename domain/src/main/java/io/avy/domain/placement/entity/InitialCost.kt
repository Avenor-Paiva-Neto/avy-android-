package io.avy.domain.placement.entity

import io.avy.domain.rearing.entity.CostNature
import io.avy.domain.rearing.entity.Sector

/** Custo informado na criação; é gravado como um lançamento comum. */
data class InitialCost(
    val name: String,
    val sector: Sector,
    val nature: CostNature,
    val amountCents: Long,
    val durationMonths: Int? = null
)
