package io.avy.auth.contract

/**
 * Contrato oficial de Efeitos Colaterais Visuais (UI Effect / Single-Shot Event) exclusivo
 * para o fluxo de Cadastro no ecossistema Avy.
 *
 * Padrão de Engenharia (MVI / SRP):
 * - Representa comandos de disparo único (fire-and-forget) que não devem sobreviver a
 *   recomposições (ex: rotação de tela).
 * - O roteamento para a verificação de e-mail não existe mais como um efeito,
 *   pois o novo Bottom Sheet reage puramente ao estado transacional (StateFlow).
 */
sealed interface RegisterUiEffect {

    /**
     * Efeito visual de roteamento definitivo para o painel de navegação base do aplicativo (`feature:main`).
     * Disparado quando o produtor conclui o cadastro e obtém autorização plena.
     *
     * Instrução para a UI / Navigation Host:
     * - Deve executar o callback `onNavigateToMain()`, limpando a pilha de navegação
     *   anterior (popUpTo AuthGraphRoute) para impedir o recuo indesejado.
     */
    data object NavigateToMain : RegisterUiEffect

    /**
     * Efeito visual para exibição de mensagens temporárias e informativas do sistema na camada visual
     * (como a barra de alertas `Snackbar` não-bloqueante).
     *
     * @property message Texto formatado e humanizado.
     * @property isError Flag que indica à UI se o Snackbar deve aplicar a semântica de alerta/erro
     *                   (vermelho) ou neutro/sucesso (verde), consumindo o Design System.
     */
    data class ShowSnackbar(
        val message: String,
        val isError: Boolean = false
    ) : RegisterUiEffect
}