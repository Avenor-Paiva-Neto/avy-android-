package io.avy.gerp.navigation.graphs

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.avy.core.common.navigation.AvyRoute
import io.avy.outflow.ui.OutflowScreen
import io.avy.outflow.viewmodel.OutflowViewModel

fun NavGraphBuilder.registerOutflowGraph(onBack: () -> Unit) {
    composable<AvyRoute.OutflowRoute> {
        val viewModel: OutflowViewModel = hiltViewModel()
        OutflowScreen(viewModel = viewModel, onBack = onBack)
    }
}