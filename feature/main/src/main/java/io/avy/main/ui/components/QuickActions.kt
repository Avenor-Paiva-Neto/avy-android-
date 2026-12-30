package io.avy.main.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Os dois atalhos do topo: novo lote e notificações. */
@Composable
fun QuickActions(onAddClick: () -> Unit, onNotificationsClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ActionBlob(
            icon = Icons.Rounded.Add,
            description = "Adicionar lote",
            background = colors.secondary,
            iconColor = colors.onSecondary,
            onClick = onAddClick,
            modifier = Modifier.weight(1f)
        )
        ActionBlob(
            icon = Icons.Rounded.Notifications,
            description = "Notificações",
            background = colors.surface,
            iconColor = colors.primary,
            onClick = onNotificationsClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActionBlob(
    icon: ImageVector,
    description: String,
    background: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.075f)
            .drawBehind {
                // Cápsula inclinada, como no design
                val capsule = Size(size.width * 1.035f, size.height * 0.875f)
                rotate(degrees = 32f) {
                    drawRoundRect(
                        color = background,
                        topLeft = Offset(
                            (size.width - capsule.width) / 2,
                            (size.height - capsule.height) / 2
                        ),
                        size = capsule,
                        cornerRadius = CornerRadius(capsule.height / 2)
                    )
                }
            }
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = iconColor,
            modifier = Modifier.size(80.dp)
        )
    }
}