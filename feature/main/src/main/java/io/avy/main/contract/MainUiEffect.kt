package io.avy.main.contract

/** Efeitos de navegação entram quando placement e rearing existirem. */
sealed interface MainUiEffect {
    data class ShowSnackbar(val message: String) : MainUiEffect
}