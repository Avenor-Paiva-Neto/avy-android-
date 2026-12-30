package io.avy.placement.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import io.avy.domain.placement.entity.AnimalType

@Composable
fun AnimalCarousel(
    animals: List<AnimalType>,
    selected: AnimalType?,
    onSelect: (AnimalType) -> Unit,
    onCreateClick: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(animals, key = { it.id }) { animal ->
            FilterChip(
                selected = animal.id == selected?.id,
                onClick = { onSelect(animal) },
                label = { Text(animal.name) }
            )
        }
        item {
            FilterChip(selected = false, onClick = onCreateClick, label = { Text("+ Criar outro") })
        }
    }
}
