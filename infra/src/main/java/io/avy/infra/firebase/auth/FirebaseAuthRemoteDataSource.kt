package io.avy.infra.firebase.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import io.avy.data.AuthRemoteDataSource
import io.avy.data.model.FirebaseUserDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Adaptador do Firebase Authentication: converte o usuário do SDK em DTO
 * e traduz as falhas para mensagens em português.
 */
class FirebaseAuthRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRemoteDataSource {

    override suspend fun register(email: String, pass: String): Result<FirebaseUserDto> = safeCall {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
        requireNotNull(result.user) { "Usuário não retornado" }.toDto()
    }

    override suspend fun login(email: String, pass: String): Result<FirebaseUserDto> = safeCall {
        val result = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
        requireNotNull(result.user) { "Usuário não retornado" }.toDto()
    }

    override suspend fun sendVerificationEmail(): Result<Unit> = safeCall {
        currentUser().sendEmailVerification().await()
        Unit
    }

    override suspend fun reloadAndCheckVerification(): Result<Boolean> = safeCall {
        currentUser().reload().await()
        val user = currentUser()
        if (user.isEmailVerified) {
            // Renova o token para o servidor enxergar o e-mail como verificado
            user.getIdToken(true).await()
        }
        user.isEmailVerified
    }

    override suspend fun logout(): Result<Unit> = safeCall {
        firebaseAuth.signOut()
    }

    override fun observeUser(): Flow<FirebaseUserDto?> = callbackFlow {
        // IdTokenListener também avisa quando o token é renovado
        val listener = FirebaseAuth.IdTokenListener { auth ->
            trySend(auth.currentUser?.toDto())
        }
        firebaseAuth.addIdTokenListener(listener)
        awaitClose { firebaseAuth.removeIdTokenListener(listener) }
    }.distinctUntilChanged()

    private fun currentUser(): FirebaseUser =
        checkNotNull(firebaseAuth.currentUser) { "Sessão não encontrada" }

    private fun FirebaseUser.toDto() = FirebaseUserDto(
        uid = uid,
        email = email,
        isEmailVerified = isEmailVerified,
        creationTimestampMs = metadata?.creationTimestamp
    )

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(translate(e), e))
        }

    private fun translate(error: Exception): String = when (error) {
        is FirebaseNetworkException ->
            "Sem conexão. Verifique a internet e tente novamente."
        is FirebaseTooManyRequestsException ->
            "Muitas tentativas. Aguarde alguns minutos."
        is IllegalStateException ->
            "Sua sessão expirou. Entre novamente."
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_INVALID_EMAIL" -> "O e-mail informado é inválido."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Este e-mail já está em uso."
            "ERROR_WEAK_PASSWORD" -> "A senha é muito fraca."
            "ERROR_WRONG_PASSWORD",
            "ERROR_USER_NOT_FOUND",
            "ERROR_INVALID_CREDENTIAL" -> "E-mail ou senha incorretos."
            "ERROR_USER_DISABLED" -> "Esta conta foi desativada."
            "ERROR_USER_TOKEN_EXPIRED" -> "Sua sessão expirou. Entre novamente."
            "ERROR_OPERATION_NOT_ALLOWED" -> "Login por e-mail não está ativado."
            else -> "Não foi possível autenticar. Tente novamente."
        }
        else -> "Algo deu errado. Tente novamente."
    }
}