package io.avy.gerp.navigation.graphs

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.avy.auth.contract.SessionUiEffect
import io.avy.auth.contract.SessionUiEvent
import io.avy.auth.viewmodel.SessionViewModel
import io.avy.core.common.navigation.AvyRoute
import io.avy.main.ui.MainScreen
import io.avy.main.viewmodel.MainViewModel

/**
 * Grafo do painel principal. É aqui que a app liga a feature:main ao logout
 * da feature:auth, sem uma feature depender da outra.
 */
fun NavGraphBuilder.registerMainGraph(
    onNavigateToAuth: () -> Unit,
    onNewBatch: () -> Unit,
    onOpenBatch: (String) -> Unit
) {
    composable<AvyRoute.MainRoute> {
        val mainViewModel: MainViewModel = hiltViewModel()
        val sessionViewModel: SessionViewModel = hiltViewModel()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(sessionViewModel) {
            sessionViewModel.uiEffect.collect { effect ->
                when (effect) {
                    SessionUiEffect.NavigateToAuth -> onNavigateToAuth()
                    is SessionUiEffect.ShowSnackbar ->
                        snackbarHostState.showSnackbar(effect.message)
                }
            }
        }

        MainScreen(
            viewModel = mainViewModel,
            onNewBatch = onNewBatch,
            onOpenBatch = onOpenBatch,
            onLogout = { sessionViewModel.onEvent(SessionUiEvent.OnLogout) },
            snackbarHostState = snackbarHostState
        )
    }
}
