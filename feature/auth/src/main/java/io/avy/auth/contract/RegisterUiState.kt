package io.avy.auth.contract

/**
 * Contrato oficial de Estados Visuais (UI State) exclusivo para o fluxo de Cadastro do ecossistema Avy.
 *
 * Padrão de Engenharia (MVI / SRP):
 * - Isolado do antigo monólito `AuthUiState`, focado apenas no provisionamento de novas contas.
 */
sealed interface RegisterUiState {

    /**
     * Estado inicial da tela de Cadastro.
     * Indica que o formulário está livre para o produtor inserir e-mail, senha e confirmação de senha.
     */
    data object Idle : RegisterUiState

    /**
     * Estado de processamento assíncrono (ex: provisionando conta e disparando e-mail no Firebase).
     *
     * Comportamento esperado na UI:
     * - O Orchestrator desabilita os inputs para prevenir duplo clique.
     */
    data object Loading : RegisterUiState

    /**
     * O Pulo do Gato (Evolução Arquitetural): Estado de retenção por segurança.
     * Após o cadastro ser bem-sucedido no domínio, a conta nasce com `isEmailVerified == false`.
     *
     * Comportamento esperado na UI:
     * - A tela de Cadastro NÃO é roteada para outra rota de aviso.
     * - O Orchestrator intercepta este estado e ergue o Modal Bottom Sheet de Verificação
     *   por cima do formulário de cadastro.
     *
     * @property email Endereço de e-mail recém-cadastrado, utilizado para preencher o Bottom Sheet.
     */
    data class RequiresVerification(val email: String) : RegisterUiState

    /**
     * Estado de sucesso transacional e autorização irrestrita.
     * (Raro no fluxo imediato de cadastro com verificação exigida, mas mapeado para garantir
     * a exaustão da interface e resiliência caso a regra mude no Domínio).
     */
    data class Authenticated(val userId: String) : RegisterUiState

    /**
     * Estado de falha (ex: e-mail já em uso, senha fraca rejeitada pelo provedor).
     */
    data class Error(val message: String) : RegisterUiState
}