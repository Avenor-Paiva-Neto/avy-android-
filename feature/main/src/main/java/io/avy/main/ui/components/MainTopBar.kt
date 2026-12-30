package io.avy.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Avatar à esquerda e busca presa à borda direita. */
@Composable
fun MainTopBar(
    initials: String,
    isSearchOpen: Boolean,
    searchText: String,
    onAvatarClick: () -> Unit,
    onSearchToggle: () -> Unit,
    onSearchChange: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClickLabel = "Abrir conta", onClick = onAvatarClick),
                contentAlignment = Alignment.Center
            ) {
                Text(text = initials, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onSearchToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSearchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (isSearchOpen) "Fechar busca" else "Buscar lote",
                    tint = MaterialTheme.colorScheme.background,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        if (isSearchOpen) {
            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchChange,
                label = { Text("BUSCAR LOTE") },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }
}