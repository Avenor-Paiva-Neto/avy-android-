package io.avy.placement.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

/** Campo que abre e fecha a lista de animais. */
@Composable
fun AnimalField(selected: String?, isOpen: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(56.dp)
    ) {
        Text(
            text = (selected ?: "Escolher animal") + if (isOpen) "  ▲" else "  ▼",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 16.sp
        )
    }
}
