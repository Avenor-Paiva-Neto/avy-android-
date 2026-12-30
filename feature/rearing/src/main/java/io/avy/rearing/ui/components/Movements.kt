package io.avy.rearing.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.avy.core.common.designsystem.components.AvyButton
import io.avy.core.common.format.Money
import io.avy.rearing.contract.MovementKind
import io.avy.rearing.contract.RearingUiEvent

@Composable
fun MovementCard(kind: MovementKind, total: String, onAdd: () -> Unit) {
    Surface(
        onClick = onAdd,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
    ) {
        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(kind.label, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("$total   +", fontSize = 13.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementSheet(
    kind: MovementKind,
    onDismiss: () -> Unit,
    onSave: (RearingUiEvent.OnSaveMovement) -> Unit
) {
    var quantity by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier.imePadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val wide = Modifier.fillMaxWidth()
            Text(kind.label, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            if (kind != MovementKind.INCOME) {
                OutlinedTextField(quantity, { quantity = it }, wide, label = { Text("QUANTIDADE") })
            }
            if (kind == MovementKind.ARRIVAL) {
                OutlinedTextField(weight, { weight = it }, wide, label = { Text("PESO MÉDIO (kg)") })
            }
            if (kind != MovementKind.LOSS) {
                OutlinedTextField(value, { value = it }, wide, label = { Text("VALOR (R$)") })
            }
            if (kind != MovementKind.ARRIVAL) {
                val label = if (kind == MovementKind.LOSS) "MOTIVO" else "DESCRIÇÃO"
                OutlinedTextField(text, { text = it }, wide, label = { Text(label) })
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            AvyButton(
                text = "SALVAR",
                modifier = wide,
                onClick = {
                    val count = quantity.trim().toIntOrNull() ?: 0
                    val cents = Money.parse(value) ?: 0
                    val grams = ((weight.replace(",", ".").toDoubleOrNull() ?: 0.0) * 1000).toInt()
                    error = when {
                        kind != MovementKind.INCOME && count <= 0 -> "Informe a quantidade."
                        kind != MovementKind.LOSS && cents <= 0 -> "Informe o valor."
                        else -> null
                    }
                    if (error == null) {
                        onSave(RearingUiEvent.OnSaveMovement(kind, count, grams, cents, text.trim()))
                    }
                }
            )
        }
    }
}