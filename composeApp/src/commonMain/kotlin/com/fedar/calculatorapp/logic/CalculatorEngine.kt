package com.fedar.calculatorapp.logic

import net.sergeych.sprintf.sprintf
import kotlin.math.pow

enum class CompoundingFrequency(val timesPerYear: Int) {
    MONTHLY(12),
    QUARTERLY(4),
    ANNUALLY(1);
}

data class CalculatorInput(
    val principal: Double,
    val annualRate: Double,
    val years: Double,
    val frequency: CompoundingFrequency
)

data class CalculatorResult(
    val finalAmount: Double,
    val totalProfit: Double,
    val yearlyBreakdown: List<YearlyData>
)

data class YearlyData(
    val year: Int,
    val amount: Double,
    val profit: Double
)

sealed class ValidationError {
    object EmptyPrincipal : ValidationError()
    object NegativePrincipal : ValidationError()
    object ZeroPrincipal : ValidationError()
    object EmptyRate : ValidationError()
    object NegativeRate : ValidationError()
    object RateTooHigh : ValidationError()
    object EmptyYears : ValidationError()
    object NegativeYears : ValidationError()
    object YearsTooHigh : ValidationError()
    object InvalidNumber : ValidationError()
}

object CalculatorEngine {

    fun validateInputs(
        principalStr: String,
        rateStr: String,
        yearsStr: String
    ): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (principalStr.isBlank()) {
            errors.add(ValidationError.EmptyPrincipal)
        } else {
            val principal = principalStr.toDoubleOrNull()
            if (principal == null) {
                errors.add(ValidationError.InvalidNumber)
            } else {
                when {
                    principal < 0 -> errors.add(ValidationError.NegativePrincipal)
                    principal == 0.0 -> errors.add(ValidationError.ZeroPrincipal)
                }
            }
        }

        if (rateStr.isBlank()) {
            errors.add(ValidationError.EmptyRate)
        } else {
            val rate = rateStr.toDoubleOrNull()
            if (rate == null) {
                errors.add(ValidationError.InvalidNumber)
            } else {
                when {
                    rate < 0 -> errors.add(ValidationError.NegativeRate)
                    rate > 100 -> errors.add(ValidationError.RateTooHigh)
                }
            }
        }

        if (yearsStr.isBlank()) {
            errors.add(ValidationError.EmptyYears)
        } else {
            val years = yearsStr.toDoubleOrNull()
            if (years == null) {
                errors.add(ValidationError.InvalidNumber)
            } else {
                when {
                    years < 0 -> errors.add(ValidationError.NegativeYears)
                    years > 100 -> errors.add(ValidationError.YearsTooHigh)
                }
            }
        }

        return errors
    }

    fun calculate(input: CalculatorInput): Result<CalculatorResult> {
        return try {
            require(input.principal > 0) { "Principal must be positive" }
            require(input.annualRate >= 0) { "Rate must be non-negative" }
            require(input.annualRate <= 100) { "Rate must not exceed 100%" }
            require(input.years > 0) { "Years must be positive" }
            require(input.years <= 100) { "Years must not exceed 100" }

            val r = input.annualRate / 100.0
            val n = input.frequency.timesPerYear.toDouble()
            val t = input.years
            val p = input.principal

            val finalAmount = p * (1 + r / n).pow(n * t)
            val totalProfit = finalAmount - p

            val yearlyBreakdown = (1..input.years.toInt()).map { year ->
                val yearAmount = p * (1 + r / n).pow(n * year.toDouble())
                YearlyData(
                    year = year,
                    amount = yearAmount,
                    profit = yearAmount - p
                )
            }

            Result.success(
                CalculatorResult(
                    finalAmount = finalAmount,
                    totalProfit = totalProfit,
                    yearlyBreakdown = yearlyBreakdown
                )
            )
        } catch (e: IllegalArgumentException) {
            println("Validation error in calculation: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            println("Unexpected error in calculation: ${e.message}")
            Result.failure(e)
        }
    }

    fun formatCurrency(value: Double): String {
        return if (value >= 1_000_000) {
            "%.2f M".sprintf(value / 1_000_000)
        } else if (value >= 1_000) {
            "%.2f M".sprintf(value / 1_000)
        } else {
            "%.2f M".sprintf(value)
        }
    }
}
