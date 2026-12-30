package io.avy.auth.ui

import io.avy.auth.ui.components.AvyHeader
import io.avy.core.common.designsystem.components.AvyButton
import io.avy.core.common.designsystem.components.AvyButtonStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.avy.auth.contract.LoginUiEffect
import io.avy.auth.contract.LoginUiState
import io.avy.auth.ui.components.VerificationBottomSheet
import io.avy.auth.orchestrator.LoginOrchestrator
import io.avy.auth.orchestrator.rememberLoginOrchestrator
import io.avy.auth.viewmodel.LoginViewModel

/**
 * Tela Raiz (Screen) exclusiva do fluxo de Login do ecossistema Avy.
 *
 * Padrão de Engenharia (Atomic Design / MVI):
 * - Aplica rigorosamente o roteamento Type-Safe e a separação de responsabilidades.
 * - Desconhece a validação visual (delegada ao [LoginOrchestrator]).
 * - Reage estritamente ao estado de negócio emitido pelo [LoginViewModel].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToMain: () -> Unit,
    onNavigateBack: () -> Unit // Caso deseje adicionar um botão de voltar para a Intro
) {
    // 1. Instanciação de Estados e Maestros
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val orchestrator = rememberLoginOrchestrator()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // 2. Barreira de Ciclo de Vida (Side-Effects)
    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is LoginUiEffect.NavigateToMain -> onNavigateToMain()
                is LoginUiEffect.ShowSnackbar -> {
                    // Aqui você pode plugar a estilização de isError futuramente no seu custom Snackbar
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // 3. O Pulo do Gato (Reatividade do Bottom Sheet de Segurança)
    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.RequiresVerification) {
            orchestrator.setVerificationBottomSheetVisibility(true)
        } else {
            orchestrator.setVerificationBottomSheetVisibility(false)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            // Organismo: Cabeçalho
            AvyHeader(
                title = "AVYS",
                slogan = "GERENCIE, MONITORE E\nALCANCE O MÁXIMO.",
                dotColor = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(64.dp))

            // =================================================================
            // ZONA DO FORMULÁRIO (MOLÉCULAS ATRELADAS AO ORCHESTRATOR)
            // =================================================================

            // Tratamento de falhas visuais instantâneas (Fail-Fast)
            AnimatedVisibility(visible = !orchestrator.localValidationError.isNullOrBlank()) {
                Text(
                    text = orchestrator.localValidationError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Componente de E-mail (Estilo Pill/CircleShape baseado na imagem 2.png)
            OutlinedTextField(
                value = orchestrator.emailInput,
                onValueChange = orchestrator::onEmailChanged,
                label = { Text("E-MAIL") },
                enabled = uiState !is LoginUiState.Loading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next // Ergonomia: Pula pro próximo campo
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Componente de Senha
            OutlinedTextField(
                value = orchestrator.passwordInput,
                onValueChange = orchestrator::onPasswordChanged,
                label = { Text("SENHA") },
                enabled = uiState !is LoginUiState.Loading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done // Ergonomia: Fecha teclado e submete
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        orchestrator.submit(uiState, viewModel::onEvent)
                    }
                ),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            // =================================================================
            // ZONA DE AÇÕES (BOTÕES)
            // =================================================================

            val isLoading = uiState is LoginUiState.Loading

            AvyButton(
                text = "ENTRAR",
                onClick = {
                    keyboardController?.hide()
                    orchestrator.submit(uiState, viewModel::onEvent)
                },
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            AvyButton(
                text = "SUPORTE",
                onClick = { orchestrator.setHelpBottomSheetVisibility(true) },
                style = AvyButtonStyle.Outlined,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(48.dp))
        }

        // =================================================================
        // ANCORAGEM DOS MODAIS (BOTTOM SHEETS)
        // =================================================================

        if (orchestrator.isHelpBottomSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { orchestrator.setHelpBottomSheetVisibility(false) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                // Conteúdo simples de suporte provisório
                Column(Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("Central de Suporte Avícola", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Entre em contato conosco: suporte@avy.io", color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (orchestrator.isVerificationBottomSheetOpen) {
            val pendingEmail = (uiState as? LoginUiState.RequiresVerification)?.email ?: ""
            val isLoading = uiState is LoginUiState.Loading

            VerificationBottomSheet(
                email = pendingEmail,
                isLoading = isLoading,
                onDismissRequest = { orchestrator.setVerificationBottomSheetVisibility(false) },
                onCheckStatus = { orchestrator.checkEmailVerificationStatus(viewModel::onEvent) },
                onResendEmail = { orchestrator.resendVerificationEmail(viewModel::onEvent) },
                onLogout = { orchestrator.logout(viewModel::onEvent) }
            )
        }
    }
}