package com.fedar.calculatorapp.data

import com.fedar.calculatorapp.logic.CompoundingFrequency
import kotlinx.serialization.Serializable

@Serializable
data class CalculationRecord(
    val id: Long,
    val timestamp: Long,
    val principal: Double,
    val annualRate: Double,
    val years: Double,
    val frequency: String,
    val finalAmount: Double,
    val totalProfit: Double
) {
    fun frequencyEnum(): CompoundingFrequency =
        CompoundingFrequency.valueOf(frequency)
}

class CalculationRepository {
    private val _records = mutableListOf<CalculationRecord>()

    val records: List<CalculationRecord> get() = _records.toList()

    fun add(record: CalculationRecord) {
        _records.add(0, record)
        if (_records.size > 50) _records.removeLast()
        println("CalculationRepository: saved record id=${record.id}")
    }

    fun clear() {
        _records.clear()
        println("CalculationRepository: history cleared")
    }

    fun loadAll(records: List<CalculationRecord>) {
        _records.clear()
        _records.addAll(records)
    }

    companion object {
        val instance = CalculationRepository()
    }
}
