package io.avy.domain.auth.usecase

import io.avy.domain.auth.entity.AuthStatus
import io.avy.domain.auth.port.AuthRepositoryPort
import kotlinx.coroutines.flow.Flow

/**
 * Caso de Uso responsável por expor o fluxo reativo do estado de autenticação do produtor agrícola.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Garante o Reatismo Limpo: transforma a observabilidade da sessão em um fluxo contínuo [Flow]
 *   de estados tipados do domínio ([AuthStatus]), sem expor listeners, callbacks ou classes
 *   nativas de SDKs externos (como FirebaseAuth.AuthStateListener).
 * - Centraliza o contrato de roteamento: permite que o Navigation Host da aplicação observe
 *   as mudanças de sessão em tempo real e orquestre o acesso aos módulos operacionais.
 * - Respeita o Princípio da Inversão de Dependência (DIP), comunicando-se unicamente via [AuthRepositoryPort].
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor.
 */
class ObserveAuthStatusUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Aciona a observabilidade contínua da sessão na porta de saída.
     *
     * @return [Flow] que emite de forma assíncrona as transições estruturais de [AuthStatus]
     * ([AuthStatus.Initial], [AuthStatus.Unauthenticated], [AuthStatus.PendingEmailVerification]
     * ou [AuthStatus.Authenticated]) durante todo o ciclo de vida da aplicação.
     */
    operator fun invoke(): Flow<AuthStatus> {
        return authRepositoryPort.observeAuthStatus()
    }
}