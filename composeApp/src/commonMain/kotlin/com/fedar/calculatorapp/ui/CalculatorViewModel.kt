package com.fedar.calculatorapp.ui

import androidx.lifecycle.ViewModel
import com.fedar.calculatorapp.data.CalculationRecord
import com.fedar.calculatorapp.data.CalculationRepository
import com.fedar.calculatorapp.i18n.AppLanguage
import com.fedar.calculatorapp.i18n.StringProvider
import com.fedar.calculatorapp.i18n.Strings
import com.fedar.calculatorapp.logic.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Clock

data class CalculatorState(
    val principalText: String = "10000",
    val rateText: String = "5",
    val yearsText: String = "10",
    val frequency: CompoundingFrequency = CompoundingFrequency.MONTHLY,
    val result: CalculatorResult? = null,
    val errors: List<ValidationError> = emptyList(),
    val history: List<CalculationRecord> = emptyList(),
    val language: AppLanguage = AppLanguage.ENGLISH,
    val strings: Strings = StringProvider.get(AppLanguage.ENGLISH),
    val isAnimating: Boolean = false,
    val selectedTab: Int = 0
)

class CalculatorViewModel : ViewModel() {
    private val repository = CalculationRepository.instance

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    fun onPrincipalChange(value: String) {
        _state.update { it.copy(principalText = value, errors = emptyList()) }
    }

    fun onRateChange(value: String) {
        _state.update { it.copy(rateText = value, errors = emptyList()) }
    }

    fun onYearsChange(value: String) {
        _state.update { it.copy(yearsText = value, errors = emptyList()) }
    }

    fun onFrequencyChange(freq: CompoundingFrequency) {
        _state.update { it.copy(frequency = freq) }
    }

    fun onTabChange(tab: Int) {
        _state.update { it.copy(selectedTab = tab) }
    }

    fun onLanguageChange(language: AppLanguage) {
        _state.update { it.copy(language = language, strings = StringProvider.get(language)) }
    }

    fun calculate() {
        val current = _state.value
        val errors = CalculatorEngine.validateInputs(
            current.principalText,
            current.rateText,
            current.yearsText
        )

        if (errors.isNotEmpty()) {
            println("CalculatorViewModel: validation errors: $errors")
            _state.update { it.copy(errors = errors, result = null) }
            return
        }

        val input = CalculatorInput(
            principal = current.principalText.toDouble(),
            annualRate = current.rateText.toDouble(),
            years = current.yearsText.toDouble(),
            frequency = current.frequency
        )

        CalculatorEngine.calculate(input).fold(
            onSuccess = { result ->
                val record = CalculationRecord(
                    id = Clock.System.now().toEpochMilliseconds(),
                    timestamp = Clock.System.now().toEpochMilliseconds(),
                    principal = input.principal,
                    annualRate = input.annualRate,
                    years = input.years,
                    frequency = input.frequency.name,
                    finalAmount = result.finalAmount,
                    totalProfit = result.totalProfit
                )
                repository.add(record)

                _state.update {
                    it.copy(
                        result = result,
                        errors = emptyList(),
                        history = repository.records,
                        isAnimating = true
                    )
                }
                _state.update { it.copy(isAnimating = false) }
            },
            onFailure = { error ->
                println("CalculatorViewModel: calculation failed: ${error.message}")
                _state.update { it.copy(errors = listOf(ValidationError.InvalidNumber)) }
            }
        )
    }

    fun reset() {
        _state.update {
            it.copy(
                principalText = "",
                rateText = "",
                yearsText = "",
                frequency = CompoundingFrequency.MONTHLY,
                result = null,
                errors = emptyList()
            )
        }
    }

    fun clearHistory() {
        repository.clear()
        _state.update { it.copy(history = emptyList()) }
    }
}
