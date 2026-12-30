package com.example.ui.sheets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.IouDirection
import com.example.data.IouEntity
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IouEditorSheet(
    existing: IouEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (IouEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var direction by remember(existing) { mutableStateOf(existing?.direction ?: IouDirection.OWED_TO_ME) }
    var personName by remember(existing) { mutableStateOf(existing?.personName ?: "") }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormat.formatEditableAmount(it.amountCents, currency) } ?: "")
    }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var showSplitHelper by remember { mutableStateOf(false) }
    var billTotalText by remember { mutableStateOf("") }
    var peopleCount by remember(existing) { mutableIntStateOf(existing?.splitCount ?: 2) }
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
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Record Split / IOU" else "Edit Split",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 27.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.paper2)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TypeToggleButton(
                    label = "Owed to me",
                    icon = Icons.Outlined.SouthWest,
                    selected = direction == IouDirection.OWED_TO_ME,
                    activeBg = palette.sageSoft,
                    activeFg = palette.sage,
                    onClick = { direction = IouDirection.OWED_TO_ME },
                    modifier = Modifier.weight(1f).testTag("iou_dir_owed")
                )
                TypeToggleButton(
                    label = "I owe",
                    icon = Icons.Outlined.NorthEast,
                    selected = direction == IouDirection.I_OWE,
                    activeBg = palette.accentSoft,
                    activeFg = palette.accent,
                    onClick = { direction = IouDirection.I_OWE },
                    modifier = Modifier.weight(1f).testTag("iou_dir_iowe")
                )
            }

            OutlinedTextField(
                value = personName,
                onValueChange = {
                    personName = it
                    errorMessage = null
                },
                label = { Text("Person") },
                placeholder = { Text("e.g., Arjun, Maya", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("iou_person_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("Share Amount (${currency.code})") },
                prefix = {
                    Text(
                        "${currency.symbol} ",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 20.sp,
                        color = palette.ink3
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { showSplitHelper = !showSplitHelper }) {
                        Icon(
                            Icons.Outlined.Group,
                            contentDescription = "Quick split helper",
                            tint = if (showSplitHelper) palette.accent else palette.ink3,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
                modifier = Modifier.fillMaxWidth().testTag("iou_amount_input")
            )

            AnimatedVisibility(visible = showSplitHelper) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.paper2,
                    border = BorderStroke(1.dp, palette.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "QUICK BILL SPLITTER",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = palette.ink3
                        )
                        OutlinedTextField(
                            value = billTotalText,
                            onValueChange = { billTotalText = it },
                            label = { Text("Total Bill (${currency.symbol})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.ink,
                                unfocusedBorderColor = palette.line2,
                                focusedContainerColor = palette.paper,
                                unfocusedContainerColor = palette.paper,
                                focusedTextColor = palette.ink,
                                unfocusedTextColor = palette.ink
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Split across $peopleCount people", style = MaterialTheme.typography.bodySmall, color = palette.ink2)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(2, 3, 4, 5).forEach { count ->
                                    val selected = peopleCount == count
                                    Surface(
                                        onClick = { peopleCount = count },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (selected) palette.ink else palette.paper,
                                        border = BorderStroke(1.dp, palette.line)
                                    ) {
                                        Text(
                                            text = "$count",
                                            fontFamily = InterFamily,
                                            fontSize = 12.sp,
                                            color = if (selected) palette.paper else palette.ink2,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                        val previewCents = MoneyFormat.parseAmountToCents(billTotalText)?.let {
                            (it.toDouble() / peopleCount.toDouble()).roundToLong()
                        }
                        if (previewCents != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Each share: ${MoneyFormat.formatCents(previewCents, currency)}",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 19.sp,
                                    color = palette.sage
                                )
                                TextButton(onClick = {
                                    amountText = MoneyFormat.formatEditableAmount(previewCents, currency)
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }) {
                                    Text("Apply Share", color = palette.accent, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("What was it for?") },
                placeholder = { Text("e.g., Dinner at Olive, cab fare", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("iou_desc_input")
            )

            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = if (existing == null) "Save Split" else "Update Split",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(amountText)
                    when {
                        personName.trim().isEmpty() -> errorMessage = "Enter a person's name."
                        cents == null -> errorMessage = "Enter a valid positive amount."
                        else -> {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSave(
                                IouEntity(
                                    id = existing?.id ?: 0L,
                                    personName = personName.trim(),
                                    direction = direction,
                                    amountCents = cents,
                                    description = description.trim().ifEmpty { "Shared expense" },
                                    splitCount = if (showSplitHelper) peopleCount else existing?.splitCount,
                                    createdEpochDay = existing?.createdEpochDay ?: LedgerDate.todayEpochDay(),
                                    dueEpochDay = existing?.dueEpochDay,
                                    isSettled = existing?.isSettled ?: false,
                                    settledEpochDay = existing?.settledEpochDay
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("iou_save_button")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IouSettleSheet(
    iou: IouEntity,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onConfirmSettle: (alsoLogTransaction: Boolean) -> Unit
) {
    val palette = LedgerTheme.palette
    var alsoLog by remember { mutableStateOf(true) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paper,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Settle with ${iou.personName}",
                fontFamily = InstrumentSerifFamily,
                fontSize = 26.sp,
                color = palette.ink
            )
            Text(
                text = "${MoneyFormat.formatCents(iou.amountCents, currency)} · ${iou.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink3
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = alsoLog,
                    onCheckedChange = { alsoLog = it },
                    colors = CheckboxDefaults.colors(checkedColor = palette.ink)
                )
                Text(
                    text = if (iou.direction == IouDirection.OWED_TO_ME) {
                        "Record repayment as Income in Ledger"
                    } else {
                        "Record repayment as Expense in Ledger"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
            }
            LedgerPrimaryButton(
                text = "Mark Settled",
                onClick = { onConfirmSettle(alsoLog) },
                modifier = Modifier.fillMaxWidth().testTag("iou_confirm_settle_button")
            )
        }
    }
}
