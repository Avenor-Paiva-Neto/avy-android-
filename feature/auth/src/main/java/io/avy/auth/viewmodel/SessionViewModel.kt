package io.avy.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.avy.auth.contract.SessionUiEffect
import io.avy.auth.contract.SessionUiEvent
import io.avy.auth.contract.SessionUiState
import io.avy.domain.auth.entity.AuthStatus
import io.avy.domain.auth.usecase.LogoutUseCase
import io.avy.domain.auth.usecase.ObserveAuthStatusUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Informa se há sessão ativa e executa o logout. */
@HiltViewModel
class SessionViewModel @Inject constructor(
    observeAuthStatusUseCase: ObserveAuthStatusUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val uiState: StateFlow<SessionUiState> = observeAuthStatusUseCase()
        .map { status ->
            when (status) {
                is AuthStatus.Initial -> SessionUiState.Checking
                is AuthStatus.Authenticated -> SessionUiState.Authenticated
                is AuthStatus.PendingEmailVerification,
                is AuthStatus.Unauthenticated -> SessionUiState.Unauthenticated
            }
        }
        .catch { emit(SessionUiState.Unauthenticated) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionUiState.Checking)

    private val _uiEffect = Channel<SessionUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onEvent(event: SessionUiEvent) {
        when (event) {
            SessionUiEvent.OnLogout -> logout()
        }
    }

    private fun logout() {
        viewModelScope.launch {
            logoutUseCase().fold(
                onSuccess = { _uiEffect.send(SessionUiEffect.NavigateToAuth) },
                onFailure = { error ->
                    _uiEffect.send(
                        SessionUiEffect.ShowSnackbar(error.message ?: "Falha ao desconectar.")
                    )
                }
            )
        }
    }
}