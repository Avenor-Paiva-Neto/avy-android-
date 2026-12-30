package io.avy.rearing.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import io.avy.domain.rearing.entity.CostEntry
import io.avy.domain.rearing.entity.CostItem
import io.avy.domain.rearing.entity.Sector
import io.avy.core.common.format.Money
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Setor retrátil com as pílulas e os últimos lançamentos. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectorCard(
    sector: Sector,
    isOpen: Boolean,
    items: List<CostItem>,
    entries: List<CostEntry>,
    onToggle: () -> Unit,
    onRepeat: (CostItem) -> Unit,
    onNew: () -> Unit,
    onEdit: (CostEntry) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(sector.label, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    Money.format(entries.sumOf { it.amountCents }) + if (isOpen) "  ▲" else "  ▼",
                    fontSize = 13.sp
                )
            }
            if (isOpen) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEach { item ->
                        Button(
                            onClick = { onRepeat(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) { Text("${item.name}  +", fontSize = 14.sp) }
                    }
                    OutlinedButton(onClick = onNew) { Text("+ novo custo", fontSize = 14.sp) }
                }
                val date = SimpleDateFormat("dd/MM", Locale.forLanguageTag("pt-BR"))
                entries.sortedByDescending { it.occurredAt }.take(5).forEach { entry ->
                    val name = items.firstOrNull { it.id == entry.itemId }?.name.orEmpty()
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onEdit(entry) }.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(date.format(Date(entry.occurredAt)), fontSize = 13.sp)
                        Text(listOfNotNull(name, entry.product).joinToString(" "), fontSize = 13.sp)
                        Text(Money.format(entry.amountCents) + "  ✎", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}