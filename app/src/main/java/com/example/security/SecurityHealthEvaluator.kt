package com.example.security

import com.example.data.UserPreferences

enum class SecurityCheckAction {
    NONE,
    SETUP_PIN,
    ENABLE_BIOMETRIC,
    EXPORT_BACKUP,
    REVIEW_AUTO_APPROVE
}

data class SecurityCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean,
    val actionLabel: String? = null,
    val action: SecurityCheckAction = SecurityCheckAction.NONE
)

data class SecurityHealthReport(
    val passedCount: Int,
    val totalCount: Int,
    val scoreFraction: Float,
    val gradeLabel: String,
    val checks: List<SecurityCheckItem>
)

/**
 * Pure 5-point evaluator for Coffer's Security Health Checklist in Settings.
 */
object SecurityHealthEvaluator {
    private const val BACKUP_FRESH_DAYS = 30L
    private const val MILLIS_PER_DAY = 86_400_000L

    fun evaluate(
        prefs: UserPreferences,
        biometricAvailableOnDevice: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): SecurityHealthReport {
        val backupAgeDays = if (prefs.lastBackupExportedAtMillis > 0L && nowMillis >= prefs.lastBackupExportedAtMillis) {
            (nowMillis - prefs.lastBackupExportedAtMillis) / MILLIS_PER_DAY
        } else null
        val backupFresh = backupAgeDays != null && backupAgeDays <= BACKUP_FRESH_DAYS

        val checks = listOf(
            SecurityCheckItem(
                id = "isolation",
                title = "Air-gapped offline posture",
                detail = "No INTERNET, no cloud backup, and no READ_SMS permissions.",
                passed = true
            ),
            SecurityCheckItem(
                id = "vault_pin",
                title = "App Vault Lock (PIN)",
                detail = if (prefs.isVaultLockEnabled) {
                    "PBKDF2 PIN enabled · auto-locks when app moves to background."
                } else {
                    "Add a 4–6 digit PIN to lock Coffer behind an Obsidian vault screen."
                },
                passed = prefs.isVaultLockEnabled,
                actionLabel = if (prefs.isVaultLockEnabled) null else "Set up",
                action = if (prefs.isVaultLockEnabled) SecurityCheckAction.NONE else SecurityCheckAction.SETUP_PIN
            ),
            SecurityCheckItem(
                id = "biometric",
                title = "Biometric fast unlock",
                detail = when {
                    !biometricAvailableOnDevice -> "Not supported on this device — PIN lock keeps you covered."
                    prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled -> "Fingerprint / face unlock active with PIN fallback."
                    !prefs.isVaultLockEnabled -> "Set up Vault PIN first, then enable biometric unlock."
                    else -> "Turn on biometric unlock for instant one-touch entry."
                },
                passed = !biometricAvailableOnDevice || (prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled),
                actionLabel = when {
                    !biometricAvailableOnDevice -> null
                    prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled -> null
                    !prefs.isVaultLockEnabled -> "Set up"
                    else -> "Enable"
                },
                action = when {
                    !biometricAvailableOnDevice -> SecurityCheckAction.NONE
                    prefs.isVaultLockEnabled && prefs.vaultBiometricEnabled -> SecurityCheckAction.NONE
                    !prefs.isVaultLockEnabled -> SecurityCheckAction.SETUP_PIN
                    else -> SecurityCheckAction.ENABLE_BIOMETRIC
                }
            ),
            SecurityCheckItem(
                id = "backup",
                title = "Encrypted .coffer backup",
                detail = when {
                    backupFresh && backupAgeDays == 0L -> "Backed up today with AES-256-GCM encryption."
                    backupFresh -> "Last encrypted backup was $backupAgeDays day(s) ago."
                    backupAgeDays != null -> "Last backup was $backupAgeDays days ago — refresh recommended."
                    else -> "Create an encrypted offline backup you control."
                },
                passed = backupFresh,
                actionLabel = if (backupFresh) null else "Back up",
                action = if (backupFresh) SecurityCheckAction.NONE else SecurityCheckAction.EXPORT_BACKUP
            ),
            SecurityCheckItem(
                id = "safe_review",
                title = "Manual alert review guard",
                detail = if (!prefs.autoApproveAlertsEnabled) {
                    "Every alert waits in Review Inbox until you approve it."
                } else {
                    "Auto-approve is on — non-duplicate alerts post straight to Ledger."
                },
                passed = !prefs.autoApproveAlertsEnabled,
                actionLabel = if (!prefs.autoApproveAlertsEnabled) null else "Turn off",
                action = if (!prefs.autoApproveAlertsEnabled) SecurityCheckAction.NONE else SecurityCheckAction.REVIEW_AUTO_APPROVE
            )
        )

        val passed = checks.count { it.passed }
        val total = checks.size
        val grade = when {
            passed == total -> "Vault Fortress"
            passed >= 4 -> "Well Protected"
            passed >= 3 -> "Good Baseline"
            else -> "Needs Attention"
        }

        return SecurityHealthReport(
            passedCount = passed,
            totalCount = total,
            scoreFraction = passed.toFloat() / total.toFloat(),
            gradeLabel = grade,
            checks = checks
        )
    }

    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L || timestampMillis > nowMillis) return "Never"
        val deltaSec = (nowMillis - timestampMillis) / 1000L
        return when {
            deltaSec < 60L -> "Just now"
            deltaSec < 3600L -> "${deltaSec / 60L}m ago"
            deltaSec < 86_400L -> "${deltaSec / 3600L}h ago"
            deltaSec < 172_800L -> "Yesterday"
            else -> "${deltaSec / 86_400L}d ago"
        }
    }
}
