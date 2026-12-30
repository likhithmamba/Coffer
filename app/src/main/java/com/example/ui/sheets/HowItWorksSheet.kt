package com.example.ui.sheets

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.alerts.AlertParseResult
import com.example.alerts.BankAlertParser
import com.example.alerts.CofferNotificationListenerService
import com.example.data.AccountEntity
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.MerchantRuleEntity
import com.example.data.MoneyFormat
import com.example.data.TransactionType
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private data class SampleAlertChip(
    val label: String,
    val message: String
)

private val SampleAlerts = listOf(
    SampleAlertChip(
        label = "UPI Debit",
        message = "INR 450.50 debited from A/c XX1234 on 30-Dec to Swiggy via UPI Ref 998811"
    ),
    SampleAlertChip(
        label = "Salary Credit",
        message = "Your A/c XXXX5678 credited with Rs. 65,000.00 towards Salary on 30-Dec"
    ),
    SampleAlertChip(
        label = "OTP Ignored",
        message = "Your OTP for INR 1,200.00 payment is 482910. Do not share with anyone."
    ),
    SampleAlertChip(
        label = "Promo Spam",
        message = "Pre-approved loan offer of Rs. 5,00,000! Paid zero fee when you apply now."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowItWorksSheet(
    currency: CurrencyOption,
    autoCaptureEnabled: Boolean,
    autoApproveAlertsEnabled: Boolean,
    ignoredKeywords: Set<String>,
    accounts: List<AccountEntity>,
    rules: List<MerchantRuleEntity>,
    onToggleAutoCapture: (Boolean) -> Unit,
    onToggleAutoApproveAlerts: (Boolean) -> Unit,
    onOpenSpamFilters: () -> Unit,
    onOpenVaultSecurity: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listenerGranted = remember {
        CofferNotificationListenerService.isNotificationAccessEnabled(context)
    }

    var testText by remember { mutableStateOf(SampleAlerts.first().message) }
    val testResult by remember(testText, rules, ignoredKeywords) {
        derivedStateOf {
            if (testText.isBlank()) null
            else BankAlertParser.parseWithDiagnostics(
                rawInput = testText,
                sourceApp = "Live Tester",
                rules = rules,
                ignoredKeywords = ignoredKeywords
            )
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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ONE-PAGE GUIDE",
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        color = palette.accent
                    )
                    Text(
                        text = "How Coffer Works",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 31.sp,
                        lineHeight = 34.sp,
                        color = palette.ink
                    )
                    Text(
                        text = "Everything runs privately on your phone—no cloud account, no SMS permission, zero network access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink3
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("guide_close_button")) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            // 01 · Offline & Private
            GuideSectionCard(index = "01", title = "Strictly Offline & Private") {
                GuideFeatureLine(Icons.Outlined.CloudOff, "No internet permission", "Financial data never leaves your phone or touches any server.")
                GuideFeatureLine(Icons.Outlined.Lock, "Auto-backup disabled", "Excluded from cloud backups and device-to-device transfers.")
                GuideFeatureLine(Icons.Outlined.Shield, "Zero SMS access", "Uses opt-in Notification Access, Smart Paste, or Share-to-Coffer instead.")
            }

            // 02 · Capture & Pause/Resume Control
            GuideSectionCard(index = "02", title = "Capture & Pause / Resume") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PipelinePill(Icons.Outlined.NotificationsActive, "Alerts", Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(14.dp))
                    PipelinePill(Icons.Outlined.ContentPaste, "Paste", Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(14.dp))
                    PipelinePill(Icons.Outlined.Share, "Share", Modifier.weight(1f))
                }

                val statusText = when {
                    !listenerGranted -> "Notification Access off"
                    autoCaptureEnabled -> "Listening"
                    else -> "Paused"
                }
                val statusBg = when {
                    !listenerGranted -> palette.paper3
                    autoCaptureEnabled -> palette.sageSoft
                    else -> palette.amberSoft
                }
                val statusFg = when {
                    !listenerGranted -> palette.ink3
                    autoCaptureEnabled -> palette.sage
                    else -> palette.amber
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper,
                    border = BorderStroke(1.dp, palette.line2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                !listenerGranted -> Icons.Outlined.NotificationsOff
                                autoCaptureEnabled -> Icons.Outlined.NotificationsActive
                                else -> Icons.Outlined.PauseCircleOutline
                            },
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Auto-Capture", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                                EditorialTag(statusText, statusBg, statusFg)
                            }
                            Text(
                                text = "Pause anytime without revoking Android access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink4
                            )
                        }
                        Switch(
                            checked = autoCaptureEnabled,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAutoCapture(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.paper,
                                checkedTrackColor = palette.sage
                            ),
                            modifier = Modifier.testTag("guide_autocapture_switch")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper,
                    border = BorderStroke(1.dp, palette.line2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Auto-Approve", style = MaterialTheme.typography.titleSmall, color = if (autoCaptureEnabled) palette.ink else palette.ink3)
                                EditorialTag(
                                    text = if (autoApproveAlertsEnabled) "On · unique" else "Off · review",
                                    containerColor = if (autoApproveAlertsEnabled) palette.amberSoft else palette.paper3,
                                    contentColor = if (autoApproveAlertsEnabled) palette.amber else palette.ink3
                                )
                            }
                            Text(
                                text = "When on, only non-duplicate incoming alerts post automatically as Auto. Smart Paste & Share stay in Review Inbox.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink4
                            )
                        }
                        Switch(
                            checked = autoApproveAlertsEnabled,
                            enabled = autoCaptureEnabled,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAutoApproveAlerts(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.paper,
                                checkedTrackColor = palette.amber
                            ),
                            modifier = Modifier.testTag("guide_autoapprove_switch")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerSecondaryButton(
                        text = if (listenerGranted) "Android Settings" else "Enable Access",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LedgerSecondaryButton(
                        text = "Spam Filters (${ignoredKeywords.size})",
                        onClick = onOpenSpamFilters,
                        modifier = Modifier.weight(1f).testTag("guide_open_spam_filters")
                    )
                }
            }

            // 03 · Review Before Posting & Source Comparison
            GuideSectionCard(index = "03", title = "Manual vs. Alert vs. Auto") {
                Text(
                    text = "By default, alerts never post on their own—they wait in Ledger → Inbox where Coffer flags duplicates, matches wallets by last 4 digits, and suggests a category. Turning Auto-Approve on posts unique alerts directly as Auto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper,
                    border = BorderStroke(1.dp, palette.line2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ComparisonRow("CHECK", "Manual", "Alert", "Auto", isHeader = true)
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        ComparisonRow("Posted", "Instant", "Tap OK", "If unique")
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        ComparisonRow("Dup check", "None", "Hash", "Hash")
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        ComparisonRow("Notes", "Typed", "Channel", "Channel")
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        ComparisonRow("Badge", "Clean", "Alert", "Auto")
                    }
                }
            }

            // 04 · Wallets & Net Worth
            GuideSectionCard(index = "04", title = "Wallets, Transfers & Net Worth") {
                GuideFeatureLine(
                    Icons.Outlined.AccountBalanceWallet,
                    "Add last 4 digits to wallets",
                    "Bank and card alerts matching those digits are pre-selected automatically in the Review Inbox."
                )
                GuideFeatureLine(
                    Icons.Outlined.AutoAwesome,
                    "Neutral transfers",
                    "Moving money between your own wallets updates balances without inflating monthly spending or budgets."
                )
            }

            // 05 · Real-World Efficiency Snapshot
            GuideSectionCard(index = "05", title = "How Efficiently It Works") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EfficiencyStat("< 5 ms", "Local parse", Modifier.weight(1f))
                    EfficiencyStat("0%", "Idle network", Modifier.weight(1f))
                    EfficiencyStat("Auto", "OTP skip", Modifier.weight(1f))
                }
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Speed, contentDescription = null, tint = palette.sage, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                    Text(
                        text = "Standard Indian and global bank, card, and UPI alerts parse accurately in milliseconds with negligible battery impact. Unusual bank formats can be adjusted in one tap inside Review Inbox, and custom ignore words block noisy promos instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink2
                    )
                }
            }

            // 06 · Live Parser Tester (in-memory sandbox)
            GuideSectionCard(index = "06", title = "Live Parser Tester") {
                Text(
                    text = "Test any SMS or notification below—runs strictly in memory and never saves to your ledger.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink3
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleAlerts.forEach { sample ->
                        val active = testText == sample.message
                        Surface(
                            onClick = { testText = sample.message },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) palette.ink else palette.paper,
                            border = BorderStroke(1.dp, if (active) palette.ink else palette.line2),
                            modifier = Modifier.testTag("guide_sample_${sample.label.lowercase().replace(' ', '_')}")
                        ) {
                            Text(
                                text = sample.label,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) palette.paper else palette.ink2,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = testText,
                    onValueChange = { testText = it },
                    label = { Text("Sample alert text") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedContainerColor = palette.paper,
                        unfocusedContainerColor = palette.paper,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("guide_tester_input")
                )

                AnimatedContent(
                    targetState = testResult,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "parser_tester_result"
                ) { result ->
                    when (result) {
                        null -> Text(
                            text = "Paste a message or tap a sample chip above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink4,
                            fontStyle = FontStyle.Italic
                        )
                        is AlertParseResult.Skipped -> Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.amberSoft,
                            border = BorderStroke(1.dp, palette.amber.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().testTag("guide_tester_skipped")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.FilterAlt, contentDescription = null, tint = palette.amber, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("SKIPPED", fontFamily = InterFamily, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = palette.amber)
                                    Text(result.reason, style = MaterialTheme.typography.bodySmall, color = palette.ink2)
                                }
                            }
                        }
                        is AlertParseResult.Parsed -> {
                            val alert = result.alert
                            val isIncome = alert.type == TransactionType.INCOME
                            val cat = LedgerCategory.byId(alert.suggestedCategoryId)
                            val matchedWallet = alert.accountLast4?.let { last4 ->
                                accounts.firstOrNull { it.last4 == last4 }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.sageSoft,
                                border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth().testTag("guide_tester_parsed")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = palette.sage, modifier = Modifier.size(16.dp))
                                            Text("PARSED · ${alert.type.label.uppercase()}", fontFamily = InterFamily, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = palette.sage)
                                        }
                                        Text(
                                            text = (if (isIncome) "+" else "-") + MoneyFormat.formatCents(alert.amountCents, currency),
                                            fontFamily = InstrumentSerifFamily,
                                            fontSize = 20.sp,
                                            color = palette.ink,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                                        )
                                    }
                                    Text(
                                        text = "Merchant: ${alert.merchant} · Category: ${cat.label}" +
                                            (result.matchedRuleKeyword?.let { " (rule: $it)" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.ink2
                                    )
                                    val routing = buildList {
                                        alert.channel?.let { add("Channel: $it") }
                                        alert.accountLast4?.let { add("Card/A/c: ••$it") }
                                        if (matchedWallet != null) add("Wallet matched: ${matchedWallet.name}")
                                    }.joinToString(" · ")
                                    if (routing.isNotBlank()) {
                                        Text(
                                            text = routing,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.ink3
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 07 · Encrypted Vault Backup
            GuideSectionCard(index = "07", title = "Encrypted .coffer Backups") {
                Text(
                    text = "Export a single passphrase-protected backup encrypted with AES-256-GCM (120,000 PBKDF2 rounds). When restoring, Coffer decrypts and validates every record before replacing your local database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
                LedgerSecondaryButton(
                    text = "Open Vault Security",
                    icon = Icons.Outlined.Shield,
                    onClick = onOpenVaultSecurity,
                    modifier = Modifier.fillMaxWidth().testTag("guide_open_vault_security")
                )
            }

            LedgerPrimaryButton(
                text = "Done Reading",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().testTag("guide_done_button")
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    manual: String,
    alert: String,
    auto: String,
    isHeader: Boolean = false
) {
    val palette = LedgerTheme.palette
    val textColor = if (isHeader) palette.ink3 else palette.ink2
    val weight = if (isHeader) FontWeight.SemiBold else FontWeight.Medium
    val size = if (isHeader) 9.5.sp else 11.sp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHeader) palette.paper2 else palette.paper)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = size,
            fontWeight = FontWeight.SemiBold,
            color = palette.ink3,
            modifier = Modifier.weight(1.15f)
        )
        Text(
            text = manual,
            fontFamily = InterFamily,
            fontSize = size,
            fontWeight = weight,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = alert,
            fontFamily = InterFamily,
            fontSize = size,
            fontWeight = weight,
            color = if (isHeader) palette.sage else palette.ink2,
            modifier = Modifier.weight(0.95f)
        )
        Text(
            text = auto,
            fontFamily = InterFamily,
            fontSize = size,
            fontWeight = weight,
            color = if (isHeader) palette.amber else palette.ink2,
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
private fun GuideSectionCard(
    index: String,
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LedgerTheme.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.paper2,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = index,
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = palette.accent,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
                Text(
                    text = title,
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 21.sp,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(thickness = 1.dp, color = palette.line)
            content()
        }
    }
}

@Composable
private fun GuideFeatureLine(icon: ImageVector, title: String, body: String) {
    val palette = LedgerTheme.palette
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.sage, modifier = Modifier.size(17.dp).padding(top = 2.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            Text(body, style = MaterialTheme.typography.bodySmall, color = palette.ink3)
        }
    }
}

@Composable
private fun PipelinePill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    val palette = LedgerTheme.palette
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = palette.ink2, modifier = Modifier.size(14.dp))
            Spacer(Modifier.size(5.dp))
            Text(label, fontFamily = InterFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = palette.ink2)
        }
    }
}

@Composable
private fun EfficiencyStat(value: String, label: String, modifier: Modifier = Modifier) {
    val palette = LedgerTheme.palette
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = InstrumentSerifFamily,
                fontSize = 19.sp,
                color = palette.ink,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
            )
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 10.sp,
                color = palette.ink4,
                maxLines = 1
            )
        }
    }
}
