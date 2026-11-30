package com.lt.calculator.core.model

enum class AngleUnit(val label: String) {
    DEG("DEG"),
    RAD("RAD"),
    GRAD("GRAD")
}

enum class ThemeMode(val label: String) {
    AMOLED_DARK("AMOLED Dark"),
    LIGHT("Crystal Light")
}

enum class NotationFormat(val label: String) {
    AUTO("Normal"),
    SCIENTIFIC("Sci"),
    FIXED("Fix")
}

enum class CalculatorMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val shortCode: String
) {
    CALCULATE("calculate", "Calculate", "Scientific & Natural Display", "COMP"),
    COMPLEX("complex", "Complex", "a+bi, Polar & Arg", "CMPLX"),
    BASE_N("base_n", "Base-N", "Bin, Oct, Dec, Hex & Bitwise", "BASE"),
    MATRIX("matrix", "Matrix", "4×4 Algebra, Det & Inverse", "MAT"),
    VECTOR("vector", "Vector", "2D/3D Dot, Cross & Angle", "VCT"),
    STATISTICS("statistics", "Statistics", "1-Var, 2-Var & Regression", "STAT"),
    EQUATION("equation", "Equation", "Systems, Quad, Cubic & Root", "EQN"),
    INEQUALITY("inequality", "Inequality", "Polynomial Interval Solver", "INEQ"),
    TABLE("table", "Table", "f(x) & g(x) Value Generator", "TABLE"),
    INTEGRATION("integration", "Integration", "Definite ∫ f(x)dx Solver", "∫dx"),
    DIFFERENTIATION("differentiation", "Differentiation", "Numerical d/dx Evaluator", "d/dx")
}

data class ComplexValue(val real: Double, val imaginary: Double)
