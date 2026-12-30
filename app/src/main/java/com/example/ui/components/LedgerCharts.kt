package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.ui.state.CategorySlice
import com.example.ui.state.HealthScore
import com.example.ui.state.MonthlyTrendPoint
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToInt

@Composable
fun HealthScoreRing(
    health: HealthScore,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val targetProgress = (health.score ?: 0) / 100f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "health_ring"
    )
    val ringColor = when {
        health.score == null -> palette.ink5
        health.score >= 70 -> palette.sage
        health.score >= 50 -> palette.amber
        else -> palette.accent
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(152.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = palette.paper2,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = health.score?.toString() ?: "—",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 46.sp,
                    lineHeight = 46.sp,
                    color = palette.ink,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = "OUT OF 100",
                    fontFamily = InterFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.3.sp,
                    color = palette.ink4
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = health.grade,
            fontFamily = InstrumentSerifFamily,
            fontSize = 23.sp,
            fontStyle = FontStyle.Italic,
            color = if (health.score == null) palette.ink3 else ringColor
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = health.description,
            style = MaterialTheme.typography.bodySmall,
            color = palette.ink3,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        if (health.score != null) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HealthPillarMini("Savings", "${health.savingsComponent}/40", Modifier.weight(1f))
                HealthPillarMini("Coverage", "${health.coverageComponent}/25", Modifier.weight(1f))
                HealthPillarMini("Budgets", "${health.budgetComponent}/20", Modifier.weight(1f))
                HealthPillarMini("Goals", "${health.goalComponent}/15", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HealthPillarMini(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LedgerTheme.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(palette.paper2)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = InstrumentSerifFamily,
            fontSize = 15.sp,
            color = palette.ink,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 9.5.sp,
            color = palette.ink4,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpendingDonutChart(
    slices: List<CategorySlice>,
    totalExpenseCents: Long,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val colors = palette.chartColors

    if (slices.isEmpty() || totalExpenseCents <= 0L) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    drawArc(
                        color = palette.paper2,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        style = Stroke(width = strokeWidth)
                    )
                }
                Text(
                    text = MoneyFormat.formatCents(0L, currency, includeDecimalsWhenWhole = false),
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 20.sp,
                    color = palette.ink4
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No expenses logged this month",
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink4
            )
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 18.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                var startAngle = -90f
                val gap = if (slices.size > 1) 2.5f else 0f
                slices.forEachIndexed { idx, slice ->
                    val rawSweep = (slice.amountCents.toFloat() / totalExpenseCents.toFloat()) * 360f
                    val sweep = (rawSweep - gap).coerceAtLeast(1f)
                    drawArc(
                        color = colors[idx % colors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )
                    startAngle += rawSweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SPENT",
                    fontFamily = InterFamily,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.ink4
                )
                Text(
                    text = MoneyFormat.formatCents(totalExpenseCents, currency, includeDecimalsWhenWhole = false),
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 19.sp,
                    color = palette.ink,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.forEachIndexed { idx, slice ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors[idx % colors.size])
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = slice.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${slice.percentage.roundToInt()}%",
                        fontFamily = InterFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.ink4
                    )
                }
            }
        }
    }
}

@Composable
fun CashFlowTrendChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val maxVal = points.maxOfOrNull { maxOf(it.incomeCents, it.expenseCents) } ?: 0L

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot("Income", palette.sage)
            LegendDot("Expense", palette.accent)
            Spacer(Modifier.weight(1f))
            if (maxVal > 0L) {
                Text(
                    text = "Peak ${MoneyFormat.formatCents(maxVal, currency, includeDecimalsWhenWhole = false)}",
                    fontFamily = InterFamily,
                    fontSize = 10.5.sp,
                    color = palette.ink4
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val chartHeight = size.height - 8.dp.toPx()
            val slotWidth = size.width / points.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.25f).coerceIn(6.dp.toPx(), 18.dp.toPx())
            val gap = 3.dp.toPx()

            // Subtle hairline grid
            listOf(0.0f, 0.5f, 1.0f).forEach { frac ->
                val y = chartHeight * frac
                drawLine(
                    color = palette.line,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            points.forEachIndexed { idx, point ->
                val centerX = slotWidth * idx + slotWidth / 2f
                if (maxVal > 0L) {
                    val incRatio = point.incomeCents.toFloat() / maxVal.toFloat()
                    val expRatio = point.expenseCents.toFloat() / maxVal.toFloat()
                    val incH = (incRatio * chartHeight).coerceAtLeast(if (point.incomeCents > 0L) 3.dp.toPx() else 0f)
                    val expH = (expRatio * chartHeight).coerceAtLeast(if (point.expenseCents > 0L) 3.dp.toPx() else 0f)

                    if (incH > 0f) {
                        drawRoundRect(
                            color = palette.sage,
                            topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - incH),
                            size = Size(barWidth, incH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            color = palette.accent,
                            topLeft = Offset(centerX + gap / 2f, chartHeight - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                } else {
                    // Calm resting tick marks when ledger is empty
                    drawRoundRect(
                        color = palette.paper3,
                        topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - 4.dp.toPx()),
                        size = Size(barWidth, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = palette.paper3,
                        topLeft = Offset(centerX + gap / 2f, chartHeight - 4.dp.toPx()),
                        size = Size(barWidth, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    fontFamily = InterFamily,
                    fontSize = 10.5.sp,
                    color = palette.ink4,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 11.sp,
            color = LedgerTheme.palette.ink3
        )
    }
}
