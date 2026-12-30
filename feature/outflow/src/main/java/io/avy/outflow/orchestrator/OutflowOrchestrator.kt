package io.avy.outflow.orchestrator

import androidx.compose.runtime.*
import io.avy.core.common.format.Money

/** O que está sendo digitado. Nulo significa "usar o valor sugerido". */
@Stable
class OutflowOrchestrator {
    var quantity by mutableStateOf<String?>(null)
    var total by mutableStateOf<String?>(null)
    var error by mutableStateOf<String?>(null)
        private set
    var confirm by mutableStateOf<Pair<Int, Long>?>(null)

    fun submit(quantityText: String, totalText: String) {
        val count = quantityText.trim().toIntOrNull()
        val cents = Money.parse(totalText)
        error = when {
            count == null || count < 0 -> "Informe a quantidade vendida."
            cents == null || cents < 0 -> "Informe o valor total."
            else -> null
        }
        if (count != null && cents != null && error == null) confirm = count to cents
    }
}

@Composable
fun rememberOutflowOrchestrator(): OutflowOrchestrator = remember { OutflowOrchestrator() }