package io.avy.domain.auth.usecase

import io.avy.domain.auth.entity.User
import io.avy.domain.auth.port.AuthRepositoryPort

/**
 * Caso de Uso responsável por orquestrar o fluxo de cadastro de um novo produtor no ecossistema Avy.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - É estritamente independente de frameworks externos, UI ou banco de dados.
 * - Centraliza as regras de negócio de validação de credenciais, garantindo que nenhum e-mail
 *   ou senha inválida chegue a trafegar pela rede ou atingir o SDK do Firebase.
 * - Depende exclusivamente da abstração (Porta de Saída [AuthRepositoryPort]), respeitando
 *   o Princípio da Inversão de Dependência (SOLID - DIP).
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor.
 */
class RegisterWithEmailUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Executa a validação do domínio e solicita o registro na porta de saída.
     *
     * @param email Endereço de e-mail bruto inserido pelo produtor.
     * @param pass Senha em texto plano a ser validada e registrada.
     * @return [Result] contendo a entidade [User] criada e imutável em caso de sucesso,
     * ou uma falha contendo uma exceção semântica com a justificativa exata da rejeição.
     */
    suspend operator fun invoke(email: String, pass: String): Result<User> {
        val sanitizedEmail = email.trim()
        val sanitizedPass = pass.trim()

        // 1. Regra de Negócio do Domínio: Validação de E-mail
        if (sanitizedEmail.isBlank() || !sanitizedEmail.contains("@") || !sanitizedEmail.contains(".")) {
            return Result.failure(
                IllegalArgumentException("O e-mail informado não possui um formato estruturalmente válido para o cadastro no sistema Avy.")
            )
        }

        // 2. Regra de Negócio do Domínio: Validação de Senha para Proteção da Granja
        if (sanitizedPass.length < 6) {
            return Result.failure(
                IllegalArgumentException("A senha deve conter no mínimo 6 caracteres para garantir a segurança dos dados operacionais e financeiros da árvore de produção.")
            )
        }

        // 3. Acionamento limpo da Porta de Saída após aprovação nas regras do domínio
        return authRepositoryPort.registerWithEmail(
            email = sanitizedEmail,
            password = sanitizedPass
        )
    }
}