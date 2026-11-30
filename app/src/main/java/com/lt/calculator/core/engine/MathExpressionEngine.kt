package com.lt.calculator.core.engine

import com.lt.calculator.core.model.AngleUnit
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

sealed class CalculationResult {
    data class Success(
        val value: Double,
        val formatted: String,
        val exactFraction: String? = null
    ) : CalculationResult()

    data class Error(val message: String, val type: ErrorType) : CalculationResult()
}

enum class ErrorType {
    SYNTAX,
    MATH_DOMAIN,
    DIVISION_BY_ZERO,
    OVERFLOW
}

data class EvaluationContext(
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val ans: Double = 0.0,
    val memory: Double = 0.0,
    val variables: Map<String, Double> = emptyMap(),
    val decimalPrecision: Int = 8,
    val notationFormat: com.lt.calculator.core.model.NotationFormat =
        com.lt.calculator.core.model.NotationFormat.AUTO
)

/**
 * Pure Kotlin recursive-descent scientific mathematical expression parser and evaluator.
 * Never uses eval() or scripting engines. Supports implicit multiplication, proper precedence,
 * domain validation, exact fraction approximation, and calculus helper functions.
 */
class MathExpressionEngine {

    private enum class TokenType {
        NUMBER, IDENTIFIER, OPERATOR, LPAREN, RPAREN, COMMA, POSTFIX
    }

    private data class Token(val type: TokenType, val text: String)

    fun evaluate(
        expression: String,
        context: EvaluationContext = EvaluationContext()
    ): CalculationResult {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) {
            return CalculationResult.Error("Enter an expression", ErrorType.SYNTAX)
        }
        return try {
            val tokens = tokenize(cleaned)
            val parser = Parser(tokens, context)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                return CalculationResult.Error("Syntax Error: Unexpected token '${parser.peek().text}'", ErrorType.SYNTAX)
            }
            if (result.isNaN()) {
                return CalculationResult.Error("Math Error: Undefined result", ErrorType.MATH_DOMAIN)
            }
            if (result.isInfinite()) {
                return CalculationResult.Error("Math Error: Value overflow", ErrorType.OVERFLOW)
            }
            val normalized = if (abs(result) < 1e-13) 0.0 else result
            val formatted = formatNumber(normalized, context.decimalPrecision, context.notationFormat)
            val fraction = tryToFraction(normalized)
            CalculationResult.Success(
                value = normalized,
                formatted = formatted,
                exactFraction = fraction
            )
        } catch (e: MathEvalException) {
            CalculationResult.Error(e.message ?: "Math Error", e.type)
        } catch (_: ArithmeticException) {
            CalculationResult.Error("Math Error: Division by zero", ErrorType.DIVISION_BY_ZERO)
        } catch (_: Exception) {
            CalculationResult.Error("Syntax Error: Check expression", ErrorType.SYNTAX)
        }
    }

    fun evaluateForVariable(
        expression: String,
        variableName: String,
        variableValue: Double,
        context: EvaluationContext = EvaluationContext()
    ): Double {
        val updatedVars = context.variables.toMutableMap().apply {
            put(variableName, variableValue)
            put(variableName.lowercase(), variableValue)
            put(variableName.uppercase(), variableValue)
        }
        return when (val res = evaluate(expression, context.copy(variables = updatedVars))) {
            is CalculationResult.Success -> res.value
            is CalculationResult.Error -> Double.NaN
        }
    }

    private class MathEvalException(val type: ErrorType, message: String) : RuntimeException(message)

    private fun tokenize(input: String): List<Token> {
        val normalized = input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁻¹", "^(-1)")

        val raw = mutableListOf<Token>()
        var i = 0
        while (i < normalized.length) {
            val ch = normalized[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val sb = StringBuilder()
                    var dotCount = 0
                    while (i < normalized.length && (normalized[i].isDigit() || normalized[i] == '.')) {
                        if (normalized[i] == '.') dotCount++
                        if (dotCount > 1) throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Invalid decimal")
                        sb.append(normalized[i])
                        i++
                    }
                    // Scientific notation inside number literal e.g. 1.5E-4 or 2E6
                    if (i < normalized.length && (normalized[i] == 'E' || normalized[i] == 'e')) {
                        val nextIdx = i + 1
                        val hasExponent = nextIdx < normalized.length && (
                            normalized[nextIdx].isDigit() ||
                                ((normalized[nextIdx] == '+' || normalized[nextIdx] == '-') &&
                                    nextIdx + 1 < normalized.length && normalized[nextIdx + 1].isDigit())
                            )
                        if (hasExponent) {
                            sb.append('E')
                            i++
                            if (normalized[i] == '+' || normalized[i] == '-') {
                                sb.append(normalized[i])
                                i++
                            }
                            while (i < normalized.length && normalized[i].isDigit()) {
                                sb.append(normalized[i])
                                i++
                            }
                        }
                    }
                    raw.add(Token(TokenType.NUMBER, sb.toString()))
                }
                ch.isLetter() || ch == '_' -> {
                    val sb = StringBuilder()
                    while (i < normalized.length && (normalized[i].isLetterOrDigit() || normalized[i] == '_')) {
                        sb.append(normalized[i])
                        i++
                    }
                    val word = sb.toString()
                    if (word.equals("mod", ignoreCase = true)) {
                        raw.add(Token(TokenType.OPERATOR, "mod"))
                    } else if (word.equals("nPr", ignoreCase = true) || word.equals("P", ignoreCase = false)) {
                        if (word.equals("nPr", ignoreCase = true)) {
                            raw.add(Token(TokenType.IDENTIFIER, "nPr"))
                        } else {
                            raw.add(Token(TokenType.IDENTIFIER, word))
                        }
                    } else {
                        raw.add(Token(TokenType.IDENTIFIER, word))
                    }
                }
                ch == '(' -> {
                    raw.add(Token(TokenType.LPAREN, "("))
                    i++
                }
                ch == ')' -> {
                    raw.add(Token(TokenType.RPAREN, ")"))
                    i++
                }
                ch == ',' || ch == ';' -> {
                    raw.add(Token(TokenType.COMMA, ","))
                    i++
                }
                ch == '!' || ch == '%' -> {
                    // Disambiguate '%' as percentage postfix vs modulo:
                    // In scientific calculators, 50% = 0.5 when followed by operator/end/rparen,
                    // whereas 10%3 is modulo when followed by number/lparen/identifier.
                    if (ch == '%') {
                        val nextNonSpace = normalized.drop(i + 1).firstOrNull { !it.isWhitespace() }
                        val prevToken = raw.lastOrNull()
                        val prevIsValue = prevToken != null && (
                            prevToken.type == TokenType.NUMBER ||
                                prevToken.type == TokenType.RPAREN ||
                                prevToken.type == TokenType.IDENTIFIER ||
                                prevToken.type == TokenType.POSTFIX
                            )
                        val nextStartsValue = nextNonSpace != null && (
                            nextNonSpace.isDigit() || nextNonSpace == '.' || nextNonSpace == '(' || nextNonSpace.isLetter()
                            )
                        if (prevIsValue && nextStartsValue) {
                            raw.add(Token(TokenType.OPERATOR, "mod"))
                        } else {
                            raw.add(Token(TokenType.POSTFIX, "%"))
                        }
                    } else {
                        raw.add(Token(TokenType.POSTFIX, "!"))
                    }
                    i++
                }
                ch in charArrayOf('+', '-', '*', '/', '^') -> {
                    raw.add(Token(TokenType.OPERATOR, ch.toString()))
                    i++
                }
                else -> throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Unknown symbol '$ch'")
            }
        }

        // Insert implicit multiplication tokens where mathematically valid:
        // NUMBER followed by IDENTIFIER or LPAREN
        // RPAREN or POSTFIX followed by NUMBER, IDENTIFIER, or LPAREN
        // CONSTANT IDENTIFIER (pi, e, Ans, M, A..F, X, Y) followed by NUMBER, IDENTIFIER, or LPAREN
        val withImplicitMul = mutableListOf<Token>()
        for (idx in raw.indices) {
            val current = raw[idx]
            if (idx > 0) {
                val prev = raw[idx - 1]
                val prevEndsValue = when (prev.type) {
                    TokenType.NUMBER, TokenType.RPAREN, TokenType.POSTFIX -> true
                    TokenType.IDENTIFIER -> !isFunctionName(prev.text)
                    else -> false
                }
                val currentStartsValue = when (current.type) {
                    TokenType.NUMBER, TokenType.LPAREN, TokenType.IDENTIFIER -> true
                    else -> false
                }
                if (prevEndsValue && currentStartsValue) {
                    withImplicitMul.add(Token(TokenType.OPERATOR, "*"))
                }
            }
            withImplicitMul.add(current)
        }
        return withImplicitMul
    }

    private fun isFunctionName(name: String): Boolean {
        return name.lowercase() in setOf(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "arcsin", "arccos", "arctan",
            "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
            "log", "ln", "log2", "logbase", "sqrt", "cbrt", "nroot",
            "abs", "exp", "floor", "ceil", "round",
            "npr", "ncr", "gcd", "lcm", "fact", "pol", "rec",
            "int", "deriv", "sum"
        )
    }

    private inner class Parser(
        private val tokens: List<Token>,
        private val context: EvaluationContext
    ) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size
        fun peek(): Token = tokens[pos]
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (hasRemaining() && peek().type == TokenType.OPERATOR && (peek().text == "+" || peek().text == "-")) {
                val op = consume().text
                val right = parseTerm()
                left = if (op == "+") left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (hasRemaining() && peek().type == TokenType.OPERATOR &&
                (peek().text == "*" || peek().text == "/" || peek().text == "mod")
            ) {
                val op = consume().text
                val right = parsePower()
                left = when (op) {
                    "*" -> left * right
                    "/" -> {
                        if (abs(right) == 0.0) {
                            throw MathEvalException(ErrorType.DIVISION_BY_ZERO, "Math Error: Division by zero")
                        }
                        left / right
                    }
                    "mod" -> {
                        if (abs(right) == 0.0) {
                            throw MathEvalException(ErrorType.DIVISION_BY_ZERO, "Math Error: Modulo by zero")
                        }
                        left % right
                    }
                    else -> left
                }
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (hasRemaining() && peek().type == TokenType.OPERATOR && peek().text == "^") {
                consume()
                val exponent = parsePower() // Right-associative: 2^3^2 = 2^(3^2)
                if (base < 0 && exponent != floor(exponent)) {
                    throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Non-real power")
                }
                if (base == 0.0 && exponent < 0) {
                    throw MathEvalException(ErrorType.DIVISION_BY_ZERO, "Math Error: Division by zero")
                }
                val res = base.pow(exponent)
                if (res.isNaN() || res.isInfinite()) {
                    throw MathEvalException(ErrorType.OVERFLOW, "Math Error: Power overflow")
                }
                return res
            }
            return base
        }

        private fun parseUnary(): Double {
            if (hasRemaining() && peek().type == TokenType.OPERATOR) {
                if (peek().text == "+") {
                    consume()
                    return parseUnary()
                }
                if (peek().text == "-") {
                    consume()
                    return -parseUnary()
                }
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (hasRemaining() && peek().type == TokenType.POSTFIX) {
                when (consume().text) {
                    "!" -> value = factorial(value)
                    "%" -> value /= 100.0
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            if (!hasRemaining()) {
                throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Unexpected end of expression")
            }
            val token = consume()
            return when (token.type) {
                TokenType.NUMBER -> {
                    token.text.toDoubleOrNull()
                        ?: throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Invalid number '${token.text}'")
                }
                TokenType.LPAREN -> {
                    val value = parseExpression()
                    if (!hasRemaining() || peek().type != TokenType.RPAREN) {
                        throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Missing ')'")
                    }
                    consume()
                    value
                }
                TokenType.IDENTIFIER -> {
                    val name = token.text
                    if (isFunctionName(name)) {
                        val args = parseFunctionArgs(name)
                        evaluateFunction(name.lowercase(), args)
                    } else {
                        resolveConstantOrVariable(name)
                    }
                }
                else -> throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Unexpected '${token.text}'")
            }
        }

        private fun parseFunctionArgs(funcName: String): List<Double> {
            if (hasRemaining() && peek().type == TokenType.LPAREN) {
                consume()
                if (hasRemaining() && peek().type == TokenType.RPAREN) {
                    consume()
                    return emptyList()
                }
                val args = mutableListOf<Double>()
                args.add(parseExpression())
                while (hasRemaining() && peek().type == TokenType.COMMA) {
                    consume()
                    args.add(parseExpression())
                }
                if (!hasRemaining() || peek().type != TokenType.RPAREN) {
                    throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: Missing ')' after $funcName")
                }
                consume()
                return args
            }
            // Allow Casio-style shorthand like "sin 30" or "sqrt 9" when followed directly by unary
            return listOf(parseUnary())
        }

        private fun resolveConstantOrVariable(name: String): Double {
            context.variables[name]?.let { return it }
            return when (name.lowercase()) {
                "pi" -> PI
                "e" -> Math.E
                "ans" -> context.ans
                "m" -> context.variables["M"] ?: context.memory
                "phi" -> (1.0 + sqrt(5.0)) / 2.0
                else -> context.variables[name.uppercase()]
                    ?: throw MathEvalException(ErrorType.SYNTAX, "Unknown symbol '$name'")
            }
        }

        private fun evaluateFunction(name: String, args: List<Double>): Double {
            fun requireArgs(count: Int) {
                if (args.size != count) {
                    throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: $name expects $count argument(s)")
                }
            }
            return when (name) {
                "sin" -> {
                    requireArgs(1)
                    val v = sin(toRadians(args[0], context.angleUnit))
                    if (abs(v) < 1e-14) 0.0 else v
                }
                "cos" -> {
                    requireArgs(1)
                    val v = cos(toRadians(args[0], context.angleUnit))
                    if (abs(v) < 1e-14) 0.0 else v
                }
                "tan" -> {
                    requireArgs(1)
                    val rad = toRadians(args[0], context.angleUnit)
                    val c = cos(rad)
                    if (abs(c) < 1e-12) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: tan undefined at asymptote")
                    }
                    val v = tan(rad)
                    if (abs(v) < 1e-14) 0.0 else v
                }
                "asin", "arcsin" -> {
                    requireArgs(1)
                    if (args[0] < -1.0 || args[0] > 1.0) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: asin domain [-1, 1]")
                    }
                    fromRadians(asin(args[0]), context.angleUnit)
                }
                "acos", "arccos" -> {
                    requireArgs(1)
                    if (args[0] < -1.0 || args[0] > 1.0) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: acos domain [-1, 1]")
                    }
                    fromRadians(acos(args[0]), context.angleUnit)
                }
                "atan", "arctan" -> {
                    requireArgs(1)
                    fromRadians(atan(args[0]), context.angleUnit)
                }
                "sinh" -> {
                    requireArgs(1); sinh(args[0])
                }
                "cosh" -> {
                    requireArgs(1); cosh(args[0])
                }
                "tanh" -> {
                    requireArgs(1); tanh(args[0])
                }
                "asinh" -> {
                    requireArgs(1); asinh(args[0])
                }
                "acosh" -> {
                    requireArgs(1)
                    if (args[0] < 1.0) throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: acosh domain [1, ∞)")
                    acosh(args[0])
                }
                "atanh" -> {
                    requireArgs(1)
                    if (args[0] <= -1.0 || args[0] >= 1.0) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: atanh domain (-1, 1)")
                    }
                    atanh(args[0])
                }
                "log" -> {
                    if (args.size == 1) {
                        if (args[0] <= 0.0) throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: log domain > 0")
                        log10(args[0])
                    } else if (args.size == 2) {
                        val base = args[0]
                        val x = args[1]
                        if (base <= 0.0 || base == 1.0 || x <= 0.0) {
                            throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Invalid log base or argument")
                        }
                        ln(x) / ln(base)
                    } else {
                        throw MathEvalException(ErrorType.SYNTAX, "Syntax Error: log expects 1 or 2 arguments")
                    }
                }
                "logbase" -> {
                    requireArgs(2)
                    val base = args[0]
                    val x = args[1]
                    if (base <= 0.0 || base == 1.0 || x <= 0.0) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Invalid log base or argument")
                    }
                    ln(x) / ln(base)
                }
                "ln" -> {
                    requireArgs(1)
                    if (args[0] <= 0.0) throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: ln domain > 0")
                    ln(args[0])
                }
                "log2" -> {
                    requireArgs(1)
                    if (args[0] <= 0.0) throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: log2 domain > 0")
                    log2(args[0])
                }
                "sqrt" -> {
                    requireArgs(1)
                    if (args[0] < 0.0) throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Negative sqrt")
                    sqrt(args[0])
                }
                "cbrt" -> {
                    requireArgs(1)
                    cbrt(args[0])
                }
                "nroot" -> {
                    requireArgs(2)
                    val n = args[0]
                    val x = args[1]
                    if (n == 0.0) throw MathEvalException(ErrorType.DIVISION_BY_ZERO, "Math Error: 0th root undefined")
                    if (x < 0 && n % 2.0 == 0.0) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Even root of negative")
                    }
                    if (x < 0) -(-x).pow(1.0 / n) else x.pow(1.0 / n)
                }
                "abs" -> {
                    requireArgs(1); abs(args[0])
                }
                "exp" -> {
                    requireArgs(1); exp(args[0])
                }
                "floor" -> {
                    requireArgs(1); floor(args[0])
                }
                "ceil" -> {
                    requireArgs(1); ceil(args[0])
                }
                "round" -> {
                    requireArgs(1); round(args[0])
                }
                "fact" -> {
                    requireArgs(1); factorial(args[0])
                }
                "npr" -> {
                    requireArgs(2)
                    val n = args[0].toLong()
                    val r = args[1].toLong()
                    if (args[0] != n.toDouble() || args[1] != r.toDouble() || n < 0 || r < 0 || r > n) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Invalid nPr domain")
                    }
                    NumberTheoryEngine.permutations(n.toInt(), r.toInt()).toDouble()
                }
                "ncr" -> {
                    requireArgs(2)
                    val n = args[0].toLong()
                    val r = args[1].toLong()
                    if (args[0] != n.toDouble() || args[1] != r.toDouble() || n < 0 || r < 0 || r > n) {
                        throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Invalid nCr domain")
                    }
                    NumberTheoryEngine.combinations(n.toInt(), r.toInt()).toDouble()
                }
                "gcd" -> {
                    requireArgs(2)
                    NumberTheoryEngine.gcd(args[0].toLong(), args[1].toLong()).toDouble()
                }
                "lcm" -> {
                    requireArgs(2)
                    NumberTheoryEngine.lcm(args[0].toLong(), args[1].toLong()).toDouble()
                }
                else -> throw MathEvalException(ErrorType.SYNTAX, "Unknown function '$name'")
            }
        }
    }

    private fun factorial(x: Double): Double {
        if (x < 0 || x != floor(x)) {
            throw MathEvalException(ErrorType.MATH_DOMAIN, "Math Error: Factorial requires non-negative integer")
        }
        if (x > 170) {
            throw MathEvalException(ErrorType.OVERFLOW, "Math Error: Factorial overflow")
        }
        var acc = 1.0
        for (i in 2..x.toInt()) {
            acc *= i
        }
        return acc
    }

    companion object {
        fun toRadians(value: Double, unit: AngleUnit): Double = when (unit) {
            AngleUnit.DEG -> value * PI / 180.0
            AngleUnit.RAD -> value
            AngleUnit.GRAD -> value * PI / 200.0
        }

        fun fromRadians(radians: Double, unit: AngleUnit): Double = when (unit) {
            AngleUnit.DEG -> radians * 180.0 / PI
            AngleUnit.RAD -> radians
            AngleUnit.GRAD -> radians * 200.0 / PI
        }

        fun formatNumber(
            value: Double,
            precision: Int = 8,
            format: com.lt.calculator.core.model.NotationFormat =
                com.lt.calculator.core.model.NotationFormat.AUTO
        ): String {
            if (value.isNaN()) return "Math Error"
            if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
            val cleanVal = if (abs(value) < 1e-13) 0.0 else value
            val clampedPrec = precision.coerceIn(2, 12)

            return when (format) {
                com.lt.calculator.core.model.NotationFormat.SCIENTIFIC -> {
                    if (cleanVal == 0.0) "0"
                    else String.format(java.util.Locale.US, "%.${clampedPrec}E", cleanVal)
                }
                com.lt.calculator.core.model.NotationFormat.FIXED -> {
                    BigDecimal.valueOf(cleanVal)
                        .setScale(clampedPrec, RoundingMode.HALF_UP)
                        .toPlainString()
                }
                com.lt.calculator.core.model.NotationFormat.AUTO -> {
                    val absVal = abs(cleanVal)
                    if (absVal != 0.0 && (absVal >= 1e10 || absVal < 1e-6)) {
                        val expStr = String.format(java.util.Locale.US, "%.${clampedPrec.coerceAtMost(8)}E", cleanVal)
                        val parts = expStr.split("E")
                        val mantissa = parts[0].trimEnd('0').trimEnd('.')
                        val exponent = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        "${mantissa}×10^$exponent"
                    } else {
                        val bd = BigDecimal(cleanVal, MathContext(14, RoundingMode.HALF_UP))
                            .setScale(clampedPrec, RoundingMode.HALF_UP)
                            .stripTrailingZeros()
                        if (bd.compareTo(BigDecimal.ZERO) == 0) "0" else bd.toPlainString()
                    }
                }
            }
        }

        /**
         * Continued-fraction rational approximator (Casio S<=>D style).
         * Returns "p/q" when the value matches a clean fraction with small denominator.
         */
        fun tryToFraction(value: Double, maxDenominator: Int = 10000): String? {
            if (value.isNaN() || value.isInfinite()) return null
            if (abs(value - round(value)) < 1e-11) return null // Already an integer
            if (abs(value) > 1e7) return null

            val sign = if (value < 0) "-" else ""
            val x = abs(value)
            var h1 = 1L; var h0 = 0L
            var k1 = 0L; var k0 = 1L
            var b = x
            for (iter in 0 until 24) {
                val a = floor(b).toLong()
                val auxH = a * h1 + h0
                val auxK = a * k1 + k0
                if (auxK > maxDenominator) break
                h0 = h1; h1 = auxH
                k0 = k1; k1 = auxK
                val frac = b - a
                if (frac < 1e-11) break
                b = 1.0 / frac
            }
            if (k1 <= 1L) return null
            val approx = h1.toDouble() / k1.toDouble()
            return if (abs(x - approx) < 1e-9) "$sign$h1/$k1" else null
        }
    }
}
