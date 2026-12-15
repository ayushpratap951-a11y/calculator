package com.example

import com.example.data.local.DecimalPrecision
import com.example.domain.engine.CalculationResult
import com.example.domain.engine.ExpressionEditor
import com.example.domain.engine.MathEngine
import com.example.domain.engine.MathError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineTest {

    private fun evalFormatted(
        expr: String,
        precision: DecimalPrecision = DecimalPrecision.AUTO
    ): String {
        val res = MathEngine.evaluate(expr, precision)
        assertTrue("Expected success for '$expr' but got $res", res is CalculationResult.Success)
        return (res as CalculationResult.Success).formatted
    }

    @Test
    fun basicArithmeticOperations() {
        assertEquals("15", evalFormatted("7 + 8"))
        assertEquals("42", evalFormatted("100 − 58"))
        assertEquals("81", evalFormatted("9 × 9"))
        assertEquals("25", evalFormatted("100 ÷ 4"))
    }

    @Test
    fun operatorPrecedenceAndBrackets() {
        assertEquals("1,050", evalFormatted("(125 × 8) + 50"))
        assertEquals("140", evalFormatted("(45 + 25) × 2"))
        assertEquals("100", evalFormatted("(12 + 8) × 5"))
        assertEquals("14", evalFormatted("2 + 3 × 4"))
        assertEquals("20", evalFormatted("(2 + 3) × 4"))
        assertEquals("14", evalFormatted("2(3 + 4)"))
        assertEquals("25", evalFormatted("(2 + 3)(4 + 1)"))
        assertEquals("20", evalFormatted("(10 + 10")) // auto-closes unmatched paren
    }

    @Test
    fun decimalPrecisionAndNoFloatingPointDrift() {
        assertEquals("0.3", evalFormatted("0.1 + 0.2"))
        assertEquals("3.33", evalFormatted("10 ÷ 3", DecimalPrecision.TWO))
        assertEquals("3.3333", evalFormatted("10 ÷ 3", DecimalPrecision.FOUR))
        assertEquals("3", evalFormatted("10 ÷ 3", DecimalPrecision.ZERO))
        assertEquals("10.00", evalFormatted("5 + 5", DecimalPrecision.TWO))
    }

    @Test
    fun percentageCalculations() {
        assertEquals("0.5", evalFormatted("50%"))
        assertEquals("220", evalFormatted("200 + 10%"))
        assertEquals("180", evalFormatted("200 − 10%"))
        assertEquals("20", evalFormatted("200 × 10%"))
    }

    @Test
    fun negativeNumbersAndConsecutiveOperations() {
        assertEquals("-2", evalFormatted("−5 + 3"))
        assertEquals("-20", evalFormatted("10 × −2"))
        assertEquals("15", evalFormatted("−5 × −3"))
        assertEquals("-7", evalFormatted("−(3 + 4)"))
        assertEquals("50", evalFormatted("10 + 20 + 30 − 10"))
    }

    @Test
    fun divisionByZeroAndErrorHandling() {
        val zeroDiv = MathEngine.evaluate("10 ÷ 0")
        assertTrue(zeroDiv is CalculationResult.Error)
        assertEquals(MathError.DIVISION_BY_ZERO, (zeroDiv as CalculationResult.Error).error)

        val zeroExprDiv = MathEngine.evaluate("5 ÷ (3 − 3)")
        assertTrue(zeroExprDiv is CalculationResult.Error)
        assertEquals(MathError.DIVISION_BY_ZERO, (zeroExprDiv as CalculationResult.Error).error)

        val invalid = MathEngine.evaluate("× ÷")
        assertTrue(invalid is CalculationResult.Error)
    }

    @Test
    fun largeNumberFormatting() {
        assertEquals("1,000,000", evalFormatted("1000 × 1000"))
        assertEquals("1E12", evalFormatted("1000000 × 1000000"))
    }

    @Test
    fun expressionEditorBehavior() {
        var expr = ""
        expr = ExpressionEditor.appendDigit(expr, '0', false)
        expr = ExpressionEditor.appendDigit(expr, '5', false)
        assertEquals("5", expr)

        expr = ExpressionEditor.appendDecimal(expr, false)
        expr = ExpressionEditor.appendDigit(expr, '2', false)
        expr = ExpressionEditor.appendDecimal(expr, false) // ignored duplicate dot
        assertEquals("5.2", expr)

        expr = ExpressionEditor.appendOperator(expr, '+')
        expr = ExpressionEditor.appendOperator(expr, '×') // replaces '+'
        assertEquals("5.2×", expr)

        expr = ExpressionEditor.appendOperator(expr, '−') // allows unary minus after ×
        assertEquals("5.2×−", expr)

        expr = ExpressionEditor.backspace(expr)
        assertEquals("5.2×", expr)

        assertEquals("−12", ExpressionEditor.toggleSign("12"))
        assertEquals("12", ExpressionEditor.toggleSign("−12"))

        // Verify maximum expression length guard
        val maxLen = "9".repeat(ExpressionEditor.MAX_EXPRESSION_LENGTH)
        assertEquals(maxLen, ExpressionEditor.appendDigit(maxLen, '5', false))
    }
}
