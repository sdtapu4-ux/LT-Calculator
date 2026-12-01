package com.lt.calculator.core.engine

import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.ComplexValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object ComplexEngine {
    fun add(a: ComplexValue, b: ComplexValue) =
        ComplexValue(a.real + b.real, a.imaginary + b.imaginary)

    fun subtract(a: ComplexValue, b: ComplexValue) =
        ComplexValue(a.real - b.real, a.imaginary - b.imaginary)

    fun multiply(a: ComplexValue, b: ComplexValue) = ComplexValue(
        a.real * b.real - a.imaginary * b.imaginary,
        a.real * b.imaginary + a.imaginary * b.real
    )

    fun divide(a: ComplexValue, b: ComplexValue): ComplexValue {
        val denom = b.real * b.real + b.imaginary * b.imaginary
        require(denom != 0.0) { "Division by zero complex number" }
        return ComplexValue(
            (a.real * b.real + a.imaginary * b.imaginary) / denom,
            (a.imaginary * b.real - a.real * b.imaginary) / denom
        )
    }

    fun conjugate(z: ComplexValue) = ComplexValue(z.real, -z.imaginary)

    fun modulus(z: ComplexValue): Double = hypot(z.real, z.imaginary)

    fun argument(z: ComplexValue, angleUnit: AngleUnit): Double {
        val rad = atan2(z.imaginary, z.real)
        return MathExpressionEngine.fromRadians(rad, angleUnit)
    }

    fun power(z: ComplexValue, n: Int): ComplexValue {
        val r = modulus(z)
        val theta = atan2(z.imaginary, z.real)
        val rN = r.pow(n)
        return ComplexValue(rN * cos(n * theta), rN * sin(n * theta))
    }

    fun fromPolar(r: Double, angle: Double, angleUnit: AngleUnit): ComplexValue {
        val rad = MathExpressionEngine.toRadians(angle, angleUnit)
        return ComplexValue(r * cos(rad), r * sin(rad))
    }

    fun formatRectangular(z: ComplexValue, precision: Int = 6): String {
        val r = if (abs(z.real) < 1e-12) 0.0 else z.real
        val im = if (abs(z.imaginary) < 1e-12) 0.0 else z.imaginary
        val rStr = MathExpressionEngine.formatNumber(r, precision)
        val imAbsStr = MathExpressionEngine.formatNumber(abs(im), precision)
        return when {
            im == 0.0 -> rStr
            r == 0.0 -> if (im < 0) "-${imAbsStr}i" else "${imAbsStr}i"
            im < 0 -> "$rStr − ${imAbsStr}i"
            else -> "$rStr + ${imAbsStr}i"
        }
    }

    fun formatPolar(z: ComplexValue, angleUnit: AngleUnit, precision: Int = 6): String {
        val r = MathExpressionEngine.formatNumber(modulus(z), precision)
        val arg = MathExpressionEngine.formatNumber(argument(z, angleUnit), precision)
        val unitSym = when (angleUnit) {
            AngleUnit.DEG -> "°"
            AngleUnit.RAD -> " rad"
            AngleUnit.GRAD -> " grad"
        }
        return "$r ∠ $arg$unitSym"
    }
}

enum class NumberBase(val radix: Int, val label: String) {
    DEC(10, "DEC"),
    HEX(16, "HEX"),
    BIN(2, "BIN"),
    OCT(8, "OCT")
}

object BaseNEngine {
    fun parse(input: String, base: NumberBase): Long {
        val trimmed = input.trim().replace(" ", "").uppercase()
        require(trimmed.isNotEmpty()) { "Empty input" }
        return if (base == NumberBase.DEC) {
            trimmed.toLong(10)
        } else {
            if (trimmed.startsWith("-")) {
                -java.lang.Long.parseUnsignedLong(trimmed.drop(1), base.radix)
            } else {
                java.lang.Long.parseUnsignedLong(trimmed, base.radix)
            }
        }
    }

    fun format(value: Long, base: NumberBase): String {
        return when (base) {
            NumberBase.DEC -> value.toString(10)
            NumberBase.HEX -> java.lang.Long.toHexString(value).uppercase()
            NumberBase.OCT -> java.lang.Long.toOctalString(value)
            NumberBase.BIN -> {
                val raw = java.lang.Long.toBinaryString(value)
                val pad = (4 - raw.length % 4) % 4
                val padded = "0".repeat(pad) + raw
                padded.chunked(4).joinToString(" ")
            }
        }
    }

    fun and(a: Long, b: Long) = a and b
    fun or(a: Long, b: Long) = a or b
    fun xor(a: Long, b: Long) = a xor b
    fun not(a: Long) = a.inv()
    fun neg(a: Long) = -a
}

data class MatrixData(
    val rows: Int,
    val cols: Int,
    val values: List<List<Double>>
) {
    companion object {
        fun zeros(rows: Int, cols: Int): MatrixData =
            MatrixData(rows, cols, List(rows) { List(cols) { 0.0 } })

        fun identity(size: Int): MatrixData =
            MatrixData(size, size, List(size) { r -> List(size) { c -> if (r == c) 1.0 else 0.0 } })
    }
}

object MatrixEngine {
    fun add(a: MatrixData, b: MatrixData): MatrixData {
        require(a.rows == b.rows && a.cols == b.cols) {
            "Dimension mismatch: (${a.rows}×${a.cols}) + (${b.rows}×${b.cols})"
        }
        return MatrixData(a.rows, a.cols, List(a.rows) { r ->
            List(a.cols) { c -> a.values[r][c] + b.values[r][c] }
        })
    }

    fun subtract(a: MatrixData, b: MatrixData): MatrixData {
        require(a.rows == b.rows && a.cols == b.cols) {
            "Dimension mismatch: (${a.rows}×${a.cols}) − (${b.rows}×${b.cols})"
        }
        return MatrixData(a.rows, a.cols, List(a.rows) { r ->
            List(a.cols) { c -> a.values[r][c] - b.values[r][c] }
        })
    }

    fun multiply(a: MatrixData, b: MatrixData): MatrixData {
        require(a.cols == b.rows) {
            "Dimension mismatch: (${a.rows}×${a.cols}) × (${b.rows}×${b.cols})"
        }
        return MatrixData(a.rows, b.cols, List(a.rows) { r ->
            List(b.cols) { c ->
                var sum = 0.0
                for (k in 0 until a.cols) {
                    sum += a.values[r][k] * b.values[k][c]
                }
                if (abs(sum) < 1e-12) 0.0 else sum
            }
        })
    }

    fun transpose(a: MatrixData): MatrixData =
        MatrixData(a.cols, a.rows, List(a.cols) { r -> List(a.rows) { c -> a.values[c][r] } })

    fun determinant(a: MatrixData): Double {
        require(a.rows == a.cols) { "Determinant requires a square matrix" }
        val n = a.rows
        val mat = Array(n) { r -> a.values[r].toDoubleArray() }
        var det = 1.0
        for (i in 0 until n) {
            var pivot = i
            for (r in i + 1 until n) {
                if (abs(mat[r][i]) > abs(mat[pivot][i])) pivot = r
            }
            if (abs(mat[pivot][i]) < 1e-12) return 0.0
            if (pivot != i) {
                val tmp = mat[i]; mat[i] = mat[pivot]; mat[pivot] = tmp
                det = -det
            }
            det *= mat[i][i]
            for (r in i + 1 until n) {
                val factor = mat[r][i] / mat[i][i]
                for (c in i until n) {
                    mat[r][c] -= factor * mat[i][c]
                }
            }
        }
        return if (abs(det) < 1e-12) 0.0 else det
    }

    fun inverse(a: MatrixData): MatrixData {
        require(a.rows == a.cols) { "Inverse requires a square matrix" }
        val n = a.rows
        val aug = Array(n) { r ->
            DoubleArray(2 * n) { c ->
                if (c < n) a.values[r][c] else if (c - n == r) 1.0 else 0.0
            }
        }
        for (i in 0 until n) {
            var pivot = i
            for (r in i + 1 until n) {
                if (abs(aug[r][i]) > abs(aug[pivot][i])) pivot = r
            }
            require(abs(aug[pivot][i]) > 1e-12) { "Matrix is singular (det = 0)" }
            if (pivot != i) {
                val tmp = aug[i]; aug[i] = aug[pivot]; aug[pivot] = tmp
            }
            val div = aug[i][i]
            for (c in 0 until 2 * n) aug[i][c] /= div
            for (r in 0 until n) {
                if (r != i) {
                    val factor = aug[r][i]
                    for (c in 0 until 2 * n) {
                        aug[r][c] -= factor * aug[i][c]
                    }
                }
            }
        }
        return MatrixData(n, n, List(n) { r ->
            List(n) { c ->
                val v = aug[r][c + n]
                if (abs(v) < 1e-12) 0.0 else v
            }
        })
    }
}

data class VectorData(val components: List<Double>) {
    val dimension: Int get() = components.size
}

object VectorEngine {
    fun add(a: VectorData, b: VectorData): VectorData {
        require(a.dimension == b.dimension) { "Vector dimensions must match" }
        return VectorData(a.components.zip(b.components) { x, y -> x + y })
    }

    fun subtract(a: VectorData, b: VectorData): VectorData {
        require(a.dimension == b.dimension) { "Vector dimensions must match" }
        return VectorData(a.components.zip(b.components) { x, y -> x - y })
    }

    fun dot(a: VectorData, b: VectorData): Double {
        require(a.dimension == b.dimension) { "Vector dimensions must match" }
        return a.components.zip(b.components) { x, y -> x * y }.sum()
    }

    fun cross(a: VectorData, b: VectorData): VectorData {
        val ax = a.components.getOrElse(0) { 0.0 }
        val ay = a.components.getOrElse(1) { 0.0 }
        val az = a.components.getOrElse(2) { 0.0 }
        val bx = b.components.getOrElse(0) { 0.0 }
        val by = b.components.getOrElse(1) { 0.0 }
        val bz = b.components.getOrElse(2) { 0.0 }
        return VectorData(listOf(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx))
    }

    fun magnitude(v: VectorData): Double = sqrt(v.components.sumOf { it * it })

    fun angleBetween(a: VectorData, b: VectorData, unit: AngleUnit): Double {
        val magA = magnitude(a)
        val magB = magnitude(b)
        require(magA > 0 && magB > 0) { "Zero-length vector has undefined angle" }
        val cosTheta = (dot(a, b) / (magA * magB)).coerceIn(-1.0, 1.0)
        return MathExpressionEngine.fromRadians(kotlin.math.acos(cosTheta), unit)
    }
}
