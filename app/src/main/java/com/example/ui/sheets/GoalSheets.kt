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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentTone
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.data.SavingsGoalEntity
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private val GoalEmojis = listOf("🌿", "🏠", "✈️", "🛡️", "🎓", "💻", "🚗", "💍", "📚", "🎯")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditorSheet(
    existing: SavingsGoalEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var emoji by remember(existing) { mutableStateOf(existing?.emoji ?: "🌿") }
    var targetText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormat.formatEditableAmount(it.targetCents, currency) } ?: "")
    }
    var savedText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.savedCents > 0L) {
                MoneyFormat.formatEditableAmount(existing.savedCents, currency)
            } else {
                ""
            }
        )
    }
    var tone by remember(existing) { mutableStateOf(existing?.accentTone ?: AccentTone.SAGE) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paper,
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
                Text(
                    text = if (existing == null) "New Savings Goal" else "Edit Goal",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 28.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text("Goal Name") },
                placeholder = { Text("e.g., Emergency Fund", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_goal_name")
            )

            Text(
                text = "EMBLEM",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                letterSpacing = 1.3.sp,
                color = palette.ink3
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalEmojis.forEach { glyph ->
                    val selected = glyph == emoji
                    Surface(
                        onClick = { emoji = glyph },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.paper3 else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line)
                    ) {
                        Text(
                            text = glyph,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it
                        errorMessage = null
                    },
                    label = { Text("Target (${currency.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.weight(1f).testTag("sheet_goal_target")
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = it },
                    label = { Text("Saved (${currency.symbol})") },
                    placeholder = { Text("0", color = palette.ink4) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "ACCENT TONE",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                letterSpacing = 1.3.sp,
                color = palette.ink3
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(AccentTone.SAGE, AccentTone.TERRACOTTA, AccentTone.AMBER, AccentTone.PLUM).forEach { option ->
                    val selected = option == tone
                    val color = palette.toneColor(option)
                    Surface(
                        onClick = { tone = option },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) palette.toneSoftColor(option) else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) color else palette.line)
                    ) {
                        Text(
                            text = option.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontFamily = InterFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) color else palette.ink3,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = "Save Goal",
                onClick = {
                    val targetCents = MoneyFormat.parseAmountToCents(targetText)
                    val savedCents = if (savedText.isBlank()) 0L else (MoneyFormat.parseAmountToCents(savedText) ?: 0L)
                    when {
                        name.trim().isEmpty() -> errorMessage = "Enter a name for this goal."
                        targetCents == null -> errorMessage = "Enter a positive target amount."
                        else -> onSave(
                            SavingsGoalEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                emoji = emoji,
                                targetCents = targetCents,
                                savedCents = savedCents,
                                targetDateEpochDay = existing?.targetDateEpochDay,
                                accentTone = tone,
                                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sheet_goal_save")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalContributeSheet(
    goal: SavingsGoalEntity,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onContribute: (amountCents: Long, alsoLogExpense: Boolean) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var alsoLogExpense by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paper,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contribute · ${goal.name}",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 25.sp,
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            Text(
                text = "${MoneyFormat.formatCents(goal.savedCents, currency)} saved of ${MoneyFormat.formatCents(goal.targetCents, currency)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink3
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("Contribution (${currency.code})") },
                prefix = {
                    Text(
                        "${currency.symbol} ",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 20.sp,
                        color = palette.ink3
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_contribute_amount")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("25", "50", "100", "250").forEach { preset ->
                    Surface(
                        onClick = {
                            amountText = preset
                            errorMessage = null
                        },
                        shape = RoundedCornerShape(6.dp),
                        color = palette.paper2,
                        border = BorderStroke(1.dp, palette.line)
                    ) {
                        Text(
                            text = "+${currency.symbol}$preset",
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = palette.ink2,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = alsoLogExpense,
                    onCheckedChange = { alsoLogExpense = it },
                    colors = CheckboxDefaults.colors(checkedColor = palette.ink)
                )
                Text(
                    text = "Also record as a Savings expense in Ledger",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
            }

            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = "Add Funds",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(amountText)
                    if (cents == null) {
                        errorMessage = "Enter a valid positive amount."
                    } else {
                        onContribute(cents, alsoLogExpense)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sheet_contribute_save")
            )
        }
    }
}
