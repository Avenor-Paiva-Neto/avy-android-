package io.avy.rearing.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import io.avy.domain.rearing.entity.CostNature
import io.avy.rearing.orchestrator.CostForm
import io.avy.core.common.designsystem.components.AvyButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun Field(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label, maxLines = 1) },
        singleLine = true, shape = CircleShape, modifier = modifier
    )
}

/** Painel para lançar um custo novo ou repetir um existente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CostSheet(form: CostForm, onDismiss: () -> Unit, onSave: () -> Unit) {
    var pickingDate by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).imePadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val wide = Modifier.fillMaxWidth()
            val title = form.item?.name ?: "NOVO CUSTO"
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text(form.sector.label)

            if (form.item == null) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CostNature.entries.filter { it != CostNature.INVESTMENT }.forEach {
                        FilterChip(
                            selected = form.nature == it,
                            onClick = { form.nature = it },
                            label = { Text(it.label) }
                        )
                    }
                }
                Field("NOME DO CUSTO", form.name, wide) { form.name = it }
            }
            Field("VALOR (R$)", form.value, wide) { form.value = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field("QTD.", form.quantity, Modifier.weight(1f)) { form.quantity = it }
                Field("UNIDADE", form.unit, Modifier.weight(1f)) { form.unit = it }
            }
            Field("PRODUTO (opcional)", form.product, wide) { form.product = it }

            val date = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
                .format(Date(form.date))
            TextButton(onClick = { pickingDate = true }) { Text("Data: $date · toque para corrigir") }
            form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            AvyButton(text = "SALVAR", onClick = onSave, modifier = wide)
        }
    }

    if (pickingDate) {
        val picker = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { form.date = it + 43_200_000 }
                    pickingDate = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = picker) }
    }
}