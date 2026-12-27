package com.moham.taxi.ui.components

import java.text.NumberFormat
import java.util.Locale

private val cachedCurrencyFormatter = ThreadLocal<Pair<Locale, NumberFormat>>()

/**
 * Formatea un valor monetario con el formato de moneda del locale actual,
 * reutilizando el NumberFormat por hilo para evitar asignaciones en cada recomposición.
 */
fun formatCurrency(amount: Double): String {
    val locale = Locale.getDefault()
    val cached = cachedCurrencyFormatter.get()
    val format = if (cached != null && cached.first == locale) {
        cached.second
    } else {
        NumberFormat.getCurrencyInstance(locale).also {
            cachedCurrencyFormatter.set(locale to it)
        }
    }
    return format.format(amount)
}
