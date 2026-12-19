package com.moham.taxi.utils

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Tarifas oficiales del taxi del Área de Prestación Conjunta de Madrid
 * utilizadas en la calculadora de presupuestos.
 */
data class MadridTariffRates(
    val year: Int,
    val t1Base: Double,
    val t1PerKm: Double,
    val t2Base: Double,
    val t2PerKm: Double,
    val t3Min: Double,
    val t3IncludedKm: Double,
    val t4Fixed: Double,
    val t7Min: Double,
    val t7IncludedKm: Double
) {
    fun perKm(isWorkday: Boolean): Double = if (isWorkday) t1PerKm else t2PerKm
}

object MadridTariffs {
    private const val MADRID_TIME_ZONE_ID = "Europe/Madrid"
    private const val RATES_2027_START_YEAR = 2027

    val RATES_2026 = MadridTariffRates(
        year = 2026,
        t1Base = 2.55,
        t1PerKm = 1.40,
        t2Base = 3.20,
        t2PerKm = 1.60,
        t3Min = 22.0,
        t3IncludedKm = 9.0,
        t4Fixed = 33.0,
        t7Min = 8.0,
        t7IncludedKm = 1.45
    )

    // Entrada en vigor: 01/01/2027 00:00:00 (hora peninsular de Madrid)
    val RATES_2027 = MadridTariffRates(
        year = 2027,
        t1Base = 2.60,
        t1PerKm = 1.50,
        t2Base = 3.25,
        t2PerKm = 1.70,
        t3Min = 22.0,
        t3IncludedKm = 9.0,
        t4Fixed = 34.0,
        t7Min = 8.50,
        t7IncludedKm = 1.45
    )

    /**
     * Devuelve las tarifas vigentes en Madrid para el instante indicado (por defecto, ahora).
     * Usa Calendar + TimeZone para mantener compatibilidad con minSdk 24 sin desugaring.
     */
    fun current(nowMillis: Long = System.currentTimeMillis()): MadridTariffRates {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone(MADRID_TIME_ZONE_ID))
        calendar.timeInMillis = nowMillis
        return if (calendar.get(Calendar.YEAR) >= RATES_2027_START_YEAR) {
            RATES_2027
        } else {
            RATES_2026
        }
    }

    /**
     * Formatea un importe omitiendo decimales cuando es entero (ej. 22.0 -> "22€", 8.5 -> "8.50€").
     */
    fun formatCompactEuro(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            "${amount.toInt()}€"
        } else {
            String.format(Locale.US, "%.2f€", amount)
        }
    }

    /**
     * Formatea una distancia en kilómetros sin ceros sobrantes (ej. 9.0 -> "9km", 1.45 -> "1.45km").
     */
    fun formatCompactKm(km: Double): String {
        return if (km % 1.0 == 0.0) {
            "${km.toInt()}km"
        } else {
            val formatted = String.format(Locale.US, "%.2f", km).trimEnd('0').trimEnd('.')
            "${formatted}km"
        }
    }
}
