package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SafeCalculator
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun CalculatorKeypad(
    expression: String,
    hasDecimals: Boolean,
    onExpressionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val preview = if (expression.any { it in listOf('+', '-', '×', '÷', '*', '/') }) {
        SafeCalculator.evaluateFormatted(expression, hasDecimals)
    } else {
        null
    }

    val rows = listOf(
        listOf("C", "÷", "×", "⌫"),
        listOf("7", "8", "9", "−"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("0", "00", ".")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.paper2)
            .border(1.dp, palette.line, RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (preview != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RESULT",
                    fontFamily = InterFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.ink4
                )
                Text(
                    text = "= $preview",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 18.sp,
                    color = palette.sage
                )
            }
        }
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    val isOperator = key in listOf("÷", "×", "−", "+")
                    val isEquals = key == "="
                    val isClear = key == "C" || key == "⌫"
                    val bg = when {
                        isEquals -> palette.ink
                        isOperator -> palette.accentSoft
                        isClear -> palette.paper3
                        else -> palette.paper
                    }
                    val fg = when {
                        isEquals -> palette.paper
                        isOperator -> palette.accent
                        isClear -> palette.ink2
                        else -> palette.ink
                    }
                    val weight = if (key == "0") 2f else 1f
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val updated = applyKey(expression, key, hasDecimals)
                            onExpressionChange(updated)
                        },
                        shape = RoundedCornerShape(7.dp),
                        color = bg,
                        border = BorderStroke(1.dp, palette.line),
                        modifier = Modifier
                            .weight(weight)
                            .height(48.dp)
                            .testTag("calc_key_$key")
                    ) {
                        androidx.compose.foundation.layout.Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontFamily = if (isOperator || isEquals) InterFamily else InstrumentSerifFamily,
                                fontSize = if (isOperator || isEquals) 17.sp else 20.sp,
                                fontWeight = if (isOperator || isEquals) FontWeight.SemiBold else FontWeight.Normal,
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun applyKey(current: String, key: String, hasDecimals: Boolean): String {
    return when (key) {
        "C" -> ""
        "⌫" -> if (current.isNotEmpty()) current.dropLast(1) else ""
        "=" -> SafeCalculator.evaluateFormatted(current, hasDecimals) ?: current
        "−" -> appendOperator(current, "-")
        "+", "×", "÷" -> appendOperator(current, key)
        "." -> {
            val lastChunk = current.takeLastWhile { it.isDigit() || it == '.' }
            if (lastChunk.contains('.')) current
            else if (lastChunk.isEmpty()) "${current}0."
            else "$current."
        }
        else -> current + key
    }
}

private fun appendOperator(current: String, op: String): String {
    if (current.isEmpty()) return current
    val last = current.last()
    return if (last in listOf('+', '-', '×', '÷', '*', '/')) {
        current.dropLast(1) + op
    } else {
        current + op
    }
}
