package io.avy.rearing.contract


sealed interface RearingUiEffect {
    data object BatchDeleted : RearingUiEffect
    class SaveReport(val fileName: String, val bytes: ByteArray) : RearingUiEffect
    data class ShowSnackbar(val message: String) : RearingUiEffect
}