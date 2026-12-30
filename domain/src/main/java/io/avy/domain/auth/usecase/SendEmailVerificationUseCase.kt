package io.avy.domain.auth.usecase

import io.avy.domain.auth.port.AuthRepositoryPort

/**
 * Caso de Uso responsável por solicitar o envio de um e-mail de verificação de conta
 * para o produtor agrícola autenticado na sessão atual do ecossistema Avy.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Atua como a fronteira oficial entre a intenção visual (clique no botão "Reenviar E-mail")
 *   e a execução real na Porta de Saída.
 * - Mantém a consistência estrutural do projeto: ViewModels/Orchestrators JAMAIS injetam
 *   ou conversam diretamente com as Portas (Ports), comunicando-se exclusivamente via Use Cases.
 * - Desconhece detalhes técnicos de transporte de e-mail (SMTP, links dinâmicos ou templates do Firebase).
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor (DIP).
 */
class SendEmailVerificationUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Aciona a solicitação de disparo de e-mail de verificação para o provedor de identidade.
     *
     * @return [Result.success] contendo [Unit] se a solicitação foi aceita e processada,
     * ou [Result.failure] encapsulando a exceção de falha (ex: sessão expirada, limite de disparos excedido
     * ou ausência de conexão no campo/granja).
     */
    suspend operator fun invoke(): Result<Unit> {
        // Acionamento limpo da Porta de Saída repassando o resultado transacional
        return authRepositoryPort.sendEmailVerification()
    }
}