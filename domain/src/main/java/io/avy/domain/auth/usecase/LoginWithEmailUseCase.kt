package io.avy.domain.auth.usecase

import io.avy.domain.auth.entity.User
import io.avy.domain.auth.port.AuthRepositoryPort

/**
 * Caso de Uso responsável por validar as credenciais e autenticar o produtor no sistema Avy.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Aplica o padrão de Fail-Fast: barra credenciais obviamente malformadas na CPU local do
 *   dispositivo sem acionar rede ou recursos externos da granja.
 * - Garante o desacoplamento: a camada visual desconhece como o login acontece, conhecendo
 *   apenas o contrato limpo de entrada (e-mail e senha) e saída ([Result<User>]).
 * - Inversão de Dependência (DIP): dependência exclusiva na interface [AuthRepositoryPort].
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor.
 */
class LoginWithEmailUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Executa a validação de formato e orquestra a chamada de autenticação.
     *
     * @param email Endereço de e-mail informado no formulário de login.
     * @param pass Senha informada no formulário de login.
     * @return [Result] encapsulando a entidade [User] legitimada em caso de sucesso,
     * ou uma falha com a justificativa de rejeição por formato ou credencial inválida.
     */
    suspend operator fun invoke(email: String, pass: String): Result<User> {
        val sanitizedEmail = email.trim()
        val sanitizedPass = pass.trim()

        // 1. Regra de Negócio de Entrada: Validação de E-mail
        if (sanitizedEmail.isBlank() || !sanitizedEmail.contains("@") || !sanitizedEmail.contains(".")) {
            return Result.failure(
                IllegalArgumentException("Por favor, insira um endereço de e-mail válido para acessar o sistema.")
            )
        }

        // 2. Regra de Negócio de Entrada: Validação Mínima de Senha
        if (sanitizedPass.isBlank() || sanitizedPass.length < 6) {
            return Result.failure(
                IllegalArgumentException("A senha informada é inválida. Verifique suas credenciais e tente novamente.")
            )
        }

        // 3. Acionamento da Porta de Saída para autenticação no provedor de identidade
        return authRepositoryPort.loginWithEmail(
            email = sanitizedEmail,
            password = sanitizedPass
        )
    }
}