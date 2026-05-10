package com.fedar.calculatorapp.integration

import com.fedar.calculatorapp.data.CalculationRecord
import com.fedar.calculatorapp.data.CalculationRepository
import com.fedar.calculatorapp.i18n.AppLanguage
import com.fedar.calculatorapp.logic.*
import com.fedar.calculatorapp.ui.CalculatorViewModel
import kotlin.test.*

class CalculatorIntegrationTest {

    private fun freshRepo() = CalculationRepository()
    private fun freshVm() = CalculatorViewModel()


    @Test
    fun `input - calculate - result stored in history`() {
        val vm = freshVm()
        vm.onPrincipalChange("20000")
        vm.onRateChange("6")
        vm.onYearsChange("15")
        vm.onFrequencyChange(CompoundingFrequency.MONTHLY)
        vm.calculate()

        val state = vm.state.value
        assertNotNull(state.result, "Result must be produced")
        assertTrue(state.history.isNotEmpty(), "History must contain at least one record")

        val record = state.history.first()
        assertEquals(20000.0, record.principal)
        assertEquals(6.0, record.annualRate)
        assertEquals(15.0, record.years)
        assertEquals(CompoundingFrequency.MONTHLY.name, record.frequency)
    }

    @Test
    fun `multiple calculations accumulate in history`() {
        val vm = freshVm()
        repeat(3) { i ->
            vm.onPrincipalChange("${(i + 1) * 1000}")
            vm.onRateChange("5")
            vm.onYearsChange("5")
            vm.calculate()
        }
        assertTrue(vm.state.value.history.size >= 3, "History should have at least 3 records")
    }


    @Test
    fun `repository stores and retrieves records correctly`() {
        val repo = freshRepo()
        val record = CalculationRecord(
            id = 1L,
            timestamp = 1000L,
            principal = 5000.0,
            annualRate = 7.0,
            years = 8.0,
            frequency = CompoundingFrequency.QUARTERLY.name,
            finalAmount = 8771.0,
            totalProfit = 3771.0
        )
        repo.add(record)
        assertEquals(1, repo.records.size)
        assertEquals(5000.0, repo.records.first().principal)
    }

    @Test
    fun `repository clear removes all records`() {
        val repo = freshRepo()
        repeat(5) { i ->
            repo.add(
                CalculationRecord(
                    id = i.toLong(), timestamp = i.toLong(), principal = i * 100.0,
                    annualRate = 5.0, years = 5.0, frequency = "MONTHLY",
                    finalAmount = i * 128.0, totalProfit = i * 28.0
                )
            )
        }
        assertEquals(5, repo.records.size)
        repo.clear()
        assertTrue(repo.records.isEmpty(), "Repository should be empty after clear")
    }

    @Test
    fun `repository loadAll replaces existing records`() {
        val repo = freshRepo()
        repo.add(
            CalculationRecord(1L, 1L, 100.0, 5.0, 1.0, "ANNUALLY", 105.0, 5.0)
        )
        val newRecords = listOf(
            CalculationRecord(2L, 2L, 200.0, 6.0, 2.0, "MONTHLY", 224.0, 24.0),
            CalculationRecord(3L, 3L, 300.0, 7.0, 3.0, "QUARTERLY", 368.0, 68.0)
        )
        repo.loadAll(newRecords)
        assertEquals(2, repo.records.size)
        assertEquals(200.0, repo.records[0].principal)
    }


    @Test
    fun `changing language mid-session preserves calculation result`() {
        val vm = freshVm()
        vm.onPrincipalChange("10000")
        vm.onRateChange("5")
        vm.onYearsChange("10")
        vm.calculate()
        assertNotNull(vm.state.value.result)

        vm.onLanguageChange(AppLanguage.CHINESE)
        assertNotNull(vm.state.value.result, "Result should survive language change")
        assertEquals(AppLanguage.CHINESE, vm.state.value.language)
        assertEquals("计算", vm.state.value.strings.calculate)
    }


    @Test
    fun `invalid input followed by correction produces valid result`() {
        val vm = freshVm()
        vm.onPrincipalChange("abc")
        vm.calculate()
        assertTrue(vm.state.value.errors.isNotEmpty())

        vm.onPrincipalChange("10000")
        vm.onRateChange("5")
        vm.onYearsChange("10")
        vm.calculate()
        assertTrue(vm.state.value.errors.isEmpty(), "Errors should be gone after fix")
        assertNotNull(vm.state.value.result, "Should produce result after fix")
    }


    @Test
    fun `monthly compounding yields more than annual for same inputs`() {
        val base = CalculatorInput(1000.0, 10.0, 5.0, CompoundingFrequency.MONTHLY)
        val annual = CalculatorInput(1000.0, 10.0, 5.0, CompoundingFrequency.ANNUALLY)

        val monthlyResult = CalculatorEngine.calculate(base).getOrThrow()
        val annualResult = CalculatorEngine.calculate(annual).getOrThrow()

        assertTrue(
            monthlyResult.finalAmount > annualResult.finalAmount,
            "Monthly compounding should yield more than annual: ${monthlyResult.finalAmount} vs ${annualResult.finalAmount}"
        )
    }


    @Test
    fun `repository caps history at 50 records`() {
        val repo = freshRepo()
        repeat(60) { i ->
            repo.add(
                CalculationRecord(
                    id = i.toLong(), timestamp = i.toLong(), principal = 100.0,
                    annualRate = 5.0, years = 1.0, frequency = "MONTHLY",
                    finalAmount = 105.0, totalProfit = 5.0
                )
            )
        }
        assertTrue(repo.records.size <= 50, "Repository should cap at 50 records, got ${repo.records.size}")
    }
}
