package com.fedar.calculatorapp.ui

import com.fedar.calculatorapp.logic.CompoundingFrequency
import com.fedar.calculatorapp.logic.ValidationError
import com.fedar.calculatorapp.i18n.AppLanguage
import com.fedar.calculatorapp.i18n.StringProvider
import kotlin.test.*

class CalculatorWidgetTest {


    @Test
    fun `error message for empty principal is localised correctly in English`() {
        val s = StringProvider.get(AppLanguage.ENGLISH)
        val msg = errorMessage(ValidationError.EmptyPrincipal, s)
        assertTrue(msg.contains(s.principal), "Error should mention the field name")
        assertTrue(msg.contains(s.errorEmpty), "Error should contain empty-field message")
    }

    @Test
    fun `error message for rate too high is localised correctly in Russian`() {
        val s = StringProvider.get(AppLanguage.RUSSIAN)
        val msg = errorMessage(ValidationError.RateTooHigh, s)
        assertTrue(msg.contains(s.errorTooHigh), "Russian error should contain localised too-high message")
    }

    @Test
    fun `error message for invalid number in Chinese`() {
        val s = StringProvider.get(AppLanguage.CHINESE)
        val msg = errorMessage(ValidationError.InvalidNumber, s)
        assertEquals(s.errorInvalid, msg, "Chinese invalid-number message should match strings")
    }


    @Test
    fun `initial default values render expected text`() {
        val vm = CalculatorViewModel()
        val state = vm.state.value
        assertEquals("10000", state.principalText)
        assertEquals("5", state.rateText)
        assertEquals("10", state.yearsText)
    }

    @Test
    fun `result card shows correct final amount after valid calculation`() {
        val vm = CalculatorViewModel()
        vm.onPrincipalChange("1000")
        vm.onRateChange("10")
        vm.onYearsChange("1")
        vm.onFrequencyChange(CompoundingFrequency.ANNUALLY)
        vm.calculate()
        val result = vm.state.value.result
        assertNotNull(result)
        assertTrue(result.finalAmount in 1099.0..1101.0, "Final amount should be ~1100")
    }

    @Test
    fun `error state is cleared when user modifies input after error`() {
        val vm = CalculatorViewModel()
        vm.onPrincipalChange("")
        vm.calculate()
        assertTrue(vm.state.value.errors.isNotEmpty())

        vm.onPrincipalChange("500")
        assertTrue(vm.state.value.errors.isEmpty(), "Errors should clear on input change")
    }

    @Test
    fun `frequency chip selection updates state correctly`() {
        val vm = CalculatorViewModel()
        vm.onFrequencyChange(CompoundingFrequency.QUARTERLY)
        assertEquals(CompoundingFrequency.QUARTERLY, vm.state.value.frequency)
        vm.onFrequencyChange(CompoundingFrequency.ANNUALLY)
        assertEquals(CompoundingFrequency.ANNUALLY, vm.state.value.frequency)
    }

    @Test
    fun `empty input edge case - all fields empty produces three errors`() {
        val vm = CalculatorViewModel()
        vm.onPrincipalChange("")
        vm.onRateChange("")
        vm.onYearsChange("")
        vm.calculate()
        val errors = vm.state.value.errors
        assertTrue(errors.any { it is ValidationError.EmptyPrincipal })
        assertTrue(errors.any { it is ValidationError.EmptyRate })
        assertTrue(errors.any { it is ValidationError.EmptyYears })
    }

    @Test
    fun `out-of-range rate produces RateTooHigh error`() {
        val vm = CalculatorViewModel()
        vm.onRateChange("999")
        vm.calculate()
        assertTrue(vm.state.value.errors.any { it is ValidationError.RateTooHigh })
    }

    @Test
    fun `language switch updates tab label strings`() {
        val vm = CalculatorViewModel()
        vm.onLanguageChange(AppLanguage.RUSSIAN)
        assertEquals("Калькулятор", vm.state.value.strings.calculator)
        assertEquals("График", vm.state.value.strings.chart)
    }

    @Test
    fun `tab navigation state is correct across all tabs`() {
        val vm = CalculatorViewModel()
        for (tab in 0..3) {
            vm.onTabChange(tab)
            assertEquals(tab, vm.state.value.selectedTab)
        }
    }

    @Test
    fun `reset after calculation shows empty inputs`() {
        val vm = CalculatorViewModel()
        vm.onPrincipalChange("5000")
        vm.onRateChange("8")
        vm.onYearsChange("20")
        vm.calculate()
        assertNotNull(vm.state.value.result)
        vm.reset()
        assertTrue(vm.state.value.principalText.isEmpty())
        assertNull(vm.state.value.result)
    }
}
