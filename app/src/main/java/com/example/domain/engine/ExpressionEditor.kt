package com.example.domain.engine

/**
 * Pure Kotlin helper for safe calculator expression editing (digits, decimals, operators,
 * brackets, percentages, sign toggle, backspace, and all-clear).
 */
object ExpressionEditor {

    const val MAX_EXPRESSION_LENGTH = 100
    private val operators = setOf('+', '−', '×', '÷')

    fun appendDigit(current: String, digit: Char, justEvaluated: Boolean): String {
        if (!digit.isDigit()) return current
        if (justEvaluated) return digit.toString()
        if (current.length >= MAX_EXPRESSION_LENGTH) return current

        // Avoid leading multiple zeros like "00" on the current number token
        val currentToken = lastNumberToken(current)
        if (currentToken == "0") {
            return current.dropLast(1) + digit
        }
        return current + digit
    }

    fun appendDecimal(current: String, justEvaluated: Boolean): String {
        if (justEvaluated || current.isEmpty()) return "0."
        if (current.length >= MAX_EXPRESSION_LENGTH) return current
        val lastChar = current.last()
        if (lastChar in operators || lastChar == '(') {
            return "${current}0."
        }
        if (lastChar == ')' || lastChar == '%') {
            return "$current×0."
        }
        val currentToken = lastNumberToken(current)
        if (currentToken.contains('.')) return current
        return "$current."
    }

    fun appendOperator(current: String, operator: Char): String {
        if (operator !in operators) return current
        if (current.isEmpty()) {
            return if (operator == '−') "−" else ""
        }
        val lastChar = current.last()
        if (lastChar == '(') {
            return if (operator == '−') "$current−" else current
        }
        if (lastChar == '.') {
            return current.dropLast(1) + operator
        }
        if (lastChar in operators) {
            // Allow negative sign after × or ÷ (e.g. 5 × −3)
            if (operator == '−' && (lastChar == '×' || lastChar == '÷')) {
                return "$current−"
            }
            // If we have two operators at end (like ×−), replace both
            val withoutLast = current.dropLast(1)
            return if (withoutLast.isNotEmpty() && withoutLast.last() in operators) {
                withoutLast.dropLast(1) + operator
            } else {
                withoutLast + operator
            }
        }
        return current + operator
    }

    fun appendPercent(current: String): String {
        if (current.isEmpty()) return current
        val last = current.last()
        if (last.isDigit() || last == ')' || last == '%') {
            return "$current%"
        }
        return current
    }

    fun appendOpenParen(current: String, justEvaluated: Boolean): String {
        if (justEvaluated) return "("
        return "$current("
    }

    fun appendCloseParen(current: String): String {
        val openCount = current.count { it == '(' }
        val closeCount = current.count { it == ')' }
        if (openCount <= closeCount) return current
        val last = current.lastOrNull() ?: return current
        if (last.isDigit() || last == ')' || last == '%') {
            return "$current)"
        }
        return current
    }

    fun toggleSign(current: String): String {
        if (current.isEmpty()) return "−"
        if (current == "−") return ""

        // Locate the trailing number token
        var idx = current.length - 1
        while (idx >= 0 && (current[idx].isDigit() || current[idx] == '.')) {
            idx--
        }
        val prefix = current.substring(0, idx + 1)
        val numberPart = current.substring(idx + 1)

        if (numberPart.isEmpty()) {
            return if (current.endsWith("(−")) {
                current.dropLast(2)
            } else {
                "$current(−"
            }
        }

        // Toggle unary minus on the trailing number
        return when {
            prefix.endsWith("(−") -> prefix.dropLast(2) + numberPart
            prefix == "−" -> numberPart
            prefix.isEmpty() -> "−$numberPart"
            prefix.last() == '+' -> prefix.dropLast(1) + "−" + numberPart
            prefix.last() == '−' -> {
                val beforeMinus = prefix.dropLast(1)
                if (beforeMinus.isNotEmpty() && (beforeMinus.last() == '×' || beforeMinus.last() == '÷' || beforeMinus.last() == '(')) {
                    beforeMinus + numberPart
                } else {
                    beforeMinus + "+" + numberPart
                }
            }
            else -> "$prefix(−$numberPart"
        }
    }

    fun backspace(current: String): String {
        if (current.isEmpty()) return ""
        return current.dropLast(1)
    }

    private fun lastNumberToken(expr: String): String {
        var idx = expr.length - 1
        while (idx >= 0 && (expr[idx].isDigit() || expr[idx] == '.')) {
            idx--
        }
        return expr.substring(idx + 1)
    }
}
