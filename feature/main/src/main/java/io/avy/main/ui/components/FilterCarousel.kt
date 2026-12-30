package io.avy.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.avy.main.contract.BatchFilter

/** Os três filtros lado a lado, com o do meio mais baixo. */
@Composable
fun FilterCarousel(
    counts: Map<BatchFilter, Int>,
    selected: BatchFilter,
    onSelect: (BatchFilter) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth().height(224.dp).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BatchFilter.entries.forEachIndexed { index, filter ->
            val isSelected = filter == selected

            Column(
                modifier = Modifier
                    .padding(top = if (index == 1) 24.dp else 0.dp)
                    .weight(1f)
                    .height(200.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .selectable(selected = isSelected, onClick = { onSelect(filter) })
                    .padding(top = 18.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = (counts[filter] ?: 0).toString(),
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = filter.label,
                    fontSize = if (filter.label.length > 6) 13.sp else 18.sp,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.primary else colors.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text(
                            text = "SL",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.background
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSecondary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
    }
}