package com.lt.calculator.core.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Natural Textbook Display AST used by the Compose math renderer to draw
 * stacked fractions, radical vinculum bars, superscripts, subscripts,
 * integration/summation symbols, and matrices.
 */
sealed class NaturalMathNode {
    data class Row(val children: List<NaturalMathNode>) : NaturalMathNode()
    data class Text(val text: String, val isOperator: Boolean = false, val isSymbol: Boolean = false) : NaturalMathNode()
    data class Fraction(val numerator: NaturalMathNode, val denominator: NaturalMathNode) : NaturalMathNode()
    data class Sqrt(val radicand: NaturalMathNode, val index: NaturalMathNode? = null) : NaturalMathNode()
    data class Power(val base: NaturalMathNode, val exponent: NaturalMathNode) : NaturalMathNode()
    data class Subscript(val base: NaturalMathNode, val subscript: NaturalMathNode) : NaturalMathNode()
    data class Paren(val inner: NaturalMathNode) : NaturalMathNode()
    data class Abs(val inner: NaturalMathNode) : NaturalMathNode()
    data class Integral(
        val lower: NaturalMathNode,
        val upper: NaturalMathNode,
        val body: NaturalMathNode,
        val variable: String = "x"
    ) : NaturalMathNode()
    data class Summation(
        val variable: String,
        val lower: NaturalMathNode,
        val upper: NaturalMathNode,
        val body: NaturalMathNode
    ) : NaturalMathNode()
    data class Derivative(
        val body: NaturalMathNode,
        val variable: String = "x",
        val atValue: NaturalMathNode? = null
    ) : NaturalMathNode()
}

object NaturalDisplayParser {

    fun parse(expression: String): NaturalMathNode {
        if (expression.isBlank()) return NaturalMathNode.Text("0")
        return try {
            val cleaned = expression
                .replace("*", "×")
                .replace("pi", "π")
            val parser = NodeParser(cleaned)
            val node = parser.parseSum()
            if (parser.pos < cleaned.length) {
                NaturalMathNode.Text(cleaned)
            } else {
                node
            }
        } catch (_: Exception) {
            NaturalMathNode.Text(expression)
        }
    }

    private class NodeParser(private val src: String) {
        var pos = 0

        fun parseSum(): NaturalMathNode {
            val parts = mutableListOf<NaturalMathNode>()
            parts.add(parseProduct())
            while (pos < src.length && (src[pos] == '+' || src[pos] == '-' || src[pos] == '−')) {
                val op = if (src[pos] == '-') "−" else src[pos].toString()
                pos++
                parts.add(NaturalMathNode.Text(" $op ", isOperator = true))
                if (pos < src.length) parts.add(parseProduct())
            }
            return if (parts.size == 1) parts[0] else NaturalMathNode.Row(parts)
        }

        private fun parseProduct(): NaturalMathNode {
            var left = parsePower()
            while (pos < src.length) {
                skipSpaces()
                if (pos >= src.length) break
                val ch = src[pos]
                if (ch == '/' || ch == '÷') {
                    pos++
                    val right = if (pos < src.length) parsePower() else NaturalMathNode.Text("?")
                    left = NaturalMathNode.Fraction(unwrapParen(left), unwrapParen(right))
                } else if (ch == '×') {
                    pos++
                    val right = if (pos < src.length) parsePower() else NaturalMathNode.Text("")
                    left = combineRow(left, NaturalMathNode.Text(" × ", isOperator = true), right)
                } else if (ch == '+' || ch == '-' || ch == '−' || ch == ')' || ch == ',') {
                    break
                } else {
                    val right = parsePower()
                    left = combineRow(left, right)
                }
            }
            return left
        }

        private fun parsePower(): NaturalMathNode {
            val base = parsePrimary()
            if (pos < src.length && src[pos] == '^') {
                pos++
                val exp = if (pos < src.length) parsePower() else NaturalMathNode.Text("□")
                return NaturalMathNode.Power(base, unwrapParen(exp))
            }
            return base
        }

        private fun parsePrimary(): NaturalMathNode {
            skipSpaces()
            if (pos >= src.length) return NaturalMathNode.Text("")
            val ch = src[pos]
            if (ch == '(') {
                pos++
                if (pos < src.length && src[pos] == ')') {
                    pos++
                    return NaturalMathNode.Paren(NaturalMathNode.Text("□"))
                }
                val inner = parseSum()
                if (pos < src.length && src[pos] == ')') pos++
                return NaturalMathNode.Paren(inner)
            }
            if (ch == '√' || ch == '∛') {
                val isCube = ch == '∛'
                pos++
                val inner = if (pos < src.length && src[pos] == '(') {
                    pos++
                    val body = parseSum()
                    if (pos < src.length && src[pos] == ')') pos++
                    body
                } else if (pos < src.length) {
                    parsePrimary()
                } else {
                    NaturalMathNode.Text("□")
                }
                return NaturalMathNode.Sqrt(
                    radicand = inner,
                    index = if (isCube) NaturalMathNode.Text("3") else null
                )
            }
            if (ch == '-' || ch == '−') {
                pos++
                return combineRow(NaturalMathNode.Text("−"), parsePrimary())
            }
            if (ch.isDigit() || ch == '.') {
                val start = pos
                while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) pos++
                var text = src.substring(start, pos)
                // Handle postfix ! or % or ² ³
                while (pos < src.length && (src[pos] == '!' || src[pos] == '%')) {
                    text += src[pos]
                    pos++
                }
                return NaturalMathNode.Text(text)
            }
            if (ch.isLetter() || ch == 'π') {
                val start = pos
                while (pos < src.length && (src[pos].isLetterOrDigit() || src[pos] == '_' || src[pos] == 'π')) pos++
                val ident = src.substring(start, pos)
                if (ident == "sqrt" && pos < src.length && src[pos] == '(') {
                    pos++
                    val inner = parseSum()
                    if (pos < src.length && src[pos] == ')') pos++
                    return NaturalMathNode.Sqrt(inner)
                }
                if (ident == "cbrt" && pos < src.length && src[pos] == '(') {
                    pos++
                    val inner = parseSum()
                    if (pos < src.length && src[pos] == ')') pos++
                    return NaturalMathNode.Sqrt(inner, NaturalMathNode.Text("3"))
                }
                if (ident == "nroot" && pos < src.length && src[pos] == '(') {
                    pos++
                    val idxNode = parseSum()
                    if (pos < src.length && src[pos] == ',') pos++
                    val body = if (pos < src.length) parseSum() else NaturalMathNode.Text("□")
                    if (pos < src.length && src[pos] == ')') pos++
                    return NaturalMathNode.Sqrt(body, idxNode)
                }
                if (ident == "abs" && pos < src.length && src[pos] == '(') {
                    pos++
                    val inner = parseSum()
                    if (pos < src.length && src[pos] == ')') pos++
                    return NaturalMathNode.Abs(inner)
                }
                if (ident == "logBase" && pos < src.length && src[pos] == '(') {
                    pos++
                    val base = parseSum()
                    if (pos < src.length && src[pos] == ',') pos++
                    val arg = if (pos < src.length) parseSum() else NaturalMathNode.Text("□")
                    if (pos < src.length && src[pos] == ')') pos++
                    return combineRow(
                        NaturalMathNode.Subscript(NaturalMathNode.Text("log"), base),
                        NaturalMathNode.Paren(arg)
                    )
                }
                if (pos < src.length && src[pos] == '(') {
                    pos++
                    val arg = if (pos < src.length && src[pos] != ')') parseSum() else NaturalMathNode.Text("□")
                    if (pos < src.length && src[pos] == ')') pos++
                    return combineRow(
                        NaturalMathNode.Text(ident, isSymbol = true),
                        NaturalMathNode.Paren(arg)
                    )
                }
                return NaturalMathNode.Text(ident, isSymbol = ident in setOf("π", "e", "Ans", "M"))
            }
            pos++
            return NaturalMathNode.Text(ch.toString())
        }

        private fun unwrapParen(node: NaturalMathNode): NaturalMathNode =
            if (node is NaturalMathNode.Paren) node.inner else node

        private fun combineRow(vararg nodes: NaturalMathNode): NaturalMathNode {
            val flat = mutableListOf<NaturalMathNode>()
            nodes.forEach { n ->
                if (n is NaturalMathNode.Row) flat.addAll(n.children)
                else if (!(n is NaturalMathNode.Text && n.text.isEmpty())) flat.add(n)
            }
            return if (flat.size == 1) flat[0] else NaturalMathNode.Row(flat)
        }

        private fun skipSpaces() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }
}

object NumberTheoryEngine {
    fun gcd(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    fun lcm(a: Long, b: Long): Long {
        if (a == 0L || b == 0L) return 0L
        return abs(a / gcd(a, b) * b)
    }

    fun primeFactorization(n: Long): Map<Long, Int> {
        if (n < 2) return emptyMap()
        val factors = linkedMapOf<Long, Int>()
        var remaining = n
        var divisor = 2L
        while (divisor * divisor <= remaining) {
            var count = 0
            while (remaining % divisor == 0L) {
                count++
                remaining /= divisor
            }
            if (count > 0) factors[divisor] = count
            divisor = if (divisor == 2L) 3L else divisor + 2L
        }
        if (remaining > 1L) factors[remaining] = 1
        return factors
    }

    fun formatPrimeFactors(n: Long): String {
        if (n < 2) return n.toString()
        val factors = primeFactorization(n)
        return factors.entries.joinToString(" × ") { (prime, exp) ->
            if (exp == 1) prime.toString() else "$prime${toSuperscript(exp)}"
        }
    }

    private fun toSuperscript(n: Int): String {
        val map = mapOf(
            '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
            '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹'
        )
        return n.toString().map { map[it] ?: it }.joinToString("")
    }

    fun permutations(n: Int, r: Int): java.math.BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Require 0 ≤ r ≤ n" }
        var res = java.math.BigInteger.ONE
        for (i in 0 until r) {
            res = res.multiply(java.math.BigInteger.valueOf((n - i).toLong()))
        }
        return res
    }

    fun combinations(n: Int, r: Int): java.math.BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Require 0 ≤ r ≤ n" }
        val k = minOf(r, n - r)
        var res = java.math.BigInteger.ONE
        for (i in 1..k) {
            res = res.multiply(java.math.BigInteger.valueOf((n - k + i).toLong()))
                .divide(java.math.BigInteger.valueOf(i.toLong()))
        }
        return res
    }

    fun cartesianToPolar(x: Double, y: Double, degrees: Boolean = true): Pair<Double, Double> {
        val r = sqrt(x * x + y * y)
        var theta = atan2(y, x)
        if (degrees) theta = theta * 180.0 / PI
        return r to theta
    }

    fun polarToCartesian(r: Double, theta: Double, degrees: Boolean = true): Pair<Double, Double> {
        val rad = if (degrees) theta * PI / 180.0 else theta
        val x = r * cos(rad)
        val y = r * sin(rad)
        return (if (abs(x) < 1e-13) 0.0 else x) to (if (abs(y) < 1e-13) 0.0 else y)
    }

    fun randomDecimal(): Double = kotlin.random.Random.nextDouble()

    fun randomInt(min: Int, max: Int): Int {
        val low = minOf(min, max)
        val high = maxOf(min, max)
        return kotlin.random.Random.nextInt(low, high + 1)
    }
}
