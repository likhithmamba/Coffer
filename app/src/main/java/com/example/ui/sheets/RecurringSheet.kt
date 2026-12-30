package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.data.RecurringFrequency
import com.example.data.RecurringItemEntity
import com.example.data.TransactionType
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringEditorSheet(
    existing: RecurringItemEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (RecurringItemEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var type by remember(existing) { mutableStateOf(existing?.type ?: TransactionType.EXPENSE) }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormat.formatEditableAmount(it.amountCents, currency) } ?: "")
    }
    var categoryId by remember(existing) { mutableStateOf(existing?.categoryId ?: LedgerCategory.HOUSING.id) }
    var frequency by remember(existing) { mutableStateOf(existing?.frequency ?: RecurringFrequency.MONTHLY) }
    var nextDue by remember(existing) { mutableLongStateOf(existing?.nextDueEpochDay ?: LedgerDate.todayEpochDay()) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = remember(type) { LedgerCategory.forType(type) }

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
                    text = if (existing == null) "Add Recurring" else "Edit Recurring",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 28.sp,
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
                    label = "Bill / Expense",
                    icon = Icons.Outlined.NorthEast,
                    selected = type == TransactionType.EXPENSE,
                    activeBg = palette.accentSoft,
                    activeFg = palette.accent,
                    onClick = {
                        type = TransactionType.EXPENSE
                        if (LedgerCategory.byId(categoryId).type != TransactionType.EXPENSE) {
                            categoryId = LedgerCategory.HOUSING.id
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                TypeToggleButton(
                    label = "Income",
                    icon = Icons.Outlined.SouthWest,
                    selected = type == TransactionType.INCOME,
                    activeBg = palette.sageSoft,
                    activeFg = palette.sage,
                    onClick = {
                        type = TransactionType.INCOME
                        if (LedgerCategory.byId(categoryId).type != TransactionType.INCOME) {
                            categoryId = LedgerCategory.SALARY.id
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text("Title") },
                placeholder = { Text("e.g., Apartment Rent or Paycheck", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_recurring_title")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("Amount (${currency.code})") },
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
                modifier = Modifier.fillMaxWidth().testTag("sheet_recurring_amount")
            )

            Text(
                text = "FREQUENCY",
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
                RecurringFrequency.entries.forEach { freq ->
                    val selected = freq == frequency
                    Surface(
                        onClick = { frequency = freq },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selected) palette.plumSoft else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.plum else palette.line)
                    ) {
                        Text(
                            text = freq.label,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.plum else palette.ink2,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            Text(
                text = "CATEGORY",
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
                categories.forEach { cat ->
                    val selected = cat.id == categoryId
                    Surface(
                        onClick = { categoryId = cat.id },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.ink else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                cat.icon,
                                contentDescription = null,
                                tint = if (selected) palette.paper else palette.ink3,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cat.label,
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = if (selected) palette.paper else palette.ink2
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(8.dp),
                color = palette.paper,
                border = BorderStroke(1.dp, palette.line2),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "NEXT DUE DATE",
                            fontFamily = InterFamily,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.2.sp,
                            color = palette.ink4
                        )
                        Text(
                            text = LedgerDate.formatDateShort(nextDue),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink
                        )
                    }
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = palette.ink3, modifier = Modifier.size(18.dp))
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = "Save Recurring Item",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(amountText)
                    when {
                        title.trim().isEmpty() -> errorMessage = "Enter a title for this item."
                        cents == null -> errorMessage = "Enter a valid positive amount."
                        else -> onSave(
                            RecurringItemEntity(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                type = type,
                                amountCents = cents,
                                categoryId = categoryId,
                                frequency = frequency,
                                nextDueEpochDay = nextDue,
                                isActive = existing?.isActive ?: true,
                                notes = notes.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sheet_recurring_save")
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LedgerDate.epochDayToMillisUtc(nextDue)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            nextDue = LedgerDate.millisUtcToEpochDay(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = palette.ink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = palette.ink3)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
