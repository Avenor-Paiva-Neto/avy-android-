package io.avy.data

import io.avy.data.mapper.UserMapper.toDomain
import io.avy.data.model.FirebaseUserDto
import io.avy.domain.auth.entity.AuthStatus
import io.avy.domain.auth.entity.User
import io.avy.domain.auth.port.AuthRepositoryPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Contrato de abstração da fonte de dados remota (Remote Data Source) para operações de autenticação.
 *
 * Padrão de Engenharia (Hexagonal / Clean Architecture):
 * - Esta interface pertence estritamente à camada `data`, atuando como a fronteira para a infraestrutura.
 * - A implementação concreta deste contrato residirá na pasta `infra/firebase/auth/`, onde o SDK
 *   real do Firebase será importado e manipulado.
 * - Esta estratégia garante que o [AuthRepositoryImpl] permaneça 100% limpo, testável via mocks e sem
 *   qualquer acoplamento com bibliotecas externas ou com o pacote `com.google.firebase`.
 */
interface AuthRemoteDataSource {
    suspend fun register(email: String, pass: String): Result<FirebaseUserDto>
    suspend fun login(email: String, pass: String): Result<FirebaseUserDto>
    suspend fun sendVerificationEmail(): Result<Unit>
    suspend fun reloadAndCheckVerification(): Result<Boolean>
    suspend fun logout(): Result<Unit>
    fun observeUser(): Flow<FirebaseUserDto?>
}

/**
 * Adaptador de Gerenciamento de Dados que implementa a Porta de Saída do domínio ([AuthRepositoryPort]).
 *
 * Responsabilidade Técnica no ecossistema Avy:
 * - Atua como o intermediário que transforma dados brutos externos ([FirebaseUserDto]) em objetos
 *   de negócio puros ([User]).
 * - Encapsula e trata falhas de requisições, garantindo a consistência transacional do fluxo.
 *
 * @property remoteDataSource Contrato da fonte de dados remota implementado pela pasta `infra/firebase/auth/`.
 */
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource
) : AuthRepositoryPort {

    override suspend fun registerWithEmail(email: String, password: String): Result<User> {
        return remoteDataSource.register(email, password).mapCatching { dto ->
            dto.toDomain()
        }
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return remoteDataSource.login(email, password).mapCatching { dto ->
            dto.toDomain()
        }
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return remoteDataSource.sendVerificationEmail()
    }

    override suspend fun reloadAndCheckEmailVerification(): Result<Boolean> {
        return remoteDataSource.reloadAndCheckVerification()
    }

    override suspend fun logout(): Result<Unit> {
        return remoteDataSource.logout()
    }

    override fun observeAuthStatus(): Flow<AuthStatus> {
        return remoteDataSource.observeUser().map { dto ->
            if (dto == null) {
                AuthStatus.Unauthenticated()
            } else {
                val user = dto.toDomain()
                // Regra de transição de estado da sessão de segurança da granja
                if (!user.isEmailVerified) {
                    AuthStatus.PendingEmailVerification(user)
                } else {
                    AuthStatus.Authenticated(user)
                }
            }
        }
    }
}