package io.avy.gerp.navigation.graphs

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.avy.core.common.navigation.AvyRoute
import io.avy.placement.ui.PlacementScreen
import io.avy.placement.viewmodel.PlacementViewModel

fun NavGraphBuilder.registerPlacementGraph(onBack: () -> Unit) {
    composable<AvyRoute.PlacementRoute> {
        val viewModel: PlacementViewModel = hiltViewModel()
        PlacementScreen(viewModel = viewModel, onBack = onBack)
    }
}
