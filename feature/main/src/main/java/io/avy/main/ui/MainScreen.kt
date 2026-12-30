package io.avy.main.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avy.main.contract.MainUiEffect
import io.avy.main.contract.MainUiEvent
import io.avy.main.contract.MainUiState
import io.avy.main.orchestrator.MainOrchestrator
import io.avy.main.orchestrator.rememberMainOrchestrator
import io.avy.main.ui.components.AccountBottomSheet
import io.avy.main.ui.components.BatchCard
import io.avy.main.ui.components.FilterCarousel
import io.avy.main.ui.components.MainEmptyState
import io.avy.main.ui.components.MainTopBar
import io.avy.main.ui.components.QuickActions
import io.avy.main.ui.components.SectionTitle
import io.avy.main.viewmodel.MainViewModel

/** Tela principal: só empilha os blocos e reage a estados e efeitos. */
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onLogout: () -> Unit,
    onNewBatch: () -> Unit,
    onOpenBatch: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val orchestrator = rememberMainOrchestrator()

    LaunchedEffect(viewModel) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is MainUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                MainUiState.Loading ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                is MainUiState.Error -> Box(modifier = Modifier.align(Alignment.Center)) {
                    MainEmptyState(
                        message = state.message,
                        actionLabel = "TENTAR NOVAMENTE",
                        onAction = { viewModel.onEvent(MainUiEvent.OnRetry) }
                    )
                }

                is MainUiState.Content -> {
                    MainContent(state, orchestrator) { event ->
                        when (event) {
                            MainUiEvent.OnAddClick -> onNewBatch()
                            is MainUiEvent.OnBatchClick -> onOpenBatch(event.batchId)
                            else -> viewModel.onEvent(event)
                        }
                    }

                    if (orchestrator.isAccountSheetOpen) {
                        AccountBottomSheet(
                            initials = state.userInitials,
                            onDismiss = { orchestrator.setAccountSheetVisibility(false) },
                            onLogout = {
                                orchestrator.setAccountSheetVisibility(false)
                                onLogout()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainContent(
    state: MainUiState.Content,
    orchestrator: MainOrchestrator,
    onEvent: (MainUiEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MainTopBar(
                initials = state.userInitials,
                isSearchOpen = orchestrator.isSearchOpen,
                searchText = orchestrator.searchText,
                onAvatarClick = { orchestrator.setAccountSheetVisibility(true) },
                onSearchToggle = { orchestrator.toggleSearch(onEvent) },
                onSearchChange = { orchestrator.onSearchChanged(it, onEvent) }
            )
        }
        item {
            Box(modifier = Modifier.padding(top = 16.dp)) {
                QuickActions(
                    onAddClick = { onEvent(MainUiEvent.OnAddClick) },
                    onNotificationsClick = { onEvent(MainUiEvent.OnNotificationsClick) }
                )
            }
        }
        item {
            SectionTitle(
                title = "FILTROS",
                subtitle = "FILTRE POR DADOS",
                modifier = Modifier.padding(start = 24.dp, top = 16.dp)
            )
        }
        item {
            FilterCarousel(
                counts = state.filterCounts,
                selected = state.selectedFilter,
                onSelect = { onEvent(MainUiEvent.OnFilterSelected(it)) }
            )
        }
        item {
            SectionTitle(
                title = "PROCESSOS",
                subtitle = "PROCESSOS PESQUISADOS",
                modifier = Modifier.padding(start = 24.dp, top = 16.dp)
            )
        }

        if (state.batches.isEmpty()) {
            item { MainEmptyState(message = "Nenhum lote encontrado.") }
        } else {
            items(state.batches, key = { it.id }) { batch ->
                BatchCard(
                    batch = batch,
                    expanded = orchestrator.expandedBatchId == batch.id,
                    onToggle = { orchestrator.toggleBatch(batch.id) },
                    onClick = { onEvent(MainUiEvent.OnBatchClick(batch.id)) }
                )
            }
        }
    }
}
