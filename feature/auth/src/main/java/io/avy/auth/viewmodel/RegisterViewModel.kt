package io.avy.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.auth.contract.RegisterUiEffect
import io.avy.auth.contract.RegisterUiEvent
import io.avy.auth.contract.RegisterUiState
import io.avy.domain.auth.usecase.LogoutUseCase
import io.avy.domain.auth.usecase.RegisterWithEmailUseCase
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
 * Motor de Apresentação Reativo (MVI) exclusivo para o fluxo de Cadastro.
 *
 * Padrão de Engenharia (SRP / MVI / Arquitetura Hexagonal):
 * - Isolado do antigo monólito `AuthViewModel`, processando apenas o provisionamento
 *   de novas contas para a plataforma Avy.
 * - Desconhece a validação do campo "Confirmar Senha" (delegada ao `RegisterOrchestrator`).
 * - Consome estritamente os UseCases do domínio, sem acoplamento com o framework Android.
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerWithEmailUseCase: RegisterWithEmailUseCase,
    private val sendEmailVerificationUseCase: SendEmailVerificationUseCase,
    private val reloadAndCheckEmailVerificationUseCase: ReloadAndCheckEmailVerificationUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    // =========================================================================
    // ESTADO AUTORITATIVO E EFEITOS COLATERAIS (MVI CORE)
    // =========================================================================

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<RegisterUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    // Email retido em memória transitória para a tela de verificação
    private var pendingVerificationEmail: String = ""

    // =========================================================================
    // DISPATCHER DE INTENÇÕES
    // =========================================================================

    fun onEvent(event: RegisterUiEvent) {
        when (event) {
            is RegisterUiEvent.OnSubmit -> handleRegister(event.email, event.password)
            is RegisterUiEvent.OnResendVerificationEmail -> handleResendVerification()
            is RegisterUiEvent.OnCheckVerificationStatus -> handleCheckVerification()
            is RegisterUiEvent.OnLogout -> handleLogout()
            is RegisterUiEvent.OnDismissError -> dismissError()
        }
    }

    // =========================================================================
    // PROCESSADORES DE CASOS DE USO (DOMÍNIO)
    // =========================================================================

    private fun handleRegister(email: String, password: String) {
        _uiState.value = RegisterUiState.Loading

        viewModelScope.launch {
            registerWithEmailUseCase(email, password).fold(
                onSuccess = { user ->
                    pendingVerificationEmail = user.email

                    // Conforme a regra de negócio do Avy, disparamos o e-mail logo após criar a conta.
                    sendEmailVerificationUseCase().fold(
                        onSuccess = {
                            // O Pulo do Gato: Aciona a UI para erguer o Modal Bottom Sheet
                            _uiState.value = RegisterUiState.RequiresVerification(user.email)
                            _uiEffect.send(RegisterUiEffect.ShowSnackbar("Conta criada! Enviamos um link de confirmação para o seu e-mail."))
                        },
                        onFailure = { error ->
                            // Mesmo que o e-mail secundário falhe em ser enviado, a conta foi criada.
                            // Retemos na tela de verificação permitindo que ele clique em "Reenviar".
                            _uiState.value = RegisterUiState.RequiresVerification(user.email)
                            _uiEffect.send(RegisterUiEffect.ShowSnackbar(error.message ?: "Conta criada, mas falhamos ao enviar o link. Tente reenviar.", isError = true))
                        }
                    )
                },
                onFailure = { error ->
                    val message = error.message ?: "Falha ao provisionar nova conta."
                    _uiState.value = RegisterUiState.Error(message)
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar(message, isError = true))
                }
            )
        }
    }

    private fun handleResendVerification() {
        _uiState.value = RegisterUiState.Loading

        viewModelScope.launch {
            sendEmailVerificationUseCase().fold(
                onSuccess = {
                    _uiState.value = RegisterUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar("E-mail de verificação reenviado com sucesso!"))
                },
                onFailure = { error ->
                    _uiState.value = RegisterUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar(error.message ?: "Falha ao reenviar e-mail.", isError = true))
                }
            )
        }
    }

    private fun handleCheckVerification() {
        _uiState.value = RegisterUiState.Loading

        viewModelScope.launch {
            reloadAndCheckEmailVerificationUseCase().fold(
                onSuccess = { isVerified ->
                    if (isVerified) {
                        _uiState.value = RegisterUiState.Authenticated("verified_user")
                        _uiEffect.send(RegisterUiEffect.NavigateToMain)
                    } else {
                        _uiState.value = RegisterUiState.RequiresVerification(pendingVerificationEmail)
                        _uiEffect.send(RegisterUiEffect.ShowSnackbar("O e-mail ainda não foi confirmado. Verifique sua caixa de entrada.", isError = true))
                    }
                },
                onFailure = { error ->
                    _uiState.value = RegisterUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar(error.message ?: "Falha ao verificar status.", isError = true))
                }
            )
        }
    }

    private fun handleLogout() {
        _uiState.value = RegisterUiState.Loading

        viewModelScope.launch {
            logoutUseCase().fold(
                onSuccess = {
                    pendingVerificationEmail = ""
                    _uiState.value = RegisterUiState.Idle
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar("Sessão revogada com sucesso."))
                },
                onFailure = { error ->
                    _uiState.value = RegisterUiState.RequiresVerification(pendingVerificationEmail)
                    _uiEffect.send(RegisterUiEffect.ShowSnackbar(error.message ?: "Falha ao desconectar.", isError = true))
                }
            )
        }
    }

    private fun dismissError() {
        if (_uiState.value is RegisterUiState.Error) {
            _uiState.value = RegisterUiState.Idle
        }
    }
}