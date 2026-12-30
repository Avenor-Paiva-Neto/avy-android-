package io.avy.gerp.navigation.graphs

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.avy.core.common.navigation.AvyRoute
import io.avy.rearing.ui.RearingScreen
import io.avy.rearing.viewmodel.RearingViewModel

fun NavGraphBuilder.registerRearingGraph(onBack: () -> Unit, onFinish: (String) -> Unit) {
    composable<AvyRoute.RearingRoute> { entry ->
        val viewModel: RearingViewModel = hiltViewModel()
        val batchId = entry.arguments?.getString("batchId").orEmpty()
        RearingScreen(viewModel = viewModel, onBack = onBack, onFinish = { onFinish(batchId) })
    }
}