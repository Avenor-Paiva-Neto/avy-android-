package io.avy.outflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avy.core.common.designsystem.components.AvyButton
import io.avy.core.common.format.Money
import io.avy.outflow.contract.OutflowUiEffect
import io.avy.outflow.contract.OutflowUiEvent
import io.avy.outflow.orchestrator.rememberOutflowOrchestrator
import io.avy.outflow.viewmodel.OutflowViewModel

@Composable
private fun Line(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = if (strong) 20.sp else 15.sp)
        Text(value, fontSize = if (strong) 20.sp else 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun OutflowScreen(viewModel: OutflowViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form = rememberOutflowOrchestrator()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is OutflowUiEffect.ShowSnackbar -> snackbar.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                modifier = Modifier.width(72.dp).height(52.dp)
            ) { Text("‹", fontSize = 24.sp) }

            val batch = state.batch ?: return@Column
            val totals = state.totals ?: return@Column
            val wide = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            val sale = batch.sale

            Text(
                if (sale == null) "FINALIZAR ${batch.name}" else "RESULTADO ${batch.name}",
                fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, modifier = wide
            )

            if (sale == null) {
                val suggested = totals.alive * batch.expectedPriceCentsPerUnit
                val quantity = form.quantity ?: totals.alive.toString()
                val total = form.total
                    ?: if (suggested > 0) "%d,%02d".format(suggested / 100, suggested % 100) else ""

                OutlinedTextField(quantity, { form.quantity = it }, wide, label = { Text("QUANTIDADE VENDIDA") })
                OutlinedTextField(total, { form.total = it }, wide, label = { Text("VALOR TOTAL DA VENDA (R$)") })
                Line("Custo até agora", Money.format(totals.costCents), false)
                form.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = wide) }
                AvyButton(text = "FINALIZAR LOTE", onClick = { form.submit(quantity, total) }, modifier = wide)
            } else {
                val result = sale.amountCents + totals.incomeCents - totals.costCents
                Column(wide, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Line("Animais vendidos", sale.quantity.toString())
                    Line("Venda", Money.format(sale.amountCents))
                    Line("Entradas irregulares", Money.format(totals.incomeCents))
                    Line("Custo total", Money.format(totals.costCents))
                    HorizontalDivider()
                    Line(if (result >= 0) "Lucro" else "Prejuízo", Money.format(result), true)
                }
            }
        }
    }

    form.confirm?.let { (quantity, cents) ->
        AlertDialog(
            onDismissRequest = { form.confirm = null },
            title = { Text("Finalizar lote?") },
            text = { Text("$quantity animais por ${Money.format(cents)}. Não dá para desfazer.") },
            confirmButton = {
                TextButton(onClick = {
                    form.confirm = null
                    viewModel.onEvent(OutflowUiEvent.OnFinish(quantity, cents))
                }) { Text("FINALIZAR") }
            },
            dismissButton = { TextButton(onClick = { form.confirm = null }) { Text("CANCELAR") } }
        )
    }
}