package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.IouDirection
import com.example.data.IouEntity
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private enum class SplitTab(val label: String) {
    OPEN("Open"),
    OWED_TO_ME("Owed to me"),
    I_OWE("I owe"),
    SETTLED("Settled")
}

@Composable
fun SplitsScreen(
    uiState: LedgerUiState,
    onAddIou: () -> Unit,
    onEditIou: (IouEntity) -> Unit,
    onSettleIou: (IouEntity) -> Unit,
    onReopenIou: (IouEntity) -> Unit,
    onDeleteIou: (IouEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val currency = uiState.preferences.currency
    val summary = uiState.iouSummary
    var tab by remember { mutableStateOf(SplitTab.OPEN) }

    val filtered = remember(uiState.ious, tab) {
        when (tab) {
            SplitTab.OPEN -> uiState.ious.filter { !it.isSettled }
            SplitTab.OWED_TO_ME -> uiState.ious.filter { !it.isSettled && it.direction == IouDirection.OWED_TO_ME }
            SplitTab.I_OWE -> uiState.ious.filter { !it.isSettled && it.direction == IouDirection.I_OWE }
            SplitTab.SETTLED -> uiState.ious.filter { it.isSettled }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialEyebrow("Splits & IOUs · ${summary.openCount} open")
                if (uiState.ious.isNotEmpty()) {
                    LedgerPrimaryButton(
                        text = "Add Split",
                        onClick = onAddIou,
                        icon = Icons.Outlined.Add,
                        modifier = Modifier.testTag("splits_add_button")
                    )
                }
            }
        }

        if (uiState.ious.isEmpty()) {
            item {
                EditorialEmptyState(
                    icon = Icons.Outlined.Group,
                    title = stringResource(R.string.empty_splits_title),
                    body = stringResource(R.string.empty_splits_body),
                    actionLabel = "Add Split / IOU",
                    onAction = onAddIou,
                    actionTestTag = "splits_empty_add_button"
                )
            }
        } else {
            item {
                LedgerPanel(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "NET POSITION",
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.3.sp,
                        color = palette.ink3
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = MoneyFormat.formatSignedCents(summary.netCents, currency),
                        style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                        color = when {
                            summary.netCents > 0L -> palette.sage
                            summary.netCents < 0L -> palette.accent
                            else -> palette.ink
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Owed to you", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                            Text(
                                text = MoneyFormat.formatCents(summary.owedToMeCents, currency),
                                fontFamily = InstrumentSerifFamily,
                                fontSize = 21.sp,
                                color = palette.sage
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("You owe", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                            Text(
                                text = MoneyFormat.formatCents(summary.iOweCents, currency),
                                fontFamily = InstrumentSerifFamily,
                                fontSize = 21.sp,
                                color = palette.accent
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SplitTab.entries.forEach { option ->
                        val active = option == tab
                        Surface(
                            onClick = { tab = option },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) palette.ink else palette.paper2,
                            border = BorderStroke(1.dp, if (active) palette.ink else palette.line)
                        ) {
                            Text(
                                text = option.label,
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) palette.paper else palette.ink2,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    LedgerPanel(contentPadding = PaddingValues(20.dp)) {
                        Text(
                            text = "No entries in ${tab.label.lowercase()}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink4
                        )
                    }
                }
            } else {
                items(items = filtered, key = { it.id }) { iou ->
                    IouCard(
                        iou = iou,
                        currency = currency,
                        onSettle = { onSettleIou(iou) },
                        onReopen = { onReopenIou(iou) },
                        onEdit = { onEditIou(iou) },
                        onDelete = { onDeleteIou(iou) }
                    )
                }
            }
        }
    }
}

@Composable
private fun IouCard(
    iou: IouEntity,
    currency: CurrencyOption,
    onSettle: () -> Unit,
    onReopen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val owedToMe = iou.direction == IouDirection.OWED_TO_ME

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (iou.isSettled) palette.paper2 else palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = iou.personName,
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 22.sp,
                        color = if (iou.isSettled) palette.ink3 else palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = iou.description + (iou.splitCount?.let { " · Split $it ways" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink4,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = MoneyFormat.formatCents(iou.amountCents, currency),
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 22.sp,
                        color = when {
                            iou.isSettled -> palette.ink3
                            owedToMe -> palette.sage
                            else -> palette.accent
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
                    )
                    EditorialTag(
                        text = when {
                            iou.isSettled -> "Settled"
                            owedToMe -> "Owed to me"
                            else -> "I owe"
                        },
                        containerColor = when {
                            iou.isSettled -> palette.paper3
                            owedToMe -> palette.sageSoft
                            else -> palette.accentSoft
                        },
                        contentColor = when {
                            iou.isSettled -> palette.ink3
                            owedToMe -> palette.sage
                            else -> palette.accent
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.line)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (iou.isSettled && iou.settledEpochDay != null) {
                        "Settled ${LedgerDate.formatDateCompact(iou.settledEpochDay)}"
                    } else {
                        "Added ${LedgerDate.formatDateCompact(iou.createdEpochDay)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!iou.isSettled) {
                        Surface(
                            onClick = onSettle,
                            shape = RoundedCornerShape(6.dp),
                            color = palette.ink,
                            modifier = Modifier.testTag("iou_settle_${iou.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircleOutline, contentDescription = null, tint = palette.paper, modifier = Modifier.size(14.dp))
                                Text(
                                    text = stringResource(R.string.action_settle),
                                    fontFamily = InterFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.paper
                                )
                            }
                        }
                    } else {
                        IconButton(onClick = onReopen) {
                            Icon(Icons.Outlined.Replay, contentDescription = "Reopen split", tint = palette.ink3, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = palette.ink3, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
