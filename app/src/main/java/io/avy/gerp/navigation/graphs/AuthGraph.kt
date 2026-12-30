package io.avy.gerp.navigation.graphs

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import io.avy.auth.ui.IntroScreen
import io.avy.auth.ui.LoginScreen
import io.avy.auth.ui.RegisterScreen
import io.avy.auth.ui.SplashScreen
import io.avy.auth.viewmodel.LoginViewModel
import io.avy.auth.viewmodel.RegisterViewModel
import io.avy.auth.viewmodel.SessionViewModel
import io.avy.core.common.navigation.AvyRoute

/**
 * Construtor de sub-grafo de navegação (Nested Graph) exclusivo para o domínio
 * de Identidade e Autenticação (feature:auth).
 *
 * Padrão de Engenharia (SRP / Inversão de Dependência):
 * - Aplica o Princípio da Responsabilidade Única (SRP) fragmentando a antiga "Golden Class"
 *   em rotas estritas: Intro (Agnóstica), Login e Register.
 * - Utiliza [navigation] ancorado em [AvyRoute.AuthGraphRoute], com ponto de
 *   ignição em [AvyRoute.SplashRoute].
 * - Resolve as dependências dos ViewModels independentes ([LoginViewModel], [RegisterViewModel])
 *   via Hilt DI ([hiltViewModel]), garantindo que cada tela receba seu próprio motor de negócio.
 *
 * @param navController Controlador de navegação injetado para orquestrar as transições
 *                      internas e efêmeras dentro deste sub-grafo (ex: Intro -> Login).
 * @param onNavigateToMain Callback transacional invocado quando o produtor agrícola
 *                         conclui o acesso com sucesso, delegando ao Host principal
 *                         a aniquilação deste sub-grafo e a transição para o painel operacional.
 */
fun NavGraphBuilder.registerAuthGraph(
    navController: NavController,
    onNavigateToMain: () -> Unit
) {
    navigation<AvyRoute.AuthGraphRoute>(
        startDestination = AvyRoute.SplashRoute
    ) {

        // Verifica a sessão antes de mostrar qualquer tela
        composable<AvyRoute.SplashRoute> {
            val viewModel: SessionViewModel = hiltViewModel()

            SplashScreen(
                viewModel = viewModel,
                onNavigateToMain = onNavigateToMain,
                onNavigateToIntro = {
                    navController.navigate(AvyRoute.IntroRoute) {
                        popUpTo<AvyRoute.SplashRoute> { inclusive = true }
                    }
                }
            )
        }

        // =====================================================================
        // ROTA DE INTRODUÇÃO (Agnóstica / Sem ViewModel)
        // =====================================================================
        composable<AvyRoute.IntroRoute> {
            IntroScreen(
                onNavigateToLogin = {
                    navController.navigate(AvyRoute.LoginRoute)
                },
                onNavigateToRegister = {
                    navController.navigate(AvyRoute.RegisterRoute)
                }
            )
        }

        // =====================================================================
        // ROTA DE LOGIN (Fluxo Isolado)
        // =====================================================================
        composable<AvyRoute.LoginRoute> {
            val viewModel: LoginViewModel = hiltViewModel()

            LoginScreen(
                viewModel = viewModel,
                onNavigateToMain = onNavigateToMain,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // =====================================================================
        // ROTA DE CADASTRO (Fluxo Isolado)
        // =====================================================================
        composable<AvyRoute.RegisterRoute> {
            val viewModel: RegisterViewModel = hiltViewModel()

            RegisterScreen(
                viewModel = viewModel,
                onNavigateToMain = onNavigateToMain,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}