package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.data.NetWorthItemEntity
import com.example.data.NetWorthKind
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private val AssetPresets = listOf("Fixed Deposit", "Mutual Funds", "Stocks", "Gold", "PPF / EPF", "Property", "Other")
private val LiabilityPresets = listOf("Home Loan", "Car Loan", "Education Loan", "Personal Loan", "EMI", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetWorthItemSheet(
    existing: NetWorthItemEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (NetWorthItemEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var kind by remember(existing) { mutableStateOf(existing?.kind ?: NetWorthKind.ASSET) }
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var categoryLabel by remember(existing) {
        mutableStateOf(existing?.categoryLabel ?: AssetPresets.first())
    }
    var valueText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormat.formatEditableAmount(it.valueCents, currency) } ?: "")
    }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    val presets = if (kind == NetWorthKind.ASSET) AssetPresets else LiabilityPresets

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
                    text = if (existing == null) "Add Net Worth Item" else "Edit Item",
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
                    label = "Asset",
                    icon = Icons.Outlined.SouthWest,
                    selected = kind == NetWorthKind.ASSET,
                    activeBg = palette.sageSoft,
                    activeFg = palette.sage,
                    onClick = {
                        kind = NetWorthKind.ASSET
                        if (categoryLabel !in AssetPresets) categoryLabel = AssetPresets.first()
                    },
                    modifier = Modifier.weight(1f).testTag("nw_kind_asset")
                )
                TypeToggleButton(
                    label = "Liability",
                    icon = Icons.Outlined.NorthEast,
                    selected = kind == NetWorthKind.LIABILITY,
                    activeBg = palette.accentSoft,
                    activeFg = palette.accent,
                    onClick = {
                        kind = NetWorthKind.LIABILITY
                        if (categoryLabel !in LiabilityPresets) categoryLabel = LiabilityPresets.first()
                    },
                    modifier = Modifier.weight(1f).testTag("nw_kind_liability")
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Item Name") },
                placeholder = { Text(if (kind == NetWorthKind.ASSET) "e.g., SBI FD, Nifty 50 SIP" else "e.g., Car Loan", color = palette.ink4) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("nw_name_input")
            )

            Text("CLASSIFICATION", fontFamily = InterFamily, fontSize = 10.sp, letterSpacing = 1.3.sp, color = palette.ink3)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    val selected = categoryLabel == preset
                    Surface(
                        onClick = { categoryLabel = preset },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) palette.ink else palette.paper2,
                        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line)
                    ) {
                        Text(
                            text = preset,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (selected) palette.paper else palette.ink2,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it; error = null },
                label = { Text("Current Value (${currency.code})") },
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
                modifier = Modifier.fillMaxWidth().testTag("nw_value_input")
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

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent, fontWeight = FontWeight.Medium)
            }

            LedgerPrimaryButton(
                text = if (existing == null) "Save Item" else "Update Item",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(valueText)
                    when {
                        name.trim().isEmpty() -> error = "Enter a name for this item."
                        cents == null || cents <= 0L -> error = "Enter a positive value."
                        else -> onSave(
                            NetWorthItemEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                kind = kind,
                                categoryLabel = categoryLabel,
                                valueCents = cents,
                                notes = notes.trim(),
                                updatedEpochDay = LedgerDate.todayEpochDay()
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("nw_save_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
