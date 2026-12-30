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
import io.avy.auth.contract.RegisterUiEffect
import io.avy.auth.contract.RegisterUiState
import io.avy.auth.orchestrator.RegisterOrchestrator
import io.avy.auth.orchestrator.rememberRegisterOrchestrator
import io.avy.auth.ui.components.VerificationBottomSheet
import io.avy.auth.viewmodel.RegisterViewModel

/**
 * Tela Raiz (Screen) exclusiva do fluxo de Cadastro do ecossistema Avy.
 *
 * Padrão de Engenharia (Atomic Design / MVI):
 * - Orquestra a interface de provisionamento de novas contas.
 * - Delega validações locais rigorosas (como 'Confirmar Senha') para o [RegisterOrchestrator].
 * - Utiliza a cor secundária [MaterialTheme.colorScheme.secondary] para diferenciar
 *   visualmente este fluxo do fluxo de Login.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateToMain: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // 1. Instanciação de Estados e Maestros
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val orchestrator = rememberRegisterOrchestrator()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // 2. Barreira de Ciclo de Vida (Side-Effects)
    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is RegisterUiEffect.NavigateToMain -> onNavigateToMain()
                is RegisterUiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // 3. O Pulo do Gato (Reatividade do Bottom Sheet de Segurança)
    LaunchedEffect(uiState) {
        if (uiState is RegisterUiState.RequiresVerification) {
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

            // Organismo: Cabeçalho com o dot secundário
            AvyHeader(
                title = "AVYS",
                slogan = "COMECE SUA JORNADA E\nTRANSFORME SUA GRANJA.",
                dotColor = MaterialTheme.colorScheme.secondary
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

            // Componente de E-mail
            OutlinedTextField(
                value = orchestrator.emailInput,
                onValueChange = orchestrator::onEmailChanged,
                label = { Text("E-MAIL") },
                enabled = uiState !is RegisterUiState.Loading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    // Utilizando a cor secundária para manter consistência com a imagem 3.png
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.secondary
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
                enabled = uiState !is RegisterUiState.Loading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Componente de Confirmar Senha
            OutlinedTextField(
                value = orchestrator.confirmPasswordInput,
                onValueChange = orchestrator::onConfirmPasswordChanged,
                label = { Text("CONFIRMAR SENHA") },
                enabled = uiState !is RegisterUiState.Loading,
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
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            // =================================================================
            // ZONA DE AÇÕES (BOTÕES)
            // =================================================================

            val isLoading = uiState is RegisterUiState.Loading

            AvyButton(
                text = "CADASTRAR",
                onClick = {
                    keyboardController?.hide()
                    orchestrator.submit(uiState, viewModel::onEvent)
                },
                style = AvyButtonStyle.Secondary,
                isLoading = isLoading,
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
                Column(Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("Central de Suporte Avícola", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Entre em contato conosco: suporte@avy.io", color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // O Hook para o nosso "Pulo do Gato" (Versão Cadastro)
        if (orchestrator.isVerificationBottomSheetOpen) {
            // CORREÇÃO: Usando RegisterUiState ao invés de LoginUiState
            val pendingEmail = (uiState as? RegisterUiState.RequiresVerification)?.email ?: ""
            val isLoading = uiState is RegisterUiState.Loading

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