package io.avy.core.common.navigation

import kotlinx.serialization.Serializable

/**
 * Contrato selado autoritativo que define todos os destinos de navegação do ecossistema Avy.
 * A adoção de objetos @Serializable garante Type-Safe Navigation (Navigation 2.8.0+),
 * eliminando riscos de falhas em tempo de execução por strings malformadas ou erros de digitação.
 */
sealed interface AvyRoute {

    // =====================================================================
    // SUB-GRAFO DE AUTENTICAÇÃO (feature:auth)
    // =====================================================================

    /**
     * Rota raiz estrutural que encapsula o sub-grafo de identidade e segurança.
     * Utilizada como o ponto de entrada da árvore de autenticação.
     */
    @Serializable
    data object AuthGraphRoute : AvyRoute

    /**
     * Tela inicial pura (sem ViewModel) para a escolha de rota pelo produtor
     * (Entrar vs. Criar Conta).
     */
    @Serializable
    data object IntroRoute : AvyRoute

    /** Primeira tela do grafo: verifica a sessão salva. */
    @Serializable
    data object SplashRoute : AvyRoute

    /**
     * Rota de fluxo isolado e exclusivo para o acesso de granjas já cadastradas (Login).
     */
    @Serializable
    data object LoginRoute : AvyRoute

    /**
     * Rota de fluxo isolado e exclusivo para o provisionamento de novas granjas (Cadastro).
     */
    @Serializable
    data object RegisterRoute : AvyRoute

    // =====================================================================
    // SUB-GRAFO PRINCIPAL (feature:main)
    // =====================================================================

    /**
     * Rota do painel principal (Dashboard/Main).
     * Atualmente atuará como container de aviso temporário ("Em construção")
     * até a finalização do módulo feature:main.
     */
    @Serializable
    data object MainRoute : AvyRoute

    @Serializable
    data object PlacementRoute : AvyRoute

    @Serializable
    data class RearingRoute(val batchId: String) : AvyRoute

    @Serializable
    data class OutflowRoute(val batchId: String) : AvyRoute
}