package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.ledgerPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ledger_preferences"
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val currency: CurrencyOption = CurrencyOption.INR,
    val autoCaptureEnabled: Boolean = true,
    val autoApproveAlertsEnabled: Boolean = false,
    val ignoredAlertKeywords: Set<String> = emptySet(),
    val hasDismissedGuideCard: Boolean = false,
    val privacyMaskEnabled: Boolean = false,
    val vaultPinHash: String? = null,
    val vaultPinSalt: String? = null,
    val vaultBiometricEnabled: Boolean = false,
    val lastAlertCapturedAtMillis: Long = 0L,
    val lastAlertSourceLabel: String? = null,
    val totalAlertsCapturedCount: Int = 0,
    val lastBackupExportedAtMillis: Long = 0L
) {
    val isVaultLockEnabled: Boolean
        get() = !vaultPinHash.isNullOrBlank() && !vaultPinSalt.isNullOrBlank()
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val AUTO_CAPTURE_ENABLED = booleanPreferencesKey("auto_capture_enabled")
        val AUTO_APPROVE_ALERTS_ENABLED = booleanPreferencesKey("auto_approve_alerts_enabled")
        val IGNORED_ALERT_KEYWORDS = stringSetPreferencesKey("ignored_alert_keywords")
        val HAS_DISMISSED_GUIDE_CARD = booleanPreferencesKey("has_dismissed_guide_card")
        val PRIVACY_MASK_ENABLED = booleanPreferencesKey("privacy_mask_enabled")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val VAULT_PIN_SALT = stringPreferencesKey("vault_pin_salt")
        val VAULT_BIOMETRIC_ENABLED = booleanPreferencesKey("vault_biometric_enabled")
        val LAST_ALERT_CAPTURED_AT = longPreferencesKey("last_alert_captured_at")
        val LAST_ALERT_SOURCE_LABEL = stringPreferencesKey("last_alert_source_label")
        val TOTAL_ALERTS_CAPTURED = intPreferencesKey("total_alerts_captured")
        val LAST_BACKUP_EXPORTED_AT = longPreferencesKey("last_backup_exported_at")
    }

    val preferences: Flow<UserPreferences> = context.ledgerPrefsDataStore.data.map { prefs ->
        val theme = if (prefs[Keys.THEME_MODE] == ThemeMode.DARK.name) {
            ThemeMode.DARK
        } else {
            ThemeMode.LIGHT
        }
        val currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE])
        val autoCapture = prefs[Keys.AUTO_CAPTURE_ENABLED] ?: true
        val autoApprove = prefs[Keys.AUTO_APPROVE_ALERTS_ENABLED] ?: false
        val ignored = prefs[Keys.IGNORED_ALERT_KEYWORDS].orEmpty()
            .map { it.trim().lowercase(Locale.US) }
            .filter { it.length >= 2 }
            .toSet()
        val dismissedGuide = prefs[Keys.HAS_DISMISSED_GUIDE_CARD] ?: false
        val privacyMask = prefs[Keys.PRIVACY_MASK_ENABLED] ?: false
        val pinHash = prefs[Keys.VAULT_PIN_HASH]
        val pinSalt = prefs[Keys.VAULT_PIN_SALT]
        val bioEnabled = prefs[Keys.VAULT_BIOMETRIC_ENABLED] ?: false
        val lastAlertAt = prefs[Keys.LAST_ALERT_CAPTURED_AT] ?: 0L
        val lastAlertSource = prefs[Keys.LAST_ALERT_SOURCE_LABEL]
        val totalAlerts = prefs[Keys.TOTAL_ALERTS_CAPTURED] ?: 0
        val lastBackupAt = prefs[Keys.LAST_BACKUP_EXPORTED_AT] ?: 0L
        UserPreferences(
            themeMode = theme,
            currency = currency,
            autoCaptureEnabled = autoCapture,
            autoApproveAlertsEnabled = autoApprove,
            ignoredAlertKeywords = ignored,
            hasDismissedGuideCard = dismissedGuide,
            privacyMaskEnabled = privacyMask,
            vaultPinHash = pinHash,
            vaultPinSalt = pinSalt,
            vaultBiometricEnabled = bioEnabled,
            lastAlertCapturedAtMillis = lastAlertAt,
            lastAlertSourceLabel = lastAlertSource,
            totalAlertsCapturedCount = totalAlerts,
            lastBackupExportedAtMillis = lastBackupAt
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currency.code
        }
    }

    suspend fun setAutoCaptureEnabled(enabled: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.AUTO_CAPTURE_ENABLED] = enabled
        }
    }

    suspend fun setAutoApproveAlertsEnabled(enabled: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.AUTO_APPROVE_ALERTS_ENABLED] = enabled
        }
    }

    suspend fun addIgnoredKeyword(rawKeyword: String): Boolean {
        val normalized = rawKeyword.trim().lowercase(Locale.US).take(MAX_KEYWORD_LENGTH)
        if (normalized.length < 2) return false
        var added = false
        context.ledgerPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.IGNORED_ALERT_KEYWORDS].orEmpty().toMutableSet()
            if (current.size < MAX_KEYWORDS && !current.contains(normalized)) {
                current.add(normalized)
                prefs[Keys.IGNORED_ALERT_KEYWORDS] = current
                added = true
            }
        }
        return added
    }

    suspend fun removeIgnoredKeyword(keyword: String) {
        val normalized = keyword.trim().lowercase(Locale.US)
        context.ledgerPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.IGNORED_ALERT_KEYWORDS].orEmpty().toMutableSet()
            if (current.remove(normalized)) {
                prefs[Keys.IGNORED_ALERT_KEYWORDS] = current
            }
        }
    }

    suspend fun setGuideCardDismissed(dismissed: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.HAS_DISMISSED_GUIDE_CARD] = dismissed
        }
    }

    suspend fun setPrivacyMaskEnabled(enabled: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.PRIVACY_MASK_ENABLED] = enabled
        }
    }

    suspend fun saveVaultPin(hashHex: String, saltHex: String, biometricEnabled: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.VAULT_PIN_HASH] = hashHex
            prefs[Keys.VAULT_PIN_SALT] = saltHex
            prefs[Keys.VAULT_BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun setVaultBiometricEnabled(enabled: Boolean) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.VAULT_BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun clearVaultPin() {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs.remove(Keys.VAULT_PIN_HASH)
            prefs.remove(Keys.VAULT_PIN_SALT)
            prefs[Keys.VAULT_BIOMETRIC_ENABLED] = false
        }
    }

    suspend fun recordAlertCaptured(
        sourceLabel: String,
        incrementBy: Int = 1,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        if (incrementBy <= 0) return
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.LAST_ALERT_CAPTURED_AT] = timestampMillis
            prefs[Keys.LAST_ALERT_SOURCE_LABEL] = sourceLabel.trim().take(32).ifBlank { "Payment Alert" }
            val current = prefs[Keys.TOTAL_ALERTS_CAPTURED] ?: 0
            prefs[Keys.TOTAL_ALERTS_CAPTURED] = (current + incrementBy).coerceAtLeast(0)
        }
    }

    suspend fun recordBackupExported(timestampMillis: Long = System.currentTimeMillis()) {
        context.ledgerPrefsDataStore.edit { prefs ->
            prefs[Keys.LAST_BACKUP_EXPORTED_AT] = timestampMillis
        }
    }

    companion object {
        const val MAX_KEYWORDS = 100
        const val MAX_KEYWORD_LENGTH = 40
    }
}
