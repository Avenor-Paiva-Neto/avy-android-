package io.avy.main.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.avy.main.contract.BatchStatus
import io.avy.main.contract.BatchUiModel
import java.text.NumberFormat
import java.util.Locale

private val Brazil = Locale.forLanguageTag("pt-BR")

private fun formatInteger(value: Long): String =
    NumberFormat.getIntegerInstance(Brazil).format(value)

/** Cartão retrátil: a seta abre os detalhes, o toque no cartão abre o lote. */
@Composable
fun BatchCard(
    batch: BatchUiModel,
    expanded: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val dimmed = colors.onSurface.copy(alpha = 0.7f)
    val statusColor = if (batch.status == BatchStatus.ACTIVE) colors.primary else dimmed
    val arrowAngle by animateFloatAsState(if (expanded) 180f else 0f, label = "seta")
    val barHeight by animateDpAsState(if (expanded) 10.dp else 4.dp, label = "barra")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(colors.secondary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = batch.typeCode,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSecondary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = batch.name,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = batch.status.label,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = statusColor,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${batch.typeName} início ${batch.startDate}",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = dimmed
                )
            }
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Recolher" else "Expandir",
                    modifier = Modifier.size(30.dp).rotate(arrowAngle)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "DIA ${batch.currentDay} de ${batch.totalDays}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Faltam ${batch.remainingDays}", fontSize = 13.sp, color = dimmed)
            }
        }

        BatchProgressBar(progress = batch.progress, height = barHeight)

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier.padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatchMetric(
                    value = formatInteger(batch.aliveBirds.toLong()),
                    label = "Vivas",
                    modifier = Modifier.weight(1f)
                )
                BatchMetric(
                    value = "${batch.viabilityPercent}%",
                    label = "Viabilidade",
                    modifier = Modifier.weight(1f)
                )
                BatchMetric(
                    value = "R$" + formatInteger(batch.costsInCents / 100),
                    label = "Custos",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}