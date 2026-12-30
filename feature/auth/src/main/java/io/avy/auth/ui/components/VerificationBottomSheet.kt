package io.avy.auth.ui.components

import io.avy.core.common.designsystem.components.AvyButton
import io.avy.core.common.designsystem.components.AvyButtonStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Componente Compartilhado: O "Pulo do Gato" da retenção de segurança.
 * Pode ser consumido tanto pela `LoginScreen` quanto pela `RegisterScreen`.
 *
 * Padrão de Engenharia:
 * - Totalmente Stateless: Recebe dados e propaga eventos via callbacks.
 * - Estilizado com o Padrão de Impacto (Halo Icon, Botões Ghost e Solid).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationBottomSheet(
    email: String,
    isLoading: Boolean,
    onDismissRequest: () -> Unit,
    onCheckStatus: () -> Unit,
    onResendEmail: () -> Unit,
    onLogout: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        // Usamos Surface para criar elevação e destacar do fundo #121212
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null // Removemos o tracinho superior para um visual mais limpo e imersivo
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 40.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. Ícone com Halo (Inspirado no seu design premium)
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailUnread,
                    contentDescription = "Ícone de E-mail Pendente",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Título Impactante
            Text(
                text = "ACESSO RETIDO",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Aviso Direto exibindo o e-mail do produtor
            Text(
                text = buildAnnotatedString {
                    append("Para garantir a segurança da granja, confirme o link que enviamos para: \n\n")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
                        append(email)
                    }
                },
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // =================================================================
            // BOTÕES VERTICAIS
            // =================================================================

            AvyButton(
                text = "JÁ CONFIRMEI MEU E-MAIL",
                onClick = onCheckStatus,
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            AvyButton(
                text = "REENVIAR LINK",
                onClick = onResendEmail,
                style = AvyButtonStyle.Outlined,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Ação de Fuga (Sair da Conta)
            Text(
                text = "Sair e entrar com outra conta",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error // Cor vermelha sutil para indicar saída/aviso
                ),
                modifier = Modifier
                    .clickable(enabled = !isLoading) { onLogout() }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}