package io.avy.main.orchestrator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.avy.main.contract.MainUiEvent

/** Estado temporário da tela: busca e painel da conta. */
@Stable
class MainOrchestrator(
    searchOpen: Boolean = false,
    text: String = "",
    expandedId: String? = null
) {
    var isSearchOpen by mutableStateOf(searchOpen)
        private set

    var searchText by mutableStateOf(text)
        private set

    var isAccountSheetOpen by mutableStateOf(false)
        private set

    /** Só um cartão fica aberto por vez. */
    var expandedBatchId by mutableStateOf(expandedId)
        private set

    fun toggleBatch(batchId: String) {
        expandedBatchId = if (expandedBatchId == batchId) null else batchId
    }

    fun toggleSearch(onSendEvent: (MainUiEvent) -> Unit) {
        isSearchOpen = !isSearchOpen
        if (!isSearchOpen) onSearchChanged("", onSendEvent)
    }

    fun onSearchChanged(newText: String, onSendEvent: (MainUiEvent) -> Unit) {
        searchText = newText
        onSendEvent(MainUiEvent.OnSearchChanged(newText))
    }

    fun setAccountSheetVisibility(isOpen: Boolean) {
        isAccountSheetOpen = isOpen
    }

    companion object {
        // Mantém a busca e o cartão aberto quando o celular é girado
        val Saver: Saver<MainOrchestrator, Any> = listSaver(
            save = { listOf(it.isSearchOpen, it.searchText, it.expandedBatchId.orEmpty()) },
            restore = {
                MainOrchestrator(
                    searchOpen = it[0] as Boolean,
                    text = it[1] as String,
                    expandedId = (it[2] as String).ifEmpty { null }
                )
            }
        )
    }
}

@Composable
fun rememberMainOrchestrator(): MainOrchestrator =
    rememberSaveable(saver = MainOrchestrator.Saver) { MainOrchestrator() }