package io.avy.rearing.ui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avy.domain.rearing.entity.Sector
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import io.avy.rearing.contract.MovementKind
import io.avy.rearing.contract.RearingUiEvent
import io.avy.rearing.ui.components.MovementCard
import io.avy.rearing.ui.components.MovementSheet
import io.avy.rearing.contract.RearingUiEffect
import io.avy.rearing.orchestrator.rememberRearingOrchestrator
import io.avy.rearing.ui.components.CostSheet
import io.avy.rearing.ui.components.SectorCard
import io.avy.rearing.viewmodel.RearingViewModel
import io.avy.core.common.format.Money

@Composable
fun RearingScreen(viewModel: RearingViewModel, onBack: () -> Unit, onFinish: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orchestrator = rememberRearingOrchestrator()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pdf by remember { mutableStateOf<ByteArray?>(null) }
    // O Android deixa o produtor escolher onde salvar, sem pedir permissão
    val saver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bytes = pdf
        if (uri != null && bytes != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
        }
        pdf = null
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                RearingUiEffect.BatchDeleted -> onBack()
                is RearingUiEffect.SaveReport -> {
                    pdf = effect.bytes
                    saver.launch(effect.fileName)
                }
                is RearingUiEffect.ShowSnackbar -> snackbar.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val batch = state.batch
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                    modifier = Modifier.width(72.dp).height(52.dp)
                ) { Text("‹", fontSize = 24.sp) }
            }
            if (batch != null) {
                item {
                    Column(Modifier.padding(horizontal = 24.dp)) {
                        Text(batch.name, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
                        val total = Money.format(state.ledger.totals(batch.initialQuantity).costCents)
                        Text("${batch.animalType.name.uppercase()} · CUSTO TOTAL $total", fontSize = 13.sp)
                        Text("${state.ledger.totals(batch.initialQuantity).alive} VIVOS", fontSize = 13.sp)
                        if (batch.expectedPriceCentsPerUnit > 0) {
                            val alive = state.ledger.totals(batch.initialQuantity).alive
                            val sale = Money.format(alive * batch.expectedPriceCentsPerUnit)
                            Text("VENDA PREVISTA $sale", fontSize = 13.sp)
                        }
                        if (batch.initialAgeDays > 0) {
                            val days = (System.currentTimeMillis() - batch.startDate) / 86_400_000
                            Text("IDADE ${batch.initialAgeDays + days.coerceAtLeast(0)} DIAS", fontSize = 13.sp)
                        }
                    }
                }
                items(Sector.entries) { sector ->
                    val items = state.items.filter { it.sector == sector }
                    val ids = items.map { it.id }.toSet()
                    val entries = state.ledger.activeEntries.filter { it.itemId in ids }
                    SectorCard(
                        sector = sector,
                        isOpen = orchestrator.openSector == sector,
                        items = items,
                        entries = entries,
                        onToggle = { orchestrator.toggle(sector) },
                        onRepeat = { item ->
                            val last = entries.filter { it.itemId == item.id }.maxByOrNull { it.occurredAt }
                            orchestrator.openForm(sector, item, last)
                        },
                        onNew = { orchestrator.openForm(sector) },
                        onEdit = { entry ->
                            items.firstOrNull { it.id == entry.itemId }
                                ?.let { orchestrator.edit(sector, it, entry) }
                        }
                    )
                }
                items(MovementKind.entries) { kind ->
                    val total = when (kind) {
                        MovementKind.LOSS -> "${state.ledger.losses.sumOf { it.quantity }}"
                        MovementKind.ARRIVAL -> "${state.ledger.arrivals.sumOf { it.quantity }}"
                        MovementKind.INCOME -> Money.format(state.ledger.incomes.sumOf { it.amountCents })
                    }
                    MovementCard(kind, total) { orchestrator.movement = kind }
                }
                item {
                    OutlinedButton(
                        onClick = onFinish,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp)
                    ) { Text(if (batch.sale == null) "VENDER OU ENCERRAR" else "VER RESULTADO") }
                }
                item {
                    OutlinedButton(
                        onClick = { viewModel.onEvent(RearingUiEvent.OnExportReport) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp)
                    ) { Text("BAIXAR RELATÓRIO") }
                }
                item {
                    TextButton(
                        onClick = { orchestrator.isDeleteDialogOpen = true },
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) { Text("Apagar lote", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    orchestrator.movement?.let { kind ->
        MovementSheet(
            kind = kind,
            onDismiss = { orchestrator.movement = null },
            onSave = {
                viewModel.onEvent(it)
                orchestrator.movement = null
            }
        )
    }

    if (orchestrator.isDeleteDialogOpen) {
        AlertDialog(
            onDismissRequest = { orchestrator.isDeleteDialogOpen = false },
            title = { Text("Apagar ${state.batch?.name.orEmpty()}?") },
            text = { Text("O lote e todos os lançamentos serão apagados. Não dá para desfazer.") },
            confirmButton = {
                TextButton(onClick = {
                    orchestrator.isDeleteDialogOpen = false
                    viewModel.onEvent(RearingUiEvent.OnDeleteBatch)
                }) { Text("APAGAR", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { orchestrator.isDeleteDialogOpen = false }) { Text("CANCELAR") }
            }
        )
    }

    orchestrator.form?.let { form ->
        CostSheet(
            form = form,
            onDismiss = orchestrator::closeForm,
            onSave = { orchestrator.submit(state.items, viewModel::onEvent) }
        )
    }
}