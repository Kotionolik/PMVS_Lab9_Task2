package com.fedar.calculatorapp.logic

import kotlin.test.*
import kotlin.math.abs

class CalculatorEngineTest {


    @Test
    fun `validateInputs returns no errors for valid inputs`() {
        val errors = CalculatorEngine.validateInputs("10000", "5", "10")
        assertTrue(errors.isEmpty(), "Expected no validation errors for valid input")
    }

    @Test
    fun `validateInputs detects empty principal`() {
        val errors = CalculatorEngine.validateInputs("", "5", "10")
        assertTrue(errors.any { it is ValidationError.EmptyPrincipal }, "Should detect empty principal")
    }

    @Test
    fun `validateInputs detects empty rate`() {
        val errors = CalculatorEngine.validateInputs("1000", "", "10")
        assertTrue(errors.any { it is ValidationError.EmptyRate }, "Should detect empty rate")
    }

    @Test
    fun `validateInputs detects empty years`() {
        val errors = CalculatorEngine.validateInputs("1000", "5", "")
        assertTrue(errors.any { it is ValidationError.EmptyYears }, "Should detect empty years")
    }

    @Test
    fun `validateInputs detects negative principal`() {
        val errors = CalculatorEngine.validateInputs("-500", "5", "10")
        assertTrue(errors.any { it is ValidationError.NegativePrincipal }, "Should detect negative principal")
    }

    @Test
    fun `validateInputs detects zero principal`() {
        val errors = CalculatorEngine.validateInputs("0", "5", "10")
        assertTrue(errors.any { it is ValidationError.ZeroPrincipal }, "Should detect zero principal")
    }

    @Test
    fun `validateInputs detects rate exceeding 100 percent`() {
        val errors = CalculatorEngine.validateInputs("1000", "150", "10")
        assertTrue(errors.any { it is ValidationError.RateTooHigh }, "Should detect rate > 100%")
    }

    @Test
    fun `validateInputs detects years exceeding 100`() {
        val errors = CalculatorEngine.validateInputs("1000", "5", "200")
        assertTrue(errors.any { it is ValidationError.YearsTooHigh }, "Should detect years > 100")
    }

    @Test
    fun `validateInputs detects non-numeric input`() {
        val errors = CalculatorEngine.validateInputs("abc", "5", "10")
        assertTrue(errors.any { it is ValidationError.InvalidNumber }, "Should detect non-numeric value")
    }


    @Test
    fun `calculate returns correct final amount for monthly compounding`() {
        val input = CalculatorInput(
            principal = 1000.0,
            annualRate = 5.0,
            years = 1.0,
            frequency = CompoundingFrequency.MONTHLY
        )
        val result = CalculatorEngine.calculate(input)
        assertTrue(result.isSuccess)
        val finalAmount = result.getOrThrow().finalAmount
        assertTrue(abs(finalAmount - 1051.16) < 0.5, "Expected ~1051.16 but got $finalAmount")
    }

    @Test
    fun `calculate returns correct final amount for annual compounding`() {
        val input = CalculatorInput(
            principal = 1000.0,
            annualRate = 10.0,
            years = 5.0,
            frequency = CompoundingFrequency.ANNUALLY
        )
        val result = CalculatorEngine.calculate(input)
        assertTrue(result.isSuccess)
        val finalAmount = result.getOrThrow().finalAmount
        assertTrue(abs(finalAmount - 1610.51) < 0.5, "Expected ~1610.51 but got $finalAmount")
    }

    @Test
    fun `calculate profit equals finalAmount minus principal`() {
        val input = CalculatorInput(
            principal = 5000.0,
            annualRate = 7.5,
            years = 3.0,
            frequency = CompoundingFrequency.QUARTERLY
        )
        val result = CalculatorEngine.calculate(input).getOrThrow()
        val expectedProfit = result.finalAmount - 5000.0
        assertTrue(abs(result.totalProfit - expectedProfit) < 0.001, "Profit should equal finalAmount - principal")
    }

    @Test
    fun `calculate yearlyBreakdown has correct number of entries`() {
        val input = CalculatorInput(
            principal = 1000.0,
            annualRate = 5.0,
            years = 10.0,
            frequency = CompoundingFrequency.MONTHLY
        )
        val result = CalculatorEngine.calculate(input).getOrThrow()
        assertEquals(10, result.yearlyBreakdown.size, "Breakdown should have 10 yearly entries")
    }

    @Test
    fun `calculate fails for zero principal`() {
        val input = CalculatorInput(
            principal = 0.0,
            annualRate = 5.0,
            years = 10.0,
            frequency = CompoundingFrequency.MONTHLY
        )
        val result = CalculatorEngine.calculate(input)
        assertTrue(result.isFailure, "Should fail for zero principal")
    }

    @Test
    fun `calculate with zero rate returns principal unchanged`() {
        val principal = 2000.0
        val input = CalculatorInput(
            principal = principal,
            annualRate = 0.0,
            years = 5.0,
            frequency = CompoundingFrequency.MONTHLY
        )
        val result = CalculatorEngine.calculate(input).getOrThrow()
        assertTrue(abs(result.finalAmount - principal) < 0.001, "Zero rate should not change principal")
        assertTrue(abs(result.totalProfit) < 0.001, "Zero rate should produce zero profit")
    }

    @Test
    fun `calculate yearlyBreakdown values are monotonically increasing`() {
        val input = CalculatorInput(
            principal = 1000.0,
            annualRate = 5.0,
            years = 5.0,
            frequency = CompoundingFrequency.MONTHLY
        )
        val breakdown = CalculatorEngine.calculate(input).getOrThrow().yearlyBreakdown
        for (i in 1 until breakdown.size) {
            assertTrue(
                breakdown[i].amount >= breakdown[i - 1].amount,
                "Amount should not decrease year over year"
            )
        }
    }


    @Test
    fun `formatCurrency formats small amounts correctly`() {
        val formatted = CalculatorEngine.formatCurrency(999.99)
        assertEquals("999.99 M", formatted)
    }

    @Test
    fun `formatCurrency formats millions with M suffix`() {
        val formatted = CalculatorEngine.formatCurrency(2_500_000.0)
        assertTrue(formatted.contains("M"), "Should use M suffix for millions")
    }
}
