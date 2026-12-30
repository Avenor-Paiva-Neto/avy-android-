package io.avy.auth.orchestrator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.avy.auth.contract.RegisterUiEvent
import io.avy.auth.contract.RegisterUiState

/**
 * Maestro Visual (Orchestrator) exclusivo para o fluxo de Cadastro do ecossistema Avy.
 *
 * Padrão de Engenharia (Atomic Design / MVI / SRP):
 * - Atua como o detentor do estado visual efêmero (State Holder) para a tela de Cadastro.
 * - Confina a lógica do campo "Confirmar Senha" estritamente à camada visual, impedindo
 *   que essa validação transacional suje os eventos do ViewModel[cite: 3].
 * - Controla a visibilidade dos modais (Suporte Técnico e Verificação de E-mail).
 */
@Stable
class RegisterOrchestrator {

    // =========================================================================
    // ESTADOS EFÊMEROS DE DIGITAÇÃO E CONTROLE VISUAL (UI LOCAL STATE)
    // =========================================================================

    /** Endereço de e-mail sendo digitado pelo usuário em tempo real. */
    var emailInput by mutableStateOf("")
        private set

    /** Senha digitada pelo produtor no campo de segurança. */
    var passwordInput by mutableStateOf("")
        private set

    /** Confirmação de senha exclusiva para o fluxo de cadastro. */
    var confirmPasswordInput by mutableStateOf("")
        private set

    /**
     * Controla a exibição de erros sintáticos locais (ex: "As senhas não coincidem").
     */
    var localValidationError by mutableStateOf<String?>(null)
        private set

    /**
     * Controla a visibilidade do modal auxiliar (Bottom Sheet) de suporte técnico da granja.
     */
    var isHelpBottomSheetOpen by mutableStateOf(false)
        private set

    /**
     * O Pulo do Gato: Controla a visibilidade do Bottom Sheet de retenção de segurança.
     * Será alterado de forma reativa quando a UI interceptar o estado [RegisterUiState.RequiresVerification].
     */
    var isVerificationBottomSheetOpen by mutableStateOf(false)
        private set

    // =========================================================================
    // EVENTOS DE ENTRADA DO USUÁRIO (INTERAÇÕES COM ÁTOMOS E MOLÉCULAS)
    // =========================================================================

    fun onEmailChanged(newEmail: String) {
        emailInput = newEmail
        if (localValidationError != null) localValidationError = null
    }

    fun onPasswordChanged(newPassword: String) {
        passwordInput = newPassword
        if (localValidationError != null) localValidationError = null
    }

    fun onConfirmPasswordChanged(newConfirmPassword: String) {
        confirmPasswordInput = newConfirmPassword
        if (localValidationError != null) localValidationError = null
    }

    fun setHelpBottomSheetVisibility(isOpen: Boolean) {
        isHelpBottomSheetOpen = isOpen
    }

    fun setVerificationBottomSheetVisibility(isOpen: Boolean) {
        isVerificationBottomSheetOpen = isOpen
    }

    fun dismissLocalError() {
        localValidationError = null
    }

    // =========================================================================
    // ORQUESTRAÇÃO E DESPACHO DE INTENÇÕES PARA O VIEWMODEL
    // =========================================================================

    /**
     * Intercepta o clique no botão "Cadastrar Nova Granja", executa a validação sintática
     * estrita na interface e, se aprovada, dispara a intenção limpa [RegisterUiEvent.OnSubmit][cite: 3].
     */
    fun submit(uiState: RegisterUiState, onSendEvent: (RegisterUiEvent) -> Unit) {
        // Trava visual contra clique duplo durante processamentos assíncronos[cite: 3].
        if (uiState is RegisterUiState.Loading) return

        val sanitizedEmail = emailInput.trim()
        val sanitizedPassword = passwordInput.trim()
        val sanitizedConfirmPassword = confirmPasswordInput.trim()

        // 1. Validação Sintática Local (Fail-Fast na UI sem acionar rede)[cite: 3]
        if (sanitizedEmail.isEmpty()) {
            localValidationError = "Por favor, insira seu endereço de e-mail."
            return
        }

        if (!sanitizedEmail.contains("@") || !sanitizedEmail.contains(".")) {
            localValidationError = "O e-mail digitado não possui um formato válido."
            return
        }

        if (sanitizedPassword.isEmpty()) {
            localValidationError = "Por favor, defina uma senha de acesso."
            return
        }

        if (sanitizedPassword.length < 6) {
            localValidationError = "A senha de segurança deve conter no mínimo 6 caracteres."
            return
        }

        if (sanitizedConfirmPassword.isEmpty()) {
            localValidationError = "Por favor, confirme sua senha de acesso."
            return
        }

        if (sanitizedPassword != sanitizedConfirmPassword) {
            localValidationError = "As senhas não coincidem. Verifique a digitação."
            return
        }

        // 2. Despacho da intenção limpa para o ViewModel[cite: 3].
        localValidationError = null
        onSendEvent(RegisterUiEvent.OnSubmit(sanitizedEmail, sanitizedPassword))
    }

    // Funções de delegação do Bottom Sheet de retenção de segurança
    fun resendVerificationEmail(onSendEvent: (RegisterUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(RegisterUiEvent.OnResendVerificationEmail)
    }

    fun checkEmailVerificationStatus(onSendEvent: (RegisterUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(RegisterUiEvent.OnCheckVerificationStatus)
    }

    fun logout(onSendEvent: (RegisterUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(RegisterUiEvent.OnLogout)
    }
}

/**
 * Função `@Composable` auxiliar que provê e memoriza uma instância de [RegisterOrchestrator]
 * vinculada ao ciclo de vida da tela atual do Jetpack Compose[cite: 3].
 */
@Composable
fun rememberRegisterOrchestrator(): RegisterOrchestrator {
    return remember { RegisterOrchestrator() }
}