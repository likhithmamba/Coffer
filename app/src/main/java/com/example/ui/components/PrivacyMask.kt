package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat

val LocalPrivacyMask = compositionLocalOf { false }

const val PRIVACY_MASK_TEXT = "••••••"

@Composable
fun displayAmount(
    cents: Long,
    currency: CurrencyOption,
    signed: Boolean = false,
    includeDecimalsWhenWhole: Boolean = true,
    compact: Boolean = false
): String {
    if (LocalPrivacyMask.current) return "${currency.symbol} $PRIVACY_MASK_TEXT"
    return when {
        compact -> MoneyFormat.formatCompactCents(cents, currency)
        signed -> MoneyFormat.formatSignedCents(cents, currency)
        else -> MoneyFormat.formatCents(cents, currency, includeDecimalsWhenWhole = includeDecimalsWhenWhole)
    }
}
