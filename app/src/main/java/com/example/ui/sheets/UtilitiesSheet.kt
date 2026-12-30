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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.ThemeMode
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UtilitiesSheet(
    themeMode: ThemeMode,
    currency: CurrencyOption,
    transactionCount: Int,
    ruleCount: Int,
    ignoredKeywordsCount: Int,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenVaultSecurity: () -> Unit,
    onOpenMerchantRules: () -> Unit,
    onOpenSpamFilters: () -> Unit,
    onExportCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.utilities_title),
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 26.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.utilities_appearance).uppercase(),
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp,
                    color = palette.ink3
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeOptionCard(
                        label = "Warm Paper",
                        icon = Icons.Outlined.LightMode,
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTheme(ThemeMode.LIGHT)
                        },
                        modifier = Modifier.weight(1f).testTag("theme_light_button")
                    )
                    ThemeOptionCard(
                        label = "Espresso Dark",
                        icon = Icons.Outlined.DarkMode,
                        selected = themeMode == ThemeMode.DARK,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTheme(ThemeMode.DARK)
                        },
                        modifier = Modifier.weight(1f).testTag("theme_dark_button")
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${stringResource(R.string.utilities_currency).uppercase()} (${currency.label})",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp,
                    color = palette.ink3
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyOption.entries.forEach { option ->
                        val selected = option == currency
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCurrency(option)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) palette.ink else palette.paper2,
                            border = BorderStroke(1.dp, if (selected) palette.ink else palette.line),
                            modifier = Modifier.testTag("currency_${option.code.lowercase()}")
                        ) {
                            Text(
                                text = "${option.symbol} ${option.code}",
                                fontFamily = InterFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) palette.paper else palette.ink2,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "GUIDE, AUTOMATION & SECURITY",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp,
                    color = palette.ink3
                )
                LedgerPrimaryButton(
                    text = "How Coffer Works (1-Page Guide)",
                    onClick = onOpenGuide,
                    icon = Icons.Outlined.MenuBook,
                    modifier = Modifier.fillMaxWidth().testTag("open_guide_button")
                )
                LedgerSecondaryButton(
                    text = "Vault Security & Encrypted Backup",
                    onClick = onOpenVaultSecurity,
                    icon = Icons.Outlined.Shield,
                    modifier = Modifier.fillMaxWidth().testTag("open_vault_security_button")
                )
                LedgerSecondaryButton(
                    text = "Merchant Auto-Rules ($ruleCount)",
                    onClick = onOpenMerchantRules,
                    icon = Icons.Outlined.AutoAwesome,
                    modifier = Modifier.fillMaxWidth().testTag("open_merchant_rules_button")
                )
                LedgerSecondaryButton(
                    text = "Spam Ignore Filters ($ignoredKeywordsCount)",
                    onClick = onOpenSpamFilters,
                    icon = Icons.Outlined.FilterAlt,
                    modifier = Modifier.fillMaxWidth().testTag("open_spam_filters_button")
                )
                LedgerSecondaryButton(
                    text = "${stringResource(R.string.action_export_csv)} ($transactionCount)",
                    onClick = onExportCsv,
                    icon = Icons.Outlined.Download,
                    modifier = Modifier.fillMaxWidth().testTag("export_csv_button")
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.paper2,
                border = BorderStroke(1.dp, palette.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = palette.sage, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.utilities_private_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink3
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ThemeOptionCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) palette.ink else palette.paper2,
        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) palette.paper else palette.ink3,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) palette.paper else palette.ink2
            )
        }
    }
}
