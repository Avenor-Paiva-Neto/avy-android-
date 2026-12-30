package io.avy.core.common.format

import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

object Money {
    /** "1.200,50" vira 120050; texto inválido devolve null. */
    fun parse(text: String): Long? {
        var t = text.replace("R$", "").trim()
        t = when {
            "," in t -> t.replace(".", "").replace(",", ".")
            t.matches(Regex("[1-9]\\d{0,2}(\\.\\d{3})+")) -> t.replace(".", "")
            else -> t
        }
        return t.toBigDecimalOrNull()?.movePointRight(2)?.setScale(0, RoundingMode.HALF_UP)?.toLong()
    }

    fun format(cents: Long): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(cents / 100.0)
}
