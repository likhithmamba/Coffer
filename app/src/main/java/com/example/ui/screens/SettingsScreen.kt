package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.alerts.AlertParseResult
import com.example.alerts.BankAlertParser
import com.example.alerts.CofferNotificationListenerService
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerRepository
import com.example.data.MoneyFormat
import com.example.data.ThemeMode
import com.example.security.SecurityCheckAction
import com.example.security.SecurityHealthEvaluator
import com.example.ui.components.BottomFadeScrim
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.components.StaggeredFadeSlideIn
import com.example.ui.components.TopFadeScrim
import com.example.ui.security.isDeviceBiometricAvailable
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: LedgerUiState,
    totalVaultRecords: Int,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onTogglePrivacy: () -> Unit,
    onPanicLock: () -> Unit,
    onOpenVaultPinSetup: () -> Unit,
    onEnableBiometric: () -> Unit,
    onOpenVaultSecurity: () -> Unit,
    onToggleAutoCapture: (Boolean) -> Unit,
    onToggleAutoApproveAlerts: (Boolean) -> Unit,
    onOpenSmartPaste: () -> Unit,
    onOpenMerchantRules: () -> Unit,
    onOpenSpamFilters: () -> Unit,
    onOpenGuide: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val prefs = uiState.preferences

    // Automatically refresh Android Notification Access status when returning from system settings
    var listenerAccessGranted by remember {
        mutableStateOf(CofferNotificationListenerService.isNotificationAccessEnabled(context))
    }
    val bioAvailable = remember { isDeviceBiometricAvailable(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerAccessGranted = CofferNotificationListenerService.isNotificationAccessEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(onBack = onBack)

    val securityReport = remember(prefs, bioAvailable) {
        SecurityHealthEvaluator.evaluate(prefs = prefs, biometricAvailableOnDevice = bioAvailable)
    }

    var testRan by remember { mutableStateOf(false) }
    var testPassed by remember { mutableStateOf(false) }
    var testSummary by remember { mutableStateOf("") }
    var testDetails by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Dedicated full-screen Settings header with back arrow + instant Panic Lock action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.ink
                    )
                }
                Column {
                    Text(
                        text = "Settings",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 28.sp,
                        lineHeight = 30.sp,
                        color = palette.ink
                    )
                    Text(
                        text = "Security, alert scanning & vault preferences",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        color = palette.ink3
                    )
                }
            }
            if (prefs.isVaultLockEnabled) {
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPanicLock()
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = palette.accentSoft,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("settings_header_lock_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = "Lock Vault Now",
                            tint = palette.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Lock",
                            fontFamily = InterFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 56.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 0. Obsidian Security Health Hero Card
            item {
                StaggeredFadeSlideIn(delayMillis = 0) {
                    SecurityHealthHeroCard(
                        report = securityReport,
                        onRunAction = { action ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (action) {
                                SecurityCheckAction.SETUP_PIN -> onOpenVaultPinSetup()
                                SecurityCheckAction.ENABLE_BIOMETRIC -> onEnableBiometric()
                                SecurityCheckAction.EXPORT_BACKUP -> onOpenVaultSecurity()
                                SecurityCheckAction.REVIEW_AUTO_APPROVE -> onToggleAutoApproveAlerts(false)
                                SecurityCheckAction.NONE -> Unit
                            }
                        }
                    )
                }
            }

            // 1. Security & Privacy
            item {
                StaggeredFadeSlideIn(delayMillis = 60) {
                SettingsSectionGroup(
                    title = "Security & Privacy",
                    trailingBadge = {
                        EditorialTag(
                            text = "Offline Only",
                            containerColor = palette.sageSoft,
                            contentColor = palette.sage
                        )
                    }
                ) {
                    SettingsActionRow(
                        icon = if (prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled) {
                            Icons.Outlined.Fingerprint
                        } else if (prefs.isVaultLockEnabled) {
                            Icons.Outlined.Lock
                        } else {
                            Icons.Outlined.LockOpen
                        },
                        iconTint = if (prefs.isVaultLockEnabled) palette.amber else palette.ink3,
                        iconBg = if (prefs.isVaultLockEnabled) palette.amberSoft else palette.paper3,
                        title = "App Vault Lock",
                        subtitle = when {
                            prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled -> "PIN & biometric active · auto-locks on background"
                            prefs.isVaultLockEnabled -> "4–6 digit PBKDF2 PIN · auto-locks on background"
                            else -> "Add a private PIN & fingerprint screen lock"
                        },
                        badgeText = if (prefs.isVaultLockEnabled) "Locked" else "Off",
                        badgeContainer = if (prefs.isVaultLockEnabled) palette.amberSoft else palette.paper3,
                        badgeContent = if (prefs.isVaultLockEnabled) palette.amber else palette.ink3,
                        onClick = onOpenVaultPinSetup,
                        testTag = "settings_vault_lock_row"
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        icon = if (prefs.privacyMaskEnabled) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        iconTint = palette.amber,
                        iconBg = palette.amberSoft,
                        title = "Hide Balances (Privacy Eye)",
                        subtitle = "Masks amounts across Overview, charts, and Ledger",
                        checked = prefs.privacyMaskEnabled,
                        checkedTrackColor = palette.amber,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePrivacy()
                        },
                        testTag = "settings_privacy_switch"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Lock,
                        iconTint = palette.accent,
                        iconBg = palette.accentSoft,
                        title = if (prefs.isVaultLockEnabled) "Lock Vault Now (Panic Lock)" else "Enable Instant Panic Lock",
                        subtitle = if (prefs.isVaultLockEnabled) {
                            "Immediately lock Coffer back to the Obsidian PIN screen"
                        } else {
                            "Set up a Vault PIN first to activate one-tap locking"
                        },
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (prefs.isVaultLockEnabled) onPanicLock() else onOpenVaultPinSetup()
                        },
                        testTag = "settings_panic_lock_row"
                    )
                    SettingsRowDivider()
                    val lastBackupText = if (prefs.lastBackupExportedAtMillis > 0L) {
                        "Last backup: ${SecurityHealthEvaluator.formatRelativeTime(prefs.lastBackupExportedAtMillis)}"
                    } else {
                        "No .coffer backup exported yet"
                    }
                    SettingsActionRow(
                        icon = Icons.Outlined.Shield,
                        iconTint = palette.sage,
                        iconBg = palette.sageSoft,
                        title = "Encrypted .coffer Backup & Restore",
                        subtitle = "$lastBackupText · AES-256-GCM passphrase sealed",
                        onClick = onOpenVaultSecurity,
                        testTag = "settings_encrypted_backup_row"
                    )
                }
                }
            }

            // 2. Smart Alert & SMS Scanning
            item {
                val scannerStatusLabel = when {
                    !listenerAccessGranted -> "Access Needed"
                    prefs.autoCaptureEnabled -> "Listening"
                    else -> "Paused"
                }
                val scannerStatusColor = when {
                    !listenerAccessGranted -> palette.accent
                    prefs.autoCaptureEnabled -> palette.sage
                    else -> palette.amber
                }
                val scannerStatusBg = when {
                    !listenerAccessGranted -> palette.accentSoft
                    prefs.autoCaptureEnabled -> palette.sageSoft
                    else -> palette.amberSoft
                }

                SettingsSectionGroup(
                    title = "Smart Alert & SMS Scanning",
                    trailingBadge = {
                        EditorialTag(scannerStatusLabel, scannerStatusBg, scannerStatusColor)
                    }
                ) {
                    // Live Telemetry + Play-safe Methods Strip
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    !listenerAccessGranted -> Icons.Outlined.NotificationsOff
                                    prefs.autoCaptureEnabled -> Icons.Outlined.NotificationsActive
                                    else -> Icons.Outlined.PauseCircleOutline
                                },
                                contentDescription = null,
                                tint = scannerStatusColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        !listenerAccessGranted -> "Grant Notification Access for auto-scan"
                                        prefs.autoCaptureEnabled -> "On-device payment scanner active"
                                        else -> "Auto-capture paused by you"
                                    },
                                    fontFamily = InterFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.ink
                                )
                                Text(
                                    text = "Play-safe · Zero READ_SMS · OTPs & promos ignored automatically",
                                    fontFamily = InterFamily,
                                    fontSize = 11.5.sp,
                                    color = palette.ink3
                                )
                            }
                        }

                        // Diagnostics mini-strip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.paper3,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "LAST CAPTURED",
                                        fontFamily = InterFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.1.sp,
                                        color = palette.ink4
                                    )
                                    val lastText = if (prefs.lastAlertCapturedAtMillis > 0L) {
                                        val src = prefs.lastAlertSourceLabel ?: "Alert"
                                        "$src · ${SecurityHealthEvaluator.formatRelativeTime(prefs.lastAlertCapturedAtMillis)}"
                                    } else {
                                        "No alerts captured yet"
                                    }
                                    Text(
                                        text = lastText,
                                        fontFamily = InterFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.ink
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "TOTAL",
                                        fontFamily = InterFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.1.sp,
                                        color = palette.ink4
                                    )
                                    Text(
                                        text = "${prefs.totalAlertsCapturedCount}",
                                        fontFamily = InstrumentSerifFamily,
                                        fontSize = 20.sp,
                                        color = palette.ink
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LedgerPrimaryButton(
                                text = if (listenerAccessGranted) "Access Settings" else "Enable Access",
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("settings_notification_access_button")
                            )
                            LedgerSecondaryButton(
                                text = "Self-Test",
                                icon = Icons.Outlined.PlayArrow,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val sample = "INR 450.00 debited from A/c XX1234 to Swiggy via UPI Ref 991122"
                                    val result = BankAlertParser.parseWithDiagnostics(
                                        rawInput = sample,
                                        sourceApp = "Self-Test",
                                        rules = uiState.merchantRules,
                                        ignoredKeywords = prefs.ignoredAlertKeywords
                                    )
                                    testRan = true
                                    when (result) {
                                        is AlertParseResult.Parsed -> {
                                            val alert = result.alert
                                            val cat = LedgerCategory.byId(alert.suggestedCategoryId).label
                                            val walletMatch = LedgerRepository.resolveAccountIdByLast4(
                                                alert.accountLast4,
                                                uiState.accounts
                                            )?.let { id -> uiState.accounts.firstOrNull { it.id == id }?.name }
                                            testPassed = true
                                            testSummary = "Pipeline verified — ${MoneyFormat.formatCents(alert.amountCents, prefs.currency)} ${alert.type.name.lowercase()} parsed"
                                            testDetails = buildString {
                                                append("Merchant: ${alert.merchant} · Category: $cat · Channel: ${alert.channel ?: "Bank"}")
                                                if (walletMatch != null) append(" · Matched wallet: $walletMatch")
                                                append("\nNo entry was added to your ledger.")
                                            }
                                        }
                                        is AlertParseResult.Skipped -> {
                                            testPassed = false
                                            testSummary = "Sample alert was filtered out"
                                            testDetails = result.reason
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("settings_run_selftest_button")
                            )
                        }

                        SelfTestResultCard(
                            visible = testRan,
                            passed = testPassed,
                            summaryLine = testSummary,
                            detailsLine = testDetails
                        )

                        // Share-from-Messages & Battery Reliability quick tip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.paper,
                            border = BorderStroke(1.dp, palette.line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, tint = palette.amber, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Tip: Long-press any bank SMS in Messages → Share → Coffer to import instantly.",
                                    fontFamily = InterFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                    color = palette.ink2,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsRowDivider()
                    SettingsSwitchRow(
                        icon = if (prefs.autoCaptureEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.PauseCircleOutline,
                        iconTint = palette.sage,
                        iconBg = palette.sageSoft,
                        title = "Auto-Capture Payment Alerts",
                        subtitle = "Pause anytime without revoking Android permission",
                        checked = prefs.autoCaptureEnabled,
                        checkedTrackColor = palette.sage,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAutoCapture(it)
                        },
                        testTag = "settings_autocapture_switch"
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.AutoAwesome,
                        iconTint = palette.amber,
                        iconBg = palette.amberSoft,
                        title = "Auto-Approve Unique Alerts",
                        subtitle = if (prefs.autoApproveAlertsEnabled) {
                            "On — non-duplicates post directly as Auto entries"
                        } else {
                            "Off — all alerts wait safely in Review Inbox (recommended)"
                        },
                        checked = prefs.autoApproveAlertsEnabled,
                        enabled = prefs.autoCaptureEnabled,
                        checkedTrackColor = palette.amber,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAutoApproveAlerts(it)
                        },
                        testTag = "settings_autoapprove_switch"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.ContentPaste,
                        iconTint = palette.ink,
                        iconBg = palette.paper3,
                        title = "Smart Paste Bulk Alerts",
                        subtitle = "Paste one or multiple bank/UPI SMS messages at once",
                        onClick = onOpenSmartPaste,
                        testTag = "settings_smart_paste_row"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.AutoAwesome,
                        iconTint = palette.plum,
                        iconBg = palette.plumSoft,
                        title = "Merchant Auto-Rules",
                        subtitle = "Automatically assign categories when alerts arrive",
                        badgeText = "${uiState.merchantRules.size}",
                        onClick = onOpenMerchantRules,
                        testTag = "settings_merchant_rules_row"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.FilterAlt,
                        iconTint = palette.accent,
                        iconBg = palette.accentSoft,
                        title = "Spam & Promo Ignore Filters",
                        subtitle = "Block loan offers, cashbacks, or marketing words",
                        badgeText = "${prefs.ignoredAlertKeywords.size}",
                        onClick = onOpenSpamFilters,
                        testTag = "settings_spam_filters_row"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.BatteryChargingFull,
                        iconTint = palette.ink2,
                        iconBg = palette.paper3,
                        title = "Keep Background Scanning Reliable",
                        subtitle = "Set Coffer battery usage to Unrestricted if alerts stop arriving",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        },
                        testTag = "settings_battery_row"
                    )
                }
            }

            // 3. Appearance & Currency
            item {
                SettingsSectionGroup(title = "Appearance & Currency") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ThemePickerCard(
                                label = "Warm Ivory",
                                icon = Icons.Outlined.LightMode,
                                selected = prefs.themeMode == ThemeMode.LIGHT,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTheme(ThemeMode.LIGHT)
                                },
                                modifier = Modifier.weight(1f).testTag("theme_light_button")
                            )
                            ThemePickerCard(
                                label = "Obsidian Dark",
                                icon = Icons.Outlined.DarkMode,
                                selected = prefs.themeMode == ThemeMode.DARK,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTheme(ThemeMode.DARK)
                                },
                                modifier = Modifier.weight(1f).testTag("theme_dark_button")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "DISPLAY CURRENCY (${prefs.currency.label})",
                                fontFamily = InterFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp,
                                color = palette.ink3
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CurrencyOption.entries.forEach { option ->
                                    val selected = option == prefs.currency
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectCurrency(option)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) palette.ink else palette.paper3,
                                        border = BorderStroke(1.dp, if (selected) palette.ink else palette.line),
                                        modifier = Modifier.testTag("currency_${option.code.lowercase()}")
                                    ) {
                                        Text(
                                            text = "${option.symbol} ${option.code}",
                                            fontFamily = InterFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) palette.paper else palette.ink2,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        TypographyPreviewCard()
                    }
                }
            }

            // 4. Data & Guides
            item {
                SettingsSectionGroup(title = "Data & Guides") {
                    SettingsActionRow(
                        icon = Icons.Outlined.MenuBook,
                        iconTint = palette.amber,
                        iconBg = palette.amberSoft,
                        title = "How Coffer Works (1-Page Guide)",
                        subtitle = "Offline alert flow, comparison table & live parser tester",
                        onClick = onOpenGuide,
                        testTag = "open_guide_button"
                    )
                    SettingsRowDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Download,
                        iconTint = palette.sage,
                        iconBg = palette.sageSoft,
                        title = stringResource(R.string.action_export_csv),
                        subtitle = "Save a readable spreadsheet of all ledger entries",
                        badgeText = "${uiState.allTransactions.size}",
                        onClick = onExportCsv,
                        testTag = "export_csv_button"
                    )
                }
            }

            // Footer summary
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.paper3,
                    border = BorderStroke(1.dp, palette.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = palette.sage,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Coffer Local Vault · $totalVaultRecords records stored on device",
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.ink2
                            )
                            Text(
                                text = stringResource(R.string.utilities_private_note),
                                fontFamily = InterFamily,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = palette.ink4
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        TopFadeScrim(height = 16.dp, modifier = Modifier.align(Alignment.TopCenter))
        BottomFadeScrim(height = 42.dp, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun ThemePickerCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) palette.ink else palette.paper3,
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
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) palette.paper else palette.ink2
            )
        }
    }
}
