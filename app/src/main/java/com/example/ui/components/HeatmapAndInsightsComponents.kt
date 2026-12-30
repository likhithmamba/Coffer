package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyOption
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.ui.state.HeatmapDay
import com.example.ui.state.NoSpendHeatmapState
import com.example.ui.state.SpendingForecastState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun NoSpendHeatmapCard(
    heatmap: NoSpendHeatmapState,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    var selectedDay by remember(heatmap.monthKey) { mutableStateOf<HeatmapDay?>(null) }

    LedgerPanel(
        headerTitle = "No-Spend Streak",
        headerIndex = "01",
        headerTrailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (heatmap.currentNoSpendStreak > 0) palette.sage else palette.ink4,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${heatmap.currentNoSpendStreak}d",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 18.sp,
                    color = if (heatmap.currentNoSpendStreak > 0) palette.sage else palette.ink4
                )
            }
        },
        modifier = modifier.animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StreakStatPill("Current", "${heatmap.currentNoSpendStreak} days", palette.sage, Modifier.weight(1f))
            StreakStatPill("Best", "${heatmap.bestNoSpendStreak} days", palette.amber, Modifier.weight(1f))
            StreakStatPill("Zero-Spend", "${heatmap.noSpendDaysCount} days", palette.ink2, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        val dayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Text(
                    text = d,
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.ink4,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        val cells = remember(heatmap) {
            val blanks = List<HeatmapDay?>(heatmap.firstDayOffset) { null }
            (blanks + heatmap.days).chunked(7)
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            cells.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (idx in 0 until 7) {
                        val day = week.getOrNull(idx)
                        if (day == null) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val bg = when (day.intensity) {
                                -1 -> Color.Transparent
                                0 -> palette.sageSoft
                                1 -> palette.amberSoft
                                2 -> palette.accentSoft
                                else -> palette.accent
                            }
                            val fg = when (day.intensity) {
                                -1 -> palette.ink5
                                0 -> palette.sage
                                3 -> palette.paper
                                else -> palette.ink
                            }
                            val isSelected = selectedDay?.epochDay == day.epochDay
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .border(
                                        width = if (isSelected || day.isToday) 1.5.dp else 1.dp,
                                        color = when {
                                            isSelected -> palette.ink
                                            day.isToday -> palette.accent
                                            day.intensity == -1 -> palette.line
                                            else -> Color.Transparent
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable(enabled = !day.isFuture) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDay = if (isSelected) null else day
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.dayOfMonth.toString(),
                                    fontFamily = InterFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (day.isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeatLegendSwatch("No spend", palette.sageSoft)
            HeatLegendSwatch("Light", palette.amberSoft)
            HeatLegendSwatch("Mod.", palette.accentSoft)
            HeatLegendSwatch("High", palette.accent)
        }

        AnimatedVisibility(visible = selectedDay != null) {
            selectedDay?.let { day ->
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper2,
                    border = BorderStroke(1.dp, palette.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = LedgerDate.formatDateShort(day.epochDay),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink
                            )
                            Text(
                                text = if (day.txCount == 0) "No-spend day" else "${day.txCount} expense(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (day.txCount == 0) palette.sage else palette.ink4
                            )
                        }
                        Text(
                            text = MoneyFormat.formatCents(day.spendCents, currency),
                            fontFamily = InstrumentSerifFamily,
                            fontSize = 20.sp,
                            color = if (day.spendCents == 0L) palette.sage else palette.ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakStatPill(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    val palette = LedgerTheme.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.paper2)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = InstrumentSerifFamily,
            fontSize = 18.sp,
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label.uppercase(),
            fontFamily = InterFamily,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            color = palette.ink4
        )
    }
}

@Composable
private fun HeatLegendSwatch(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 10.sp,
            color = LedgerTheme.palette.ink4
        )
    }
}

@Composable
fun ForecastAndHabitsCard(
    forecast: SpendingForecastState,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    LedgerPanel(
        headerTitle = "Forecast & Habits",
        headerIndex = "02",
        modifier = modifier
    ) {
        if (!forecast.hasEnoughData) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Outlined.AutoGraph, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Awaiting expense rhythm",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 20.sp,
                    fontStyle = FontStyle.Italic,
                    color = palette.ink2
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Log a few expenses this month to project your month-end pace and discover your peak spending day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4,
                    textAlign = TextAlign.Center
                )
            }
            return@LedgerPanel
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "PROJECTED MONTH-END SPEND",
                    fontFamily = InterFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.ink3
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = MoneyFormat.formatCents(forecast.projectedMonthExpenseCents, currency),
                    style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                    color = palette.ink
                )
            }
            forecast.paceDeltaPercent?.let { delta ->
                val isHigher = delta > 0
                EditorialTag(
                    text = if (isHigher) "+$delta% pace" else "$delta% pace",
                    containerColor = if (isHigher) palette.accentSoft else palette.sageSoft,
                    contentColor = if (isHigher) palette.accent else palette.sage
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.line)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            forecast.peakWeekdayName?.let { day ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.paper2)
                        .padding(12.dp)
                ) {
                    Text("PEAK DAY", fontFamily = InterFamily, fontSize = 9.sp, letterSpacing = 1.1.sp, color = palette.ink4)
                    Text(day, fontFamily = InstrumentSerifFamily, fontSize = 20.sp, color = palette.ink)
                    Text(
                        MoneyFormat.formatCents(forecast.peakWeekdaySpendCents, currency, includeDecimalsWhenWhole = false),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink3
                    )
                }
            }
            forecast.topCategoryLabel?.let { cat ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.paper2)
                        .padding(12.dp)
                ) {
                    Text("BIGGEST SHIFT", fontFamily = InterFamily, fontSize = 9.sp, letterSpacing = 1.1.sp, color = palette.ink4)
                    Text(cat, fontFamily = InstrumentSerifFamily, fontSize = 20.sp, color = palette.ink, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            imageVector = if (forecast.topCategoryDeltaCents >= 0L) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                            contentDescription = null,
                            tint = if (forecast.topCategoryDeltaCents >= 0L) palette.accent else palette.sage,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            MoneyFormat.formatSignedCents(forecast.topCategoryDeltaCents, currency),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (forecast.topCategoryDeltaCents >= 0L) palette.accent else palette.sage
                        )
                    }
                }
            }
        }

        if (forecast.insightLines.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                forecast.insightLines.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(palette.accent)
                        )
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink2
                        )
                    }
                }
            }
        }
    }
}
