package io.avy.core.common.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class AvyButtonStyle { Primary, Secondary, Outlined }

/** Botão padrão do Avy: formato pílula, 56 dp de altura e estado de carregamento. */
@Composable
fun AvyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AvyButtonStyle = AvyButtonStyle.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val container = when (style) {
        AvyButtonStyle.Primary -> colors.primary
        AvyButtonStyle.Secondary -> colors.secondary
        AvyButtonStyle.Outlined -> Color.Transparent
    }
    val content = when (style) {
        AvyButtonStyle.Primary -> colors.onPrimary
        AvyButtonStyle.Secondary -> colors.onSecondary
        AvyButtonStyle.Outlined -> colors.onBackground
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.height(56.dp),
        shape = CircleShape,
        border = if (style == AvyButtonStyle.Outlined) BorderStroke(1.dp, colors.outline) else null,
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = container.alpha * 0.5f),
            disabledContentColor = content.copy(alpha = 0.6f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = content,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                maxLines = 1,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}