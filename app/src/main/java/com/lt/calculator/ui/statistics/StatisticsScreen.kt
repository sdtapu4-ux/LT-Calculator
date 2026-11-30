package com.lt.calculator.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.StatisticsEngine
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtActionButton
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.LtResultCard
import com.lt.calculator.ui.theme.ModeScreenScaffold

@Composable
fun StatisticsScreen(onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = 1-Var, 1 = 2-Var Regression
    var oneVarInput by remember { mutableStateOf("12, 15, 18, 21, 24, 29, 32") }
    var xValuesInput by remember { mutableStateOf("1, 2, 3, 4, 5") }
    var yValuesInput by remember { mutableStateOf("2.1, 3.9, 6.2, 8.0, 10.1") }

    var resultTitle by remember { mutableStateOf("Statistical Analysis") }
    var resultText by remember { mutableStateOf("Tap Calculate to compute statistics") }
    var isError by remember { mutableStateOf(false) }

    fun fmt(v: Double) = MathExpressionEngine.formatNumber(v, 6)

    ModeScreenScaffold(
        title = "Statistics Mode",
        subtitle = "1-Variable, 2-Variable & Linear Regression",
        onBack = onBack
    ) {
        LtChipSelector(
            options = listOf("1-Variable Stats", "2-Variable & Regression"),
            selectedIndex = modeTab,
            onSelect = { modeTab = it }
        )

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (modeTab == 0) {
                    Text(
                        "Enter values separated by commas or spaces",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    LtOutlinedInput(
                        value = oneVarInput,
                        onValueChange = { oneVarInput = it },
                        label = "Data X (e.g., 10, 20, 30, 40)",
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LtActionButton(
                        text = "Analyze 1-Variable Data",
                        onClick = {
                            try {
                                val nums = oneVarInput.split(Regex("[,\\s]+"))
                                    .filter { it.isNotBlank() }
                                    .map { it.toDouble() }
                                val s = StatisticsEngine.computeOneVar(nums)
                                resultTitle = "1-Variable Summary (n = ${s.n})"
                                resultText = """
                                    Mean (x̄)      = ${fmt(s.mean)}
                                    Median        = ${fmt(s.median)}
                                    Sum (Σx)      = ${fmt(s.sumX)}
                                    Sum Sq (Σx²)  = ${fmt(s.sumX2)}
                                    Sample SD (s) = ${fmt(s.sampleStdDev)}
                                    Pop SD (σ)    = ${fmt(s.popStdDev)}
                                    Sample Var s² = ${fmt(s.sampleVariance)}
                                    Pop Var σ²    = ${fmt(s.popVariance)}
                                    Min / Q1 / Q3 / Max = ${fmt(s.min)} / ${fmt(s.q1)} / ${fmt(s.q3)} / ${fmt(s.max)}
                                """.trimIndent()
                                isError = false
                            } catch (e: Exception) {
                                resultTitle = "Statistics Error"
                                resultText = e.message ?: "Invalid numbers"
                                isError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "stats_calc_button"
                    )
                } else {
                    Text(
                        "Enter matching X and Y data sequences",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    LtOutlinedInput(
                        value = xValuesInput,
                        onValueChange = { xValuesInput = it },
                        label = "X values",
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LtOutlinedInput(
                        value = yValuesInput,
                        onValueChange = { yValuesInput = it },
                        label = "Y values",
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LtActionButton(
                        text = "Compute Regression (y = a + bx)",
                        onClick = {
                            try {
                                val xs = xValuesInput.split(Regex("[,\\s]+")).filter { it.isNotBlank() }.map { it.toDouble() }
                                val ys = yValuesInput.split(Regex("[,\\s]+")).filter { it.isNotBlank() }.map { it.toDouble() }
                                require(xs.size == ys.size) { "X (${xs.size}) and Y (${ys.size}) counts must match" }
                                val reg = StatisticsEngine.computeLinearRegression(xs.zip(ys))
                                resultTitle = "2-Variable Linear Regression (n = ${reg.n})"
                                resultText = """
                                    y = ${fmt(reg.interceptA)} + ${fmt(reg.slopeB)}x
                                    Intercept (a) = ${fmt(reg.interceptA)}
                                    Slope (b)     = ${fmt(reg.slopeB)}
                                    Corr. (r)     = ${fmt(reg.correlationR)}
                                    R²            = ${fmt(reg.rSquared)}
                                    Mean x̄ / ȳ    = ${fmt(reg.meanX)} / ${fmt(reg.meanY)}
                                    Σxy           = ${fmt(reg.sumXY)}
                                """.trimIndent()
                                isError = false
                            } catch (e: Exception) {
                                resultTitle = "Regression Error"
                                resultText = e.message ?: "Invalid X/Y data"
                                isError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        accent = colors.accentPurple
                    )
                }
            }
        }

        LtResultCard(title = resultTitle, resultText = resultText, isError = isError)
        Spacer(Modifier.height(16.dp))
    }
}
