package com.lt.calculator.ui.scientific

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lt.calculator.core.engine.BaseNEngine
import com.lt.calculator.core.engine.ComplexEngine
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.NumberBase
import com.lt.calculator.core.engine.VectorData
import com.lt.calculator.core.engine.VectorEngine
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.ComplexValue
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtActionButton
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.LtResultCard
import com.lt.calculator.ui.theme.ModeScreenScaffold

@Composable
fun ComplexScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var aReal by remember { mutableStateOf("3") }
    var aImag by remember { mutableStateOf("4") }
    var bReal by remember { mutableStateOf("1") }
    var bImag by remember { mutableStateOf("-2") }

    var resultTitle by remember { mutableStateOf("Complex Result") }
    var resultText by remember { mutableStateOf("Enter z₁ and z₂ and pick an operation") }
    var isError by remember { mutableStateOf(false) }

    fun parseZ1() = ComplexValue(aReal.toDoubleOrNull() ?: 0.0, aImag.toDoubleOrNull() ?: 0.0)
    fun parseZ2() = ComplexValue(bReal.toDoubleOrNull() ?: 0.0, bImag.toDoubleOrNull() ?: 0.0)

    fun showComplex(title: String, z: ComplexValue) {
        resultTitle = title
        resultText = "Rectangular: ${ComplexEngine.formatRectangular(z)}\n" +
            "Polar:       ${ComplexEngine.formatPolar(z, angleUnit)}\n" +
            "|z| = ${MathExpressionEngine.formatNumber(ComplexEngine.modulus(z), 6)}   " +
            "arg = ${MathExpressionEngine.formatNumber(ComplexEngine.argument(z, angleUnit), 4)} ${angleUnit.label}"
        isError = false
    }

    ModeScreenScaffold(
        title = "Complex Numbers",
        subtitle = "a + bi, Modulus, Argument & Polar Conversion",
        onBack = onBack
    ) {
        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("z₁ = a + bi", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LtOutlinedInput(aReal, { aReal = it }, "Re(z₁)", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(aImag, { aImag = it }, "Im(z₁)", Modifier.weight(1f), KeyboardType.Decimal)
                }
                Text("z₂ = c + di", style = MaterialTheme.typography.titleMedium, color = colors.accentPurple)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LtOutlinedInput(bReal, { bReal = it }, "Re(z₂)", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(bImag, { bImag = it }, "Im(z₂)", Modifier.weight(1f), KeyboardType.Decimal)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("z₁ + z₂", { showComplex("z₁ + z₂", ComplexEngine.add(parseZ1(), parseZ2())) }, Modifier.weight(1f))
            LtActionButton("z₁ − z₂", { showComplex("z₁ − z₂", ComplexEngine.subtract(parseZ1(), parseZ2())) }, Modifier.weight(1f))
            LtActionButton("z₁ × z₂", { showComplex("z₁ × z₂", ComplexEngine.multiply(parseZ1(), parseZ2())) }, Modifier.weight(1f), colors.accentPurple)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("z₁ ÷ z₂", {
                try {
                    showComplex("z₁ ÷ z₂", ComplexEngine.divide(parseZ1(), parseZ2()))
                } catch (e: Exception) {
                    resultTitle = "Complex Error"; resultText = e.message ?: "Error"; isError = true
                }
            }, Modifier.weight(1f))
            LtActionButton("conj(z₁)", { showComplex("Conjugate z̄₁", ComplexEngine.conjugate(parseZ1())) }, Modifier.weight(1f), colors.accentPurple)
            LtActionButton("|z₁|, ∠", { showComplex("z₁ Rectangular & Polar", parseZ1()) }, Modifier.weight(1f))
        }

        LtResultCard(title = resultTitle, resultText = resultText, isError = isError)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun BaseNScreen(onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var activeBaseIdx by remember { mutableIntStateOf(0) }
    val bases = NumberBase.entries
    var inputA by remember { mutableStateOf("42") }
    var inputB by remember { mutableStateOf("15") }
    var opResult by remember { mutableStateOf<Long?>(42L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectedBase = bases[activeBaseIdx]

    fun parseCurrent(raw: String): Long? {
        return try {
            errorMsg = null
            BaseNEngine.parse(raw, selectedBase)
        } catch (_: Exception) {
            errorMsg = "Invalid ${selectedBase.label} digit"
            null
        }
    }

    ModeScreenScaffold(
        title = "Base-N Mode",
        subtitle = "Binary, Octal, Decimal, Hexadecimal & Bitwise",
        onBack = onBack
    ) {
        LtChipSelector(
            options = bases.map { it.label },
            selectedIndex = activeBaseIdx,
            onSelect = { newIdx ->
                val currentVal = parseCurrent(inputA)
                activeBaseIdx = newIdx
                if (currentVal != null) {
                    inputA = BaseNEngine.format(currentVal, bases[newIdx]).replace(" ", "")
                    opResult = currentVal
                }
            }
        )

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LtOutlinedInput(
                    value = inputA,
                    onValueChange = {
                        inputA = it.uppercase()
                        opResult = parseCurrent(it)
                    },
                    label = "Value A (${selectedBase.label})",
                    modifier = Modifier.fillMaxWidth()
                )
                LtOutlinedInput(
                    value = inputB,
                    onValueChange = { inputB = it.uppercase() },
                    label = "Value B (${selectedBase.label}) for Bitwise / Arithmetic",
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LtActionButton("AND", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = BaseNEngine.and(a, b)
                    }, Modifier.weight(1f))
                    LtActionButton("OR", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = BaseNEngine.or(a, b)
                    }, Modifier.weight(1f))
                    LtActionButton("XOR", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = BaseNEngine.xor(a, b)
                    }, Modifier.weight(1f), colors.accentPurple)
                    LtActionButton("NOT A", {
                        val a = parseCurrent(inputA)
                        if (a != null) opResult = BaseNEngine.not(a)
                    }, Modifier.weight(1f), colors.accentPurple)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LtActionButton("A + B", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = a + b
                    }, Modifier.weight(1f))
                    LtActionButton("A − B", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = a - b
                    }, Modifier.weight(1f))
                    LtActionButton("A × B", {
                        val a = parseCurrent(inputA); val b = parseCurrent(inputB)
                        if (a != null && b != null) opResult = a * b
                    }, Modifier.weight(1f), colors.accentPurple)
                }
            }
        }

        val displayText = if (errorMsg != null) {
            errorMsg!!
        } else {
            val v = opResult ?: 0L
            """
            DEC : ${BaseNEngine.format(v, NumberBase.DEC)}
            HEX : ${BaseNEngine.format(v, NumberBase.HEX)}
            OCT : ${BaseNEngine.format(v, NumberBase.OCT)}
            BIN : ${BaseNEngine.format(v, NumberBase.BIN)}
            """.trimIndent()
        }
        LtResultCard(title = "Multi-Base Register", resultText = displayText, isError = errorMsg != null)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun VectorScreen(angleUnit: AngleUnit, onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var dimTab by remember { mutableIntStateOf(1) } // 0 = 2D, 1 = 3D
    var ax by remember { mutableStateOf("2") }
    var ay by remember { mutableStateOf("3") }
    var az by remember { mutableStateOf("1") }
    var bx by remember { mutableStateOf("-1") }
    var by by remember { mutableStateOf("4") }
    var bz by remember { mutableStateOf("2") }

    var resultTitle by remember { mutableStateOf("Vector Output") }
    var resultText by remember { mutableStateOf("Select a vector operation") }
    var isError by remember { mutableStateOf(false) }

    fun vecA() = if (dimTab == 0) {
        VectorData(listOf(ax.toDoubleOrNull() ?: 0.0, ay.toDoubleOrNull() ?: 0.0))
    } else {
        VectorData(listOf(ax.toDoubleOrNull() ?: 0.0, ay.toDoubleOrNull() ?: 0.0, az.toDoubleOrNull() ?: 0.0))
    }

    fun vecB() = if (dimTab == 0) {
        VectorData(listOf(bx.toDoubleOrNull() ?: 0.0, by.toDoubleOrNull() ?: 0.0))
    } else {
        VectorData(listOf(bx.toDoubleOrNull() ?: 0.0, by.toDoubleOrNull() ?: 0.0, bz.toDoubleOrNull() ?: 0.0))
    }

    fun fmtVec(v: VectorData) =
        "⟨ " + v.components.joinToString(", ") { MathExpressionEngine.formatNumber(it, 6) } + " ⟩"

    ModeScreenScaffold(
        title = "Vector Mode",
        subtitle = "2D & 3D Vector Algebra",
        onBack = onBack
    ) {
        LtChipSelector(
            options = listOf("2D Vectors", "3D Vectors"),
            selectedIndex = dimTab,
            onSelect = { dimTab = it }
        )

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Vector A", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LtOutlinedInput(ax, { ax = it }, "Ax", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(ay, { ay = it }, "Ay", Modifier.weight(1f), KeyboardType.Decimal)
                    if (dimTab == 1) {
                        LtOutlinedInput(az, { az = it }, "Az", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                }
                Text("Vector B", style = MaterialTheme.typography.titleMedium, color = colors.accentPurple)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LtOutlinedInput(bx, { bx = it }, "Bx", Modifier.weight(1f), KeyboardType.Decimal)
                    LtOutlinedInput(by, { by = it }, "By", Modifier.weight(1f), KeyboardType.Decimal)
                    if (dimTab == 1) {
                        LtOutlinedInput(bz, { bz = it }, "Bz", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("A + B", {
                resultTitle = "Vector Sum A + B"
                resultText = fmtVec(VectorEngine.add(vecA(), vecB()))
                isError = false
            }, Modifier.weight(1f))
            LtActionButton("A − B", {
                resultTitle = "Vector Diff A − B"
                resultText = fmtVec(VectorEngine.subtract(vecA(), vecB()))
                isError = false
            }, Modifier.weight(1f))
            LtActionButton("A · B", {
                resultTitle = "Dot Product A · B"
                resultText = MathExpressionEngine.formatNumber(VectorEngine.dot(vecA(), vecB()), 8)
                isError = false
            }, Modifier.weight(1f), colors.accentPurple)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("A × B", {
                resultTitle = "Cross Product A × B"
                resultText = fmtVec(VectorEngine.cross(vecA(), vecB()))
                isError = false
            }, Modifier.weight(1f), colors.accentPurple)
            LtActionButton("|A| & |B|", {
                resultTitle = "Magnitudes"
                resultText = "|A| = ${MathExpressionEngine.formatNumber(VectorEngine.magnitude(vecA()), 6)}\n" +
                    "|B| = ${MathExpressionEngine.formatNumber(VectorEngine.magnitude(vecB()), 6)}"
                isError = false
            }, Modifier.weight(1f))
            LtActionButton("Angle θ", {
                try {
                    resultTitle = "Angle Between A & B"
                    val ang = VectorEngine.angleBetween(vecA(), vecB(), angleUnit)
                    resultText = "${MathExpressionEngine.formatNumber(ang, 6)} ${angleUnit.label}"
                    isError = false
                } catch (e: Exception) {
                    resultTitle = "Vector Error"; resultText = e.message ?: "Error"; isError = true
                }
            }, Modifier.weight(1f))
        }

        LtResultCard(title = resultTitle, resultText = resultText, isError = isError)
        Spacer(Modifier.height(16.dp))
    }
}
