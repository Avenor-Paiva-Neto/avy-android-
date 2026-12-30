package io.avy.domain.rearing.entity

/** Tudo o que foi lançado em um lote. */
data class BatchLedger(
    val entries: List<CostEntry> = emptyList(),
    val losses: List<Loss> = emptyList(),
    val arrivals: List<Arrival> = emptyList(),
    val incomes: List<ExtraIncome> = emptyList()
) {
    /** Lançamentos válidos, sem os que foram corrigidos. */
    val activeEntries: List<CostEntry>
        get() {
            val replaced = entries.mapNotNull { it.replacesId }.toSet()
            return entries.filterNot { it.id in replaced }
        }

    fun totals(initialQuantity: Int): BatchTotals {
        val received = initialQuantity + arrivals.sumOf { it.quantity }
        val lost = losses.sumOf { it.quantity }
        return BatchTotals(
            alive = received - lost,
            viabilityPercent = if (received > 0) (received - lost) * 100 / received else 0,
            costCents = activeEntries.sumOf { it.amountCents } + arrivals.sumOf { it.amountCents },
            incomeCents = incomes.sumOf { it.amountCents }
        )
    }
}

data class BatchTotals(
    val alive: Int,
    val viabilityPercent: Int,
    val costCents: Long,
    val incomeCents: Long
)
