package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.SwapHoriz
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
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.CurrencyOption
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountEditorSheet(
    existing: AccountEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (AccountEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var type by remember(existing) { mutableStateOf(existing?.type ?: AccountType.BANK) }
    var openingText by remember(existing) {
        mutableStateOf(
            existing?.let {
                val absStr = MoneyFormat.formatEditableAmount(kotlin.math.abs(it.openingBalanceCents), currency)
                if (it.openingBalanceCents < 0L) "-$absStr" else absStr
            } ?: ""
        )
    }
    var last4 by remember(existing) { mutableStateOf(existing?.last4.orEmpty()) }
    var tone by remember(existing) { mutableStateOf(existing?.accentTone ?: AccentTone.SAGE) }
    var error by remember { mutableStateOf<String?>(null) }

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
                    text = if (existing == null) "Add Wallet" else "Edit Wallet",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 27.sp,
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
                    error = null
                },
                label = { Text("Account Name") },
                placeholder = { Text("e.g., HDFC Savings, Cash, UPI Wallet", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("wallet_name_input")
            )

            Text("ACCOUNT TYPE", fontFamily = InterFamily, fontSize = 10.sp, letterSpacing = 1.3.sp, color = palette.ink3)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccountType.entries.forEach { option ->
                    val selected = option == type
                    Surface(
                        onClick = { type = option },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.ink else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line)
                    ) {
                        Text(
                            text = option.label,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.paper else palette.ink2,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = openingText,
                    onValueChange = {
                        openingText = it
                        error = null
                    },
                    label = { Text("Opening Balance") },
                    prefix = { Text("${currency.symbol} ", fontFamily = InstrumentSerifFamily, color = palette.ink3) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.weight(1.4f).testTag("wallet_opening_input")
                )
                OutlinedTextField(
                    value = last4,
                    onValueChange = { input ->
                        last4 = input.filter { it.isDigit() }.take(4)
                    },
                    label = { Text("Last 4") },
                    placeholder = { Text("1234", color = palette.ink4) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.weight(1f).testTag("wallet_last4_input")
                )
            }

            Text("ACCENT", fontFamily = InterFamily, fontSize = 10.sp, letterSpacing = 1.3.sp, color = palette.ink3)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccentTone.entries.forEach { t ->
                    val selected = t == tone
                    Surface(
                        onClick = { tone = t },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.toneSoftColor(t) else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.toneColor(t) else palette.line)
                    ) {
                        Text(
                            text = t.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.toneColor(t) else palette.ink3,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent, fontWeight = FontWeight.Medium)
            }

            LedgerPrimaryButton(
                text = if (existing == null) "Save Wallet" else "Update Wallet",
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        error = "Enter a wallet name."
                        return@LedgerPrimaryButton
                    }
                    val openingCents = if (openingText.isBlank()) {
                        0L
                    } else {
                        val neg = openingText.trim().startsWith("-")
                        val clean = openingText.trim().removePrefix("-").removePrefix("+")
                        val absVal = MoneyFormat.parseAmountToCents(clean)
                        if (absVal == null) {
                            error = "Enter a valid balance amount."
                            return@LedgerPrimaryButton
                        }
                        if (neg) -absVal else absVal
                    }
                    onSave(
                        AccountEntity(
                            id = existing?.id ?: 0L,
                            name = trimmedName,
                            type = type,
                            openingBalanceCents = openingCents,
                            last4 = last4.takeIf { it.length == 4 },
                            accentTone = tone,
                            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("wallet_save_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferSheet(
    accounts: List<AccountEntity>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onTransfer: (AccountEntity, AccountEntity, Long, Long, String) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fromId by remember(accounts) { mutableStateOf(accounts.firstOrNull()?.id) }
    var toId by remember(accounts) { mutableStateOf(accounts.getOrNull(1)?.id) }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                    text = "Transfer Between Wallets",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 25.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            if (accounts.size < 2) {
                Text(
                    text = "Add at least two wallets to record a neutral transfer. Transfers update wallet balances without inflating income or expenses.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink3
                )
                LedgerPrimaryButton(text = "Got it", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                return@Column
            }

            Text("FROM WALLET", fontFamily = InterFamily, fontSize = 10.sp, letterSpacing = 1.3.sp, color = palette.ink3)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    val selected = acc.id == fromId
                    Surface(
                        onClick = { fromId = acc.id; error = null },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.accentSoft else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.accent else palette.line)
                    ) {
                        Text(
                            text = acc.name,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.accent else palette.ink2,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Text("TO WALLET", fontFamily = InterFamily, fontSize = 10.sp, letterSpacing = 1.3.sp, color = palette.ink3)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    val selected = acc.id == toId
                    Surface(
                        onClick = { toId = acc.id; error = null },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.sageSoft else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.sage else palette.line)
                    ) {
                        Text(
                            text = acc.name,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.sage else palette.ink2,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; error = null },
                label = { Text("Transfer Amount (${currency.code})") },
                prefix = { Text("${currency.symbol} ", fontFamily = InstrumentSerifFamily, color = palette.ink3) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("transfer_amount_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Transfers stay neutral and are excluded from monthly spending, budgets, and Safe-to-Spend.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink4
            )

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent, fontWeight = FontWeight.Medium)
            }

            LedgerPrimaryButton(
                text = "Record Transfer",
                icon = Icons.Outlined.SwapHoriz,
                onClick = {
                    val fromAcc = accounts.firstOrNull { it.id == fromId }
                    val toAcc = accounts.firstOrNull { it.id == toId }
                    val cents = MoneyFormat.parseAmountToCents(amountText)
                    when {
                        fromAcc == null || toAcc == null -> error = "Select both wallets."
                        fromAcc.id == toAcc.id -> error = "Choose two different wallets."
                        cents == null || cents <= 0L -> error = "Enter a valid positive amount."
                        else -> onTransfer(fromAcc, toAcc, cents, LedgerDate.todayEpochDay(), notes.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("transfer_submit_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
