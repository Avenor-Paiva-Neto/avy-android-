package io.avy.auth.ui

import io.avy.auth.ui.components.AvyHeader
import io.avy.core.common.designsystem.components.AvyButton
import io.avy.core.common.designsystem.components.AvyButtonStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Tela agnóstica de introdução (IntroRoute) do módulo de Identidade.
 *
 * Padrão de Engenharia (Atomic Design / UI):
 * - Puramente visual (Stateless), sem dependência de ViewModels.
 * - Consome estritamente as primitivas do módulo `core:designsystem` via MaterialTheme.
 */
@Composable
fun IntroScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
        ) {
            // Container superior (ocupa todo o espaço disponível empurrando os botões para baixo)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                IntroHeader()
            }

            // Container inferior com os botões lado a lado (Row)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                AvyButton(
                    text = "LOGIN",
                    onClick = onNavigateToLogin,
                    style = AvyButtonStyle.Outlined,
                    modifier = Modifier.weight(1f)
                )

                AvyButton(
                    text = "CADASTRAR",
                    onClick = onNavigateToRegister,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun IntroHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        AvyHeader(
            title = "EI VOCÊ",
            slogan = "É UM GRANDE PASSO ESTAR\nAQUI!"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Badge de Identificação (Alinhado à direita)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AVÍCOLA",

                    color = MaterialTheme.colorScheme.background,
                    fontWeight = FontWeight.Black,
                    fontSize = MaterialTheme.typography.labelMedium.fontSize
                )
            }
        }
    }
}