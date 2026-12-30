package io.avy.core.common.designsystem.theme

import androidx.compose.ui.graphics.Color

// 1. FUNDO - Cor de Fundo Principal
// #121212 - Preto profundo
val AvyBackground = Color(0xFF121212)

// 2. PRIMÁRIA - Cor de Ação e Destaques
// #b0d347 - Verde lima / amarelo vibrante (Usado no botão "Entrar", borda do E-mail)
val AvyPrimary = Color(0xFFb0D347)

// 3. SECUNDÁRIA - Suporte a ação secundário
// #535d70 - Azul-cinza escuro (Usado para ações de suporte ou estados menos ativos)
val AvySecondary = Color(0xFF535D70)

// 4. BORDA & AÇÕES MÍNIMAS
// #bebebe - Cinza claro (Usado para bordas e textos de botões secundários, como "Loguin" e "Suporte")
val AvyBorder = Color(0xFFBEBEBE)

// 5. SUPERFÍCIE SECUNDÁRIA - Cor base para item de destaque secundário
// #222222 - Cinza muito escuro (Usado para o preenchimento sutil de inputs ou cards secundários)
val AvySurface = Color(0xFF222222)

// 6. TEXTO PRINCIPAL - Branco para textos e destaques
// #ffffff - Branco puro
val AvyText = Color(0xFFFFFFFF)

// 7. TEXTO OPACADO - Uma variação para legendas ou placeholders
val AvyTextDimmed = AvyText.copy(alpha = 0.6f)

// 8. SUPERFÍCIE CLARA - Blocos de indicadores e avatar
val AvySurfaceHigh = Color(0xFF393939)