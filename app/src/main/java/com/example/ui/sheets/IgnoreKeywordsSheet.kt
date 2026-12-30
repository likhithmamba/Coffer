package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PreferencesRepository
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private val SuggestedSpamKeywords = listOf(
    "pre-approved",
    "loan offer",
    "credit limit",
    "voucher",
    "win up to",
    "apply now"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IgnoreKeywordsSheet(
    ignoredKeywords: Set<String>,
    onAddKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val sortedKeywords = remember(ignoredKeywords) { ignoredKeywords.sorted() }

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
                    text = "Spam Ignore Filters",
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
                        text = "Built-in protection always ignores OTPs, CVVs, login codes, and verification texts. Add phrases below to skip promo messages too.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink2
                    )
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it.take(PreferencesRepository.MAX_KEYWORD_LENGTH)
                    error = null
                },
                label = { Text("Phrase to ignore (e.g., loan offer)") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("ignore_keyword_input")
            )

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent, fontWeight = FontWeight.Medium)
            }

            LedgerPrimaryButton(
                text = "Add Ignore Keyword",
                icon = Icons.Outlined.Add,
                onClick = {
                    val trimmed = input.trim()
                    if (trimmed.length < 2) {
                        error = "Enter at least 2 characters."
                        return@LedgerPrimaryButton
                    }
                    onAddKeyword(trimmed)
                    input = ""
                },
                modifier = Modifier.fillMaxWidth().testTag("ignore_keyword_add_button")
            )

            val remainingSuggestions = SuggestedSpamKeywords.filter { it !in ignoredKeywords }
            if (remainingSuggestions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "QUICK ADD PROMO PHRASES",
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.3.sp,
                        color = palette.ink4
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        remainingSuggestions.forEach { suggestion ->
                            Surface(
                                onClick = { onAddKeyword(suggestion) },
                                shape = RoundedCornerShape(6.dp),
                                color = palette.paper2,
                                border = BorderStroke(1.dp, palette.line),
                                modifier = Modifier.testTag("ignore_suggest_${suggestion.replace(' ', '_')}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, tint = palette.ink3, modifier = Modifier.size(14.dp))
                                    Text(suggestion, fontFamily = InterFamily, fontSize = 12.sp, color = palette.ink2)
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Text(
                text = "CUSTOM FILTERS (${sortedKeywords.size})",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                letterSpacing = 1.3.sp,
                color = palette.ink4
            )

            if (sortedKeywords.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.FilterAltOff, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(18.dp))
                    Text(
                        text = "No custom spam keywords yet. Built-in OTP filtering is active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink3
                    )
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sortedKeywords.forEach { keyword ->
                        Surface(
                            onClick = { onRemoveKeyword(keyword) },
                            shape = RoundedCornerShape(8.dp),
                            color = palette.amberSoft,
                            border = BorderStroke(1.dp, palette.amber.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("ignore_chip_${keyword.replace(' ', '_')}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = keyword,
                                    fontFamily = InterFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.ink
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $keyword",
                                    tint = palette.ink2,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
