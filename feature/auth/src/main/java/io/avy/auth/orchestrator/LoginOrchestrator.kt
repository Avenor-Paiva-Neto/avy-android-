package io.avy.auth.orchestrator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.avy.auth.contract.LoginUiEvent
import io.avy.auth.contract.LoginUiState

/**
 * Maestro Visual (Orchestrator) exclusivo para o fluxo de Login do ecossistema Avy.
 *
 * Padrão de Engenharia (Atomic Design / MVI / Jetpack Compose / SRP):
 * - Atua como o detentor do estado visual efêmero (State Holder) para a tela de Login.
 * - Substitui a antiga "Golden Class" (`AuthOrchestrator`), eliminando variáveis de
 *   estado mistas como `isRegisterMode`.
 * - Controla a visibilidade dos modais visuais (Suporte Técnico e Verificação de E-mail).
 * - Executa a validação fail-fast local antes de acionar o `LoginViewModel`[cite: 3].
 */
@Stable
class LoginOrchestrator {

    // =========================================================================
    // ESTADOS EFÊMEROS DE DIGITAÇÃO E CONTROLE VISUAL (UI LOCAL STATE)
    // =========================================================================

    /** Endereço de e-mail sendo digitado pelo usuário em tempo real. */
    var emailInput by mutableStateOf("")
        private set

    /** Senha digitada pelo produtor no campo de segurança. */
    var passwordInput by mutableStateOf("")
        private set

    /**
     * Controla a exibição de erros sintáticos locais (ex: "Preencha o e-mail antes de continuar").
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
     * Será alterado de forma reativa quando a UI interceptar o estado [LoginUiState.RequiresVerification].
     */
    var isVerificationBottomSheetOpen by mutableStateOf(false)
        private set

    // =========================================================================
    // EVENTOS DE ENTRADA DO USUÁRIO (INTERAÇÕES COM ÁTOMOS E MOLÉCULAS)
    // =========================================================================

    /**
     * Atualiza o campo de e-mail na memória visual limpa do Compose e remove erros locais.
     */
    fun onEmailChanged(newEmail: String) {
        emailInput = newEmail
        if (localValidationError != null) {
            localValidationError = null
        }
    }

    /**
     * Atualiza o campo de senha na memória visual limpa do Compose e remove erros locais.
     */
    fun onPasswordChanged(newPassword: String) {
        passwordInput = newPassword
        if (localValidationError != null) {
            localValidationError = null
        }
    }

    /**
     * Abre ou fecha o modal auxiliar (Bottom Sheet) de ajuda/suporte.
     */
    fun setHelpBottomSheetVisibility(isOpen: Boolean) {
        isHelpBottomSheetOpen = isOpen
    }

    /**
     * Abre ou fecha o Modal Bottom Sheet de Verificação de E-mail.
     * Chamado pela UI quando o domínio recusa o acesso de um e-mail pendente[cite: 3].
     */
    fun setVerificationBottomSheetVisibility(isOpen: Boolean) {
        isVerificationBottomSheetOpen = isOpen
    }

    /**
     * Limpa explicitamente o erro de validação local.
     */
    fun dismissLocalError() {
        localValidationError = null
    }

    // =========================================================================
    // ORQUESTRAÇÃO E DESPACHO DE INTENÇÕES PARA O VIEWMODEL
    // =========================================================================

    /**
     * Intercepta o clique no botão "Entrar", executa a validação sintática reativa na
     * interface e, se aprovada, dispara a intenção limpa [LoginUiEvent.OnSubmit][cite: 3].
     */
    fun submit(uiState: LoginUiState, onSendEvent: (LoginUiEvent) -> Unit) {
        // Trava visual contra clique duplo durante carregamentos de rede[cite: 3].
        if (uiState is LoginUiState.Loading) return

        val sanitizedEmail = emailInput.trim()
        val sanitizedPassword = passwordInput.trim()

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
            localValidationError = "Por favor, insira sua senha de acesso."
            return
        }

        // Removida a checagem de < 6 caracteres que existia no Orchestrator antigo para
        // o "isRegisterMode", pois isso é responsabilidade do fluxo de Cadastro.

        // 2. Despacho da intenção limpa para o ViewModel[cite: 3].
        localValidationError = null
        onSendEvent(LoginUiEvent.OnSubmit(sanitizedEmail, sanitizedPassword))
    }

    /**
     * Orquestra a solicitação de reenvio do link de segurança a partir do Bottom Sheet[cite: 3].
     */
    fun resendVerificationEmail(onSendEvent: (LoginUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(LoginUiEvent.OnResendVerificationEmail)
    }

    /**
     * Orquestra a verificação de status a partir do botão principal do Bottom Sheet[cite: 3].
     */
    fun checkEmailVerificationStatus(onSendEvent: (LoginUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(LoginUiEvent.OnCheckVerificationStatus)
    }

    /**
     * Orquestra a desconexão a partir do rodapé do Bottom Sheet para trocar de conta[cite: 3].
     */
    fun logout(onSendEvent: (LoginUiEvent) -> Unit) {
        localValidationError = null
        onSendEvent(LoginUiEvent.OnLogout)
    }
}

/**
 * Função `@Composable` auxiliar que provê e memoriza uma instância de [LoginOrchestrator]
 * vinculada ao ciclo de vida da tela atual do Jetpack Compose[cite: 3].
 */
@Composable
fun rememberLoginOrchestrator(): LoginOrchestrator {
    return remember { LoginOrchestrator() }
}