package com.moham.taxi.utils

import com.moham.taxi.ui.screens.MadridTariff
import com.moham.taxi.ui.screens.TrafficLevel
import com.moham.taxi.ui.screens.calculatePrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MadridTariffsTest {

    private fun epochMillis(
        zoneId: String,
        year: Int,
        monthZeroBased: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        millis: Int = 0
    ): Long {
        return Calendar.getInstance(TimeZone.getTimeZone(zoneId)).apply {
            set(year, monthZeroBased, day, hour, minute, second)
            set(Calendar.MILLISECOND, millis)
        }.timeInMillis
    }

    @Test
    fun switchesTo2027AtExactMadridMidnight() {
        val lastMoment2026 = epochMillis("Europe/Madrid", 2026, Calendar.DECEMBER, 31, 23, 59, 59, 999)
        val firstMoment2027 = epochMillis("Europe/Madrid", 2027, Calendar.JANUARY, 1, 0, 0, 0, 0)

        assertEquals(MadridTariffs.RATES_2026, MadridTariffs.current(lastMoment2026))
        assertEquals(MadridTariffs.RATES_2027, MadridTariffs.current(firstMoment2027))
    }

    @Test
    fun evaluatesMadridTimeRegardlessOfDeviceTimeZone() {
        val previousDefault = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Atlantic/Canary"))
            // 22:59:59 UTC = 23:59:59 Madrid (2026)
            val beforeMadridMidnightUtc = epochMillis("UTC", 2026, Calendar.DECEMBER, 31, 22, 59, 59, 999)
            // 23:00:00 UTC = 00:00:00 Madrid (2027), aunque en Canarias sean las 23:00
            val atMadridMidnightUtc = epochMillis("UTC", 2026, Calendar.DECEMBER, 31, 23, 0, 0, 0)

            assertEquals(MadridTariffs.RATES_2026, MadridTariffs.current(beforeMadridMidnightUtc))
            assertEquals(MadridTariffs.RATES_2027, MadridTariffs.current(atMadridMidnightUtc))
        } finally {
            TimeZone.setDefault(previousDefault)
        }
    }

    @Test
    fun formatsCompactEuroAndKmLabels() {
        assertEquals("22€", MadridTariffs.formatCompactEuro(22.0))
        assertEquals("8€", MadridTariffs.formatCompactEuro(8.0))
        assertEquals("8.50€", MadridTariffs.formatCompactEuro(8.50))
        assertEquals("9km", MadridTariffs.formatCompactKm(9.0))
        assertEquals("1.45km", MadridTariffs.formatCompactKm(1.45))
    }

    @Test
    fun calculates2026And2027TariffsCorrectly() {
        val delta = 1e-6
        val r2026 = MadridTariffs.RATES_2026
        val r2027 = MadridTariffs.RATES_2027

        // T1 (10 km)
        assertEquals(2.55 + 10.0 * 1.40, calculatePrice(MadridTariff.T1, true, 10.0, null, r2026)!!, delta)
        assertEquals(2.60 + 10.0 * 1.50, calculatePrice(MadridTariff.T1, true, 10.0, null, r2027)!!, delta)

        // T2 (10 km)
        assertEquals(3.20 + 10.0 * 1.60, calculatePrice(MadridTariff.T2, false, 10.0, null, r2026)!!, delta)
        assertEquals(3.25 + 10.0 * 1.70, calculatePrice(MadridTariff.T2, false, 10.0, null, r2027)!!, delta)

        // T3 dentro y fuera de los 9 km incluidos
        assertEquals(22.0, calculatePrice(MadridTariff.T3, true, 5.0, null, r2026)!!, delta)
        assertEquals(22.0, calculatePrice(MadridTariff.T3, false, 9.0, null, r2027)!!, delta)
        assertEquals(22.0 + 3.0 * 1.40, calculatePrice(MadridTariff.T3, true, 12.0, null, r2026)!!, delta)
        assertEquals(22.0 + 3.0 * 1.50, calculatePrice(MadridTariff.T3, true, 12.0, null, r2027)!!, delta)
        assertEquals(22.0 + 3.0 * 1.70, calculatePrice(MadridTariff.T3, false, 12.0, null, r2027)!!, delta)

        // T7 dentro y fuera de 1.45 km incluidos
        assertEquals(8.0, calculatePrice(MadridTariff.T7, true, 1.0, null, r2026)!!, delta)
        assertEquals(8.50, calculatePrice(MadridTariff.T7, false, 1.45, null, r2027)!!, delta)
        assertEquals(8.0 + 2.0 * 1.60, calculatePrice(MadridTariff.T7, false, 3.45, null, r2026)!!, delta)
        assertEquals(8.50 + 2.0 * 1.50, calculatePrice(MadridTariff.T7, true, 3.45, null, r2027)!!, delta)
        assertEquals(8.50 + 2.0 * 1.70, calculatePrice(MadridTariff.T7, false, 3.45, null, r2027)!!, delta)

        // T4 fija con km > 0 y con km == 0 (modo manual)
        assertEquals(33.0, calculatePrice(MadridTariff.T4, true, 15.0, null, r2026)!!, delta)
        assertEquals(33.0, calculatePrice(MadridTariff.T4, true, 0.0, null, r2026)!!, delta)
        assertEquals(34.0, calculatePrice(MadridTariff.T4, true, 15.0, null, r2027)!!, delta)
        assertEquals(34.0, calculatePrice(MadridTariff.T4, true, 0.0, null, r2027)!!, delta)
    }

    @Test
    fun returnsNullForInvalidTariffOrNonFixedZeroKm() {
        assertNull(calculatePrice(null, true, 10.0, null, MadridTariffs.RATES_2027))
        assertNull(calculatePrice(MadridTariff.T1, true, 0.0, null, MadridTariffs.RATES_2027))
        assertNull(calculatePrice(MadridTariff.T2, false, 0.0, null, MadridTariffs.RATES_2027))
        assertNull(calculatePrice(MadridTariff.T3, true, 0.0, null, MadridTariffs.RATES_2027))
        assertNull(calculatePrice(MadridTariff.T7, true, -2.0, null, MadridTariffs.RATES_2027))
    }

    @Test
    fun appliesTrafficSurchargesConsistently() {
        val delta = 1e-6
        val r2027 = MadridTariffs.RATES_2027

        assertEquals(34.0, calculatePrice(MadridTariff.T4, true, 0.0, TrafficLevel.HEAVY, r2027)!!, delta)
        assertEquals(22.0, calculatePrice(MadridTariff.T3, true, 5.0, TrafficLevel.LIGHT, r2027)!!, delta)
        assertEquals(27.0, calculatePrice(MadridTariff.T3, true, 5.0, TrafficLevel.MODERATE, r2027)!!, delta)
        assertEquals(2.60 + 10.0 * 1.50 + 2.5, calculatePrice(MadridTariff.T1, true, 10.0, TrafficLevel.LIGHT, r2027)!!, delta)
    }
}
