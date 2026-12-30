package io.avy.placement.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avy.placement.contract.PlacementUiEffect
import io.avy.placement.contract.PlacementUiEvent
import io.avy.placement.orchestrator.rememberPlacementOrchestrator
import io.avy.placement.ui.components.AnimalCarousel
import io.avy.placement.ui.components.AnimalField
import io.avy.placement.ui.components.PlacementField
import io.avy.placement.viewmodel.PlacementViewModel
import io.avy.core.common.designsystem.components.AvyButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacementScreen(viewModel: PlacementViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form = rememberPlacementOrchestrator()
    val snackbar = remember { SnackbarHostState() }
    var pickingDate by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                PlacementUiEffect.BatchCreated -> onBack()
                is PlacementUiEffect.AnimalCreated -> form.select(effect.animal)
                is PlacementUiEffect.ShowSnackbar -> snackbar.showSnackbar(effect.message)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                modifier = Modifier.width(72.dp).height(52.dp)
            ) { Text("‹", fontSize = 24.sp) }

            Column(Modifier.padding(horizontal = 24.dp)) {
                Text("NOVO LOTE", fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
                Text("DADOS INICIAIS DA CRIAÇÃO", fontSize = 13.sp)
            }

            AnimalField(form.animal?.name, form.isAnimalListOpen) {
                form.isAnimalListOpen = !form.isAnimalListOpen
            }
            if (form.isAnimalListOpen) {
                AnimalCarousel(state.animalTypes, form.animal, form::select) {
                    form.newAnimalName = ""
                }
            }

            val wide = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            form.newAnimalName?.let { typed ->
                Row(wide, verticalAlignment = Alignment.CenterVertically) {
                    PlacementField("NOME DO ANIMAL", typed, { form.newAnimalName = it }, Modifier.weight(1f), false)
                    TextButton(onClick = { viewModel.onEvent(PlacementUiEvent.OnCreateAnimal(typed)) }) {
                        Text("SALVAR")
                    }
                }
            }

            PlacementField("NOME DO LOTE", form.name, { form.name = it }, wide, false)
            Row(wide, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlacementField("QUANTIDADE", form.quantity, { form.quantity = it }, Modifier.weight(1f))
                PlacementField("PESO kg (opcional)", form.weightKg, { form.weightKg = it }, Modifier.weight(1f))
            }
            PlacementField("CUSTO DE AQUISIÇÃO (R$)", form.acquisition, { form.acquisition = it }, wide)
            Row(wide, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PlacementField("IDADE (opcional)", form.age, { form.age = it }, Modifier.weight(1f))
                FilterChip(!form.isAgeInMonths, { form.isAgeInMonths = false }, { Text("dias") })
                FilterChip(form.isAgeInMonths, { form.isAgeInMonths = true }, { Text("meses") })
            }
            PlacementField("PREPARAÇÃO DO LOTE (R$)", form.structure, { form.structure = it }, wide)
            PlacementField("ALIMENTAÇÃO INICIAL (R$)", form.feed, { form.feed = it }, wide)
            PlacementField("DIAS PREVISTOS ATÉ A VENDA", form.days, { form.days = it }, wide)
            PlacementField("PREÇO POR UNIDADE (opcional)", form.unitPrice, { form.unitPrice = it }, wide)

            val date = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
                .format(Date(form.startDate))
            TextButton(onClick = { pickingDate = true }, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Início: $date · toque para corrigir")
            }

            form.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = wide)
            }
            AvyButton(
                text = "CRIAR LOTE",
                onClick = { form.submit(viewModel::onEvent) },
                isLoading = state.isSaving,
                modifier = wide
            )
        }
    }

    if (pickingDate) {
        val picker = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    // O seletor devolve meia-noite UTC; 12 h mantém o mesmo dia no Brasil
                    picker.selectedDateMillis?.let { form.startDate = it + 43_200_000 }
                    pickingDate = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = picker) }
    }
}