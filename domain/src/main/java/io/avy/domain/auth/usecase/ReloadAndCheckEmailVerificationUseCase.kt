package io.avy.domain.auth.usecase

import io.avy.domain.auth.port.AuthRepositoryPort

/**
 * Caso de Uso responsável por atualizar os dados da sessão ativa no provedor de identidade
 * e verificar o status em tempo real da confirmação de e-mail do produtor.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Atua como o intermediário entre a ação visual ("Já confirmei meu e-mail" ou um pull-to-refresh)
 *   e a renovação de token no provedor de identidade na camada de infraestrutura.
 * - Centraliza a verificação transacional de segurança antes do desbloqueio do aplicativo para
 *   as telas operacionais da avicultura (alojamento, manejo diário e escoamento).
 * - Respeita a Inversão de Dependência (DIP), comunicando-se unicamente via [AuthRepositoryPort].
 *
 * @property authRepositoryPort Contrato da porta de saída injetado via construtor.
 */
class ReloadAndCheckEmailVerificationUseCase(
    private val authRepositoryPort: AuthRepositoryPort
) {

    /**
     * Executa a atualização silenciosa dos dados de sessão na porta de saída e avalia o status.
     *
     * @return [Result] encapsulando um [Boolean]:
     * - `true` se o token foi renovado e o e-mail consta agora como oficialmente verificado.
     * - `false` se o produtor ainda não confirmou o e-mail na sua caixa de entrada.
     * - [Result.failure] contendo a exceção semântica em caso de queda de rede na granja ou expiração da sessão.
     */
    suspend operator fun invoke(): Result<Boolean> {
        // Aciona a renovação transacional de token no adaptador e retorna o estado limpo de verificação
        return authRepositoryPort.reloadAndCheckEmailVerification()
    }
}