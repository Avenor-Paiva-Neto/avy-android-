package io.avy.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.auth.contract.LoginUiEffect
import io.avy.auth.contract.LoginUiEvent
import io.avy.auth.contract.LoginUiState
import io.avy.domain.auth.usecase.LoginWithEmailUseCase
import io.avy.domain.auth.usecase.LogoutUseCase
import io.avy.domain.auth.usecase.ReloadAndCheckEmailVerificationUseCase
import io.avy.domain.auth.usecase.SendEmailVerificationUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Motor de Apresentação Reativo (MVI) exclusivo para o fluxo de Login.
 *
 * Padrão de Engenharia (SRP / MVI / Arquitetura Hexagonal):
 * - Isolado do antigo monólito `AuthViewModel`, processando apenas a entrada de contas existentes.
 * - Desconhece regras de validação de UI (delegadas ao `LoginOrchestrator`).
 * - Consome estritamente os UseCases do domínio, sem acoplamento com o framework Android (exceto o lifecycle da ViewModel).
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginWithEmailUseCase: LoginWithEmailUseCase,
    private val sendEmailVerificationUseCase: SendEmailVerificationUseCase,
    private val reloadAndCheckEmailVerificationUseCase: ReloadAndCheckEmailVerificationUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    // =========================================================================
    // ESTADO AUTORITATIVO E EFEITOS COLATERAIS (MVI CORE)
    // =========================================================================

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<LoginUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    // Email retido em memória transitória caso o usuário caia na regra de segurança
    private var pendingVerificationEmail: String = ""

    // =========================================================================
    // DISPATCHER DE INTENÇÕES
    // =========================================================================

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.OnSubmit -> handleLogin(event.email, event.password)
            is LoginUiEvent.OnResendVerificationEmail -> handleResendVerification()
            is LoginUiEvent.OnCheckVerificationStatus -> handleCheckVerification()
            is LoginUiEvent.OnLogout -> handleLogout()
            is LoginUiEvent.OnDismissError -> dismissError()
        }
    }

    // =========================================================================
    // PROCESSADORES DE CASOS DE USO (DOMÍNIO)
    // =========================================================================

    private fun handleLogin(email: String, password: String) {
        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            loginWithEmailUseCase(email, password).fold(
                onSuccess = { user ->
                    // Regra de Segurança Innegociável do Agronegócio
                    if (user.isEmailVerified) {
                        _uiState.value = LoginUiState.Authenticated(user.id)
                        _uiEffect.send(LoginUiEffect.NavigateToMain)
                    } else {
                        // O Pulo do Gato: Aciona a UI para erguer o Modal Bottom Sheet reativamente
                        pendingVerificationEmail = user.email
                        _uiState.value = LoginUiState.RequiresVerification(user.email)
                        _uiEffect.send(LoginUiEffect.ShowSnackbar("Confirme seu e-mail para acessar os lotes da granja.", isError = true))
                    }
                },
                onFailure = { error ->
                    val message = error.message ?: "Falha ao autenticar."
                    _uiState.value = LoginUiState.Error(message)
                    _uiEffect.send(LoginUiEffect.ShowSnackbar(message, isError = true))
                }
            )
        }
    }

    private fun handleResendVerification() {
        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            sendEmailVerificationUseCase().fold(
                onSuccess = {
                    _uiState.value = LoginUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(LoginUiEffect.ShowSnackbar("E-mail de verificação reenviado com sucesso!"))
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(LoginUiEffect.ShowSnackbar(error.message ?: "Falha ao reenviar e-mail.", isError = true))
                }
            )
        }
    }

    private fun handleCheckVerification() {
        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            reloadAndCheckEmailVerificationUseCase().fold(
                onSuccess = { isVerified ->
                    if (isVerified) {
                        // Sincronização aprovada, libera o acesso da granja
                        _uiState.value = LoginUiState.Authenticated("verified_user")
                        _uiEffect.send(LoginUiEffect.NavigateToMain)
                    } else {
                        _uiState.value = LoginUiState.RequiresVerification(pendingVerificationEmail)
                        _uiEffect.send(LoginUiEffect.ShowSnackbar("O e-mail ainda não foi confirmado. Verifique sua caixa de entrada.", isError = true))
                    }
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(LoginUiEffect.ShowSnackbar(error.message ?: "Falha ao verificar status.", isError = true))
                }
            )
        }
    }

    private fun handleLogout() {
        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            logoutUseCase().fold(
                onSuccess = {
                    pendingVerificationEmail = ""
                    _uiState.value = LoginUiState.Idle
                    _uiEffect.send(LoginUiEffect.ShowSnackbar("Sessão revogada com sucesso."))
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(LoginUiEffect.ShowSnackbar(error.message ?: "Falha ao desconectar.", isError = true))
                }
            )
        }
    }

    private fun dismissError() {
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }
}