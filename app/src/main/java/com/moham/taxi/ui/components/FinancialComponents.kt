package com.moham.taxi.ui.components

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatea un valor monetario en euros con el formato adecuado.
 */
fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    return format.format(amount)
} 
