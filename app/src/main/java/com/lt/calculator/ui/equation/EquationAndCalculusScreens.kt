package com.lt.calculator.ui.equation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lt.calculator.core.engine.CalculusEngine
import com.lt.calculator.core.engine.ComplexEngine
import com.lt.calculator.core.engine.EquationEngine
import com.lt.calculator.core.engine.InequalityOperator
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.NaturalDisplayParser
import com.lt.calculator.core.engine.NaturalMathNode
import com.lt.calculator.core.engine.SystemSolution
import com.lt.calculator.core.engine.TableRow
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.ui.calculator.NaturalMathRenderer
import com.lt.calculator.ui.theme.JetBrainsMonoFamily
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtActionButton
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.LtResultCard
import com.lt.calculator.ui.theme.ModeScreenScaffold

@Composable
fun EquationScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var tab by remember { mutableIntStateOf(2) } // 0=Linear, 1=Simul 2x2, 2=Quadratic, 3=Cubic, 4=Root f(x)=0

    // Linear / Quadratic / Cubic coefficients
    var aStr by remember { mutableStateOf("1") }
    var bStr by remember { mutableStateOf("-5") }
    var cStr by remember { mutableStateOf("6") }
    var dStr by remember { mutableStateOf("0") }

    // Simultaneous 2x2 / 3x3
    var simSize by remember { mutableIntStateOf(0) } // 0 -> 2x2, 1 -> 3x3
    var sGrid by remember {
        mutableStateOf(
            listOf(
                listOf("2", "1", "0", "5"),
                listOf("1", "-1", "0", "1"),
                listOf("1", "1", "1", "6")
            )
        )
    }

    // Numerical root solver
    var rootExpr by remember { mutableStateOf("x^3 - 2*x - 5") }
    var rootGuess by remember { mutableStateOf("2") }

    var resultTitle by remember { mutableStateOf("Equation Solver") }
    var resultText by remember { mutableStateOf("Configure coefficients and tap Solve") }
    var isError by remember { mutableStateOf(false) }

    fun fmt(v: Double) = MathExpressionEngine.formatNumber(v, 7)

    ModeScreenScaffold(
        title = "Equation Mode",
        subtitle = "Linear, Simultaneous, Polynomial & Root Solver",
        onBack = onBack
    ) {
        LtChipSelector(
            options = listOf("ax+b", "Simul", "Quad", "Cubic", "f(x)=0"),
            selectedIndex = tab,
            onSelect = { tab = it }
        )

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (tab) {
                    0 -> {
                        Text("ax + b = 0", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LtOutlinedInput(aStr, { aStr = it }, "a", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(bStr, { bStr = it }, "b", Modifier.weight(1f), KeyboardType.Decimal)
                        }
                    }
                    1 -> {
                        LtChipSelector(
                            options = listOf("2 Unknowns (x, y)", "3 Unknowns (x, y, z)"),
                            selectedIndex = simSize,
                            onSelect = { simSize = it }
                        )
                        val count = if (simSize == 0) 2 else 3
                        for (r in 0 until count) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (c in 0 until count) {
                                    LtOutlinedInput(
                                        value = sGrid[r][c],
                                        onValueChange = { v ->
                                            sGrid = sGrid.mapIndexed { ri, row ->
                                                row.mapIndexed { ci, cell -> if (ri == r && ci == c) v else cell }
                                            }
                                        },
                                        label = listOf("x", "y", "z")[c] + (r + 1),
                                        keyboardType = KeyboardType.Decimal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                LtOutlinedInput(
                                    value = sGrid[r][3],
                                    onValueChange = { v ->
                                        sGrid = sGrid.mapIndexed { ri, row ->
                                            row.mapIndexed { ci, cell -> if (ri == r && ci == 3) v else cell }
                                        }
                                    },
                                    label = "=c${r + 1}",
                                    keyboardType = KeyboardType.Decimal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    2 -> {
                        Text("ax² + bx + c = 0", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LtOutlinedInput(aStr, { aStr = it }, "a", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(bStr, { bStr = it }, "b", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(cStr, { cStr = it }, "c", Modifier.weight(1f), KeyboardType.Decimal)
                        }
                    }
                    3 -> {
                        Text("ax³ + bx² + cx + d = 0", style = MaterialTheme.typography.titleMedium, color = colors.accentPurple)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LtOutlinedInput(aStr, { aStr = it }, "a", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(bStr, { bStr = it }, "b", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(cStr, { cStr = it }, "c", Modifier.weight(1f), KeyboardType.Decimal)
                            LtOutlinedInput(dStr, { dStr = it }, "d", Modifier.weight(1f), KeyboardType.Decimal)
                        }
                    }
                    else -> {
                        Text("Numerical Root Finder (Newton-Raphson)", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                        LtOutlinedInput(rootExpr, { rootExpr = it }, "f(x) = 0", Modifier.fillMaxWidth())
                        LtOutlinedInput(rootGuess, { rootGuess = it }, "Initial guess x₀", Modifier.fillMaxWidth(), KeyboardType.Decimal)
                    }
                }

                LtActionButton(
                    text = "Solve Equation",
                    onClick = {
                        try {
                            isError = false
                            when (tab) {
                                0 -> {
                                    val a = aStr.toDoubleOrNull() ?: 0.0
                                    val b = bStr.toDoubleOrNull() ?: 0.0
                                    resultTitle = "Linear Solution"
                                    resultText = EquationEngine.solveLinear(a, b)
                                }
                                1 -> {
                                    val count = if (simSize == 0) 2 else 3
                                    val coeffs = List(count) { r -> List(count) { c -> sGrid[r][c].toDoubleOrNull() ?: 0.0 } }
                                    val consts = List(count) { r -> sGrid[r][3].toDoubleOrNull() ?: 0.0 }
                                    resultTitle = "Simultaneous ${count}×$count System"
                                    resultText = when (val sol = EquationEngine.solveSimultaneous(coeffs, consts)) {
                                        is SystemSolution.Unique -> {
                                            val vars = listOf("x", "y", "z")
                                            sol.values.mapIndexed { idx, v -> "${vars[idx]} = ${fmt(v)}" }.joinToString("\n")
                                        }
                                        SystemSolution.NoSolution -> "No solution (inconsistent system)"
                                        SystemSolution.InfiniteSolutions -> "Infinitely many solutions"
                                    }
                                }
                                2 -> {
                                    val a = aStr.toDoubleOrNull() ?: 0.0
                                    val b = bStr.toDoubleOrNull() ?: 0.0
                                    val c = cStr.toDoubleOrNull() ?: 0.0
                                    val roots = EquationEngine.solveQuadratic(a, b, c)
                                    resultTitle = "Quadratic Roots"
                                    resultText = "x₁ = ${ComplexEngine.formatRectangular(roots[0], 6)}\n" +
                                        "x₂ = ${ComplexEngine.formatRectangular(roots[1], 6)}"
                                }
                                3 -> {
                                    val a = aStr.toDoubleOrNull() ?: 0.0
                                    val b = bStr.toDoubleOrNull() ?: 0.0
                                    val c = cStr.toDoubleOrNull() ?: 0.0
                                    val d = dStr.toDoubleOrNull() ?: 0.0
                                    val roots = EquationEngine.solveCubic(a, b, c, d)
                                    resultTitle = "Cubic Roots"
                                    resultText = roots.mapIndexed { i, r ->
                                        "x${i + 1} = ${ComplexEngine.formatRectangular(r, 6)}"
                                    }.joinToString("\n")
                                }
                                else -> {
                                    val guess = rootGuess.toDoubleOrNull() ?: 0.0
                                    val root = EquationEngine.solveNumericalRoot(rootExpr, guess, angleUnit)
                                    resultTitle = "Numerical Root"
                                    resultText = "x ≈ ${fmt(root)}"
                                }
                            }
                        } catch (e: Exception) {
                            resultTitle = "Solver Error"
                            resultText = e.message ?: "Invalid input"
                            isError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "solve_equation_button"
                )
            }
        }

        LtResultCard(title = resultTitle, resultText = resultText, isError = isError)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun InequalityScreen(onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var opIndex by remember { mutableIntStateOf(0) }
    val ops = InequalityOperator.entries
    var aStr by remember { mutableStateOf("1") }
    var bStr by remember { mutableStateOf("-5") }
    var cStr by remember { mutableStateOf("6") }
    var resultText by remember { mutableStateOf("x ∈ (−∞, 2) ∪ (3, +∞)") }
    var isError by remember { mutableStateOf(false) }

    ModeScreenScaffold(
        title = "Inequality Mode",
        subtitle = "Quadratic Interval Solver ax² + bx + c",
        onBack = onBack
    ) {
        LtChipSelector(
            options = ops.map { it.symbol },
            selectedIndex = opIndex,
            onSelect = { opIndex = it }
        )

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "ax² + bx + c ${ops[opIndex].symbol}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.accentCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LtOutlinedInput(aStr, { aStr = it }, "a", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(bStr, { bStr = it }, "b", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(cStr, { cStr = it }, "c", Modifier.weight(1f), KeyboardType.Decimal)
                }
                LtActionButton(
                    text = "Solve Inequality",
                    onClick = {
                        try {
                            val a = aStr.toDoubleOrNull() ?: 0.0
                            val b = bStr.toDoubleOrNull() ?: 0.0
                            val c = cStr.toDoubleOrNull() ?: 0.0
                            resultText = EquationEngine.solveQuadraticInequality(a, b, c, ops[opIndex])
                            isError = false
                        } catch (e: Exception) {
                            resultText = e.message ?: "Invalid coefficients"
                            isError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LtResultCard(title = "Solution Interval", resultText = resultText, isError = isError)
    }
}

@Composable
fun TableScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var fxExpr by remember { mutableStateOf("x^2 - 2*x + 1") }
    var gxExpr by remember { mutableStateOf("sin(x)") }
    var startStr by remember { mutableStateOf("-2") }
    var endStr by remember { mutableStateOf("4") }
    var stepStr by remember { mutableStateOf("1") }
    var rows by remember { mutableStateOf<List<TableRow>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModeScreenScaffold(
        title = "Table Mode",
        subtitle = "Evaluate f(x) & g(x) over [Start, End]",
        onBack = onBack,
        scrollable = false
    ) {
        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LtOutlinedInput(fxExpr, { fxExpr = it }, "f(x)", Modifier.fillMaxWidth())
                LtOutlinedInput(gxExpr, { gxExpr = it }, "g(x) (optional)", Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LtOutlinedInput(startStr, { startStr = it }, "Start", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(endStr, { endStr = it }, "End", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(stepStr, { stepStr = it }, "Step", Modifier.weight(1f), KeyboardType.Decimal)
                }
                LtActionButton(
                    text = "Generate Value Table",
                    onClick = {
                        try {
                            errorMsg = null
                            rows = CalculusEngine.generateTable(
                                fxExpr = fxExpr,
                                gxExpr = gxExpr.ifBlank { null },
                                start = startStr.toDouble(),
                                end = endStr.toDouble(),
                                step = stepStr.toDouble(),
                                angleUnit = angleUnit
                            )
                        } catch (e: Exception) {
                            errorMsg = e.message ?: "Invalid table parameters"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (errorMsg != null) {
            LtResultCard("Table Error", errorMsg!!, isError = true)
        }

        LiquidGlassPanel(
            cornerRadius = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("x", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = colors.accentCyan, modifier = Modifier.weight(1f))
                    Text("f(x)", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    if (gxExpr.isNotBlank()) {
                        Text("g(x)", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = colors.accentPurple, modifier = Modifier.weight(1f))
                    }
                }
                HorizontalDivider(color = colors.glassBorder)
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(rows) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(MathExpressionEngine.formatNumber(row.x, 4), fontFamily = JetBrainsMonoFamily, color = colors.accentCyan, modifier = Modifier.weight(1f))
                            Text(MathExpressionEngine.formatNumber(row.fx, 6), fontFamily = JetBrainsMonoFamily, color = colors.textPrimary, modifier = Modifier.weight(1f))
                            if (row.gx != null) {
                                Text(MathExpressionEngine.formatNumber(row.gx, 6), fontFamily = JetBrainsMonoFamily, color = colors.accentPurple, modifier = Modifier.weight(1f))
                            }
                        }
                        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
fun IntegrationScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var expr by remember { mutableStateOf("x^2") }
    var lower by remember { mutableStateOf("0") }
    var upper by remember { mutableStateOf("3") }
    var resultText by remember { mutableStateOf("9") }
    var isError by remember { mutableStateOf(false) }

    ModeScreenScaffold(
        title = "Numerical Integration",
        subtitle = "Adaptive Simpson Definite Integral ∫ f(x)dx",
        onBack = onBack
    ) {
        LiquidGlassPanel(cornerRadius = 18.dp, glowAccent = colors.accentCyan) {
            BoxWrapperIntegral(expr, lower, upper)
        }

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LtOutlinedInput(expr, { expr = it }, "Integrand f(x)", Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LtOutlinedInput(lower, { lower = it }, "Lower a", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(upper, { upper = it }, "Upper b", Modifier.weight(1f), KeyboardType.Decimal)
                }
                LtActionButton(
                    text = "Compute ∫ f(x) dx",
                    onClick = {
                        try {
                            val a = lower.toDouble()
                            val b = upper.toDouble()
                            val res = CalculusEngine.integrate(expr, a, b, angleUnit)
                            resultText = "∫[$a, $b] ($expr) dx = ${MathExpressionEngine.formatNumber(res, 9)}"
                            isError = false
                        } catch (e: Exception) {
                            resultText = e.message ?: "Integration error"
                            isError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LtResultCard(title = "Definite Integral Result", resultText = resultText, isError = isError)
    }
}

@Composable
private fun BoxWrapperIntegral(expr: String, lower: String, upper: String) {
    val node = remember(expr, lower, upper) {
        NaturalMathNode.Integral(
            lower = NaturalDisplayParser.parse(lower.ifBlank { "a" }),
            upper = NaturalDisplayParser.parse(upper.ifBlank { "b" }),
            body = NaturalDisplayParser.parse(expr.ifBlank { "f(x)" })
        )
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NaturalMathRenderer(node = node, fontSize = 21.sp)
    }
}

@Composable
fun DifferentiationScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var expr by remember { mutableStateOf("x^3 + 2*x") }
    var atX by remember { mutableStateOf("2") }
    var resultText by remember { mutableStateOf("14") }
    var isError by remember { mutableStateOf(false) }

    ModeScreenScaffold(
        title = "Numerical Differentiation",
        subtitle = "5-Point Central Difference d/dx f(x)",
        onBack = onBack
    ) {
        LiquidGlassPanel(cornerRadius = 18.dp, glowAccent = colors.accentPurple) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NaturalMathRenderer(
                    node = NaturalMathNode.Derivative(
                        body = NaturalDisplayParser.parse(expr.ifBlank { "f(x)" }),
                        atValue = NaturalDisplayParser.parse("x=$atX")
                    ),
                    fontSize = 21.sp
                )
            }
        }

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LtOutlinedInput(expr, { expr = it }, "Function f(x)", Modifier.fillMaxWidth())
                LtOutlinedInput(atX, { atX = it }, "Evaluate at x =", Modifier.fillMaxWidth(), KeyboardType.Decimal)
                LtActionButton(
                    text = "Evaluate d/dx",
                    onClick = {
                        try {
                            val xVal = atX.toDouble()
                            val res = CalculusEngine.differentiate(expr, xVal, angleUnit)
                            resultText = "f'($xVal) = ${MathExpressionEngine.formatNumber(res, 9)}"
                            isError = false
                        } catch (e: Exception) {
                            resultText = e.message ?: "Differentiation error"
                            isError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    accent = colors.accentPurple
                )
            }
        }

        LtResultCard(title = "Derivative Value", resultText = resultText, isError = isError)
    }
}
