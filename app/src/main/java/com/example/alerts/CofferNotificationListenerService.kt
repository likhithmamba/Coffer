package com.example.alerts

import android.app.Notification
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.LedgerDatabase
import com.example.data.LedgerRepository
import com.example.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Play-safe, opt-in NotificationListenerService that detects bank, card, and UPI payment alerts
 * completely offline on device without requesting READ_SMS or INTERNET permissions.
 */
class CofferNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val posted = sbn ?: return
        val pkg = posted.packageName ?: return
        if (pkg == packageName) return

        val extras = posted.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty().trim()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        val content = if (bigText.length >= body.length) bigText else body
        if (content.length < 8) return

        val combined = listOf(title, content)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .take(2000)

        // Filter aggressively so unrelated app notifications never hit the database
        val isKnownPaymentApp = KNOWN_PAYMENT_PACKAGES.any { pkg.startsWith(it) }
        if (!isKnownPaymentApp && !looksLikeFinancialNotification(combined)) return

        val friendlySource = resolveSourceLabel(pkg, title)

        scope.launch {
            runCatching {
                val prefsRepo = PreferencesRepository(applicationContext)
                val prefs = prefsRepo.preferences.first()
                if (!prefs.autoCaptureEnabled) return@runCatching

                val db = LedgerDatabase.getInstance(applicationContext)
                val repo = LedgerRepository(db)
                repo.ensureDefaultRulesSeeded()
                val rules = repo.merchantRules.first()
                val parsed = BankAlertParser.parseSingle(
                    rawInput = combined,
                    sourceApp = friendlySource,
                    rules = rules,
                    ignoredKeywords = prefs.ignoredAlertKeywords
                ) ?: return@runCatching
                repo.processIncomingAlert(
                    parsed = parsed,
                    allowAutoApprove = prefs.autoApproveAlertsEnabled,
                    rules = rules
                )
                prefsRepo.recordAlertCaptured(sourceLabel = friendlySource, incrementBy = 1)
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun resolveSourceLabel(pkg: String, title: String): String {
        return when {
            pkg.contains("paisa") -> "Google Pay"
            pkg.contains("phonepe") -> "PhonePe"
            pkg.contains("paytm") -> "Paytm"
            pkg.contains("amazon") -> "Amazon Pay"
            pkg.contains("cred") -> "CRED"
            pkg.contains("bhim") -> "BHIM"
            pkg.contains("hdfc") -> "HDFC"
            pkg.contains("icici") -> "ICICI"
            pkg.contains("sbi") -> "SBI"
            pkg.contains("axis") -> "Axis"
            pkg.contains("kotak") -> "Kotak"
            pkg.contains("idfc") -> "IDFC"
            pkg.contains("indusind") -> "IndusInd"
            pkg.contains("jupiter") -> "Jupiter"
            pkg.contains("slice") -> "Slice"
            pkg.contains("messaging") || pkg.contains("mms") || pkg.contains("sms") -> "Messages"
            else -> title.take(24).ifBlank { "Payment Alert" }
        }
    }

    companion object {
        private val KNOWN_PAYMENT_PACKAGES = listOf(
            "com.google.android.apps.nbu.paisa",
            "com.phonepe.app",
            "net.one97.paytm",
            "in.org.npci.upiapp",
            "com.dreamplug.androidapp",
            "in.amazon.mShop.android.shopping",
            "com.snapwork.hdfc",
            "com.csam.icici.bank.imobile",
            "com.sbi.lotusintouch",
            "com.axis.mobile",
            "com.msf.kbank.mobile",
            "com.idfcfirstbank",
            "com.fss.indus",
            "money.jupiter",
            "indwin.c3.shareapp",
            "com.whatsapp",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging"
        )

        private val FINANCIAL_SIGNALS = listOf(
            "₹", "rs.", "rs ", "inr", "$", "€", "£", "aed", "sgd", "usd", "eur", "gbp",
            "debited", "credited", "spent", "paid", "received", "refund", "cashback",
            "transaction", "txn", "withdrawn", "deducted", "purchase", "charged",
            "deposited", "salary", "neft", "imps", "rtgs", "upi", "atm"
        )

        fun looksLikeFinancialNotification(text: String): Boolean {
            if (text.length < 8) return false
            val lower = text.lowercase()
            return FINANCIAL_SIGNALS.any { lower.contains(it) }
        }

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            return enabled.contains(context.packageName)
        }
    }
}
