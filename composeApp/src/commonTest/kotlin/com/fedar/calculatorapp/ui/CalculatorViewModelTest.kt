package com.fedar.calculatorapp.ui

import com.fedar.calculatorapp.logic.CompoundingFrequency
import com.fedar.calculatorapp.logic.ValidationError
import com.fedar.calculatorapp.i18n.AppLanguage
import kotlin.test.*

class CalculatorViewModelTest {

    private fun createViewModel() = CalculatorViewModel()

    @Test
    fun `initial state has default values`() {
        val vm = createViewModel()
        val state = vm.state.value
        assertEquals("10000", state.principalText)
        assertEquals("5", state.rateText)
        assertEquals("10", state.yearsText)
        assertEquals(CompoundingFrequency.MONTHLY, state.frequency)
        assertNull(state.result)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun `onPrincipalChange updates state`() {
        val vm = createViewModel()
        vm.onPrincipalChange("25000")
        assertEquals("25000", vm.state.value.principalText)
    }

    @Test
    fun `onRateChange updates state`() {
        val vm = createViewModel()
        vm.onRateChange("7.5")
        assertEquals("7.5", vm.state.value.rateText)
    }

    @Test
    fun `onYearsChange updates state`() {
        val vm = createViewModel()
        vm.onYearsChange("15")
        assertEquals("15", vm.state.value.yearsText)
    }

    @Test
    fun `onFrequencyChange updates frequency`() {
        val vm = createViewModel()
        vm.onFrequencyChange(CompoundingFrequency.QUARTERLY)
        assertEquals(CompoundingFrequency.QUARTERLY, vm.state.value.frequency)
    }

    @Test
    fun `calculate with valid inputs produces result`() {
        val vm = createViewModel()
        vm.onPrincipalChange("10000")
        vm.onRateChange("5")
        vm.onYearsChange("10")
        vm.calculate()
        assertNotNull(vm.state.value.result, "Should have result after calculation")
        assertTrue(vm.state.value.errors.isEmpty(), "Should have no errors")
    }

    @Test
    fun `calculate with empty principal produces validation error`() {
        val vm = createViewModel()
        vm.onPrincipalChange("")
        vm.calculate()
        assertTrue(vm.state.value.errors.any { it is ValidationError.EmptyPrincipal }, "Should produce EmptyPrincipal error")
        assertNull(vm.state.value.result, "Should have no result on error")
    }

    @Test
    fun `calculate with invalid number produces error`() {
        val vm = createViewModel()
        vm.onPrincipalChange("not-a-number")
        vm.calculate()
        assertTrue(vm.state.value.errors.isNotEmpty(), "Should produce errors for non-numeric input")
    }

    @Test
    fun `reset clears all inputs and result`() {
        val vm = createViewModel()
        vm.onPrincipalChange("5000")
        vm.calculate()
        vm.reset()
        val state = vm.state.value
        assertEquals("", state.principalText)
        assertEquals("", state.rateText)
        assertEquals("", state.yearsText)
        assertNull(state.result)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun `onLanguageChange updates language and strings`() {
        val vm = createViewModel()
        assertEquals(AppLanguage.ENGLISH, vm.state.value.language)
        vm.onLanguageChange(AppLanguage.RUSSIAN)
        assertEquals(AppLanguage.RUSSIAN, vm.state.value.language)
        assertEquals("Рассчитать", vm.state.value.strings.calculate)
    }

    @Test
    fun `calculate adds record to history`() {
        val vm = createViewModel()
        vm.onPrincipalChange("1000")
        vm.onRateChange("5")
        vm.onYearsChange("5")
        vm.calculate()
        assertTrue(vm.state.value.history.isNotEmpty(), "History should be populated after calculation")
    }

    @Test
    fun `clearHistory empties the history list`() {
        val vm = createViewModel()
        vm.onPrincipalChange("1000")
        vm.onRateChange("5")
        vm.onYearsChange("5")
        vm.calculate()
        vm.clearHistory()
        assertTrue(vm.state.value.history.isEmpty(), "History should be cleared")
    }

    @Test
    fun `tab change updates selectedTab`() {
        val vm = createViewModel()
        vm.onTabChange(2)
        assertEquals(2, vm.state.value.selectedTab)
    }
}
