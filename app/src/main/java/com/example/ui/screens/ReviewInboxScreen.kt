package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alerts.CofferNotificationListenerService
import com.example.data.AccountEntity
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.data.PendingAlertEntity
import com.example.data.TransactionType
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun ReviewInboxContent(
    alerts: List<PendingAlertEntity>,
    accounts: List<AccountEntity>,
    currency: CurrencyOption,
    autoCaptureEnabled: Boolean,
    autoApproveAlertsEnabled: Boolean,
    ignoredKeywordsCount: Int,
    onToggleAutoCapture: (Boolean) -> Unit,
    onToggleAutoApproveAlerts: (Boolean) -> Unit,
    onOpenSpamFilters: () -> Unit,
    onOpenSmartPaste: () -> Unit,
    onApproveAlert: (PendingAlertEntity, String, Long?, Boolean) -> Unit,
    onIgnoreAlert: (PendingAlertEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val listenerEnabled = remember(alerts.size, autoCaptureEnabled) {
        CofferNotificationListenerService.isNotificationAccessEnabled(context)
    }

    val bannerBg = when {
        !listenerEnabled -> palette.paper2
        autoCaptureEnabled -> palette.sageSoft
        else -> palette.amberSoft
    }
    val bannerBorder = when {
        !listenerEnabled -> palette.line2
        autoCaptureEnabled -> palette.sage.copy(alpha = 0.3f)
        else -> palette.amber.copy(alpha = 0.35f)
    }
    val statusLabel = when {
        !listenerEnabled -> "Access off"
        autoCaptureEnabled -> "Listening"
        else -> "Paused"
    }
    val statusFg = when {
        !listenerEnabled -> palette.ink3
        autoCaptureEnabled -> palette.sage
        else -> palette.amber
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bannerBg,
                border = BorderStroke(1.dp, bannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                !listenerEnabled -> Icons.Outlined.NotificationsOff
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
                                Text(
                                    text = when {
                                        !listenerEnabled -> "Auto-capture"
                                        autoCaptureEnabled -> "Listening offline"
                                        else -> "Capture paused"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.ink
                                )
                                EditorialTag(statusLabel, palette.paper, statusFg)
                            }
                            Text(
                                text = when {
                                    !listenerEnabled -> "Enable Notification Access to capture bank/UPI alerts without SMS permission."
                                    autoCaptureEnabled -> "Bank & UPI alerts queue here. OTPs & spam words are skipped."
                                    else -> "Incoming alerts are paused. Smart Paste & Share still work."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink2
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
                            modifier = Modifier.testTag("inbox_autocapture_switch")
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = bannerBorder.copy(alpha = 0.6f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Auto-approve alerts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (autoCaptureEnabled) palette.ink else palette.ink3
                                )
                                EditorialTag(
                                    text = if (autoApproveAlertsEnabled) "On · unique" else "Off · review",
                                    containerColor = palette.paper,
                                    contentColor = if (autoApproveAlertsEnabled) palette.amber else palette.ink3
                                )
                            }
                            Text(
                                text = when {
                                    !autoCaptureEnabled -> "Resume auto-capture above to use auto-approve."
                                    autoApproveAlertsEnabled -> "Non-duplicate alerts post straight to Entries as Auto. Duplicates still wait here."
                                    else -> "Off by default — every captured alert waits here for your tap."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink3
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
                            modifier = Modifier.testTag("inbox_autoapprove_switch")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LedgerPrimaryButton(
                            text = "Smart Paste",
                            icon = Icons.Outlined.ContentPaste,
                            onClick = onOpenSmartPaste,
                            modifier = Modifier.weight(1f).testTag("inbox_smart_paste_button")
                        )
                        LedgerSecondaryButton(
                            text = "Spam ($ignoredKeywordsCount)",
                            icon = Icons.Outlined.FilterAlt,
                            onClick = onOpenSpamFilters,
                            modifier = Modifier.weight(0.9f).testTag("inbox_spam_filters_button")
                        )
                    }
                    if (!listenerEnabled) {
                        LedgerSecondaryButton(
                            text = "Enable Android Notification Access",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("inbox_listener_settings_button")
                        )
                    }
                }
            }
        }

        if (alerts.isEmpty()) {
            item {
                EditorialEmptyState(
                    icon = Icons.Outlined.Inbox,
                    title = "Review inbox is clear",
                    body = "Paste bank or UPI alert messages, share a text directly to Coffer, or enable Notification Access to review incoming entries before posting.",
                    actionLabel = "Paste Alerts",
                    onAction = onOpenSmartPaste,
                    actionTestTag = "inbox_empty_paste_button"
                )
            }
        } else {
            items(items = alerts, key = { it.id }) { alert ->
                PendingAlertCard(
                    alert = alert,
                    accounts = accounts,
                    currency = currency,
                    onApprove = onApproveAlert,
                    onIgnore = { onIgnoreAlert(alert) }
                )
            }
        }
    }
}

@Composable
private fun PendingAlertCard(
    alert: PendingAlertEntity,
    accounts: List<AccountEntity>,
    currency: CurrencyOption,
    onApprove: (PendingAlertEntity, String, Long?, Boolean) -> Unit,
    onIgnore: () -> Unit
) {
    val palette = LedgerTheme.palette
    val isIncome = alert.type == TransactionType.INCOME
    val autoMatchedAccount = remember(alert.accountLast4, accounts) {
        alert.accountLast4?.let { last4 ->
            accounts.firstOrNull { !it.last4.isNullOrBlank() && it.last4 == last4 }
        }
    }
    var selectedCategoryId by remember(alert.id) { mutableStateOf(alert.suggestedCategoryId) }
    var selectedAccountId by remember(alert.id, autoMatchedAccount?.id) {
        mutableStateOf(autoMatchedAccount?.id)
    }
    var learnRule by remember(alert.id) { mutableStateOf(false) }
    val categories = remember(alert.type) { LedgerCategory.forType(alert.type) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.paper,
        border = BorderStroke(
            1.dp,
            if (alert.isPossibleDuplicate) palette.amber.copy(alpha = 0.6f) else palette.line2
        ),
        modifier = Modifier.fillMaxWidth().testTag("alert_card_${alert.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = alert.merchant,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        alert.channel?.let {
                            EditorialTag(it, palette.paper2, palette.ink2)
                        }
                    }
                    val meta = listOfNotNull(
                        alert.sourceApp,
                        alert.accountLast4?.let { "••$it" },
                        LedgerDate.formatDateCompact(alert.detectedEpochDay)
                    ).joinToString(" · ")
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                }
                Text(
                    text = if (isIncome) "+${MoneyFormat.formatCents(alert.amountCents, currency)}" else "-${MoneyFormat.formatCents(alert.amountCents, currency)}",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 22.sp,
                    color = if (isIncome) palette.sage else palette.ink,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
                )
            }

            if (alert.isPossibleDuplicate) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = palette.amberSoft,
                    border = BorderStroke(1.dp, palette.amber.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = palette.amber, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Possible duplicate — matches an existing entry or alert today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink2,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Raw snippet preview
            Text(
                text = alert.rawText,
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink3,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.paper2, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            )

            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val active = cat.id == selectedCategoryId
                    Surface(
                        onClick = { selectedCategoryId = cat.id },
                        shape = RoundedCornerShape(6.dp),
                        color = if (active) palette.ink else palette.paper2,
                        border = BorderStroke(1.dp, if (active) palette.ink else palette.line)
                    ) {
                        Text(
                            text = cat.label,
                            fontFamily = InterFamily,
                            fontSize = 11.5.sp,
                            color = if (active) palette.paper else palette.ink2,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Wallet selector with last-4 auto-match indicator
            if (accounts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "WALLET",
                            fontFamily = InterFamily,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.1.sp,
                            color = palette.ink4
                        )
                        if (autoMatchedAccount != null && selectedAccountId == autoMatchedAccount.id) {
                            EditorialTag(
                                text = "Matched ••${alert.accountLast4}",
                                containerColor = palette.sageSoft,
                                contentColor = palette.sage
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        accounts.forEach { acc ->
                            val active = acc.id == selectedAccountId
                            Surface(
                                onClick = { selectedAccountId = if (active) null else acc.id },
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) palette.sageSoft else palette.paper,
                                border = BorderStroke(1.dp, if (active) palette.sage else palette.line2)
                            ) {
                                Text(
                                    text = if (!acc.last4.isNullOrBlank()) "${acc.name} ••${acc.last4}" else acc.name,
                                    fontFamily = InterFamily,
                                    fontSize = 11.5.sp,
                                    color = if (active) palette.sage else palette.ink3,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                                )
                            }
                        }
                    }
                    if (alert.accountLast4 != null && autoMatchedAccount == null) {
                        Text(
                            text = "Tip: Add \"${alert.accountLast4}\" as Last 4 on a wallet in Plan → Wallets to auto-match future alerts.",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink4
                        )
                    }
                }
            } else if (alert.accountLast4 != null) {
                Text(
                    text = "Tip: Create a wallet with Last 4 \"${alert.accountLast4}\" in Plan → Wallets for automatic matching.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.ink4
                )
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = learnRule,
                    onCheckedChange = { learnRule = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = palette.ink,
                        checkmarkColor = palette.paper
                    ),
                    modifier = Modifier.testTag("alert_learn_rule_${alert.id}")
                )
                Text(
                    text = "Remember merchant rule",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink2
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerSecondaryButton(
                    text = "Ignore",
                    icon = Icons.Outlined.Close,
                    onClick = onIgnore,
                    modifier = Modifier.weight(1f).testTag("alert_ignore_${alert.id}")
                )
                LedgerPrimaryButton(
                    text = "Approve",
                    icon = Icons.Outlined.Check,
                    onClick = { onApprove(alert, selectedCategoryId, selectedAccountId, learnRule) },
                    modifier = Modifier.weight(1.3f).testTag("alert_approve_${alert.id}")
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
