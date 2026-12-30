package io.avy.domain.auth.entity

/**
 * Representação selada (Sealed Interface) dos estados de autenticação possíveis no ecossistema Avy.
 *
 * Em conformidade com a Arquitetura Hexagonal:
 * - Garante segurança de tipos em tempo de compilação (type safety) em expressões `when` exaustivas.
 * - Desacopla o controle de navegação da aplicação de tokens de sessão ou flags nativas de SDKs externos.
 * - É estritamente pura, contendo apenas referências a entidades de domínio da própria camada.
 */
sealed interface AuthStatus {

    /**
     * Estado inicial da aplicação durante o carregamento frio, antes de consultar
     * o adaptador de persistência ou o provedor de identidade externo.
     */
    data object Initial : AuthStatus

    /**
     * Representa que não há sessão ativa, ou que a sessão expirou/foi encerrada pelo produtor.
     *
     * @property reason Justificativa opcional para o encerramento da sessão (ex: "Sessão expirada" ou "Desconectado voluntariamente"),
     * útil para telemetria ou feedback visual sem acoplar exceções técnicas.
     */
    data class Unauthenticated(val reason: String? = null) : AuthStatus

    /**
     * Representa um usuário com credenciais válidas e sessão criada, porém bloqueado por
     * pendência na verificação de segurança (e-mail não confirmado).
     *
     * Regra do Domínio: O produtor neste estado NÃO DEVE ser roteado para a `feature:main` ou para módulos
     * de manejo (`rearing`, `placement`, `outflow`), devendo permanecer retido na tela de verificação.
     *
     * @property user Entidade do usuário contendo os dados básicos cadastrados.
     */
    data class PendingEmailVerification(val user: User) : AuthStatus

    /**
     * Representa um produtor totalmente legitimado no sistema (credenciais válidas E e-mail verificado).
     * Este é o único estado que autoriza o acesso irrestrito ao ciclo biológico e financeiro das árvores de avicultura.
     *
     * @property user Entidade do usuário validado.
     */
    data class Authenticated(val user: User) : AuthStatus
}