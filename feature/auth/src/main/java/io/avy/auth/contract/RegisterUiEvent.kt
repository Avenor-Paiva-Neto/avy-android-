package io.avy.auth.contract

/**
 * Contrato oficial de Eventos e Intenções de Negócio (UI Event / Intent) exclusivo
 * para o fluxo de Cadastro no ecossistema Avy.
 *
 * Padrão de Engenharia (MVI / SRP):
 * - Substitui o antigo monólito `AuthUiEvent`, isolando as intenções de provisionamento
 *   de novas granjas.
 * - O ViewModel recebe estritamente intenções limpas e prontas para processamento de domínio.
 */
sealed interface RegisterUiEvent {

    /**
     * Intenção de criar uma nova conta de produtor.
     * Disparado pelo `RegisterOrchestrator` APÓS os campos de e-mail, senha e confirmação de senha
     * passarem pela validação visual (fail-fast) em memória.
     *
     * @property email Endereço de e-mail validado e sanitizado.
     * @property password Senha de acesso já confirmada visualmente pelo usuário (o campo
     *                    'confirmar senha' morre no Orchestrator e não polui o evento).
     */
    data class OnSubmit(
        val email: String,
        val password: String
    ) : RegisterUiEvent

    /**
     * Intenção de solicitar o reenvio do e-mail de segurança.
     * Acionado pelo botão secundário de reenvio DENTRO do Modal Bottom Sheet de Verificação.
     */
    data object OnResendVerificationEmail : RegisterUiEvent

    /**
     * Intenção de forçar a sincronização de status de e-mail no servidor remoto.
     * Acionado pelo botão principal "Já confirmei meu e-mail" DENTRO do Modal Bottom Sheet.
     */
    data object OnCheckVerificationStatus : RegisterUiEvent

    /**
     * Intenção de revogar a conta recém-criada (ou deslogar da retenção).
     * Acionado no rodapé do Modal Bottom Sheet, permitindo que a tela retorne ao estado
     * [RegisterUiState.Idle] caso o produtor desista.
     */
    data object OnLogout : RegisterUiEvent

    /**
     * Intenção de reconhecer e descartar uma notificação de erro da UI (Snackbar ou Badge).
     */
    data object OnDismissError : RegisterUiEvent
}