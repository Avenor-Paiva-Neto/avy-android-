package io.avy.domain.auth.usecase

import io.avy.domain.auth.port.AuthRepositoryPort

/**
 * Caso de Uso responsável por efetuar a desconexão (logout) de um produtor no sistema Avy.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Representa a intenção de negócio de encerramento de sessão (ex: fim do expediente na granja ou
 *   troca de operador do lote).
 * - Isola a UI de detalhes de liberação de cache, limpeza de tokens ou chamadas de rede externas.
 * - Respeita a Inversão de Dependência (DIP), delegando a execução técnica à [AuthRepositoryPort].
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor.
 */
class LogoutUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Aciona o encerramento da sessão ativa na porta de saída.
     *
     * @return [Result.success] com [Unit] ao concluir a desconexão, ou [Result.failure] encapsulando
     * eventuais falhas de I/O na camada de infraestrutura.
     */
    suspend operator fun invoke(): Result<Unit> {
        return authRepositoryPort.logout()
    }
}