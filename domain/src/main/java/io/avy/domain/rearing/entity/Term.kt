package io.avy.domain.rearing.entity

import java.text.Normalizer

/** "Vacína " e "vacina" são o mesmo termo. */
fun String.asTerm(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("\\s+"), " ")
        .lowercase()