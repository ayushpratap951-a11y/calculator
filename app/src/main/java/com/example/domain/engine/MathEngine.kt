package com.example.domain.engine

import com.example.data.local.DecimalPrecision
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class MathError {
    DIVISION_BY_ZERO,
    INVALID_EXPRESSION,
    OVERFLOW
}

sealed interface CalculationResult {
    data class Success(
        val value: BigDecimal,
        val formatted: String,
        val plainString: String
    ) : CalculationResult

    data class Error(val error: MathError) : CalculationResult
}

/**
 * Reliable recursive-descent mathematical expression parser and evaluator backed by [BigDecimal].
 * Supports +, −, ×, ÷, %, decimal numbers, negative numbers, nested parentheses, implicit
 * multiplication, operator precedence, and smart calculator percentage semantics.
 */
object MathEngine {

    private val MATH_CONTEXT = MathContext(34, RoundingMode.HALF_UP)
    private val HUNDRED = BigDecimal("100")
    private val MAX_ABS_VALUE = BigDecimal("1E100")
    private val SCI_UPPER_THRESHOLD = BigDecimal("1E12")
    private val SCI_LOWER_THRESHOLD = BigDecimal("1E-7")

    fun evaluate(
        rawExpression: String,
        precision: DecimalPrecision = DecimalPrecision.AUTO
    ): CalculationResult {
        val cleaned = normalizeExpression(rawExpression)
        if (cleaned.isEmpty()) {
            return CalculationResult.Error(MathError.INVALID_EXPRESSION)
        }
        return try {
            val balanced = autoCloseParentheses(cleaned)
            val tokens = tokenize(balanced)
            if (tokens.isEmpty()) {
                return CalculationResult.Error(MathError.INVALID_EXPRESSION)
            }
            val parser = Parser(tokens)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                return CalculationResult.Error(MathError.INVALID_EXPRESSION)
            }
            if (result.abs() > MAX_ABS_VALUE) {
                return CalculationResult.Error(MathError.OVERFLOW)
            }
            val normalized = normalizeZero(result)
            val formatted = formatNumber(normalized, precision)
            val plain = toPlainEditableString(normalized, precision)
            CalculationResult.Success(
                value = normalized,
                formatted = formatted,
                plainString = plain
            )
        } catch (_: DivisionByZeroException) {
            CalculationResult.Error(MathError.DIVISION_BY_ZERO)
        } catch (_: OverflowException) {
            CalculationResult.Error(MathError.OVERFLOW)
        } catch (_: Exception) {
            CalculationResult.Error(MathError.INVALID_EXPRESSION)
        }
    }

    /**
     * Computes a live preview while the user is actively typing.
     * Strips trailing dangling operators/dots so intermediate results display smoothly.
     */
    fun evaluateLivePreview(
        rawExpression: String,
        precision: DecimalPrecision = DecimalPrecision.AUTO
    ): String? {
        val normalized = normalizeExpression(rawExpression)
        if (normalized.isEmpty()) return null

        // Strip trailing incomplete operators or open parens for live preview
        var trimmed = normalized
        while (trimmed.isNotEmpty() && trimmed.last() in charArrayOf('+', '-', '*', '/', '(', '.')) {
            trimmed = trimmed.dropLast(1)
        }
        if (trimmed.isEmpty()) return null

        // Don't show live preview if it's just a single plain number with no operation
        val hasOperatorOrParen = trimmed.any { it in charArrayOf('+', '*', '/', '%', '(', ')') } ||
            trimmed.drop(1).contains('-')
        if (!hasOperatorOrParen) return null

        return when (val res = evaluate(trimmed, precision)) {
            is CalculationResult.Success -> res.formatted
            is CalculationResult.Error -> null
        }
    }

    fun formatNumber(value: BigDecimal, precision: DecimalPrecision): String {
        val clean = normalizeZero(value)
        if (clean.compareTo(BigDecimal.ZERO) == 0) {
            return when (precision) {
                DecimalPrecision.AUTO, DecimalPrecision.ZERO -> "0"
                else -> "0." + "0".repeat(precision.digits)
            }
        }

        val absVal = clean.abs()
        if (absVal >= SCI_UPPER_THRESHOLD || (absVal < SCI_LOWER_THRESHOLD && precision == DecimalPrecision.AUTO)) {
            val symbols = DecimalFormatSymbols(Locale.US)
            val sciFormat = DecimalFormat("0.######E0", symbols)
            return sciFormat.format(clean)
        }

        val symbols = DecimalFormatSymbols(Locale.US)
        return when (precision) {
            DecimalPrecision.AUTO -> {
                val rounded = clean.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
                val df = DecimalFormat("#,##0.##########", symbols)
                df.format(rounded)
            }
            DecimalPrecision.ZERO -> {
                val rounded = clean.setScale(0, RoundingMode.HALF_UP)
                val df = DecimalFormat("#,##0", symbols)
                df.format(rounded)
            }
            else -> {
                val scale = precision.digits
                val rounded = clean.setScale(scale, RoundingMode.HALF_UP)
                val pattern = "#,##0." + "0".repeat(scale)
                val df = DecimalFormat(pattern, symbols)
                df.format(rounded)
            }
        }
    }

    fun formatExpressionForDisplay(rawExpression: String): String {
        if (rawExpression.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < rawExpression.length) {
            val ch = rawExpression[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    while (i < rawExpression.length && (rawExpression[i].isDigit() || rawExpression[i] == '.')) {
                        i++
                    }
                    sb.append(formatTypedNumberSegment(rawExpression.substring(start, i)))
                }
                ch == '+' -> {
                    sb.append(" + ")
                    i++
                }
                ch == '-' || ch == '−' -> {
                    val prevNonSpace = findPreviousNonSpace(rawExpression, i - 1)
                    val isUnary = prevNonSpace == null || prevNonSpace in charArrayOf('+', '-', '−', '*', '×', '/', '÷', '(')
                    if (isUnary) {
                        sb.append('−')
                    } else {
                        sb.append(" − ")
                    }
                    i++
                }
                ch == '*' || ch == '×' -> {
                    sb.append(" × ")
                    i++
                }
                ch == '/' || ch == '÷' -> {
                    sb.append(" ÷ ")
                    i++
                }
                ch == ' ' -> i++
                else -> {
                    sb.append(ch)
                    i++
                }
            }
        }
        return sb.toString().trim()
    }

    private fun formatTypedNumberSegment(segment: String): String {
        val parts = segment.split('.', limit = 2)
        val intPart = parts[0]
        val formattedInt = if (intPart.length > 3) {
            val grouped = StringBuilder()
            var count = 0
            for (idx in intPart.length - 1 downTo 0) {
                if (count > 0 && count % 3 == 0) grouped.append(',')
                grouped.append(intPart[idx])
                count++
            }
            grouped.reverse().toString()
        } else {
            intPart
        }
        return if (parts.size == 2) "$formattedInt.${parts[1]}" else formattedInt
    }

    private fun findPreviousNonSpace(str: String, startIndex: Int): Char? {
        var idx = startIndex
        while (idx >= 0) {
            if (str[idx] != ' ') return str[idx]
            idx--
        }
        return null
    }

    private fun toPlainEditableString(value: BigDecimal, precision: DecimalPrecision): String {
        val clean = normalizeZero(value)
        val scaled = when (precision) {
            DecimalPrecision.AUTO -> clean.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
            else -> clean.setScale(precision.digits, RoundingMode.HALF_UP).stripTrailingZeros()
        }
        return normalizeZero(scaled).toPlainString()
    }

    private fun normalizeZero(value: BigDecimal): BigDecimal {
        return if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value
    }

    private fun normalizeExpression(input: String): String {
        return input
            .replace(",", "")
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
    }

    private fun autoCloseParentheses(expr: String): String {
        var balance = 0
        for (c in expr) {
            if (c == '(') balance++
            else if (c == ')') balance--
        }
        return if (balance > 0) expr + ")".repeat(balance) else expr
    }

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Op(val symbol: Char) : Token
        data object Percent : Token
        data object LParen : Token
        data object RParen : Token
    }

    private fun tokenize(expr: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') dotCount++
                        i++
                    }
                    if (dotCount > 1) throw IllegalArgumentException("Invalid decimal number")
                    val numStr = expr.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Standalone dot")
                    val parsed = BigDecimal(if (numStr.startsWith(".")) "0$numStr" else numStr)
                    raw.add(Token.Number(parsed))
                }
                c == '+' || c == '-' || c == '*' || c == '/' -> {
                    raw.add(Token.Op(c))
                    i++
                }
                c == '%' -> {
                    raw.add(Token.Percent)
                    i++
                }
                c == '(' -> {
                    raw.add(Token.LParen)
                    i++
                }
                c == ')' -> {
                    raw.add(Token.RParen)
                    i++
                }
                else -> throw IllegalArgumentException("Unexpected character: $c")
            }
        }

        // Insert implicit multiplication: e.g. 2(3), (2)(3), 50%(10), (2)3
        val result = mutableListOf<Token>()
        for (idx in raw.indices) {
            val current = raw[idx]
            if (idx > 0) {
                val prev = raw[idx - 1]
                val needsImplicitMul =
                    (prev is Token.Number && current is Token.LParen) ||
                        (prev is Token.RParen && current is Token.LParen) ||
                        (prev is Token.RParen && current is Token.Number) ||
                        (prev is Token.Percent && (current is Token.LParen || current is Token.Number))
                if (needsImplicitMul) {
                    result.add(Token.Op('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private class DivisionByZeroException : ArithmeticException("Division by zero")
    private class OverflowException : ArithmeticException("Overflow")

    private data class TermResult(val value: BigDecimal, val isDirectPercent: Boolean)

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): BigDecimal {
            var left = parseTerm().value
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                    consume()
                    val right = parseTerm()
                    val adjustment = if (right.isDirectPercent) {
                        // Calculator-standard relative percentage for + and -: A ± B% = A ± (A * B/100)
                        left.multiply(right.value, MATH_CONTEXT)
                    } else {
                        right.value
                    }
                    left = if (next.symbol == '+') {
                        left.add(adjustment, MATH_CONTEXT)
                    } else {
                        left.subtract(adjustment, MATH_CONTEXT)
                    }
                    checkBounds(left)
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): TermResult {
            var first = parseUnary()
            var value = first.value
            var isSinglePercent = first.isDirectPercent
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '*' || next.symbol == '/')) {
                    consume()
                    isSinglePercent = false
                    val right = parseUnary().value
                    value = if (next.symbol == '*') {
                        value.multiply(right, MATH_CONTEXT)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw DivisionByZeroException()
                        }
                        value.divide(right, MATH_CONTEXT)
                    }
                    checkBounds(value)
                } else {
                    break
                }
            }
            return TermResult(value, isSinglePercent)
        }

        private fun parseUnary(): TermResult {
            val next = peek()
            if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                consume()
                val operand = parseUnary()
                val signed = if (next.symbol == '-') operand.value.negate() else operand.value
                return TermResult(signed, operand.isDirectPercent)
            }
            return parsePostfix()
        }

        private fun parsePostfix(): TermResult {
            var value = parsePrimary()
            var percentCount = 0
            while (peek() is Token.Percent) {
                consume()
                value = value.divide(HUNDRED, MATH_CONTEXT)
                percentCount++
            }
            return TermResult(value, isDirectPercent = percentCount == 1)
        }

        private fun parsePrimary(): BigDecimal {
            return when (val token = peek()) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) {
                        throw IllegalArgumentException("Expected closing parenthesis")
                    }
                    consume()
                    inner
                }
                else -> throw IllegalArgumentException("Unexpected token: $token")
            }
        }

        private fun checkBounds(value: BigDecimal) {
            if (value.abs() > MAX_ABS_VALUE) {
                throw OverflowException()
            }
        }
    }
}
