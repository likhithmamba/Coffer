package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.ui.components.CategoryGlyphCircle
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.state.AccountBalanceState
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun WalletsScreen(
    uiState: LedgerUiState,
    onAddAccount: () -> Unit,
    onEditAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onOpenTransfer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val currency = uiState.preferences.currency
    val balances = uiState.accountBalances
    val totalLiquid = balances.sumOf { it.balanceCents }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialEyebrow("Wallets & Accounts · ${balances.size}")
            }
        }

        if (balances.isNotEmpty()) {
            item {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "COMBINED WALLET BALANCE",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp,
                            color = palette.ink4
                        )
                        Text(
                            text = MoneyFormat.formatSignedCents(totalLiquid, currency),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 36.sp,
                                lineHeight = 40.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (totalLiquid < 0L) palette.accent else palette.ink
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LedgerPrimaryButton(
                                text = "Add Wallet",
                                icon = Icons.Outlined.Add,
                                onClick = onAddAccount,
                                modifier = Modifier.weight(1f).testTag("wallets_add_button")
                            )
                            LedgerSecondaryButton(
                                text = "Transfer",
                                icon = Icons.Outlined.SwapHoriz,
                                onClick = onOpenTransfer,
                                modifier = Modifier.weight(1f).testTag("wallets_transfer_button")
                            )
                        }
                    }
                }
            }
        }

        if (balances.isEmpty()) {
            item {
                EditorialEmptyState(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "Organize your wallets",
                    body = "Add bank accounts, cash, credit cards, or UPI wallets to track live balances and record neutral transfers between them.",
                    actionLabel = "Add Wallet",
                    onAction = onAddAccount,
                    actionTestTag = "wallets_empty_add_button"
                )
            }
        } else {
            items(items = balances, key = { it.account.id }) { state ->
                WalletCard(
                    state = state,
                    currency = currency,
                    onEdit = { onEditAccount(state.account) },
                    onDelete = { onDeleteAccount(state.account) }
                )
            }
        }
    }
}

@Composable
private fun WalletCard(
    state: AccountBalanceState,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val account = state.account
    val icon = accountIcon(account.type)
    val accent = palette.toneColor(account.accentTone)
    val accentSoft = palette.toneSoftColor(account.accentTone)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryGlyphCircle(
                icon = icon,
                containerColor = accentSoft,
                iconTint = accent,
                sizeDp = 42
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = account.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    EditorialTag(
                        text = account.type.label,
                        containerColor = accentSoft,
                        contentColor = accent
                    )
                }
                val meta = buildString {
                    if (!account.last4.isNullOrBlank()) append("••${account.last4} · ")
                    append("${state.txCount} ${if (state.txCount == 1) "entry" else "entries"}")
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4,
                    maxLines = 1
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MoneyFormat.formatCents(state.balanceCents, currency),
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 20.sp,
                    color = if (state.balanceCents < 0L) palette.accent else palette.ink,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    maxLines = 1
                )
                if (account.type == AccountType.CREDIT_CARD && state.balanceCents < 0L) {
                    Text(
                        text = "Due",
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
            }
            IconButton(onClick = onEdit, modifier = Modifier.testTag("wallet_edit_${account.id}")) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${account.name}", tint = palette.ink3, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("wallet_delete_${account.id}")) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${account.name}", tint = palette.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun accountIcon(type: AccountType): ImageVector = when (type) {
    AccountType.BANK -> Icons.Outlined.AccountBalance
    AccountType.CASH -> Icons.Outlined.Payments
    AccountType.UPI_WALLET -> Icons.Outlined.AccountBalanceWallet
    AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
    AccountType.SAVINGS -> Icons.Outlined.Savings
}
