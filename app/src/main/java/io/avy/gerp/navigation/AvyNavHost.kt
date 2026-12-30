package io.avy.gerp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import io.avy.core.common.navigation.AvyRoute
import io.avy.gerp.navigation.graphs.registerAuthGraph
import io.avy.gerp.navigation.graphs.registerMainGraph
import io.avy.gerp.navigation.graphs.registerPlacementGraph
import io.avy.gerp.navigation.graphs.registerRearingGraph
import io.avy.gerp.navigation.graphs.registerOutflowGraph

/**
 * Maestro raiz de navegação do Avy.
 *
 * É o único [NavHost] da aplicação: registra os sub-grafos e define como a pilha
 * de telas é limpa na passagem entre autenticação e painel principal.
 *
 * @param modifier Modificador de layout aplicado ao [NavHost].
 * @param navController Controlador de navegação da aplicação.
 * @param startDestination Destino inicial: o sub-grafo de autenticação.
 */
@Composable
fun AvyNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: AvyRoute = AvyRoute.AuthGraphRoute
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        registerPlacementGraph(onBack = { navController.popBackStack() })

        // Autenticação: Intro, Login e Cadastro
        registerAuthGraph(
            navController = navController,
            onNavigateToMain = {
                navController.navigate(AvyRoute.MainRoute) {
                    // Remove todo o sub-grafo de autenticação da pilha,
                    // para o botão "voltar" não retornar ao login.
                    popUpTo<AvyRoute.AuthGraphRoute> {
                        inclusive = true
                    }
                }
            }
        )

        // Painel principal (ainda em construção)
        registerRearingGraph(
            onBack = { navController.popBackStack() },
            onFinish = { navController.navigate(AvyRoute.OutflowRoute(it)) }
        )

        registerOutflowGraph(onBack = { navController.popBackStack() })

        registerMainGraph(
            onOpenBatch = { navController.navigate(AvyRoute.RearingRoute(it)) },
            onNewBatch = { navController.navigate(AvyRoute.PlacementRoute) },
            onNavigateToAuth = {
                navController.navigate(AvyRoute.AuthGraphRoute) {
                    // Remove o painel da pilha ao voltar para a autenticação.
                    popUpTo<AvyRoute.MainRoute> {
                        inclusive = true
                    }
                }
            }
        )
    }
}