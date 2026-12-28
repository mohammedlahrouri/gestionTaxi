package com.moham.taxi.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommissionUtilsTest {

    @Test
    fun `valid commission without vat passes`() {
        val result = CommissionUtils.validateCommissionAndVat("15", "")
        assertTrue(result.isValid)
        assertEquals(15.0, result.commission!!, 0.0001)
        assertNull(result.vat)
    }

    @Test
    fun `valid commission and vat with comma decimal passes`() {
        val result = CommissionUtils.validateCommissionAndVat("12,5", "21")
        assertTrue(result.isValid)
        assertEquals(12.5, result.commission!!, 0.0001)
        assertEquals(21.0, result.vat!!, 0.0001)
    }

    @Test
    fun `zero commission and zero vat passes`() {
        val result = CommissionUtils.validateCommissionAndVat("0", "0")
        assertTrue(result.isValid)
        assertEquals(0.0, result.commission!!, 0.0001)
        assertEquals(0.0, result.vat!!, 0.0001)
    }

    @Test
    fun `commission over 100 fails with OUT_OF_RANGE`() {
        val result = CommissionUtils.validateCommissionAndVat("15521", "21")
        assertFalse(result.isValid)
        assertEquals(CommissionErrorType.OUT_OF_RANGE, result.commissionError)
        assertNull(result.vatError)
    }

    @Test
    fun `negative commission fails with OUT_OF_RANGE`() {
        val result = CommissionUtils.validateCommissionAndVat("-5", "")
        assertFalse(result.isValid)
        assertEquals(CommissionErrorType.OUT_OF_RANGE, result.commissionError)
    }

    @Test
    fun `vat over 100 or negative fails with OUT_OF_RANGE`() {
        val highVat = CommissionUtils.validateCommissionAndVat("15", "120")
        assertFalse(highVat.isValid)
        assertNull(highVat.commissionError)
        assertEquals(CommissionErrorType.OUT_OF_RANGE, highVat.vatError)

        val negativeVat = CommissionUtils.validateCommissionAndVat("15", "-1")
        assertFalse(negativeVat.isValid)
        assertEquals(CommissionErrorType.OUT_OF_RANGE, negativeVat.vatError)
    }

    @Test
    fun `commission equal to 100 fails because total deduction reaches 100 percent`() {
        val result = CommissionUtils.validateCommissionAndVat("100", "0")
        assertFalse(result.isValid)
        assertEquals(CommissionErrorType.DEDUCTION_EXCEEDS_LIMIT, result.commissionError)
    }

    @Test
    fun `commission plus vat deduction at or above 100 percent fails`() {
        val result = CommissionUtils.validateCommissionAndVat("85", "21")
        assertFalse(result.isValid)
        assertEquals(CommissionErrorType.DEDUCTION_EXCEEDS_LIMIT, result.commissionError)
        assertEquals(CommissionErrorType.DEDUCTION_EXCEEDS_LIMIT, result.vatError)
    }

    @Test
    fun `non numeric values fail with INVALID_NUMBER`() {
        val result = CommissionUtils.validateCommissionAndVat("abc", "xyz")
        assertFalse(result.isValid)
        assertEquals(CommissionErrorType.INVALID_NUMBER, result.commissionError)
        assertEquals(CommissionErrorType.INVALID_NUMBER, result.vatError)
    }

    @Test
    fun `safe ride amounts computes normal gross and net correctly`() {
        // 15% commission + 21% VAT -> factor = 0.1815
        val grossMode = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 100.0,
            isCancelled = false,
            hasPlatformCommission = true,
            isNetInputMode = false,
            commissionPercent = 15.0,
            vatPercent = 21.0,
            useAlternativeMath = false
        )
        assertEquals(100.0, grossMode.grossPrice, 0.0001)
        assertEquals(81.85, grossMode.netPrice, 0.0001)

        val netMode = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 81.85,
            isCancelled = false,
            hasPlatformCommission = true,
            isNetInputMode = true,
            commissionPercent = 15.0,
            vatPercent = 21.0,
            useAlternativeMath = false
        )
        assertEquals(100.0, netMode.grossPrice, 0.01)
        assertEquals(81.85, netMode.netPrice, 0.0001)
    }

    @Test
    fun `safe ride amounts ignores corrupted commission over 100 percent (Option A)`() {
        // Regression test for issue #52: 15521% commission on 25.00 EUR must not produce -3855.25 EUR
        val grossMode = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 25.0,
            isCancelled = false,
            hasPlatformCommission = true,
            isNetInputMode = false,
            commissionPercent = 15521.0,
            vatPercent = 0.0,
            useAlternativeMath = false
        )
        assertEquals(25.0, grossMode.grossPrice, 0.0001)
        assertEquals(25.0, grossMode.netPrice, 0.0001)

        val netMode = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 25.0,
            isCancelled = false,
            hasPlatformCommission = true,
            isNetInputMode = true,
            commissionPercent = 15521.0,
            vatPercent = 0.0,
            useAlternativeMath = false
        )
        assertEquals(25.0, netMode.grossPrice, 0.0001)
        assertEquals(25.0, netMode.netPrice, 0.0001)
    }

    @Test
    fun `safe ride amounts avoids division by zero when deduction factor is exactly 1`() {
        val netMode = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 25.0,
            isCancelled = false,
            hasPlatformCommission = true,
            isNetInputMode = true,
            commissionPercent = 100.0,
            vatPercent = 0.0,
            useAlternativeMath = false
        )
        assertTrue(netMode.grossPrice.isFinite())
        assertEquals(25.0, netMode.grossPrice, 0.0001)
        assertEquals(25.0, netMode.netPrice, 0.0001)
    }

    @Test
    fun `cancelled ride always produces zero net price`() {
        val cancelled = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = 25.0,
            isCancelled = true,
            hasPlatformCommission = true,
            isNetInputMode = false,
            commissionPercent = 15.0,
            vatPercent = 21.0,
            useAlternativeMath = false
        )
        assertEquals(25.0, cancelled.grossPrice, 0.0001)
        assertEquals(0.0, cancelled.netPrice, 0.0001)
    }
}
