package com.example.data

import java.util.Locale
import kotlin.math.roundToLong

/**
 * Pure, safe recursive-descent arithmetic evaluator for the built-in entry calculator keypad.
 * Supports addition, subtraction, multiplication, division, decimals, operator precedence,
 * and safe division-by-zero handling.
 */
object SafeCalculator {

    fun evaluate(rawExpression: String): Double? {
        val expr = rawExpression
            .replace(",", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
        if (expr.isEmpty()) return null
        val parser = Parser(expr)
        val result = parser.parseExpression() ?: return null
        if (!parser.isAtEnd() || result.isNaN() || result.isInfinite()) return null
        return result
    }

    fun evaluateFormatted(rawExpression: String, hasDecimals: Boolean = true): String? {
        val value = evaluate(rawExpression) ?: return null
        val cents = (value * 100.0).roundToLong()
        if (cents < 0L) return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        return if (!hasDecimals) {
            (cents / 100L).toString()
        } else {
            val whole = cents / 100L
            val frac = cents % 100L
            if (frac == 0L) whole.toString()
            else String.format(Locale.US, "%d.%02d", whole, frac)
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        fun parseExpression(): Double? {
            var left = parseTerm() ?: return null
            while (!isAtEnd()) {
                when (peek()) {
                    '+' -> {
                        pos++
                        val right = parseTerm() ?: return null
                        left += right
                    }
                    '-' -> {
                        pos++
                        val right = parseTerm() ?: return null
                        left -= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double? {
            var left = parseUnary() ?: return null
            while (!isAtEnd()) {
                when (peek()) {
                    '*' -> {
                        pos++
                        val right = parseUnary() ?: return null
                        left *= right
                    }
                    '/' -> {
                        pos++
                        val right = parseUnary() ?: return null
                        if (right == 0.0) return null
                        left /= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseUnary(): Double? {
            return when (peek()) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-' -> {
                    pos++
                    val v = parseUnary() ?: return null
                    -v
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double? {
            val start = pos
            var dotSeen = false
            while (!isAtEnd()) {
                val c = input[pos]
                when {
                    c.isDigit() -> pos++
                    c == '.' && !dotSeen -> {
                        dotSeen = true
                        pos++
                    }
                    else -> break
                }
            }
            if (start == pos) return null
            val token = input.substring(start, pos)
            if (token == ".") return null
            return token.toDoubleOrNull()
        }
    }
}
