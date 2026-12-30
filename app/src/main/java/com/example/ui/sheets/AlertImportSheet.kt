package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.alerts.BankAlertParser
import com.example.data.MerchantRuleEntity
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertImportSheet(
    initialText: String = "",
    rules: List<MerchantRuleEntity>,
    ignoredKeywords: Set<String> = emptySet(),
    onImport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rawText by remember(initialText) { mutableStateOf(initialText) }

    val detectedCount by remember(rawText, rules, ignoredKeywords) {
        derivedStateOf {
            if (rawText.isBlank()) 0
            else BankAlertParser.parseBatch(
                rawBlob = rawText,
                rules = rules,
                ignoredKeywords = ignoredKeywords
            ).size
        }
    }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Smart Paste Alerts",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 27.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.sageSoft,
                border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = palette.sage, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Parsed strictly offline on device. OTPs and verification codes are automatically ignored.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink2
                    )
                }
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                label = { Text("Paste 1 or more bank / UPI alerts") },
                placeholder = {
                    Text(
                        "Separate multiple messages with a blank line.\ne.g. INR 450.00 debited from A/c XX1234 to Swiggy via UPI",
                        color = palette.ink4
                    )
                },
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("smart_paste_input")
            )

            Text(
                text = when {
                    rawText.isBlank() -> "Ready to scan pasted SMS or notification text."
                    detectedCount == 0 -> "No debit/credit payment alerts detected yet."
                    detectedCount == 1 -> "Detected 1 payment alert ready for review."
                    else -> "Detected $detectedCount payment alerts ready for review."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (detectedCount > 0) palette.sage else palette.ink3,
                fontWeight = if (detectedCount > 0) FontWeight.Medium else FontWeight.Normal
            )

            LedgerPrimaryButton(
                text = if (detectedCount > 0) "Send $detectedCount to Inbox" else "Scan & Send to Inbox",
                icon = Icons.Outlined.ContentPaste,
                enabled = rawText.isNotBlank(),
                onClick = { onImport(rawText) },
                modifier = Modifier.fillMaxWidth().testTag("smart_paste_submit_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
