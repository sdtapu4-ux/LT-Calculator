package com.lt.calculator

import com.lt.calculator.core.engine.BaseNEngine
import com.lt.calculator.core.engine.CalculationResult
import com.lt.calculator.core.engine.CalculusEngine
import com.lt.calculator.core.engine.ComplexEngine
import com.lt.calculator.core.engine.EquationEngine
import com.lt.calculator.core.engine.ErrorType
import com.lt.calculator.core.engine.EvaluationContext
import com.lt.calculator.core.engine.InequalityOperator
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.engine.MatrixData
import com.lt.calculator.core.engine.MatrixEngine
import com.lt.calculator.core.engine.NumberBase
import com.lt.calculator.core.engine.NumberTheoryEngine
import com.lt.calculator.core.engine.StatisticsEngine
import com.lt.calculator.core.engine.SystemSolution
import com.lt.calculator.core.engine.UnitCategory
import com.lt.calculator.core.engine.UnitConverterEngine
import com.lt.calculator.core.engine.VectorData
import com.lt.calculator.core.engine.VectorEngine
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.ComplexValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class MathEngineUnitTests {

    private val engine = MathExpressionEngine()

    @Test
    fun `arithmetic and operator precedence`() {
        val res = engine.evaluate("2 + 3 * 4 - 6 / 2") as CalculationResult.Success
        assertEquals(11.0, res.value, 1e-9)

        val powerRightAssoc = engine.evaluate("2^3^2") as CalculationResult.Success
        assertEquals(512.0, powerRightAssoc.value, 1e-9)

        val implicitMul = engine.evaluate("2(3 + 4)") as CalculationResult.Success
        assertEquals(14.0, implicitMul.value, 1e-9)
    }

    @Test
    fun `trigonometric functions in deg rad and grad`() {
        val sin30Deg = engine.evaluate("sin(30)", EvaluationContext(angleUnit = AngleUnit.DEG)) as CalculationResult.Success
        assertEquals(0.5, sin30Deg.value, 1e-9)

        val cosPiRad = engine.evaluate("cos(π)", EvaluationContext(angleUnit = AngleUnit.RAD)) as CalculationResult.Success
        assertEquals(-1.0, cosPiRad.value, 1e-9)

        val sin100Grad = engine.evaluate("sin(100)", EvaluationContext(angleUnit = AngleUnit.GRAD)) as CalculationResult.Success
        assertEquals(1.0, sin100Grad.value, 1e-9)

        val asinHalf = engine.evaluate("asin(0.5)", EvaluationContext(angleUnit = AngleUnit.DEG)) as CalculationResult.Success
        assertEquals(30.0, asinHalf.value, 1e-9)
    }

    @Test
    fun `logarithmic factorial percentage and fraction operations`() {
        val log1000 = engine.evaluate("log(1000)") as CalculationResult.Success
        assertEquals(3.0, log1000.value, 1e-9)

        val lnE = engine.evaluate("ln(e^3)") as CalculationResult.Success
        assertEquals(3.0, lnE.value, 1e-9)

        val fact5 = engine.evaluate("5!") as CalculationResult.Success
        assertEquals(120.0, fact5.value, 1e-9)

        val pct = engine.evaluate("200 * 15%") as CalculationResult.Success
        assertEquals(30.0, pct.value, 1e-9)

        val frac = engine.evaluate("1/3 + 1/6") as CalculationResult.Success
        assertEquals(0.5, frac.value, 1e-9)
        assertEquals("1/2", frac.exactFraction)
    }

    @Test
    fun `error handling for division by zero domain and syntax`() {
        val divZero = engine.evaluate("5 / (3 - 3)") as CalculationResult.Error
        assertEquals(ErrorType.DIVISION_BY_ZERO, divZero.type)

        val negSqrt = engine.evaluate("sqrt(-9)") as CalculationResult.Error
        assertEquals(ErrorType.MATH_DOMAIN, negSqrt.type)

        val badLog = engine.evaluate("ln(0)") as CalculationResult.Error
        assertEquals(ErrorType.MATH_DOMAIN, badLog.type)

        val syntax = engine.evaluate("2 + * 3") as CalculationResult.Error
        assertEquals(ErrorType.SYNTAX, syntax.type)
    }

    @Test
    fun `matrix algebra operations`() {
        val a = MatrixData(2, 2, listOf(listOf(4.0, 7.0), listOf(2.0, 6.0)))
        val b = MatrixData(2, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))

        val sum = MatrixEngine.add(a, b)
        assertEquals(5.0, sum.values[0][0], 1e-9)
        assertEquals(10.0, sum.values[1][1], 1e-9)

        val det = MatrixEngine.determinant(a)
        assertEquals(10.0, det, 1e-9)

        val inv = MatrixEngine.inverse(a)
        val prod = MatrixEngine.multiply(a, inv)
        assertEquals(1.0, prod.values[0][0], 1e-9)
        assertEquals(0.0, prod.values[0][1], 1e-9)
        assertEquals(1.0, prod.values[1][1], 1e-9)

        val t = MatrixEngine.transpose(b)
        assertEquals(3.0, t.values[0][1], 1e-9)
    }

    @Test
    fun `vector operations 2D and 3D`() {
        val a = VectorData(listOf(1.0, 0.0, 0.0))
        val b = VectorData(listOf(0.0, 1.0, 0.0))
        assertEquals(0.0, VectorEngine.dot(a, b), 1e-9)

        val cross = VectorEngine.cross(a, b)
        assertEquals(listOf(0.0, 0.0, 1.0), cross.components)

        assertEquals(90.0, VectorEngine.angleBetween(a, b, AngleUnit.DEG), 1e-9)
        assertEquals(5.0, VectorEngine.magnitude(VectorData(listOf(3.0, 4.0))), 1e-9)
    }

    @Test
    fun `statistics one variable and linear regression`() {
        val oneVar = StatisticsEngine.computeOneVar(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))
        assertEquals(5.0, oneVar.mean, 1e-9)
        assertEquals(4.5, oneVar.median, 1e-9)
        assertEquals(4.0, oneVar.popVariance, 1e-9)
        assertEquals(2.0, oneVar.popStdDev, 1e-9)

        val reg = StatisticsEngine.computeLinearRegression(listOf(1.0 to 2.0, 2.0 to 4.0, 3.0 to 6.0))
        assertEquals(2.0, reg.slopeB, 1e-9)
        assertEquals(0.0, reg.interceptA, 1e-9)
        assertEquals(1.0, reg.correlationR, 1e-9)
    }

    @Test
    fun `equation solving simultaneous quadratic cubic root and inequality`() {
        val sim = EquationEngine.solveSimultaneous(
            listOf(listOf(2.0, 1.0), listOf(1.0, -1.0)),
            listOf(5.0, 1.0)
        ) as SystemSolution.Unique
        assertEquals(2.0, sim.values[0], 1e-9)
        assertEquals(1.0, sim.values[1], 1e-9)

        val quad = EquationEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertEquals(3.0, quad[0].real, 1e-9)
        assertEquals(2.0, quad[1].real, 1e-9)

        val cubic = EquationEngine.solveCubic(1.0, -6.0, 11.0, -6.0)
        val reals = cubic.map { it.real }.sorted()
        assertEquals(1.0, reals[0], 1e-7)
        assertEquals(2.0, reals[1], 1e-7)
        assertEquals(3.0, reals[2], 1e-7)

        val root = EquationEngine.solveNumericalRoot("x^2 - 9", 2.0, AngleUnit.DEG)
        assertEquals(3.0, root, 1e-7)

        val ineq = EquationEngine.solveQuadraticInequality(1.0, -5.0, 6.0, InequalityOperator.LT)
        assertTrue(ineq.contains("2") && ineq.contains("3"))
    }

    @Test
    fun `complex numbers base n calculus and tools`() {
        val z1 = ComplexValue(3.0, 4.0)
        val z2 = ComplexValue(1.0, -2.0)
        assertEquals(5.0, ComplexEngine.modulus(z1), 1e-9)
        val prod = ComplexEngine.multiply(z1, z2)
        assertEquals(11.0, prod.real, 1e-9)
        assertEquals(-2.0, prod.imaginary, 1e-9)

        assertEquals("101010", BaseNEngine.format(42L, NumberBase.BIN).replace(" ", "").trimStart('0'))
        assertEquals("2A", BaseNEngine.format(42L, NumberBase.HEX))
        assertEquals(-5L, BaseNEngine.parse(BaseNEngine.format(-5L, NumberBase.HEX), NumberBase.HEX))

        val integral = CalculusEngine.integrate("x^2", 0.0, 3.0, AngleUnit.RAD)
        assertEquals(9.0, integral, 1e-6)

        val deriv = CalculusEngine.differentiate("x^3 + 2*x", 2.0, AngleUnit.RAD)
        assertEquals(14.0, deriv, 1e-6)

        val table = CalculusEngine.generateTable("2*x", null, 0.0, 2.0, 1.0, AngleUnit.RAD)
        assertEquals(3, table.size)
        assertEquals(4.0, table[2].fx, 1e-9)

        assertEquals(12L, NumberTheoryEngine.gcd(48, 180))
        assertEquals(720L, NumberTheoryEngine.lcm(48, 180))
        assertEquals("2³ × 3² × 5", NumberTheoryEngine.formatPrimeFactors(360))
        assertNotNull(UnitConverterEngine.unitsByCategory[UnitCategory.TEMPERATURE])
        val tempUnits = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.TEMPERATURE)
        val f = UnitConverterEngine.convert(100.0, UnitCategory.TEMPERATURE, tempUnits[0], tempUnits[1])
        assertEquals(212.0, f, 1e-9)
        assertEquals(PI, MathExpressionEngine.toRadians(180.0, AngleUnit.DEG), 1e-9)
    }
}
