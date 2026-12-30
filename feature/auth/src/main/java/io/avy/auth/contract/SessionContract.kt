package io.avy.auth.contract

/** O que o app sabe sobre a sessão. */
sealed interface SessionUiState {
    data object Checking : SessionUiState
    data object Authenticated : SessionUiState
    data object Unauthenticated : SessionUiState
}

sealed interface SessionUiEvent {
    data object OnLogout : SessionUiEvent
}

sealed interface SessionUiEffect {
    data object NavigateToAuth : SessionUiEffect
    data class ShowSnackbar(val message: String) : SessionUiEffect
}