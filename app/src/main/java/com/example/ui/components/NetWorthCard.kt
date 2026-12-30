package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.data.NetWorthItemEntity
import com.example.data.NetWorthKind
import com.example.ui.state.NetWorthSummaryState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun NetWorthCard(
    summary: NetWorthSummaryState,
    items: List<NetWorthItemEntity>,
    currency: CurrencyOption,
    onAddItem: () -> Unit,
    onEditItem: (NetWorthItemEntity) -> Unit,
    onDeleteItem: (NetWorthItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val assets = items.filter { it.kind == NetWorthKind.ASSET }
    val liabilities = items.filter { it.kind == NetWorthKind.LIABILITY }

    LedgerPanel(
        modifier = modifier.fillMaxWidth(),
        headerTitle = "Net Worth",
        headerIndex = "NW",
        headerTrailing = {
            Surface(
                onClick = onAddItem,
                shape = RoundedCornerShape(6.dp),
                color = palette.paper2,
                border = BorderStroke(1.dp, palette.line2),
                modifier = Modifier.testTag("net_worth_add_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = palette.ink, modifier = Modifier.size(15.dp))
                    Text("Add Item", fontFamily = InterFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.ink)
                }
            }
        },
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ASSETS MINUS LIABILITIES",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp,
                    color = palette.ink4
                )
                Text(
                    text = MoneyFormat.formatSignedCents(summary.netWorthCents, currency),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        lineHeight = 40.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (summary.netWorthCents < 0L) palette.accent else palette.ink
                )
            }

            // Proportional visual bar
            val totalPool = (summary.totalAssetsCents + summary.totalLiabilitiesCents).coerceAtLeast(1L)
            val assetFraction = (summary.totalAssetsCents.toFloat() / totalPool.toFloat()).coerceIn(0f, 1f)
            if (summary.totalAssetsCents > 0L || summary.totalLiabilitiesCents > 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.paper2)
                ) {
                    if (assetFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(assetFraction.coerceAtLeast(0.02f))
                                .height(8.dp)
                                .background(palette.sage)
                        )
                    }
                    if (assetFraction < 1f) {
                        Box(
                            modifier = Modifier
                                .weight((1f - assetFraction).coerceAtLeast(0.02f))
                                .height(8.dp)
                                .background(palette.accent)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.sageSoft,
                    border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.SouthWest, contentDescription = null, tint = palette.sage, modifier = Modifier.size(13.dp))
                            Text("ASSETS", fontFamily = InterFamily, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = palette.sage)
                        }
                        Text(
                            text = MoneyFormat.formatCents(summary.totalAssetsCents, currency, includeDecimalsWhenWhole = false),
                            fontFamily = InstrumentSerifFamily,
                            fontSize = 20.sp,
                            color = palette.ink,
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Wallets ${MoneyFormat.formatCents(summary.walletAssetsCents, currency, includeDecimalsWhenWhole = false)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink3,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.accentSoft,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.NorthEast, contentDescription = null, tint = palette.accent, modifier = Modifier.size(13.dp))
                            Text("LIABILITIES", fontFamily = InterFamily, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = palette.accent)
                        }
                        Text(
                            text = MoneyFormat.formatCents(summary.totalLiabilitiesCents, currency, includeDecimalsWhenWhole = false),
                            fontFamily = InstrumentSerifFamily,
                            fontSize = 20.sp,
                            color = palette.ink,
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Cards ${MoneyFormat.formatCents(summary.walletLiabilitiesCents, currency, includeDecimalsWhenWhole = false)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink3,
                            maxLines = 1
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.paper2,
                    border = BorderStroke(1.dp, palette.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = palette.ink3, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Track FDs, mutual funds, gold, property, loans, or EMIs alongside your wallet balances.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink3
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    val ordered = assets + liabilities
                    ordered.forEachIndexed { idx, item ->
                        NetWorthItemRow(
                            item = item,
                            currency = currency,
                            onEdit = { onEditItem(item) },
                            onDelete = { onDeleteItem(item) }
                        )
                        if (idx < ordered.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = palette.line)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetWorthItemRow(
    item: NetWorthItemEntity,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val isAsset = item.kind == NetWorthKind.ASSET
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                EditorialTag(
                    text = item.categoryLabel,
                    containerColor = if (isAsset) palette.sageSoft else palette.accentSoft,
                    contentColor = if (isAsset) palette.sage else palette.accent
                )
            }
            if (item.notes.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (isAsset) {
                MoneyFormat.formatCents(item.valueCents, currency, includeDecimalsWhenWhole = false)
            } else {
                "-${MoneyFormat.formatCents(item.valueCents, currency, includeDecimalsWhenWhole = false)}"
            },
            fontFamily = InstrumentSerifFamily,
            fontSize = 17.sp,
            color = if (isAsset) palette.sage else palette.accent,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
        )
        IconButton(onClick = onEdit, modifier = Modifier.testTag("nw_edit_${item.id}")) {
            Icon(Icons.Outlined.Edit, contentDescription = "Edit ${item.name}", tint = palette.ink3, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("nw_delete_${item.id}")) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${item.name}", tint = palette.accent, modifier = Modifier.size(17.dp))
        }
    }
}
