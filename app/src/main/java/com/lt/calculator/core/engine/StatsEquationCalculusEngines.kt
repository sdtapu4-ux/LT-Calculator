package com.lt.calculator.core.engine

import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.ComplexValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sqrt

data class OneVarStats(
    val n: Int,
    val sumX: Double,
    val sumX2: Double,
    val mean: Double,
    val median: Double,
    val popVariance: Double,
    val sampleVariance: Double,
    val popStdDev: Double,
    val sampleStdDev: Double,
    val min: Double,
    val q1: Double,
    val q3: Double,
    val max: Double
)

data class TwoVarRegression(
    val n: Int,
    val meanX: Double,
    val meanY: Double,
    val slopeB: Double,
    val interceptA: Double,
    val correlationR: Double,
    val rSquared: Double,
    val sumXY: Double
)

object StatisticsEngine {
    fun computeOneVar(values: List<Double>): OneVarStats {
        require(values.isNotEmpty()) { "Enter at least 1 data point" }
        val sorted = values.sorted()
        val n = sorted.size
        val sumX = sorted.sum()
        val sumX2 = sorted.sumOf { it * it }
        val mean = sumX / n
        val median = medianOf(sorted)
        val sqDiff = sorted.sumOf { (it - mean) * (it - mean) }
        val popVar = sqDiff / n
        val sampleVar = if (n > 1) sqDiff / (n - 1) else 0.0
        val lowerHalf = sorted.subList(0, n / 2)
        val upperHalf = sorted.subList((n + 1) / 2, n)
        return OneVarStats(
            n = n,
            sumX = sumX,
            sumX2 = sumX2,
            mean = mean,
            median = median,
            popVariance = popVar,
            sampleVariance = sampleVar,
            popStdDev = sqrt(popVar),
            sampleStdDev = sqrt(sampleVar),
            min = sorted.first(),
            q1 = if (lowerHalf.isEmpty()) sorted.first() else medianOf(lowerHalf),
            q3 = if (upperHalf.isEmpty()) sorted.last() else medianOf(upperHalf),
            max = sorted.last()
        )
    }

    private fun medianOf(sorted: List<Double>): Double {
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
    }

    fun computeLinearRegression(points: List<Pair<Double, Double>>): TwoVarRegression {
        require(points.size >= 2) { "Enter at least 2 (x, y) pairs" }
        val n = points.size.toDouble()
        val sumX = points.sumOf { it.first }
        val sumY = points.sumOf { it.second }
        val sumX2 = points.sumOf { it.first * it.first }
        val sumY2 = points.sumOf { it.second * it.second }
        val sumXY = points.sumOf { it.first * it.second }
        val meanX = sumX / n
        val meanY = sumY / n

        val sxx = sumX2 - (sumX * sumX) / n
        val syy = sumY2 - (sumY * sumY) / n
        val sxy = sumXY - (sumX * sumY) / n
        require(abs(sxx) > 1e-12) { "Vertical x data: slope undefined" }

        val b = sxy / sxx
        val a = meanY - b * meanX
        val denom = sqrt(sxx * syy)
        val r = if (denom > 1e-12) (sxy / denom).coerceIn(-1.0, 1.0) else 0.0

        return TwoVarRegression(
            n = points.size,
            meanX = meanX,
            meanY = meanY,
            slopeB = b,
            interceptA = a,
            correlationR = r,
            rSquared = r * r,
            sumXY = sumXY
        )
    }
}

sealed class SystemSolution {
    data class Unique(val values: List<Double>) : SystemSolution()
    data object NoSolution : SystemSolution()
    data object InfiniteSolutions : SystemSolution()
}

enum class InequalityOperator(val symbol: String) {
    GT("> 0"),
    GTE("≥ 0"),
    LT("< 0"),
    LTE("≤ 0")
}

object EquationEngine {
    fun solveLinear(a: Double, b: Double): String {
        return when {
            abs(a) < 1e-12 && abs(b) < 1e-12 -> "Infinite solutions (0 = 0)"
            abs(a) < 1e-12 -> "No solution"
            else -> "x = ${MathExpressionEngine.formatNumber(-b / a, 8)}"
        }
    }

    fun solveSimultaneous(coefficients: List<List<Double>>, constants: List<Double>): SystemSolution {
        val n = constants.size
        val aug = Array(n) { r ->
            DoubleArray(n + 1) { c -> if (c < n) coefficients[r][c] else constants[r] }
        }
        var rank = 0
        for (col in 0 until n) {
            var pivot = rank
            for (r in rank + 1 until n) {
                if (abs(aug[r][col]) > abs(aug[pivot][col])) pivot = r
            }
            if (abs(aug[pivot][col]) < 1e-11) continue
            val tmp = aug[rank]; aug[rank] = aug[pivot]; aug[pivot] = tmp
            val div = aug[rank][col]
            for (c in col..n) aug[rank][c] /= div
            for (r in 0 until n) {
                if (r != rank && abs(aug[r][col]) > 1e-12) {
                    val factor = aug[r][col]
                    for (c in col..n) aug[r][c] -= factor * aug[rank][c]
                }
            }
            rank++
        }
        for (r in rank until n) {
            if (abs(aug[r][n]) > 1e-9) return SystemSolution.NoSolution
        }
        if (rank < n) return SystemSolution.InfiniteSolutions
        return SystemSolution.Unique(List(n) { r ->
            val v = aug[r][n]
            if (abs(v) < 1e-12) 0.0 else v
        })
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): List<ComplexValue> {
        require(abs(a) > 1e-12) { "Coefficient 'a' cannot be 0" }
        val disc = b * b - 4 * a * c
        return if (disc >= 0) {
            val sqrtD = sqrt(disc)
            listOf(
                ComplexValue((-b + sqrtD) / (2 * a), 0.0),
                ComplexValue((-b - sqrtD) / (2 * a), 0.0)
            )
        } else {
            val sqrtD = sqrt(-disc)
            listOf(
                ComplexValue(-b / (2 * a), sqrtD / (2 * a)),
                ComplexValue(-b / (2 * a), -sqrtD / (2 * a))
            )
        }
    }

    fun solveCubic(a: Double, b: Double, c: Double, d: Double): List<ComplexValue> {
        require(abs(a) > 1e-12) { "Coefficient 'a' cannot be 0" }
        val p = (3 * a * c - b * b) / (3 * a * a)
        val q = (2 * b * b * b - 9 * a * b * c + 27 * a * a * d) / (27 * a * a * a)
        val offset = -b / (3 * a)
        val disc = (q / 2) * (q / 2) + (p / 3) * (p / 3) * (p / 3)

        return if (disc > 1e-12) {
            val sqrtD = sqrt(disc)
            val u = cbrtSigned(-q / 2 + sqrtD)
            val v = cbrtSigned(-q / 2 - sqrtD)
            val x1 = u + v + offset
            val realPart = -(u + v) / 2 + offset
            val imagPart = (u - v) * sqrt(3.0) / 2
            listOf(
                ComplexValue(x1, 0.0),
                ComplexValue(realPart, imagPart),
                ComplexValue(realPart, -imagPart)
            )
        } else if (abs(disc) <= 1e-12) {
            val u = cbrtSigned(-q / 2)
            listOf(
                ComplexValue(2 * u + offset, 0.0),
                ComplexValue(-u + offset, 0.0),
                ComplexValue(-u + offset, 0.0)
            )
        } else {
            val r = sqrt(-(p / 3).pow(3))
            val phi = acos((-q / (2 * r)).coerceIn(-1.0, 1.0))
            val t = 2 * cbrtSigned(r)
            listOf(
                ComplexValue(t * cos(phi / 3) + offset, 0.0),
                ComplexValue(t * cos((phi + 2 * PI) / 3) + offset, 0.0),
                ComplexValue(t * cos((phi + 4 * PI) / 3) + offset, 0.0)
            )
        }
    }

    private fun cbrtSigned(x: Double): Double = sign(x) * abs(x).pow(1.0 / 3.0)

    fun solveNumericalRoot(
        expression: String,
        initialGuess: Double,
        angleUnit: AngleUnit,
        engine: MathExpressionEngine = MathExpressionEngine()
    ): Double {
        val ctx = EvaluationContext(angleUnit = angleUnit)
        var x = initialGuess
        val h = 1e-6
        for (iter in 0 until 60) {
            val fx = engine.evaluateForVariable(expression, "x", x, ctx)
            if (fx.isNaN()) throw IllegalArgumentException("Function undefined at x=$x")
            if (abs(fx) < 1e-11) return if (abs(x) < 1e-12) 0.0 else x
            val fp = (engine.evaluateForVariable(expression, "x", x + h, ctx) -
                engine.evaluateForVariable(expression, "x", x - h, ctx)) / (2 * h)
            if (fp.isNaN() || abs(fp) < 1e-12) break
            val next = x - fx / fp
            if (abs(next - x) < 1e-11) return if (abs(next) < 1e-12) 0.0 else next
            x = next
        }
        val finalFx = engine.evaluateForVariable(expression, "x", x, ctx)
        if (!finalFx.isNaN() && abs(finalFx) < 1e-5) return x
        throw IllegalArgumentException("Root did not converge from x₀=$initialGuess")
    }

    fun solveQuadraticInequality(a: Double, b: Double, c: Double, op: InequalityOperator): String {
        require(abs(a) > 1e-12) { "Coefficient 'a' cannot be 0" }
        val inclusive = op == InequalityOperator.GTE || op == InequalityOperator.LTE
        val wantPositive = op == InequalityOperator.GT || op == InequalityOperator.GTE
        val disc = b * b - 4 * a * c
        if (disc < -1e-12) {
            val alwaysPos = a > 0
            return if (alwaysPos == wantPositive) "All real numbers: (−∞, +∞)" else "No real solution (∅)"
        }
        val r1 = (-b - sqrt(maxOf(0.0, disc))) / (2 * a)
        val r2 = (-b + sqrt(maxOf(0.0, disc))) / (2 * a)
        val low = minOf(r1, r2)
        val high = maxOf(r1, r2)
        val lowS = MathExpressionEngine.formatNumber(low, 6)
        val highS = MathExpressionEngine.formatNumber(high, 6)

        if (abs(low - high) < 1e-10) {
            val outsideMatches = (a > 0) == wantPositive
            return when {
                outsideMatches && inclusive -> "All real numbers: (−∞, +∞)"
                outsideMatches && !inclusive -> "x ≠ $lowS  i.e. (−∞, $lowS) ∪ ($lowS, +∞)"
                !outsideMatches && inclusive -> "x = $lowS"
                else -> "No real solution (∅)"
            }
        }

        val leftBr = if (inclusive) "[" else "("
        val rightBr = if (inclusive) "]" else ")"
        val leftOutBr = if (inclusive) "]" else ")"
        val rightOutBr = if (inclusive) "[" else "("
        val outsideMatches = (a > 0) == wantPositive
        return if (outsideMatches) {
            "x ∈ (−∞, $lowS$leftOutBr ∪ $rightOutBr$highS, +∞)"
        } else {
            "x ∈ $leftBr$lowS, $highS$rightBr"
        }
    }
}

data class TableRow(val x: Double, val fx: Double, val gx: Double? = null)

object CalculusEngine {
    fun generateTable(
        fxExpr: String,
        gxExpr: String?,
        start: Double,
        end: Double,
        step: Double,
        angleUnit: AngleUnit,
        engine: MathExpressionEngine = MathExpressionEngine()
    ): List<TableRow> {
        require(step > 0) { "Step must be > 0" }
        require(end >= start) { "End must be ≥ Start" }
        val maxRows = 250
        val ctx = EvaluationContext(angleUnit = angleUnit)
        val rows = mutableListOf<TableRow>()
        var x = start
        var count = 0
        while (x <= end + step * 1e-7 && count < maxRows) {
            val cleanX = if (abs(x) < 1e-12) 0.0 else x
            val fx = engine.evaluateForVariable(fxExpr, "x", cleanX, ctx)
            val gx = if (!gxExpr.isNullOrBlank()) engine.evaluateForVariable(gxExpr, "x", cleanX, ctx) else null
            rows.add(TableRow(cleanX, fx, gx))
            x += step
            count++
        }
        return rows
    }

    /**
     * Composite Simpson's rule with 200 subintervals for fast, accurate offline definite integration.
     */
    fun integrate(
        expression: String,
        lower: Double,
        upper: Double,
        angleUnit: AngleUnit,
        engine: MathExpressionEngine = MathExpressionEngine()
    ): Double {
        if (lower == upper) return 0.0
        val n = 200
        val h = (upper - lower) / n
        val ctx = EvaluationContext(angleUnit = angleUnit)
        var sum = engine.evaluateForVariable(expression, "x", lower, ctx) +
            engine.evaluateForVariable(expression, "x", upper, ctx)
        for (i in 1 until n) {
            val x = lower + i * h
            val weight = if (i % 2 == 0) 2.0 else 4.0
            sum += weight * engine.evaluateForVariable(expression, "x", x, ctx)
        }
        val result = sum * h / 3.0
        require(!result.isNaN() && !result.isInfinite()) { "Integral failed: domain error inside bounds" }
        return if (abs(result) < 1e-12) 0.0 else result
    }

    /**
     * 5-point central difference stencil for high-precision numerical differentiation.
     */
    fun differentiate(
        expression: String,
        atX: Double,
        angleUnit: AngleUnit,
        engine: MathExpressionEngine = MathExpressionEngine()
    ): Double {
        val h = 1e-4
        val ctx = EvaluationContext(angleUnit = angleUnit)
        val f1 = engine.evaluateForVariable(expression, "x", atX - 2 * h, ctx)
        val f2 = engine.evaluateForVariable(expression, "x", atX - h, ctx)
        val f3 = engine.evaluateForVariable(expression, "x", atX + h, ctx)
        val f4 = engine.evaluateForVariable(expression, "x", atX + 2 * h, ctx)
        val deriv = (f1 - 8 * f2 + 8 * f3 - f4) / (12 * h)
        require(!deriv.isNaN() && !deriv.isInfinite()) { "Derivative undefined at x = $atX" }
        return if (abs(deriv) < 1e-11) 0.0 else deriv
    }
}
