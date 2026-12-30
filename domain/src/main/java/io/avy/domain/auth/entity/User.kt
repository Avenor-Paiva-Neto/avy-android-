package io.avy.domain.auth.entity

/**
 * Entidade de domínio pura que representa o produtor (usuário) autenticado no ecossistema Avy.
 *
 * Em conformidade estrita com a Arquitetura Hexagonal (Ports & Adapters), esta classe:
 * - É 100% imutável (data class exclusivamente com propriedades `val`).
 * - Não possui anotações de frameworks de persistência, serialização ou rede (ex: sem @Entity, @SerializedName ou @Keep).
 * - Desconhece completamente a existência do SDK do Firebase, do Android ou do Jetpack Compose.
 *
 * @property id Identificador único do produtor gerado pelo provedor de identidade, repassado como tipo primitivo puro.
 * @property email Endereço de e-mail institucional ou pessoal vinculado à conta do produtor.
 * @property isEmailVerified Sinalizador de verificação de segurança. Indica se o produtor confirmou a posse do e-mail.
 * @property createdAt Timestamp (em milissegundos UTC) de criação da conta para controle de auditoria e telemetria do lote.
 */
data class User(
    val id: String,
    val email: String,
    val isEmailVerified: Boolean,
    val createdAt: Long
) {
    /**
     * Valida se a conta do produtor atende aos requisitos mínimos de segurança do agronegócio
     * para operar os módulos de manejo diário, alojamento e escoamento.
     *
     * Regra de negócio do Domínio: Uma conta só é considerada operacionalmente ativa se possuir
     * identificadores válidos e o e-mail de segurança estiver estritamente verificado.
     *
     * @return `true` se o usuário puder acessar o sistema; `false` caso necessite ser direcionado
     * à tela de pendência de verificação de e-mail.
     */
    fun canAccessOperationalModules(): Boolean {
        return id.isNotBlank() &&
                email.isNotBlank() &&
                email.contains("@") &&
                isEmailVerified
    }
}
