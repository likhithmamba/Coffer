package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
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
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditorSheet(
    existing: BudgetEntity?,
    monthKey: String,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (BudgetEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var categoryId by remember(existing) { mutableStateOf(existing?.categoryId ?: LedgerCategory.GROCERIES.id) }
    var limitText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormat.formatEditableAmount(it.limitCents, currency) } ?: "")
    }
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
                Column {
                    Text(
                        text = if (existing == null) "Set Budget" else "Edit Budget",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 28.sp,
                        color = palette.ink
                    )
                    Text(
                        text = LedgerDate.formatMonthHeader(monthKey),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink4
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            Text(
                text = "EXPENSE CATEGORY",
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
                LedgerCategory.expenseCategories.forEach { cat ->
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

            OutlinedTextField(
                value = limitText,
                onValueChange = {
                    limitText = it
                    errorMessage = null
                },
                label = { Text("Monthly Limit (${currency.code})") },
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
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("sheet_budget_limit")
            )

            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = "Save Budget",
                onClick = {
                    val cents = MoneyFormat.parseAmountToCents(limitText)
                    if (cents == null) {
                        errorMessage = "Enter a valid positive limit."
                    } else {
                        onSave(
                            BudgetEntity(
                                id = existing?.id ?: 0L,
                                categoryId = categoryId,
                                monthKey = existing?.monthKey ?: monthKey,
                                limitCents = cents
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sheet_budget_save")
            )
        }
    }
}
