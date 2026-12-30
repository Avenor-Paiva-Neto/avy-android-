package io.avy.data.mapper

import io.avy.data.model.FirebaseUserDto
import io.avy.domain.auth.entity.User

/**
 * Objeto responsável por realizar o mapeamento (transformação estrutural) entre os dados brutos
 * de infraestrutura e os modelos puros de negócio do ecossistema Avy.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Atua como uma Camada Anticorrupção (ACL): isola o Domínio das imperfeições, nulidades
 *   e inconsistências de APIs externas (como o SDK do Firebase).
 * - Aplica Programação Defensiva: garante que qualquer dado ausente (`null`) no DTO externo
 *   seja convertido em valores padrão seguros antes de tocar a camada de regras de negócio.
 * - Centraliza a lógica de conversão em funções puras sem estado (stateless e extensões do Kotlin)[cite: 1].
 */
object UserMapper {

    /**
     * Converte um [FirebaseUserDto] capturado da infraestrutura externa para uma entidade pura [User][cite: 1].
     *
     * Regras de Saneamento:
     * - Se `uid` for nulo ou vazio, atribui uma `String` vazia (o domínio rejeitará no método `canAccessOperationalModules()`).
     * - Se `email` for nulo, converte para uma `String` vazia.
     * - Se `creationTimestampMs` for nulo ou zero, assume o timestamp exato do processamento (fallback de segurança).
     *
     * @param dto Objeto de transferência de dados originado pelo provedor de identidade.
     * @return Entidade imutável [User] em conformidade com as regras rigorosas do domínio.
     */
    fun fromDto(dto: FirebaseUserDto): User {
        val sanitizedId = dto.uid?.trim() ?: ""
        val sanitizedEmail = dto.email?.trim() ?: ""
        val sanitizedTimestamp = if (dto.creationTimestampMs != null && dto.creationTimestampMs > 0L) {
            dto.creationTimestampMs
        } else {
            System.currentTimeMillis()
        }

        return User(
            id = sanitizedId,
            email = sanitizedEmail,
            isEmailVerified = dto.isEmailVerified,
            createdAt = sanitizedTimestamp
        )
    }

    /**
     * Função de extensão de utilidade para mapear listas ou fluxos de DTOs de forma declarativa e ergonômica.
     *
     * @return Entidade pura [User] correspondente ao DTO em questão.
     */
    fun FirebaseUserDto.toDomain(): User = fromDto(this)
}