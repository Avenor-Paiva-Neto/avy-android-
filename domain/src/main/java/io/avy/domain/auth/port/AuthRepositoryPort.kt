package io.avy.domain.auth.port

import io.avy.domain.auth.entity.AuthStatus
import io.avy.domain.auth.entity.User
import kotlinx.coroutines.flow.Flow

/**
 * Porta de Saída (Output/Driven Port) do sistema de autenticação no ecossistema Avy.
 *
 * Pelo contrato da Arquitetura Hexagonal:
 * - Esta interface pertence exclusivamente à camada de Domínio (`domain/auth/port/`).
 * - Define O QUE o domínio precisa que a infraestrutura faça, sem se importar COMO será feito.
 * - É agnóstica de tecnologia: desconhece Firebase, tokens JWT nativos, SharedPreferences ou APIs REST.
 * - Utiliza [Result] do próprio Kotlin para encapsular sucessos e falhas, evitando que exceções
 *   técnicas externas (ex: FirebaseAuthException) rompam a fronteira e explodam no domínio ou na UI sem tratamento.
 */
interface AuthRepositoryPort {

    /**
     * Realiza o cadastro de um novo produtor utilizando credenciais de e-mail e senha.
     *
     * @param email Endereço de e-mail válido repassado pelo caso de uso.
     * @param password Senha em texto plano (a criptografia/hash é responsabilidade do provedor externo na camada infra).
     * @return [Result] encapsulando a entidade [User] recém-criada em caso de sucesso,
     * ou a falha com a justificativa de erro do domínio/adaptador.
     */
    suspend fun registerWithEmail(email: String, password: String): Result<User>

    /**
     * Autentica um produtor existente no sistema utilizando e-mail e senha.
     *
     * @param email Endereço de e-mail cadastrado.
     * @param password Senha do usuário.
     * @return [Result] encapsulando a entidade [User] autenticada em caso de sucesso.
     */
    suspend fun loginWithEmail(email: String, password: String): Result<User>

    /**
     * Solicita o envio de um e-mail com link criptografado de verificação para o endereço
     * vinculado ao usuário atualmente autenticado na sessão ativa.
     *
     * @return [Result.success] com [Unit] se o e-mail foi enfileirado/disparado com sucesso pelo provedor,
     * ou [Result.failure] em caso de bloqueio de requisição ou sessão inválida.
     */
    suspend fun sendEmailVerification(): Result<Unit>

    /**
     * Força uma atualização (reload) silenciosa no estado do usuário no provedor de identidade
     * para verificar se o link do e-mail de confirmação foi clicado desde a última checagem.
     *
     * @return [Result] encapsulando um [Boolean]: `true` se o e-mail estiver confirmado; `false` caso contrário.
     */
    suspend fun reloadAndCheckEmailVerification(): Result<Boolean>

    /**
     * Encerra a sessão ativa do usuário localmente e no provedor externo, revogando o acesso aos
     * módulos operacionais (alojamento, manejo e escoamento).
     *
     * @return [Result.success] com [Unit] ao concluir a desconexão com segurança.
     */
    suspend fun logout(): Result<Unit>

    /**
     * Retorna um fluxo reativo contínuo ([Flow]) que emite as transições de estado da sessão
     * do usuário ([AuthStatus]) em tempo real.
     *
     * Este fluxo é consumido pelo caso de uso de observabilidade e permite que a camada de orquestração
     * ou o Navigation Host redirecione o produtor instantaneamente caso sua sessão expire,
     * seja invalidada ou quando a verificação de e-mail for concluída.
     *
     * @return [Flow] emitindo objetos do contrato imutável [AuthStatus].
     */
    fun observeAuthStatus(): Flow<AuthStatus>
}