package io.avy.main.contract

enum class BatchStatus(val label: String) {
    ACTIVE("ATIVO"),
    FINISHED("FINALIZADO")
}

/** Dados de um lote prontos para o cartão. Valores em dinheiro em centavos. */
data class BatchUiModel(
    val id: String,
    val name: String,
    val typeCode: String,
    val typeName: String,
    val startDate: String,
    val currentDay: Int,
    val totalDays: Int,
    val aliveBirds: Int,
    val viabilityPercent: Int,
    val costsInCents: Long,
    val status: BatchStatus
) {
    val remainingDays: Int
        get() = (totalDays - currentDay).coerceAtLeast(0)

    val progress: Float
        get() = if (totalDays > 0) (currentDay.toFloat() / totalDays).coerceIn(0f, 1f) else 0f
}