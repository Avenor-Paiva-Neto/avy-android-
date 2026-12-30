package io.avy.auth.contract

/**
 * Contrato oficial de Eventos e Intenções de Negócio (UI Event / Intent) exclusivo
 * para o fluxo de Login no ecossistema Avy.
 *
 * Padrão de Engenharia (MVI / Jetpack Compose / SRP):
 * - Substitui o antigo monólito `AuthUiEvent`, isolando as intenções de entrada
 *   de produtores agrícolas já cadastrados.
 * - Elimina ruído de digitação: eventos temporários de teclado (como mudanças em caracteres)
 *   ficam confinados na memória do maestro visual (LoginOrchestrator).
 * - O ViewModel recebe estritamente intenções limpas e prontas para processamento de domínio.
 */
sealed interface LoginUiEvent {

    /**
     * Intenção de autenticar um produtor existente no sistema.
     * Disparado pelo Orchestrator apenas APÓS os campos de e-mail e senha passarem
     * pela validação visual (fail-fast) em memória.
     *
     * @property email Endereço de e-mail do produtor (sanitizado).
     * @property password Senha para acesso aos módulos operacionais da granja.
     */
    data class OnSubmit(
        val email: String,
        val password: String
    ) : LoginUiEvent

    /**
     * Intenção de solicitar o reenvio do e-mail de segurança com o link criptografado.
     * Acionado pelo botão secundário de reenvio DENTRO do Modal Bottom Sheet de Verificação.
     */
    data object OnResendVerificationEmail : LoginUiEvent

    /**
     * Intenção de forçar a sincronização de status de e-mail no servidor remoto.
     * Acionado pelo botão principal "Já confirmei meu e-mail" DENTRO do Modal Bottom Sheet.
     */
    data object OnCheckVerificationStatus : LoginUiEvent

    /**
     * Intenção de revogar o token provisório e encerrar a sessão retida.
     * Acionado no rodapé do Modal Bottom Sheet (ex: "Sair e entrar com outra conta"),
     * permitindo que a tela retorne ao estado [LoginUiState.Idle] e libere o dispositivo
     * para outro operador na granja.
     */
    data object OnLogout : LoginUiEvent

    /**
     * Intenção de reconhecer e descartar uma notificação de erro da UI (Snackbar ou Badge).
     *
     * Instrução para o ViewModel:
     * - Deve reverter o estado de [LoginUiState.Error] para [LoginUiState.Idle],
     *   liberando os botões da interface para uma nova tentativa sem reprocessar chamadas.
     */
    data object OnDismissError : LoginUiEvent
}