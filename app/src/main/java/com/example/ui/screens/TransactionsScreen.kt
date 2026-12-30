package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.EntrySource
import com.example.data.LedgerCategory
import com.example.data.MoneyFormat
import com.example.data.PendingAlertEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.CategoryGlyphCircle
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.ReceiptViewerDialog
import com.example.ui.components.displayAmount
import com.example.ui.state.LedgerUiState
import com.example.ui.state.TransactionFilter
import com.example.ui.state.TransactionSourceFilter
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import java.io.File

enum class LedgerSubTab(val label: String) {
    ENTRIES("All Entries"),
    INBOX("Review Inbox")
}

@Composable
fun TransactionsScreen(
    uiState: LedgerUiState,
    activeTab: LedgerSubTab,
    onSelectTab: (LedgerSubTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionFilter) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onSourceFilterChange: (TransactionSourceFilter) -> Unit,
    onClearFilters: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onToggleAutoCapture: (Boolean) -> Unit,
    onToggleAutoApproveAlerts: (Boolean) -> Unit,
    onOpenSpamFilters: () -> Unit,
    onOpenSmartPaste: () -> Unit,
    onApproveAlert: (PendingAlertEntity, String, Long?, Boolean) -> Unit,
    onIgnoreAlert: (PendingAlertEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val pendingCount = uiState.pendingAlerts.size

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.paper2)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LedgerSubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val label = if (tab == LedgerSubTab.INBOX && pendingCount > 0) {
                    "${tab.label} ($pendingCount)"
                } else {
                    tab.label
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) palette.paper else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTab(tab)
                        }
                        .padding(vertical = 12.dp)
                        .testTag("ledger_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) palette.ink else palette.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ledger_subtab_switch",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                LedgerSubTab.ENTRIES -> EntriesListContent(
                    uiState = uiState,
                    onSearchChange = onSearchChange,
                    onTypeFilterChange = onTypeFilterChange,
                    onCategoryFilterChange = onCategoryFilterChange,
                    onSourceFilterChange = onSourceFilterChange,
                    onClearFilters = onClearFilters,
                    onAddTransaction = onAddTransaction,
                    onEditTransaction = onEditTransaction,
                    onDeleteTransaction = onDeleteTransaction
                )
                LedgerSubTab.INBOX -> ReviewInboxContent(
                    alerts = uiState.pendingAlerts,
                    accounts = uiState.accounts,
                    currency = uiState.preferences.currency,
                    autoCaptureEnabled = uiState.preferences.autoCaptureEnabled,
                    autoApproveAlertsEnabled = uiState.preferences.autoApproveAlertsEnabled,
                    ignoredKeywordsCount = uiState.preferences.ignoredAlertKeywords.size,
                    onToggleAutoCapture = onToggleAutoCapture,
                    onToggleAutoApproveAlerts = onToggleAutoApproveAlerts,
                    onOpenSpamFilters = onOpenSpamFilters,
                    onOpenSmartPaste = onOpenSmartPaste,
                    onApproveAlert = onApproveAlert,
                    onIgnoreAlert = onIgnoreAlert
                )
            }
        }
    }
}

@Composable
private fun EntriesListContent(
    uiState: LedgerUiState,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionFilter) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onSourceFilterChange: (TransactionSourceFilter) -> Unit,
    onClearFilters: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit
) {
    val palette = LedgerTheme.palette
    val currency = uiState.preferences.currency
    var categoryMenuOpen by remember { mutableStateOf(false) }
    var viewingReceipt by remember { mutableStateOf<TransactionEntity?>(null) }

    val accountNames = remember(uiState.accounts) {
        uiState.accounts.associate { it.id to it.name }
    }

    val availableCategories = remember(uiState.filter.typeFilter) {
        when (uiState.filter.typeFilter) {
            TransactionFilter.ALL -> LedgerCategory.entries
            TransactionFilter.INCOME -> LedgerCategory.incomeCategories
            TransactionFilter.EXPENSE -> LedgerCategory.expenseCategories
        }
    }
    val selectedCategory = uiState.filter.categoryId?.let { LedgerCategory.byId(it) }
    val hasActiveFilter = uiState.filter.query.isNotBlank() ||
        uiState.filter.typeFilter != TransactionFilter.ALL ||
        uiState.filter.categoryId != null ||
        uiState.filter.sourceFilter != TransactionSourceFilter.ALL

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialEyebrow("Entries · ${uiState.allTransactions.size}")
                    if (hasActiveFilter) {
                        TextButton(onClick = onClearFilters) {
                            Text(
                                text = "Reset filters",
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = palette.accent
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.filter.query,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            "Search description, category, or notes…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink4
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (uiState.filter.query.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = palette.ink3, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.ink,
                        unfocusedBorderColor = palette.line2,
                        focusedContainerColor = palette.paper,
                        unfocusedContainerColor = palette.paper,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("tx_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransactionFilter.entries.forEach { filter ->
                        val active = uiState.filter.typeFilter == filter
                        Surface(
                            onClick = { onTypeFilterChange(filter) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) palette.ink else palette.paper2,
                            border = BorderStroke(1.dp, if (active) palette.ink else palette.line),
                            modifier = Modifier.testTag("tx_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.label,
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) palette.paper else palette.ink2,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { categoryMenuOpen = true },
                            shape = RoundedCornerShape(6.dp),
                            color = if (selectedCategory != null) palette.accentSoft else palette.paper,
                            border = BorderStroke(1.dp, if (selectedCategory != null) palette.accent else palette.line2),
                            modifier = Modifier.testTag("tx_category_filter_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.FilterList,
                                    contentDescription = null,
                                    tint = if (selectedCategory != null) palette.accent else palette.ink3,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = selectedCategory?.label ?: "Category",
                                    fontFamily = InterFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selectedCategory != null) palette.accent else palette.ink2
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = categoryMenuOpen,
                            onDismissRequest = { categoryMenuOpen = false },
                            containerColor = palette.paper
                        ) {
                            DropdownMenuItem(
                                text = { Text("All categories", color = palette.ink) },
                                onClick = {
                                    onCategoryFilterChange(null)
                                    categoryMenuOpen = false
                                }
                            )
                            availableCategories.forEach { cat ->
                                DropdownMenuItem(
                                    leadingIcon = { Icon(cat.icon, contentDescription = null, tint = palette.ink3, modifier = Modifier.size(18.dp)) },
                                    text = { Text(cat.label, color = palette.ink) },
                                    onClick = {
                                        onCategoryFilterChange(cat.id)
                                        categoryMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Entry source filter chips (Manual / Alert / Auto / Transfer)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransactionSourceFilter.entries.forEach { sourceFilter ->
                        val active = uiState.filter.sourceFilter == sourceFilter
                        val count = uiState.sourceCounts[sourceFilter] ?: 0
                        val activeBg = when (sourceFilter) {
                            TransactionSourceFilter.ALERT -> palette.sageSoft
                            TransactionSourceFilter.AUTO -> palette.amberSoft
                            else -> palette.ink
                        }
                        val activeFg = when (sourceFilter) {
                            TransactionSourceFilter.ALERT -> palette.sage
                            TransactionSourceFilter.AUTO -> palette.amber
                            else -> palette.paper
                        }
                        val activeBorder = when (sourceFilter) {
                            TransactionSourceFilter.ALERT -> palette.sage.copy(alpha = 0.45f)
                            TransactionSourceFilter.AUTO -> palette.amber.copy(alpha = 0.5f)
                            else -> palette.ink
                        }
                        Surface(
                            onClick = { onSourceFilterChange(sourceFilter) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) activeBg else palette.paper,
                            border = BorderStroke(1.dp, if (active) activeBorder else palette.line),
                            modifier = Modifier.testTag("tx_source_filter_${sourceFilter.name.lowercase()}")
                        ) {
                            Text(
                                text = "${sourceFilter.label} ($count)",
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (active) activeFg else palette.ink3,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (uiState.allTransactions.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    EditorialEmptyState(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = stringResource(R.string.empty_ledger_title),
                        body = stringResource(R.string.empty_ledger_body),
                        actionLabel = stringResource(R.string.action_add_entry),
                        onAction = onAddTransaction,
                        showIllustration = true,
                        actionTestTag = "ledger_empty_add_button"
                    )
                }
            }
        } else if (uiState.groupedTransactions.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    EditorialEmptyState(
                        icon = Icons.Outlined.Search,
                        title = "No matching entries",
                        body = "Try loosening your search terms or clearing the active type and category filters.",
                        actionLabel = "Clear filters",
                        onAction = onClearFilters,
                        actionTestTag = "ledger_clear_filters_button"
                    )
                }
            }
        } else {
            uiState.groupedTransactions.forEach { group ->
                item(key = "header_${group.epochDay}") {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.paper2)
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.label.uppercase(),
                                fontFamily = InterFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.3.sp,
                                color = palette.ink3
                            )
                            Text(
                                text = displayAmount(group.dayNetCents, currency, signed = true),
                                fontFamily = InstrumentSerifFamily,
                                fontSize = 15.sp,
                                color = when {
                                    group.dayNetCents > 0L -> palette.sage
                                    group.dayNetCents < 0L -> palette.ink2
                                    else -> palette.ink3
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                    }
                }
                items(
                    items = group.transactions,
                    key = { it.id }
                ) { tx ->
                    TransactionRowItem(
                        tx = tx,
                        currency = currency,
                        accountName = tx.accountId?.let { accountNames[it] },
                        onOpenReceipt = { viewingReceipt = tx },
                        onEdit = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx) }
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.line)
                }
            }
        }
    }

    viewingReceipt?.let { tx ->
        val path = tx.receiptPath
        if (!path.isNullOrBlank()) {
            ReceiptViewerDialog(
                receiptPath = path,
                title = tx.description,
                onDismiss = { viewingReceipt = null }
            )
        }
    }
}

@Composable
private fun TransactionRowItem(
    tx: TransactionEntity,
    currency: CurrencyOption,
    accountName: String?,
    onOpenReceipt: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val category = LedgerCategory.byId(tx.categoryId)
    val isIncome = tx.type == TransactionType.INCOME
    val isTransfer = tx.transferGroupId != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.glassFill)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!tx.receiptPath.isNullOrBlank()) {
            AsyncImage(
                model = File(tx.receiptPath),
                contentDescription = stringResource(R.string.cd_receipt_thumbnail),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenReceipt)
            )
        } else {
            CategoryGlyphCircle(
                icon = if (isTransfer) Icons.Outlined.SwapHoriz else category.icon,
                containerColor = when {
                    isTransfer -> palette.paper2
                    isIncome -> palette.sageSoft
                    else -> palette.accentSoft
                },
                iconTint = when {
                    isTransfer -> palette.ink2
                    isIncome -> palette.sage
                    else -> palette.accent
                },
                sizeDp = 40
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tx.description,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isTransfer || tx.entrySource == EntrySource.TRANSFER) {
                    EditorialTag("Transfer", palette.paper2, palette.ink3)
                } else if (tx.entrySource == EntrySource.ALERT_AUTO) {
                    EditorialTag("Auto", palette.amberSoft, palette.amber)
                } else if (tx.entrySource == EntrySource.ALERT_REVIEWED) {
                    EditorialTag("Alert", palette.sageSoft, palette.sage)
                }
                if (!isTransfer && tx.isRecurring) {
                    EditorialTag("Recurring", palette.plumSoft, palette.plum)
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!tx.receiptPath.isNullOrBlank()) {
                    Icon(
                        Icons.Outlined.Image,
                        contentDescription = null,
                        tint = palette.sage,
                        modifier = Modifier.size(12.dp)
                    )
                }
                val subtitleParts = buildList {
                    if (!isTransfer) add(category.label)
                    if (!accountName.isNullOrBlank()) add(accountName)
                    if (tx.notes.isNotBlank()) add(tx.notes)
                }
                Text(
                    text = subtitleParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (isIncome) {
                "+${displayAmount(tx.amountCents, currency)}"
            } else {
                "-${displayAmount(tx.amountCents, currency)}"
            },
            fontFamily = InstrumentSerifFamily,
            fontSize = 18.sp,
            color = when {
                isTransfer -> palette.ink3
                isIncome -> palette.sage
                else -> palette.ink
            },
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
        )
        IconButton(onClick = onEdit, modifier = Modifier.testTag("tx_edit_${tx.id}")) {
            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = palette.ink3, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("tx_delete_${tx.id}")) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = palette.accent, modifier = Modifier.size(18.dp))
        }
    }
}
