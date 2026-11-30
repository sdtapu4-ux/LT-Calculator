package com.lt.calculator.ui.matrix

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
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.MatrixData
import com.lt.calculator.core.engine.MatrixEngine
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtActionButton
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.LtResultCard
import com.lt.calculator.ui.theme.ModeScreenScaffold

@Composable
fun MatrixScreen(onBack: () -> Unit) {
    val colors = LocalLtColors.current
    var activeMatrixTab by remember { mutableIntStateOf(0) } // 0 = MatA, 1 = MatB
    var rowsA by remember { mutableIntStateOf(2) }
    var colsA by remember { mutableIntStateOf(2) }
    var rowsB by remember { mutableIntStateOf(2) }
    var colsB by remember { mutableIntStateOf(2) }

    var matA by remember {
        mutableStateOf(List(4) { r -> List(4) { c -> if (r == c) "1" else if (r == 0 && c == 1) "2" else "0" } })
    }
    var matB by remember {
        mutableStateOf(List(4) { r -> List(4) { c -> if (r == c) "3" else "1" } })
    }

    var resultTitle by remember { mutableStateOf("Matrix Output") }
    var resultText by remember { mutableStateOf("Choose an operation below") }
    var isError by remember { mutableStateOf(false) }

    fun toMatrixData(grid: List<List<String>>, rCount: Int, cCount: Int): MatrixData {
        return MatrixData(
            rows = rCount,
            cols = cCount,
            values = List(rCount) { r ->
                List(cCount) { c -> grid[r][c].toDoubleOrNull() ?: 0.0 }
            }
        )
    }

    fun formatMatrix(m: MatrixData): String {
        return m.values.joinToString("\n") { row ->
            "[ " + row.joinToString("   ") { MathExpressionEngine.formatNumber(it, 5) } + " ]"
        }
    }

    fun runOp(label: String, block: () -> String) {
        try {
            resultTitle = label
            resultText = block()
            isError = false
        } catch (e: Exception) {
            resultTitle = "Matrix Error"
            resultText = e.message ?: "Invalid operation"
            isError = true
        }
    }

    ModeScreenScaffold(
        title = "Matrix Mode",
        subtitle = "Up to 4×4 Linear Algebra",
        onBack = onBack
    ) {
        LtChipSelector(
            options = listOf("Edit MatA ($rowsA×$colsA)", "Edit MatB ($rowsB×$colsB)"),
            selectedIndex = activeMatrixTab,
            onSelect = { activeMatrixTab = it }
        )

        val currentRows = if (activeMatrixTab == 0) rowsA else rowsB
        val currentCols = if (activeMatrixTab == 0) colsA else colsB
        val currentGrid = if (activeMatrixTab == 0) matA else matB

        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dimensions", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Rows", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        LtChipSelector(
                            options = listOf("1", "2", "3", "4"),
                            selectedIndex = currentRows - 1,
                            onSelect = { idx ->
                                if (activeMatrixTab == 0) rowsA = idx + 1 else rowsB = idx + 1
                            }
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Cols", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        LtChipSelector(
                            options = listOf("1", "2", "3", "4"),
                            selectedIndex = currentCols - 1,
                            onSelect = { idx ->
                                if (activeMatrixTab == 0) colsA = idx + 1 else colsB = idx + 1
                            }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                for (r in 0 until currentRows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until currentCols) {
                            LtOutlinedInput(
                                value = currentGrid[r][c],
                                onValueChange = { newVal ->
                                    val updated = currentGrid.mapIndexed { ri, rowList ->
                                        rowList.mapIndexed { ci, cell ->
                                            if (ri == r && ci == c) newVal else cell
                                        }
                                    }
                                    if (activeMatrixTab == 0) matA = updated else matB = updated
                                },
                                label = "${r + 1},${c + 1}",
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Matrix Operations
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("A + B", onClick = {
                runOp("MatA + MatB") {
                    formatMatrix(MatrixEngine.add(toMatrixData(matA, rowsA, colsA), toMatrixData(matB, rowsB, colsB)))
                }
            }, modifier = Modifier.weight(1f), testTag = "matrix_add_btn")
            LtActionButton("A − B", onClick = {
                runOp("MatA − MatB") {
                    formatMatrix(MatrixEngine.subtract(toMatrixData(matA, rowsA, colsA), toMatrixData(matB, rowsB, colsB)))
                }
            }, modifier = Modifier.weight(1f))
            LtActionButton("A × B", onClick = {
                runOp("MatA × MatB") {
                    formatMatrix(MatrixEngine.multiply(toMatrixData(matA, rowsA, colsA), toMatrixData(matB, rowsB, colsB)))
                }
            }, modifier = Modifier.weight(1f), accent = colors.accentPurple)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LtActionButton("det(A)", onClick = {
                runOp("Determinant det(MatA)") {
                    val d = MatrixEngine.determinant(toMatrixData(matA, rowsA, colsA))
                    "det(A) = ${MathExpressionEngine.formatNumber(d, 8)}"
                }
            }, modifier = Modifier.weight(1f), accent = colors.accentPurple, testTag = "matrix_det_btn")
            LtActionButton("A⁻¹", onClick = {
                runOp("Inverse MatA⁻¹") {
                    formatMatrix(MatrixEngine.inverse(toMatrixData(matA, rowsA, colsA)))
                }
            }, modifier = Modifier.weight(1f), testTag = "matrix_inv_btn")
            LtActionButton("Aᵀ", onClick = {
                runOp("Transpose MatAᵀ") {
                    formatMatrix(MatrixEngine.transpose(toMatrixData(matA, rowsA, colsA)))
                }
            }, modifier = Modifier.weight(1f))
            LtActionButton("Iₙ", onClick = {
                val n = rowsA.coerceAtMost(4)
                val id = MatrixData.identity(n)
                matA = List(4) { r -> List(4) { c -> if (r < n && c < n) id.values[r][c].toInt().toString() else "0" } }
                colsA = n
                runOp("Identity Matrix I$n") { formatMatrix(id) }
            }, modifier = Modifier.weight(1f), accent = colors.accentPurple)
        }

        LtResultCard(title = resultTitle, resultText = resultText, isError = isError)
        Spacer(Modifier.height(16.dp))
    }
}
