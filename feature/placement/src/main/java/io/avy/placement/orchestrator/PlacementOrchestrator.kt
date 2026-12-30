package io.avy.placement.orchestrator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.avy.domain.placement.entity.AnimalType
import io.avy.domain.placement.entity.Batch
import io.avy.domain.placement.entity.InitialCost
import io.avy.domain.rearing.entity.CostNature
import io.avy.domain.rearing.entity.Sector
import io.avy.placement.contract.PlacementUiEvent
import java.math.BigDecimal
import java.math.RoundingMode

/** Guarda o que está sendo digitado e monta o lote para envio. */
@Stable
class PlacementOrchestrator {
    var name by mutableStateOf("")
    var quantity by mutableStateOf("")
    var weightKg by mutableStateOf("")
    var acquisition by mutableStateOf("")
    var structure by mutableStateOf("")
    var age by mutableStateOf("")
    var unitPrice by mutableStateOf("")
    var isAgeInMonths by mutableStateOf(false)
    var feed by mutableStateOf("")
    var days by mutableStateOf("")
    var startDate by mutableStateOf(System.currentTimeMillis())
    var animal by mutableStateOf<AnimalType?>(null)
    var isAnimalListOpen by mutableStateOf(false)
    var newAnimalName by mutableStateOf<String?>(null)
    var error by mutableStateOf<String?>(null)
        private set

    fun select(type: AnimalType) {
        animal = type
        isAnimalListOpen = false
        newAnimalName = null
    }

    fun submit(onSendEvent: (PlacementUiEvent) -> Unit) {
        val selected = animal
        val count = quantity.trim().toIntOrNull()
        val expected = days.trim().toIntOrNull()
        val grams = weightKg.trim().replace(",", ".").toBigDecimalOrNull()
        val money = listOf(acquisition, structure, feed, unitPrice).map(::cents)
        error = when {
            selected == null -> "Escolha o animal."
            name.isBlank() -> "Informe o nome do lote."
            count == null || count <= 0 -> "Informe a quantidade."
            weightKg.isNotBlank() && grams == null -> "Confira o peso."
            expected == null || expected <= 0 -> "Informe os dias até a venda."
            age.isNotBlank() && age.trim().toIntOrNull() == null -> "Confira a idade."
            money.any { it == null } -> "Confira os valores em reais."
            else -> null
        }
        if (error != null || selected == null || count == null || expected == null) return

        val (buy, build, food, price) = money.map { it ?: 0L }
        val batch = Batch(
            name = name, animalType = selected, initialQuantity = count,
            initialWeightGrams = grams?.movePointRight(3)?.toInt() ?: 0,
            startDate = startDate, expectedDays = expected,
            initialAgeDays = (age.trim().toIntOrNull() ?: 0) * if (isAgeInMonths) 30 else 1,
            expectedPriceCentsPerUnit = price
        )
        val costs = listOf(
            InitialCost("Aquisição", Sector.OTHER, CostNature.VARIABLE, buy),
            InitialCost("Preparação do lote", Sector.STRUCTURE, CostNature.VARIABLE, build),
            InitialCost("Alimentação inicial", Sector.FEED, CostNature.VARIABLE, food)
        )
        onSendEvent(PlacementUiEvent.OnSubmit(batch, costs))
    }

    /** "12.000,50" vira 1200050. Vazio vale zero; texto inválido devolve null. */
    private fun cents(text: String): Long? {
        var t = text.replace("R$", "").trim()
        if (t.isEmpty()) return 0
        t = when {
            "," in t -> t.replace(".", "").replace(",", ".")
            t.matches(Regex("[1-9]\\d{0,2}(\\.\\d{3})+")) -> t.replace(".", "")
            else -> t
        }
        return t.toBigDecimalOrNull()?.takeIf { it >= BigDecimal.ZERO }
            ?.movePointRight(2)?.setScale(0, RoundingMode.HALF_UP)?.toLong()
    }
}

@Composable
fun rememberPlacementOrchestrator(): PlacementOrchestrator =
    rememberSaveable(saver = FormSaver) { PlacementOrchestrator() }

/** Mantém o que foi digitado quando o celular é girado. */
private val FormSaver: Saver<PlacementOrchestrator, Any> = listSaver(
    save = {
        listOf(
            it.name, it.quantity, it.weightKg, it.acquisition, it.structure,
            it.age, it.feed, it.days, it.isAgeInMonths.toString(), it.startDate.toString(),
            it.animal?.id.orEmpty(), it.animal?.name.orEmpty(), it.unitPrice
        )
    },
    restore = { saved ->
        PlacementOrchestrator().apply {
            name = saved[0]
            quantity = saved[1]
            weightKg = saved[2]
            acquisition = saved[3]
            structure = saved[4]
            age = saved[5]
            feed = saved[6]
            days = saved[7]
            isAgeInMonths = saved[8].toBoolean()
            startDate = saved[9].toLong()
            unitPrice = saved[12]
            if (saved[10].isNotEmpty()) animal = AnimalType(saved[10], saved[11])
        }
    }
)