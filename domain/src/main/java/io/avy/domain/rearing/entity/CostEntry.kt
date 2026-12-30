package io.avy.domain.rearing.entity

data class CostEntry(
    val id: String = "",
    val batchId: String,
    val itemId: String,
    val amountCents: Long,
    val occurredAt: Long,
    val createdAt: Long = 0,
    val quantity: Double? = null,
    val unit: String? = null,
    val product: String? = null,
    val durationMonths: Int? = null,
    /** Id do lançamento que este corrige. O antigo fica no histórico. */
    val replacesId: String? = null
)
