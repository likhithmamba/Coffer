package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.data.SavingsGoalEntity
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.state.FlagshipInsights
import com.example.ui.state.PaycheckBucketInput
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaycheckSplitterSheet(
    currency: CurrencyOption,
    accounts: List<AccountEntity>,
    goals: List<SavingsGoalEntity>,
    onCommit: (Long, String, Long?, List<Pair<SavingsGoalEntity, Long>>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("Monthly Paycheck") }
    var amountText by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val buckets = remember(goals) {
        val activeGoals = goals.take(3)
        val goalShareEach = if (activeGoals.isNotEmpty()) (30 / activeGoals.size).coerceAtLeast(5) else 0
        val usedByGoals = goalShareEach * activeGoals.size
        buildList {
            activeGoals.forEach { g ->
                add(PaycheckBucketInput(id = "goal_${g.id}", label = "${g.emoji} ${g.name}", percent = goalShareEach, goalId = g.id))
            }
            add(PaycheckBucketInput(id = "essentials", label = "Essentials & Bills", percent = 50))
            add(PaycheckBucketInput(id = "living", label = "Flexible Living", percent = (50 - usedByGoals).coerceAtLeast(0)))
        }
    }

    val percents = remember(buckets) {
        mutableStateMapOf<String, Int>().apply {
            buckets.forEach { put(it.id, it.percent) }
        }
    }

    val totalPercent = buckets.sumOf { percents[it.id] ?: 0 }
    val amountCents = MoneyFormat.parseAmountToCents(amountText) ?: 0L
    val computed = remember(amountCents, buckets, percents.toMap()) {
        val inputs = buckets.map { it.copy(percent = percents[it.id] ?: 0) }
        FlagshipInsights.computePaycheckSplits(amountCents, inputs)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paper2,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PAY YOURSELF FIRST",
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        color = palette.amber
                    )
                    Text(
                        text = "Paycheck Splitter",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 29.sp,
                        color = palette.ink
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.ink3)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Income label") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("splitter_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; errorMessage = null },
                label = { Text("Paycheck amount (${currency.symbol})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("splitter_amount_input")
            )

            if (accounts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { acc ->
                        val active = selectedAccountId == acc.id
                        Surface(
                            onClick = { selectedAccountId = acc.id },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) palette.ink else palette.paper3,
                            border = BorderStroke(1.dp, if (active) palette.ink else palette.line)
                        ) {
                            Text(
                                text = acc.name,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                color = if (active) palette.paper2 else palette.ink2,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ALLOCATION MIX",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.3.sp,
                    color = palette.ink3
                )
                EditorialTag(
                    text = "$totalPercent% total",
                    containerColor = if (totalPercent == 100) palette.sageSoft else palette.accentSoft,
                    contentColor = if (totalPercent == 100) palette.sage else palette.accent
                )
            }

            buckets.forEach { bucket ->
                val pct = percents[bucket.id] ?: 0
                val amount = computed.firstOrNull { it.id == bucket.id }?.amountCents ?: 0L
                val isGoal = bucket.goalId != null
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bucket.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$pct% · ${MoneyFormat.formatCents(amount, currency, includeDecimalsWhenWhole = false)}",
                            fontFamily = InstrumentSerifFamily,
                            fontSize = 17.sp,
                            color = if (isGoal) palette.sage else palette.ink2,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                        )
                    }
                    Slider(
                        value = pct.toFloat(),
                        onValueChange = { raw ->
                            val snapped = (raw / 5f).roundToInt() * 5
                            if (percents[bucket.id] != snapped) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                percents[bucket.id] = snapped.coerceIn(0, 100)
                                errorMessage = null
                            }
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = if (isGoal) palette.sage else palette.amber,
                            activeTrackColor = if (isGoal) palette.sage else palette.amber,
                            inactiveTrackColor = palette.paper3
                        )
                    )
                }
            }

            if (goals.isEmpty()) {
                Text(
                    text = "Tip: Create savings goals in Plan → Goals to route percentages straight into your goals automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4
                )
            }

            if (errorMessage != null) {
                Text(text = errorMessage!!, style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = if (amountCents > 0L) {
                    "Record & Split ${MoneyFormat.formatCents(amountCents, currency, includeDecimalsWhenWhole = false)}"
                } else {
                    "Record & Split Paycheck"
                },
                onClick = {
                    when {
                        amountCents <= 0L -> errorMessage = "Enter a valid paycheck amount."
                        totalPercent != 100 -> errorMessage = "Adjust sliders so total allocation equals 100% (currently $totalPercent%)."
                        else -> {
                            val goalMap = goals.associateBy { it.id }
                            val allocations = computed.mapNotNull { res ->
                                val g = res.goalId?.let { goalMap[it] } ?: return@mapNotNull null
                                if (res.amountCents > 0L) g to res.amountCents else null
                            }
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCommit(amountCents, title, selectedAccountId, allocations)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("splitter_commit_button")
            )
        }
    }
}
