package io.avy.rearing.orchestrator

import androidx.compose.runtime.*
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.CostNature
import io.avy.domain.rearing.entity.Sector
import io.avy.domain.rearing.entity.asTerm
import io.avy.rearing.contract.MovementKind
import io.avy.rearing.contract.RearingUiEvent
import io.avy.core.common.format.Money

/** Formulário do painel de custo. */
@Stable
class CostForm(
    val sector: Sector, val item: CostItem?, last: CostEntry?, val editing: CostEntry? = null
) {
    var name by mutableStateOf(item?.name.orEmpty())
    var nature by mutableStateOf(item?.nature ?: CostNature.VARIABLE)
    var value by mutableStateOf(
        last?.let { "%d,%02d".format(it.amountCents / 100, it.amountCents % 100) }.orEmpty()
    )
    var quantity by mutableStateOf(last?.quantity?.toString().orEmpty())
    var unit by mutableStateOf(last?.unit.orEmpty())
    var product by mutableStateOf(last?.product.orEmpty())
    var date by mutableStateOf(editing?.occurredAt ?: System.currentTimeMillis())
    var error by mutableStateOf<String?>(null)
}

@Stable
class RearingOrchestrator {
    var openSector by mutableStateOf<Sector?>(null)
        private set
    var form by mutableStateOf<CostForm?>(null)
        private set

    fun toggle(sector: Sector) {
        openSector = if (openSector == sector) null else sector
    }

    fun openForm(sector: Sector, item: CostItem? = null, last: CostEntry? = null) {
        form = CostForm(sector, item, last)
    }

    var movement by mutableStateOf<MovementKind?>(null)
    var isDeleteDialogOpen by mutableStateOf(false)

    fun edit(sector: Sector, item: CostItem, entry: CostEntry) {
        form = CostForm(sector, item, entry, entry)
    }

    fun closeForm() {
        form = null
    }

    fun submit(existing: List<CostItem>, onSendEvent: (RearingUiEvent) -> Unit) {
        val f = form ?: return
        val cents = Money.parse(f.value)
        val amount = f.quantity.trim().replace(",", ".")
        f.error = when {
            f.name.isBlank() -> "Informe o nome do custo."
            f.item == null && existing.any { it.name.asTerm() == f.name.asTerm() } ->
                "Esse custo já existe. Use a pílula dele."
            cents == null || cents <= 0 -> "Informe um valor válido."
            amount.isNotEmpty() && amount.toDoubleOrNull() == null -> "Confira a quantidade."
            else -> null
        }
        if (f.error != null || cents == null) return
        onSendEvent(
            RearingUiEvent.OnSaveCost(
                f.sector, f.item, f.name, f.nature, cents, amount.toDoubleOrNull(),
                f.unit.trim().ifEmpty { null }, f.product.trim().ifEmpty { null }, f.date, f.editing
            )
        )
        closeForm()
    }
}

@Composable
fun rememberRearingOrchestrator(): RearingOrchestrator = remember { RearingOrchestrator() }