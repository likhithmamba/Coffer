package com.example.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.alerts.RuleMatcher
import com.example.data.AccountEntity
import com.example.data.CurrencyOption
import com.example.data.EntrySource
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.MerchantRuleEntity
import com.example.data.MoneyFormat
import com.example.data.ReceiptStore
import com.example.data.RecurringFrequency
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditorSheet(
    existing: TransactionEntity?,
    currency: CurrencyOption,
    accounts: List<AccountEntity> = emptyList(),
    merchantRules: List<MerchantRuleEntity> = emptyList(),
    isPrefillTemplate: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity, RecurringFrequency?, String?) -> Unit
) {
    val isEditing = existing != null && !isPrefillTemplate
    val palette = LedgerTheme.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(existing, isPrefillTemplate) { mutableStateOf(existing?.type ?: TransactionType.EXPENSE) }
    var amountText by remember(existing, isPrefillTemplate) {
        mutableStateOf(
            existing?.takeIf { it.amountCents > 0L }?.let { MoneyFormat.formatEditableAmount(it.amountCents, currency) } ?: ""
        )
    }
    var description by remember(existing, isPrefillTemplate) { mutableStateOf(existing?.description ?: "") }
    var notes by remember(existing, isPrefillTemplate) { mutableStateOf(existing?.notes ?: "") }
    var categoryId by remember(existing, isPrefillTemplate) {
        mutableStateOf(
            existing?.categoryId ?: if (existing?.type == TransactionType.INCOME) {
                LedgerCategory.SALARY.id
            } else {
                LedgerCategory.GROCERIES.id
            }
        )
    }
    var categoryManuallyPicked by remember(existing, isPrefillTemplate) {
        mutableStateOf(isEditing || (isPrefillTemplate && existing?.description?.isNotBlank() == true))
    }
    var accountId by remember(existing, isPrefillTemplate) { mutableStateOf(existing?.accountId) }
    var dateEpochDay by remember(existing, isPrefillTemplate) {
        mutableLongStateOf(if (isEditing) existing!!.dateEpochDay else LedgerDate.todayEpochDay())
    }
    var isRecurring by remember(existing) { mutableStateOf(existing?.isRecurring ?: false) }
    var recurringFrequency by remember { mutableStateOf(RecurringFrequency.MONTHLY) }
    var receiptPath by remember(existing) { mutableStateOf(existing?.receiptPath) }
    var showKeypad by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                try {
                    receiptPath = ReceiptStore.saveReceiptImage(context, uri)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } catch (_: Exception) {
                    errorMessage = "Could not attach photo."
                } finally {
                    isSavingPhoto = false
                }
            }
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEditing) "Edit Entry" else "Record Entry",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 28.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.ink3
                    )
                }
            }

            if (isEditing && existing != null) {
                EntrySourceDetailCard(existing = existing)
            }

            // Segmented Income / Expense toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.paper2)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TypeToggleButton(
                    label = "Expense",
                    icon = Icons.Outlined.NorthEast,
                    selected = type == TransactionType.EXPENSE,
                    activeBg = palette.accentSoft,
                    activeFg = palette.accent,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        type = TransactionType.EXPENSE
                        if (LedgerCategory.byId(categoryId).type != TransactionType.EXPENSE) {
                            categoryId = LedgerCategory.GROCERIES.id
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("sheet_type_expense")
                )
                TypeToggleButton(
                    label = "Income",
                    icon = Icons.Outlined.SouthWest,
                    selected = type == TransactionType.INCOME,
                    activeBg = palette.sageSoft,
                    activeFg = palette.sage,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        type = TransactionType.INCOME
                        if (LedgerCategory.byId(categoryId).type != TransactionType.INCOME) {
                            categoryId = LedgerCategory.SALARY.id
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("sheet_type_income")
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("Amount (${currency.code})") },
                prefix = {
                    Text(
                        text = "${currency.symbol} ",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 20.sp,
                        color = palette.ink3
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showKeypad = !showKeypad
                        },
                        modifier = Modifier.testTag("sheet_calc_toggle")
                    ) {
                        Icon(
                            Icons.Outlined.Calculate,
                            contentDescription = "Toggle calculator keypad",
                            tint = if (showKeypad) palette.accent else palette.ink3,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_tx_amount")
            )

            AnimatedVisibility(visible = showKeypad) {
                CalculatorKeypad(
                    expression = amountText,
                    hasDecimals = currency.hasDecimals,
                    onExpressionChange = {
                        amountText = it
                        errorMessage = null
                    }
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    errorMessage = null
                    if (!categoryManuallyPicked && merchantRules.isNotEmpty() && it.trim().length >= 3) {
                        val fallback = if (type == TransactionType.INCOME) {
                            LedgerCategory.OTHER_INCOME.id
                        } else {
                            LedgerCategory.OTHER_EXPENSE.id
                        }
                        val matched = RuleMatcher.matchCategory(it, type, merchantRules)
                        if (matched != fallback) {
                            categoryId = matched
                        }
                    }
                },
                label = { Text("Description") },
                placeholder = { Text("e.g., Weekly groceries or monthly salary", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_tx_description")
            )

            Text(
                text = "CATEGORY",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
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
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            categoryId = cat.id
                            categoryManuallyPicked = true
                        },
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
                                color = if (selected) palette.paper else palette.ink2,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (accounts.isNotEmpty()) {
                Text(
                    text = "WALLET (OPTIONAL)",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.3.sp,
                    color = palette.ink3
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { acc ->
                        val selected = acc.id == accountId
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                accountId = if (selected) null else acc.id
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) palette.sageSoft else palette.paper2,
                            border = BorderStroke(1.dp, if (selected) palette.sage else palette.line)
                        ) {
                            Text(
                                text = acc.name,
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = if (selected) palette.sage else palette.ink2,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Date + Receipt photo side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper,
                    border = BorderStroke(1.dp, palette.line2),
                    modifier = Modifier.weight(1f).testTag("sheet_tx_date")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("DATE", fontFamily = InterFamily, fontSize = 9.sp, letterSpacing = 1.1.sp, color = palette.ink4)
                            Text(
                                text = LedgerDate.formatDateCompact(dateEpochDay),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink
                            )
                        }
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = palette.ink3, modifier = Modifier.size(17.dp))
                    }
                }

                Surface(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (receiptPath != null) palette.sageSoft else palette.paper,
                    border = BorderStroke(1.dp, if (receiptPath != null) palette.sage else palette.line2),
                    modifier = Modifier.weight(1f).testTag("sheet_tx_receipt_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("RECEIPT", fontFamily = InterFamily, fontSize = 9.sp, letterSpacing = 1.1.sp, color = palette.ink4)
                            Text(
                                text = when {
                                    isSavingPhoto -> "Attaching…"
                                    receiptPath != null -> "Photo attached"
                                    else -> "Add photo"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (receiptPath != null) palette.sage else palette.ink
                            )
                        }
                        Icon(
                            Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Attach receipt photo",
                            tint = if (receiptPath != null) palette.sage else palette.ink3,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (receiptPath != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.paper2)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = File(receiptPath!!),
                        contentDescription = "Receipt thumbnail preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = "Stored privately on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink3,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { receiptPath = null }) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove receipt",
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Recurring toggle
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.paper2,
                border = BorderStroke(1.dp, palette.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Recurring entry", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            Text(
                                text = if (!isEditing) "Also add to your recurring schedule" else "Mark this entry as repeating",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink4
                            )
                        }
                        Switch(
                            checked = isRecurring,
                            onCheckedChange = { isRecurring = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.paper,
                                checkedTrackColor = palette.plum
                            )
                        )
                    }
                    AnimatedVisibility(visible = isRecurring && !isEditing) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecurringFrequency.entries.forEach { freq ->
                                val selected = recurringFrequency == freq
                                Surface(
                                    onClick = { recurringFrequency = freq },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selected) palette.plumSoft else palette.paper,
                                    border = BorderStroke(1.dp, if (selected) palette.plum else palette.line)
                                ) {
                                    Text(
                                        text = freq.label,
                                        fontFamily = InterFamily,
                                        fontSize = 11.5.sp,
                                        color = if (selected) palette.plum else palette.ink3,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 3,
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
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accent,
                    fontWeight = FontWeight.Medium
                )
            }

            LedgerPrimaryButton(
                text = if (isEditing) "Update Entry" else "Save Entry",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(amountText)
                    when {
                        cents == null -> errorMessage = "Enter a valid positive amount."
                        description.trim().isEmpty() -> errorMessage = "Add a short description for this entry."
                        else -> {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val entity = TransactionEntity(
                                id = if (isEditing) existing!!.id else 0L,
                                type = type,
                                amountCents = cents,
                                categoryId = categoryId,
                                description = description.trim(),
                                notes = notes.trim(),
                                dateEpochDay = dateEpochDay,
                                isRecurring = isRecurring,
                                recurringRuleId = if (isEditing) existing?.recurringRuleId else null,
                                createdAtMillis = if (isEditing) existing!!.createdAtMillis else System.currentTimeMillis(),
                                receiptPath = receiptPath,
                                accountId = accountId,
                                transferGroupId = if (isEditing) existing?.transferGroupId else null,
                                alertFingerprint = if (isEditing) existing?.alertFingerprint else null,
                                entrySource = if (isEditing) existing!!.entrySource else EntrySource.MANUAL
                            )
                            val scheduleFreq = if (isRecurring && !isEditing) recurringFrequency else null
                            val removedPath = if (isEditing) existing?.receiptPath?.takeIf { it != receiptPath } else null
                            onSave(entity, scheduleFreq, removedPath)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sheet_tx_save_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LedgerDate.epochDayToMillisUtc(dateEpochDay)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            dateEpochDay = LedgerDate.millisUtcToEpochDay(it)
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

@Composable
private fun EntrySourceDetailCard(existing: TransactionEntity) {
    val palette = LedgerTheme.palette
    val effectiveSource = if (existing.entrySource == EntrySource.MANUAL &&
        (!existing.transferGroupId.isNullOrBlank() || !existing.alertFingerprint.isNullOrBlank())
    ) {
        EntrySource.infer(existing.transferGroupId, existing.alertFingerprint)
    } else {
        existing.entrySource
    }

    val (icon, bg, fg, detail) = when (effectiveSource) {
        EntrySource.MANUAL -> Quad(
            Icons.Outlined.EditNote,
            palette.paper2,
            palette.ink2,
            "Entered manually by you. No duplicate alert fingerprint attached."
        )
        EntrySource.ALERT_REVIEWED -> Quad(
            Icons.Outlined.NotificationsActive,
            palette.sageSoft,
            palette.sage,
            "Captured from a payment or SMS alert and approved in Review Inbox. Duplicate fingerprint saved."
        )
        EntrySource.ALERT_AUTO -> Quad(
            Icons.Outlined.AutoAwesome,
            palette.amberSoft,
            palette.amber,
            "Posted automatically while Auto-Approve was on (non-duplicate). Edit or delete anytime."
        )
        EntrySource.TRANSFER -> Quad(
            Icons.Outlined.SwapHoriz,
            palette.paper2,
            palette.ink2,
            "Internal wallet transfer — excluded from monthly spending totals and budgets."
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth().testTag("sheet_tx_source_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp).padding(top = 1.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ENTRY SOURCE",
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                        color = fg
                    )
                    EditorialTag(effectiveSource.label, palette.paper, fg)
                }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
internal fun TypeToggleButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeBg: androidx.compose.ui.graphics.Color,
    activeFg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) activeBg else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) activeFg else palette.ink3,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) activeFg else palette.ink3
            )
        }
    }
}
