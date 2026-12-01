package com.lt.calculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lt.calculator.core.di.AppContainer
import com.lt.calculator.core.engine.CalculationResult
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.NaturalDisplayParser
import com.lt.calculator.core.engine.NaturalMathNode
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.NotationFormat
import com.lt.calculator.core.model.ThemeMode
import com.lt.calculator.data.local.db.CalculationHistoryEntity
import com.lt.calculator.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val naturalNode: NaturalMathNode = NaturalMathNode.Text("0"),
    val previewResult: String = "",
    val mainResult: String = "0",
    val exactFraction: String? = null,
    val showFraction: Boolean = false,
    val errorMessage: String? = null,
    val isShiftActive: Boolean = false,
    val isAlphaActive: Boolean = false,
    val isStoPending: Boolean = false,
    val isRclPending: Boolean = false,
    val lastOperatorForRepeat: String? = null,
    val lastOperandForRepeat: String? = null,
    val justEvaluated: Boolean = false,
    val statusBanner: String? = null
)

class CalculatorViewModel(
    private val container: AppContainer
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = container.preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val allHistory: StateFlow<List<CalculationHistoryEntity>> = container.historyRepository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedHistory: StateFlow<List<CalculationHistoryEntity>> = container.historyRepository.savedHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun toggleShift() {
        _uiState.update {
            it.copy(
                isShiftActive = !it.isShiftActive,
                isAlphaActive = false,
                statusBanner = null
            )
        }
    }

    fun toggleAlpha() {
        _uiState.update {
            it.copy(
                isAlphaActive = !it.isAlphaActive,
                isShiftActive = false,
                statusBanner = if (it.isStoPending || it.isRclPending) it.statusBanner else null
            )
        }
    }

    fun triggerSto() {
        _uiState.update {
            it.copy(
                isStoPending = !it.isStoPending,
                isRclPending = false,
                isShiftActive = false,
                isAlphaActive = false,
                statusBanner = if (!it.isStoPending) "STO → Tap A–F, X, Y, or M" else null
            )
        }
    }

    fun triggerRcl() {
        _uiState.update {
            it.copy(
                isRclPending = !it.isRclPending,
                isStoPending = false,
                isShiftActive = false,
                isAlphaActive = false,
                statusBanner = if (!it.isRclPending) "RCL → Tap A–F, X, Y, or M" else null
            )
        }
    }

    fun handleVariableKey(varName: String) {
        val state = _uiState.value
        val prefs = preferences.value
        when {
            state.isStoPending -> {
                val valueToStore = when (val res = container.mathEngine.evaluate(
                    state.expression.ifBlank { state.mainResult },
                    com.lt.calculator.core.engine.EvaluationContext(
                        angleUnit = prefs.angleUnit,
                        ans = prefs.ansValue,
                        memory = prefs.memoryValue,
                        variables = prefs.variables
                    )
                )) {
                    is CalculationResult.Success -> res.value
                    is CalculationResult.Error -> prefs.ansValue
                }
                viewModelScope.launch {
                    if (varName == "M") {
                        container.preferencesRepository.setMemoryValue(valueToStore)
                    } else {
                        container.preferencesRepository.setVariable(varName, valueToStore)
                    }
                }
                val formatted = MathExpressionEngine.formatNumber(valueToStore, prefs.decimalPrecision)
                _uiState.update {
                    it.copy(
                        isStoPending = false,
                        statusBanner = "$varName ← $formatted"
                    )
                }
            }
            state.isRclPending -> {
                val valNum = if (varName == "M") prefs.memoryValue else (prefs.variables[varName] ?: 0.0)
                val formatted = MathExpressionEngine.formatNumber(valNum, prefs.decimalPrecision)
                _uiState.update {
                    it.copy(
                        isRclPending = false,
                        statusBanner = "$varName = $formatted"
                    )
                }
                appendToken(varName)
            }
            else -> appendToken(varName)
        }
    }

    fun appendToken(token: String) {
        val current = _uiState.value
        if (current.isStoPending || current.isRclPending) {
            if (token in setOf("A", "B", "C", "D", "E", "F", "X", "Y", "M")) {
                handleVariableKey(token)
                return
            }
        }

        val isOperatorStart = token in setOf("+", "-", "×", "÷", "^", "mod", "!", "%", "²", "³", "⁻¹")
        val nextExpr = if (current.justEvaluated) {
            if (isOperatorStart) {
                "Ans$token"
            } else {
                token
            }
        } else {
            current.expression + token
        }

        updateExpression(nextExpr)
    }

    fun backspace() {
        val current = _uiState.value
        if (current.expression.isEmpty()) {
            _uiState.update { it.copy(errorMessage = null, statusBanner = null) }
            return
        }
        val functions = listOf(
            "asinh(", "acosh(", "atanh(", "logBase(", "sinh(", "cosh(", "tanh(",
            "asin(", "acos(", "atan(", "sqrt(", "cbrt(", "nroot(", "nCr(", "nPr(",
            "sin(", "cos(", "tan(", "log(", "ln(", "abs(", "exp(", "Ans", "mod"
        )
        val trimmed = functions.firstOrNull { current.expression.endsWith(it) }?.let {
            current.expression.dropLast(it.length)
        } ?: current.expression.dropLast(1)

        updateExpression(trimmed)
    }

    fun allClear() {
        _uiState.update {
            CalculatorUiState(
                expression = "",
                naturalNode = NaturalMathNode.Text("0"),
                previewResult = "",
                mainResult = "0",
                exactFraction = null,
                showFraction = false,
                errorMessage = null,
                isShiftActive = false,
                isAlphaActive = false
            )
        }
    }

    fun toggleFractionDisplay() {
        _uiState.update {
            if (it.exactFraction != null) {
                it.copy(showFraction = !it.showFraction)
            } else it
        }
    }

    fun memoryAdd(subtract: Boolean = false) {
        val prefs = preferences.value
        val currentExpr = _uiState.value.expression.ifBlank { _uiState.value.mainResult }
        val res = container.mathEngine.evaluate(
            currentExpr,
            com.lt.calculator.core.engine.EvaluationContext(
                angleUnit = prefs.angleUnit,
                ans = prefs.ansValue,
                memory = prefs.memoryValue,
                variables = prefs.variables
            )
        )
        if (res is CalculationResult.Success) {
            val delta = if (subtract) -res.value else res.value
            val updated = prefs.memoryValue + delta
            viewModelScope.launch {
                container.preferencesRepository.setMemoryValue(updated)
            }
            _uiState.update {
                it.copy(
                    statusBanner = "M = ${MathExpressionEngine.formatNumber(updated, prefs.decimalPrecision)}",
                    justEvaluated = true
                )
            }
        }
    }

    fun memoryClear() {
        viewModelScope.launch {
            container.preferencesRepository.setMemoryValue(0.0)
        }
        _uiState.update { it.copy(statusBanner = "Memory M cleared") }
    }

    fun evaluate() {
        val state = _uiState.value
        val prefs = preferences.value

        // Support repeated '=' press (e.g. 2+3 = 5, = 8, = 11)
        val exprToEval = if (state.justEvaluated && state.lastOperatorForRepeat != null && state.lastOperandForRepeat != null) {
            "Ans${state.lastOperatorForRepeat}${state.lastOperandForRepeat}"
        } else {
            balanceParentheses(state.expression)
        }

        if (exprToEval.isBlank()) return

        val context = com.lt.calculator.core.engine.EvaluationContext(
            angleUnit = prefs.angleUnit,
            ans = prefs.ansValue,
            memory = prefs.memoryValue,
            variables = prefs.variables,
            decimalPrecision = prefs.decimalPrecision,
            notationFormat = prefs.notationFormat
        )
        val outcome = container.mathEngine.evaluate(exprToEval, context)
        when (outcome) {
            is CalculationResult.Success -> {
                val repeatPair = extractTrailingOp(exprToEval)
                _uiState.update {
                    it.copy(
                        expression = exprToEval,
                        naturalNode = NaturalDisplayParser.parse(exprToEval),
                        mainResult = outcome.formatted,
                        previewResult = "",
                        exactFraction = outcome.exactFraction,
                        showFraction = false,
                        errorMessage = null,
                        justEvaluated = true,
                        isShiftActive = false,
                        isAlphaActive = false,
                        lastOperatorForRepeat = repeatPair?.first,
                        lastOperandForRepeat = repeatPair?.second,
                        statusBanner = null
                    )
                }
                viewModelScope.launch {
                    container.historyRepository.recordCalculation(
                        expression = exprToEval,
                        result = outcome.formatted,
                        exactFraction = outcome.exactFraction,
                        modeName = "Calculate",
                        angleUnit = prefs.angleUnit.label
                    )
                    container.preferencesRepository.setAnsValue(outcome.value)
                }
            }
            is CalculationResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorMessage = outcome.message,
                        justEvaluated = false,
                        isShiftActive = false,
                        isAlphaActive = false
                    )
                }
            }
        }
    }

    fun saveCurrentCalculation() {
        val state = _uiState.value
        val prefs = preferences.value
        if (state.expression.isBlank()) return
        viewModelScope.launch {
            container.historyRepository.recordCalculation(
                expression = state.expression,
                result = state.mainResult,
                exactFraction = state.exactFraction,
                modeName = "Saved",
                angleUnit = prefs.angleUnit.label,
                isSaved = true
            )
            _uiState.update { it.copy(statusBanner = "Saved to Bookmarks") }
        }
    }

    fun insertFromExternal(text: String) {
        val current = _uiState.value
        val next = if (current.justEvaluated) text else current.expression + text
        updateExpression(next)
    }

    fun loadExpressionFromHistory(expression: String) {
        updateExpression(expression)
    }

    fun cycleAngleUnit() {
        val next = when (preferences.value.angleUnit) {
            AngleUnit.DEG -> AngleUnit.RAD
            AngleUnit.RAD -> AngleUnit.GRAD
            AngleUnit.GRAD -> AngleUnit.DEG
        }
        viewModelScope.launch {
            container.preferencesRepository.setAngleUnit(next)
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        container.preferencesRepository.setThemeMode(mode)
    }

    fun setAngleUnit(unit: AngleUnit) = viewModelScope.launch {
        container.preferencesRepository.setAngleUnit(unit)
    }

    fun setDecimalPrecision(precision: Int) = viewModelScope.launch {
        container.preferencesRepository.setDecimalPrecision(precision)
    }

    fun setNotationFormat(format: NotationFormat) = viewModelScope.launch {
        container.preferencesRepository.setNotationFormat(format)
    }

    fun setHapticEnabled(enabled: Boolean) = viewModelScope.launch {
        container.preferencesRepository.setHapticEnabled(enabled)
    }

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        container.preferencesRepository.setSoundEnabled(enabled)
    }

    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch {
        container.preferencesRepository.setReducedMotion(enabled)
    }

    fun setShowParticles(enabled: Boolean) = viewModelScope.launch {
        container.preferencesRepository.setShowParticles(enabled)
    }

    fun toggleHistorySaved(entry: CalculationHistoryEntity) = viewModelScope.launch {
        container.historyRepository.toggleSaved(entry.id, entry.isSaved)
    }

    fun deleteHistoryEntry(id: Long) = viewModelScope.launch {
        container.historyRepository.deleteEntry(id)
    }

    fun clearHistory(includeSaved: Boolean) = viewModelScope.launch {
        if (includeSaved) container.historyRepository.clearAll()
        else container.historyRepository.clearUnsaved()
    }

    fun playKeyFeedbackSound() {
        container.feedbackManager.playKeySound(preferences.value.soundEnabled)
    }

    private fun updateExpression(newExpr: String) {
        val prefs = preferences.value
        val node = NaturalDisplayParser.parse(newExpr)
        val preview = if (newExpr.isNotBlank()) {
            val balanced = balanceParentheses(newExpr)
            when (val res = container.mathEngine.evaluate(
                balanced,
                com.lt.calculator.core.engine.EvaluationContext(
                    angleUnit = prefs.angleUnit,
                    ans = prefs.ansValue,
                    memory = prefs.memoryValue,
                    variables = prefs.variables,
                    decimalPrecision = prefs.decimalPrecision,
                    notationFormat = prefs.notationFormat
                )
            )) {
                is CalculationResult.Success -> res.formatted
                is CalculationResult.Error -> ""
            }
        } else ""

        _uiState.update {
            it.copy(
                expression = newExpr,
                naturalNode = node,
                previewResult = preview,
                errorMessage = null,
                justEvaluated = false,
                isShiftActive = false,
                isAlphaActive = false,
                statusBanner = null
            )
        }
    }

    private fun balanceParentheses(expr: String): String {
        val opens = expr.count { it == '(' }
        val closes = expr.count { it == ')' }
        return if (opens > closes) expr + ")".repeat(opens - closes) else expr
    }

    private fun extractTrailingOp(expr: String): Pair<String, String>? {
        val regex = Regex("""^.+([+\-×÷^])([0-9.]+)$""")
        val match = regex.matchEntire(expr) ?: return null
        return match.groupValues[1] to match.groupValues[2]
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = CalculatorViewModel(container) as T
    }
}
