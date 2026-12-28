package com.moham.taxi.utils

enum class CommissionErrorType {
    INVALID_NUMBER,
    OUT_OF_RANGE,
    DEDUCTION_EXCEEDS_LIMIT
}

data class CommissionValidationResult(
    val commission: Double? = null,
    val vat: Double? = null,
    val commissionError: CommissionErrorType? = null,
    val vatError: CommissionErrorType? = null
) {
    val isValid: Boolean
        get() = commissionError == null && vatError == null
}

data class SafeRideAmounts(
    val grossPrice: Double,
    val netPrice: Double
)

object CommissionUtils {

    fun parsePercent(text: String): Double? {
        val normalized = text.trim().replace(',', '.')
        if (normalized.isBlank()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value.isFinite()) value else null
    }

    fun calculateDeductionFactor(commissionPercent: Double?, vatPercent: Double?): Double {
        val commissionRate = (commissionPercent ?: 0.0) / 100.0
        val vatRate = (vatPercent ?: 0.0) / 100.0
        return commissionRate * (1.0 + vatRate)
    }

    fun isValidDeductionFactor(factor: Double): Boolean {
        return factor.isFinite() && factor >= 0.0 && factor < 1.0
    }

    fun validateCommissionAndVat(
        commissionText: String,
        vatText: String
    ): CommissionValidationResult {
        val commission = parsePercent(commissionText)
        val commissionError = when {
            commission == null -> CommissionErrorType.INVALID_NUMBER
            commission < 0.0 || commission > 100.0 -> CommissionErrorType.OUT_OF_RANGE
            else -> null
        }

        val vatTrimmed = vatText.trim()
        var vat: Double? = null
        var vatError: CommissionErrorType? = null
        if (vatTrimmed.isNotEmpty()) {
            vat = parsePercent(vatTrimmed)
            vatError = when {
                vat == null -> CommissionErrorType.INVALID_NUMBER
                vat < 0.0 || vat > 100.0 -> CommissionErrorType.OUT_OF_RANGE
                else -> null
            }
        }

        if (commissionError != null || vatError != null) {
            return CommissionValidationResult(
                commission = commission,
                vat = vat,
                commissionError = commissionError,
                vatError = vatError
            )
        }

        val factor = calculateDeductionFactor(commission, vat)
        if (!isValidDeductionFactor(factor)) {
            return CommissionValidationResult(
                commission = commission,
                vat = vat,
                commissionError = CommissionErrorType.DEDUCTION_EXCEEDS_LIMIT,
                vatError = if (vat != null && vat > 0.0) CommissionErrorType.DEDUCTION_EXCEEDS_LIMIT else null
            )
        }

        return CommissionValidationResult(
            commission = commission,
            vat = vat
        )
    }

    /**
     * Computes gross and net ride prices safely.
     * If the stored platform commission/VAT produces an invalid deduction factor (< 0 or >= 1),
     * the invalid deduction is ignored (factor = 0.0) so net income is never negative or NaN/Infinity.
     */
    fun calculateSafeRideAmounts(
        inputPrice: Double,
        isCancelled: Boolean,
        hasPlatformCommission: Boolean,
        isNetInputMode: Boolean,
        commissionPercent: Double?,
        vatPercent: Double?,
        useAlternativeMath: Boolean
    ): SafeRideAmounts {
        if (isCancelled) {
            return SafeRideAmounts(grossPrice = inputPrice, netPrice = 0.0)
        }
        if (!hasPlatformCommission) {
            return SafeRideAmounts(grossPrice = inputPrice, netPrice = inputPrice)
        }

        val rawFactor = calculateDeductionFactor(commissionPercent, vatPercent)
        val safeFactor = if (isValidDeductionFactor(rawFactor)) rawFactor else 0.0

        val grossPrice = if (isNetInputMode) {
            if (useAlternativeMath) {
                inputPrice * (1.0 + safeFactor)
            } else {
                inputPrice / (1.0 - safeFactor)
            }
        } else {
            inputPrice
        }

        val netPrice = if (isNetInputMode) {
            inputPrice
        } else {
            (inputPrice * (1.0 - safeFactor)).coerceAtLeast(0.0)
        }

        return SafeRideAmounts(
            grossPrice = grossPrice.coerceAtLeast(0.0),
            netPrice = netPrice.coerceAtLeast(0.0)
        )
    }
}
