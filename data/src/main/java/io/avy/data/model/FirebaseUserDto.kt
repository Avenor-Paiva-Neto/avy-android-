package io.avy.data.model

/**
 * Objeto de Transferência de Dados (DTO) que representa os dados brutos de autenticação
 * capturados da camada de infraestrutura (Firebase SDK).
 *
 * Em conformidade com a Arquitetura Hexagonal:
 * - Esta classe pertence exclusivamente à camada `data/auth/model/`.
 * - Funciona como um anteparo anti-corrupção (Anti-Corruption Layer - ACL): se a estrutura ou a
 *   nomenclatura do provedor externo (Firebase, Auth0, Supabase) mudar no futuro, apenas este DTO
 *   e seu respectivo Mapper serão atualizados, mantendo a entidade pura [io.avy.domain.auth.entity.User] intacta.
 *
 * @property uid Identificador único de recurso gerado pelo servidor de identidade.
 * @property email Endereço de e-mail bruto associado à conta externa.
 * @property isEmailVerified Estado bruto booleano retornado pelo provedor indicando se o e-mail foi confirmado.
 * @property creationTimestampMs Carimbo de data/hora (em milissegundos UTC) de criação do registro bruto no servidor.
 */
data class FirebaseUserDto(
    val uid: String?,
    val email: String?,
    val isEmailVerified: Boolean,
    val creationTimestampMs: Long?
)