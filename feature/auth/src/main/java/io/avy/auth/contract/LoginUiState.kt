package io.avy.auth.contract

/**
 * Contrato oficial de Estados Visuais (UI State) exclusivo para o fluxo de Login do ecossistema Avy.
 *
 * Padrão de Engenharia (MVI / Jetpack Compose / SRP):
 * - Substitui o antigo monólito `AuthUiState`, isolando as responsabilidades de entrada no sistema.
 * - Desacopla o ViewModel da UI: o ViewModel apenas emite transições desse estado, sem saber
 *   como o Jetpack Compose desenha os modais na tela.
 */
sealed interface LoginUiState {

    /**
     * Estado inicial e de repouso da tela de Login.
     * Indica que o formulário está livre para submissão e não há chamadas de rede ativas.
     */
    data object Idle : LoginUiState

    /**
     * Estado de processamento assíncrono (ex: validando credenciais no Firebase).
     *
     * Comportamento esperado na UI:
     * - Desabilitar campos e botões via Orchestrator para evitar clique duplo (double-submit).
     * - Exibir indicadores de carregamento transicionais.
     */
    data object Loading : LoginUiState

    /**
     * O Pulo do Gato (Evolução Arquitetural): Estado de retenção por segurança.
     * O provedor confirmou que as credenciais estão corretas, mas o e-mail não foi validado pelo produtor.
     *
     * Comportamento esperado na UI:
     * - A tela de Login NÃO é destruída ou roteada.
     * - O Orchestrator intercepta este estado e ergue o Modal Bottom Sheet de Verificação,
     *   travando o acesso ao módulo operacional, mas mantendo o contexto visual.
     *
     * @property email Endereço de e-mail retido, utilizado para preencher o Bottom Sheet.
     */
    data class RequiresVerification(val email: String) : LoginUiState

    /**
     * Estado de sucesso transacional e autorização de acesso irrestrito.
     * Indica que o produtor foi autenticado e seu e-mail está legitimamente confirmado.
     *
     * Comportamento esperado na UI:
     * - Acionar o efeito visual de navegação definitiva para o container base do aplicativo (`feature:main`).
     *
     * @property userId Identificador único do produtor legitimado.
     */
    data class Authenticated(val userId: String) : LoginUiState

    /**
     * Estado de falha operacional ou rejeição por regra de negócio (ex: senha incorreta).
     *
     * Comportamento esperado na UI:
     * - O Orchestrator limpa o estado de Loading e exibe a mensagem via Snackbar ou Badge.
     *
     * @property message Mensagem de erro semântica, pronta para leitura do produtor agrícola.
     */
    data class Error(val message: String) : LoginUiState
}