package com.lt.calculator.domain.usecase

import com.lt.calculator.core.engine.CalculationResult
import com.lt.calculator.core.engine.EvaluationContext
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.data.local.preferences.UserPreferences
import com.lt.calculator.data.repository.HistoryRepository

class EvaluateExpressionUseCase(
    private val engine: MathExpressionEngine,
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(
        expression: String,
        preferences: UserPreferences,
        modeName: String = "Calculate",
        persistToHistory: Boolean = true
    ): CalculationResult {
        val context = EvaluationContext(
            angleUnit = preferences.angleUnit,
            ans = preferences.ansValue,
            memory = preferences.memoryValue,
            variables = preferences.variables,
            decimalPrecision = preferences.decimalPrecision,
            notationFormat = preferences.notationFormat
        )
        val result = engine.evaluate(expression, context)
        if (persistToHistory && result is CalculationResult.Success) {
            historyRepository.recordCalculation(
                expression = expression,
                result = result.formatted,
                exactFraction = result.exactFraction,
                modeName = modeName,
                angleUnit = preferences.angleUnit.label
            )
        }
        return result
    }
}
