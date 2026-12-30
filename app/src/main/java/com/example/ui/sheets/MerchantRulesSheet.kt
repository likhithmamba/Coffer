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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LedgerCategory
import com.example.data.MerchantRuleEntity
import com.example.data.TransactionType
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantRulesSheet(
    rules: List<MerchantRuleEntity>,
    onSaveRule: (MerchantRuleEntity) -> Unit,
    onToggleRule: (MerchantRuleEntity) -> Unit,
    onDeleteRule: (MerchantRuleEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var keyword by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var categoryId by remember { mutableStateOf(LedgerCategory.DINING.id) }
    var error by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Merchant Auto-Rules",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 26.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            OutlinedTextField(
                value = keyword,
                onValueChange = { keyword = it; error = null },
                label = { Text("Merchant keyword (e.g., starbucks)") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("rule_keyword_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransactionType.entries.forEach { t ->
                    val active = type == t
                    Surface(
                        onClick = {
                            type = t
                            categoryId = LedgerCategory.forType(t).first().id
                        },
                        shape = RoundedCornerShape(6.dp),
                        color = if (active) palette.ink else palette.paper2,
                        border = BorderStroke(1.dp, if (active) palette.ink else palette.line)
                    ) {
                        Text(
                            text = t.label,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = if (active) palette.paper else palette.ink2,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val active = cat.id == categoryId
                    Surface(
                        onClick = { categoryId = cat.id },
                        shape = RoundedCornerShape(6.dp),
                        color = if (active) palette.sageSoft else palette.paper2,
                        border = BorderStroke(1.dp, if (active) palette.sage else palette.line)
                    ) {
                        Text(
                            text = cat.label,
                            fontFamily = InterFamily,
                            fontSize = 11.5.sp,
                            color = if (active) palette.sage else palette.ink2,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                        )
                    }
                }
            }

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = "Add Rule",
                icon = Icons.Outlined.Add,
                onClick = {
                    val kw = keyword.trim()
                    if (kw.length < 2) {
                        error = "Enter at least 2 characters."
                        return@LedgerPrimaryButton
                    }
                    onSaveRule(
                        MerchantRuleEntity(
                            keyword = kw,
                            categoryId = categoryId,
                            type = type,
                            isEnabled = true
                        )
                    )
                    keyword = ""
                },
                modifier = Modifier.fillMaxWidth().testTag("rule_add_button")
            )

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Text(
                text = "ACTIVE RULES (${rules.size})",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                letterSpacing = 1.3.sp,
                color = palette.ink4
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(items = rules, key = { it.id }) { rule ->
                    val cat = LedgerCategory.byId(rule.categoryId)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.paper2,
                        border = BorderStroke(1.dp, palette.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(rule.keyword, style = MaterialTheme.typography.titleSmall, color = palette.ink)
                                    EditorialTag(cat.label, palette.paper, palette.ink2)
                                }
                                Text(
                                    text = "${rule.type.label} · ${if (rule.isEnabled) "Enabled" else "Paused"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.ink4
                                )
                            }
                            Switch(
                                checked = rule.isEnabled,
                                onCheckedChange = { onToggleRule(rule) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = palette.paper,
                                    checkedTrackColor = palette.sage
                                )
                            )
                            IconButton(onClick = { onDeleteRule(rule) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${rule.keyword}", tint = palette.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
