package com.moham.taxi.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.moham.taxi.ui.theme.tabular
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

/**
 * Muestra un importe monetario con cifras tabulares (tnum) para alineación visual limpia.
 */
@Composable
fun CurrencyText(
    amount: Double,
    modifier: Modifier = Modifier,
    prefix: String = "",
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    Text(
        text = "$prefix${formatCurrency(amount)}",
        modifier = modifier,
        style = style.tabular,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}
