package com.lt.calculator.ui.scientific

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.NumberTheoryEngine
import com.lt.calculator.core.engine.ScientificConstantsLibrary
import com.lt.calculator.core.engine.UnitCategory
import com.lt.calculator.core.engine.UnitConverterEngine
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.ui.theme.JetBrainsMonoFamily
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtActionButton
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.LtResultCard
import com.lt.calculator.ui.theme.ModeScreenScaffold

@Composable
fun ScientificToolsScreen(
    angleUnit: AngleUnit,
    onInsertConstant: (String) -> Unit,
    onBack: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }

    ModeScreenScaffold(
        title = "Scientific Tools",
        subtitle = "Constants, Unit Converter & Number Theory",
        onBack = onBack,
        scrollable = activeTab != 0
    ) {
        LtChipSelector(
            options = listOf("Constants", "Converter", "Math Toolkit"),
            selectedIndex = activeTab,
            onSelect = { activeTab = it }
        )

        when (activeTab) {
            0 -> ConstantsLibraryTab(onInsertConstant)
            1 -> UnitConverterTab()
            else -> MathToolkitTab(angleUnit)
        }
    }
}

@Composable
private fun ConstantsLibraryTab(onInsertConstant: (String) -> Unit) {
    val colors = LocalLtColors.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        if (query.isBlank()) ScientificConstantsLibrary.constants
        else ScientificConstantsLibrary.constants.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    LtOutlinedInput(
        value = query,
        onValueChange = { query = it },
        label = "Search CODATA constants (c, h, G, k, Nₐ...)",
        modifier = Modifier.fillMaxWidth()
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(filtered) { item ->
            LiquidGlassPanel(
                cornerRadius = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onInsertConstant(item.value.toString())
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentCyan.copy(alpha = 0.16f))
                            .border(1.dp, colors.accentCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.symbol,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.accentCyan
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            "${item.formattedValue} ${item.unit}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            color = colors.accentPurple
                        )
                        Text("${item.category} • Tap to insert", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitConverterTab() {
    val colors = LocalLtColors.current
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = UnitConverterEngine.unitsByCategory[category].orEmpty()
    var fromIdx by remember(category) { mutableIntStateOf(0) }
    var toIdx by remember(category) { mutableIntStateOf(1.coerceAtMost(units.lastIndex)) }
    var inputVal by remember { mutableStateOf("1") }

    val fromUnit = units.getOrNull(fromIdx) ?: return
    val toUnit = units.getOrNull(toIdx) ?: return
    val numVal = inputVal.toDoubleOrNull()
    val converted = numVal?.let { UnitConverterEngine.convert(it, category, fromUnit, toUnit) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        UnitCategory.entries.forEach { cat ->
            val selected = cat == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.accentCyan.copy(alpha = 0.22f) else colors.glassKey)
                    .border(1.dp, if (selected) colors.accentCyan else colors.glassBorder, RoundedCornerShape(10.dp))
                    .clickable { category = cat }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    cat.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) colors.accentCyan else colors.textSecondary
                )
            }
        }
    }

    LiquidGlassPanel(cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LtOutlinedInput(
                value = inputVal,
                onValueChange = { inputVal = it },
                label = "Value in ${fromUnit.name} (${fromUnit.symbol})",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth()
            )
            Text("From Unit", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                units.forEachIndexed { i, u ->
                    val sel = i == fromIdx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) colors.accentCyan.copy(alpha = 0.2f) else colors.glassKey)
                            .border(1.dp, if (sel) colors.accentCyan else colors.glassBorder, RoundedCornerShape(10.dp))
                            .clickable { fromIdx = i }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(u.symbol, fontFamily = JetBrainsMonoFamily, color = if (sel) colors.accentCyan else colors.textPrimary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = {
                    val tmp = fromIdx; fromIdx = toIdx; toIdx = tmp
                }) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = "Swap Units", tint = colors.accentCyan)
                }
            }

            Text("To Unit", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                units.forEachIndexed { i, u ->
                    val sel = i == toIdx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) colors.accentPurple.copy(alpha = 0.2f) else colors.glassKey)
                            .border(1.dp, if (sel) colors.accentPurple else colors.glassBorder, RoundedCornerShape(10.dp))
                            .clickable { toIdx = i }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(u.symbol, fontFamily = JetBrainsMonoFamily, color = if (sel) colors.accentPurple else colors.textPrimary)
                    }
                }
            }
        }
    }

    val outText = if (converted != null) {
        "$inputVal ${fromUnit.symbol} = ${MathExpressionEngine.formatNumber(converted, 8)} ${toUnit.symbol}"
    } else "Enter a valid numeric value"
    LtResultCard(title = "${category.label} Conversion", resultText = outText)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun MathToolkitTab(angleUnit: AngleUnit) {
    val colors = LocalLtColors.current
    var intA by remember { mutableStateOf("48") }
    var intB by remember { mutableStateOf("180") }
    var primeN by remember { mutableStateOf("360") }
    var combN by remember { mutableStateOf("10") }
    var combR by remember { mutableStateOf("3") }
    var coordX by remember { mutableStateOf("3") }
    var coordY by remember { mutableStateOf("4") }
    var randMin by remember { mutableStateOf("1") }
    var randMax by remember { mutableStateOf("100") }

    var toolTitle by remember { mutableStateOf("Toolkit Output") }
    var toolResult by remember { mutableStateOf("Run any number-theory, coordinate, or random tool") }
    var isError by remember { mutableStateOf(false) }

    LiquidGlassPanel(cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("GCD, LCM & Prime Factorization", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtOutlinedInput(intA, { intA = it }, "Integer A", Modifier.weight(1f), KeyboardType.Number)
                LtOutlinedInput(intB, { intB = it }, "Integer B", Modifier.weight(1f), KeyboardType.Number)
            }
            LtActionButton("Compute GCD & LCM", {
                val a = intA.toLongOrNull(); val b = intB.toLongOrNull()
                if (a != null && b != null) {
                    toolTitle = "GCD & LCM($a, $b)"
                    toolResult = "GCD = ${NumberTheoryEngine.gcd(a, b)}\nLCM = ${NumberTheoryEngine.lcm(a, b)}"
                    isError = false
                } else {
                    toolTitle = "Input Error"; toolResult = "Enter valid integers"; isError = true
                }
            }, Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LtOutlinedInput(primeN, { primeN = it }, "Factorize N", Modifier.weight(1f), KeyboardType.Number)
                LtActionButton("Factors", {
                    val n = primeN.toLongOrNull()
                    if (n != null && n >= 2) {
                        toolTitle = "Prime Factorization of $n"
                        toolResult = "$n = ${NumberTheoryEngine.formatPrimeFactors(n)}"
                        isError = false
                    } else {
                        toolTitle = "Input Error"; toolResult = "Enter integer ≥ 2"; isError = true
                    }
                }, Modifier.weight(0.75f), colors.accentPurple)
            }
        }
    }

    LiquidGlassPanel(cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Permutations & Combinations", style = MaterialTheme.typography.titleMedium, color = colors.accentPurple)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtOutlinedInput(combN, { combN = it }, "n", Modifier.weight(1f), KeyboardType.Number)
                LtOutlinedInput(combR, { combR = it }, "r", Modifier.weight(1f), KeyboardType.Number)
            }
            LtActionButton("Compute nPr & nCr", {
                try {
                    val n = combN.toInt(); val r = combR.toInt()
                    toolTitle = "Combinatorics (n=$n, r=$r)"
                    toolResult = "nPr = ${NumberTheoryEngine.permutations(n, r)}\nnCr = ${NumberTheoryEngine.combinations(n, r)}"
                    isError = false
                } catch (e: Exception) {
                    toolTitle = "Domain Error"; toolResult = e.message ?: "Require 0 ≤ r ≤ n"; isError = true
                }
            }, Modifier.fillMaxWidth(), colors.accentPurple)
        }
    }

    LiquidGlassPanel(cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Coordinate Conversion & RNG", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtOutlinedInput(coordX, { coordX = it }, "x / r", Modifier.weight(1f), KeyboardType.Decimal)
                LtOutlinedInput(coordY, { coordY = it }, "y / θ", Modifier.weight(1f), KeyboardType.Decimal)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtActionButton("Pol(x, y)", {
                    val x = coordX.toDoubleOrNull() ?: 0.0
                    val y = coordY.toDoubleOrNull() ?: 0.0
                    val (r, theta) = NumberTheoryEngine.cartesianToPolar(x, y, angleUnit == AngleUnit.DEG)
                    toolTitle = "Rectangular → Polar"
                    toolResult = "r = ${MathExpressionEngine.formatNumber(r, 6)}\nθ = ${MathExpressionEngine.formatNumber(theta, 6)} ${if (angleUnit == AngleUnit.DEG) "°" else "rad"}"
                    isError = false
                }, Modifier.weight(1f))
                LtActionButton("Rec(r, θ)", {
                    val r = coordX.toDoubleOrNull() ?: 0.0
                    val theta = coordY.toDoubleOrNull() ?: 0.0
                    val (x, y) = NumberTheoryEngine.polarToCartesian(r, theta, angleUnit == AngleUnit.DEG)
                    toolTitle = "Polar → Rectangular"
                    toolResult = "x = ${MathExpressionEngine.formatNumber(x, 6)}\ny = ${MathExpressionEngine.formatNumber(y, 6)}"
                    isError = false
                }, Modifier.weight(1f), colors.accentPurple)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtOutlinedInput(randMin, { randMin = it }, "Min", Modifier.weight(1f), KeyboardType.Number)
                LtOutlinedInput(randMax, { randMax = it }, "Max", Modifier.weight(1f), KeyboardType.Number)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LtActionButton("Ran# (0..1)", {
                    toolTitle = "Random Decimal"
                    toolResult = MathExpressionEngine.formatNumber(NumberTheoryEngine.randomDecimal(), 6)
                    isError = false
                }, Modifier.weight(1f))
                LtActionButton("RanInt#", {
                    val mn = randMin.toIntOrNull() ?: 1
                    val mx = randMax.toIntOrNull() ?: 100
                    toolTitle = "Random Integer [$mn, $mx]"
                    toolResult = NumberTheoryEngine.randomInt(mn, mx).toString()
                    isError = false
                }, Modifier.weight(1f), colors.accentPurple)
            }
        }
    }

    LtResultCard(title = toolTitle, resultText = toolResult, isError = isError)
    Spacer(Modifier.height(16.dp))
}
