package io.avy.main.viewmodel

import io.avy.main.contract.BatchStatus
import io.avy.main.contract.BatchUiModel

/** TEMPORÁRIO: será substituído por um caso de uso do domain. */
internal object MainSampleData {

    val batches = listOf(
        batch("03", 36, 4150, 96, 819_600),
        batch("33", 36, 3100, 92, 539_600),
        batch("41", 141, 2800, 94, 1_245_000),
        batch("12", 150, 3900, 95, 1_890_000, BatchStatus.FINISHED),
        batch("18", 150, 2500, 91, 1_120_000, BatchStatus.FINISHED),
        batch("27", 150, 3300, 93, 1_475_000, BatchStatus.FINISHED)
    )

    private fun batch(
        number: String,
        currentDay: Int,
        alive: Int,
        viability: Int,
        costsInCents: Long,
        status: BatchStatus = BatchStatus.ACTIVE
    ) = BatchUiModel(
        id = number,
        name = "LOTE $number",
        typeCode = "FR",
        typeName = "Frango",
        startDate = "29/09",
        currentDay = currentDay,
        totalDays = 150,
        aliveBirds = alive,
        viabilityPercent = viability,
        costsInCents = costsInCents,
        status = status
    )
}