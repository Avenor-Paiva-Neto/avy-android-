package io.avy.domain.yield.usecase

import io.avy.domain.placement.entity.Batch
import io.avy.domain.rearing.entity.BatchLedger
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.Sector
import io.avy.domain.yield.entity.BatchReport
import io.avy.domain.yield.entity.ReportRow
import io.avy.domain.yield.entity.ReportSection
import io.avy.domain.yield.port.PdfGeneratorPort
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GenerateBatchReportUseCase(private val generator: PdfGeneratorPort) {

    private val brazil = Locale.forLanguageTag("pt-BR")

    operator fun invoke(batch: Batch, items: List<CostItem>, ledger: BatchLedger): Result<ByteArray> =
        runCatching { generator.generate(build(batch, items, ledger)) }

    private fun money(cents: Long) =
        NumberFormat.getCurrencyInstance(brazil).format(cents / 100.0)

    private fun date(millis: Long) = SimpleDateFormat("dd/MM/yyyy", brazil).format(Date(millis))

    private fun build(batch: Batch, items: List<CostItem>, ledger: BatchLedger): BatchReport {
        val totals = ledger.totals(batch.initialQuantity)
        val byId = items.associateBy { it.id }
        val sections = mutableListOf(
            ReportSection(
                "Dados do lote",
                listOf(
                    ReportRow("Animal", batch.animalType.name),
                    ReportRow("Início", date(batch.startDate)),
                    ReportRow("Quantidade inicial", batch.initialQuantity.toString()),
                    ReportRow("Vivos", totals.alive.toString()),
                    ReportRow("Viabilidade", "${totals.viabilityPercent}%")
                )
            )
        )
        Sector.entries.forEach { sector ->
            val entries = ledger.activeEntries
                .filter { (byId[it.itemId]?.sector ?: Sector.OTHER) == sector }
                .sortedBy { it.occurredAt }
            if (entries.isNotEmpty()) {
                sections += ReportSection(
                    "${sector.label}: ${money(entries.sumOf { it.amountCents })}",
                    entries.map {
                        val name = byId[it.itemId]?.name ?: "Custo"
                        val text = listOfNotNull(date(it.occurredAt), name, it.product).joinToString("  ")
                        ReportRow(text, money(it.amountCents))
                    }
                )
            }
        }
        if (ledger.arrivals.isNotEmpty()) {
            sections += ReportSection("Entradas de animais", ledger.arrivals.map {
                ReportRow("${date(it.occurredAt)}  ${it.quantity} animais", money(it.amountCents))
            })
        }
        if (ledger.losses.isNotEmpty()) {
            sections += ReportSection("Perdas", ledger.losses.map {
                ReportRow("${date(it.occurredAt)}  ${it.reason}", it.quantity.toString())
            })
        }
        if (ledger.incomes.isNotEmpty()) {
            sections += ReportSection("Entradas irregulares", ledger.incomes.map {
                ReportRow("${date(it.occurredAt)}  ${it.description}", money(it.amountCents))
            })
        }
        val summary = mutableListOf(ReportRow("Custo total", money(totals.costCents)))
        batch.sale?.let {
            val result = it.amountCents + totals.incomeCents - totals.costCents
            summary += ReportRow("Venda (${it.quantity} animais)", money(it.amountCents))
            summary += ReportRow("Entradas irregulares", money(totals.incomeCents))
            summary += ReportRow(if (result >= 0) "Lucro" else "Prejuízo", money(result))
        }
        sections += ReportSection("Resumo", summary)
        val status = if (batch.sale == null) "Lote em andamento (parcial)" else "Lote finalizado"
        return BatchReport(batch.name, "$status · emitido em ${date(System.currentTimeMillis())}", sections)
    }
}