package io.avy.domain.rearing.entity

data class Loss(
    val id: String = "", val batchId: String, val quantity: Int,
    val reason: String, val occurredAt: Long
)

data class Arrival(
    val id: String = "", val batchId: String, val quantity: Int,
    val weightGrams: Int, val amountCents: Long, val occurredAt: Long
)

data class ExtraIncome(
    val id: String = "", val batchId: String, val description: String,
    val amountCents: Long, val occurredAt: Long
)
