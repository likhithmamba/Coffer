package com.example.ui.sheets

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.alerts.CofferNotificationListenerService
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultSecuritySheet(
    totalRecordCount: Int,
    autoCaptureEnabled: Boolean,
    autoApproveAlertsEnabled: Boolean,
    ignoredKeywordsCount: Int,
    isVaultLockEnabled: Boolean,
    vaultBiometricEnabled: Boolean,
    onOpenVaultPinSetup: () -> Unit,
    onToggleAutoCapture: (Boolean) -> Unit,
    onToggleAutoApproveAlerts: (Boolean) -> Unit,
    onOpenSpamFilters: () -> Unit,
    onRequestExportVault: (String) -> Unit,
    onRequestRestoreVault: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LedgerTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listenerEnabled = remember {
        CofferNotificationListenerService.isNotificationAccessEnabled(context)
    }

    var exportPassphrase by remember { mutableStateOf("") }
    var confirmPassphrase by remember { mutableStateOf("") }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vault Security",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 27.sp,
                    color = palette.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close), tint = palette.ink3)
                }
            }

            // App Vault Lock (PIN & Biometric)
            Surface(
                onClick = onOpenVaultPinSetup,
                shape = RoundedCornerShape(12.dp),
                color = if (isVaultLockEnabled) palette.amberSoft else palette.paper2,
                border = BorderStroke(
                    1.dp,
                    if (isVaultLockEnabled) palette.amber.copy(alpha = 0.45f) else palette.line
                ),
                modifier = Modifier.fillMaxWidth().testTag("vault_pin_lock_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isVaultLockEnabled && vaultBiometricEnabled -> Icons.Outlined.Fingerprint
                            isVaultLockEnabled -> Icons.Outlined.Lock
                            else -> Icons.Outlined.LockOpen
                        },
                        contentDescription = null,
                        tint = if (isVaultLockEnabled) palette.amber else palette.ink3,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "App Vault Lock",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink
                            )
                            EditorialTag(
                                text = if (isVaultLockEnabled) "Locked" else "Off",
                                containerColor = if (isVaultLockEnabled) palette.paper else palette.paper3,
                                contentColor = if (isVaultLockEnabled) palette.amber else palette.ink3
                            )
                        }
                        Text(
                            text = when {
                                isVaultLockEnabled && vaultBiometricEnabled -> "PIN & Biometric unlock · auto-locks on background"
                                isVaultLockEnabled -> "4–6 digit PIN · auto-locks on background"
                                else -> "Protect Coffer with a local PIN & fingerprint"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink3
                        )
                    }
                    Text(
                        text = if (isVaultLockEnabled) "Manage" else "Set up",
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isVaultLockEnabled) palette.amber else palette.ink
                    )
                }
            }

            // Offline isolation checklist
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.paper2,
                border = BorderStroke(1.dp, palette.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "OFFLINE ISOLATION AUDIT",
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.3.sp,
                        color = palette.ink3
                    )
                    AuditRow(
                        icon = Icons.Outlined.CloudOff,
                        title = "Internet permission removed",
                        subtitle = "No network access, servers, or trackers",
                        active = true
                    )
                    AuditRow(
                        icon = Icons.Outlined.Lock,
                        title = "Cloud auto-backup disabled",
                        subtitle = "Local data excluded from cloud & device transfers",
                        active = true
                    )
                    AuditRow(
                        icon = when {
                            !listenerEnabled -> Icons.Outlined.NotificationsOff
                            autoCaptureEnabled -> Icons.Outlined.NotificationsActive
                            else -> Icons.Outlined.PauseCircleOutline
                        },
                        title = when {
                            !listenerEnabled -> "Payment listener off"
                            autoCaptureEnabled -> "Payment listener listening"
                            else -> "Payment listener paused"
                        },
                        subtitle = "Opt-in only · no SMS permission requested",
                        active = listenerEnabled && autoCaptureEnabled
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pause / resume auto-capture", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            Text("Toggle capture without revoking Android access", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                        }
                        Switch(
                            checked = autoCaptureEnabled,
                            onCheckedChange = onToggleAutoCapture,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.paper,
                                checkedTrackColor = palette.sage
                            ),
                            modifier = Modifier.testTag("vault_autocapture_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-approve unique alerts",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (autoCaptureEnabled) palette.ink else palette.ink3
                            )
                            Text(
                                text = if (autoApproveAlertsEnabled) "On — posts non-duplicates directly as Auto" else "Off — all alerts wait in Review Inbox",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink4
                            )
                        }
                        Switch(
                            checked = autoApproveAlertsEnabled,
                            enabled = autoCaptureEnabled,
                            onCheckedChange = onToggleAutoApproveAlerts,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.paper,
                                checkedTrackColor = palette.amber
                            ),
                            modifier = Modifier.testTag("vault_autoapprove_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LedgerSecondaryButton(
                            text = if (listenerEnabled) "Android Access" else "Enable Access",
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
                            text = "Spam ($ignoredKeywordsCount)",
                            icon = Icons.Outlined.FilterAlt,
                            onClick = onOpenSpamFilters,
                            modifier = Modifier.weight(1f).testTag("vault_open_spam_filters")
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.line)

            Text(
                text = "ENCRYPTED OFFLINE BACKUP (.COFFER)",
                fontFamily = InterFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
                color = palette.ink3
            )
            Text(
                text = "Protected with AES-256-GCM and a key derived from your passphrase (120,000 PBKDF2 rounds). Losing your passphrase prevents recovery. Receipt image files stay separate on-device.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink3
            )

            OutlinedTextField(
                value = exportPassphrase,
                onValueChange = { exportPassphrase = it; error = null },
                label = { Text("Backup passphrase (min 8 characters)") },
                leadingIcon = { Icon(Icons.Outlined.Key, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(18.dp)) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("vault_export_passphrase")
            )

            OutlinedTextField(
                value = confirmPassphrase,
                onValueChange = { confirmPassphrase = it; error = null },
                label = { Text("Confirm passphrase") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("vault_export_confirm")
            )

            if (error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent, fontWeight = FontWeight.Medium)
            }

            LedgerPrimaryButton(
                text = "Export Encrypted Vault ($totalRecordCount)",
                icon = Icons.Outlined.Save,
                onClick = {
                    when {
                        exportPassphrase.length < 8 -> error = "Use at least 8 characters."
                        exportPassphrase != confirmPassphrase -> error = "Passphrases do not match."
                        else -> onRequestExportVault(exportPassphrase)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("vault_export_button")
            )

            LedgerSecondaryButton(
                text = "Restore From Encrypted .coffer File",
                icon = Icons.Outlined.Restore,
                onClick = onRequestRestoreVault,
                modifier = Modifier.fillMaxWidth().testTag("vault_restore_button")
            )

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun AuditRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    active: Boolean
) {
    val palette = LedgerTheme.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) palette.sage else palette.ink4,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.ink4)
        }
        if (active) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Enabled",
                tint = palette.sage,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun VaultRestorePassphraseDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    var passphrase by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.paper,
        title = {
            Text(
                text = "Decrypt Vault Backup",
                fontFamily = InstrumentSerifFamily,
                fontSize = 24.sp,
                color = palette.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the passphrase used when creating this .coffer backup. Current ledger records will be replaced only after decryption and validation succeed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink3
                )
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = { passphrase = it; error = null },
                    label = { Text("Passphrase") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vault_restore_passphrase_input")
                )
                if (error != null) {
                    Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = palette.accent)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (passphrase.isBlank()) {
                        error = "Enter your passphrase."
                    } else {
                        onConfirm(passphrase)
                    }
                },
                modifier = Modifier.testTag("vault_restore_confirm_button")
            ) {
                Text("Decrypt & Restore", color = palette.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.ink3)
            }
        }
    )
}
