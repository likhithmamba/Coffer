package com.example.ui.state

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AccountEntity
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.EntrySource
import com.example.data.IouEntity
import com.example.data.LedgerDate
import com.example.data.LedgerRepository
import com.example.data.MerchantRuleEntity
import com.example.data.NetWorthItemEntity
import com.example.data.PendingAlertEntity
import com.example.data.PreferencesRepository
import com.example.data.ReceiptStore
import com.example.data.RecurringFrequency
import com.example.data.RecurringItemEntity
import com.example.data.SavingsGoalEntity
import com.example.data.ThemeMode
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LedgerDestination(val label: String) {
    OVERVIEW("Overview"),
    LEDGER("Ledger"),
    PLAN("Plan"),
    SCHEDULE("Schedule"),
    SPLITS("Splits")
}

sealed interface LedgerSnackbarEvent {
    data class Message(val text: String) : LedgerSnackbarEvent
    data class DeletedTransaction(val entity: TransactionEntity) : LedgerSnackbarEvent
}

data class FilterState(
    val query: String = "",
    val typeFilter: TransactionFilter = TransactionFilter.ALL,
    val categoryId: String? = null,
    val sourceFilter: TransactionSourceFilter = TransactionSourceFilter.ALL
)

data class LedgerUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val selectedMonthKey: String = LedgerDate.currentMonthKey(),
    val filter: FilterState = FilterState(),
    val summary: DashboardSummary = LedgerCalculations.computeDashboardSummary(
        emptyList(), emptyList(), emptyList(), emptyList(), LedgerDate.currentMonthKey()
    ),
    val safeToSpend: SafeToSpendState = InsightsEngine.computeSafeToSpend(
        emptyList(), emptyList(), emptyList(), LedgerDate.currentMonthKey()
    ),
    val heatmap: NoSpendHeatmapState = InsightsEngine.computeNoSpendHeatmap(
        emptyList(), LedgerDate.currentMonthKey()
    ),
    val subscriptionRadar: SubscriptionRadarState = SubscriptionRadarState(emptyList(), 0L, 0L),
    val forecast: SpendingForecastState = InsightsEngine.computeForecastAndHabits(
        emptyList(), LedgerDate.currentMonthKey()
    ),
    val iouSummary: IouSummaryState = IouSummaryState(0L, 0L, 0L, 0, 0),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val groupedTransactions: List<DateTransactionGroup> = emptyList(),
    val sourceCounts: Map<TransactionSourceFilter, Int> = emptyMap(),
    val budgetProgress: List<BudgetProgress> = emptyList(),
    val goals: List<SavingsGoalEntity> = emptyList(),
    val recurringItems: List<RecurringItemEntity> = emptyList(),
    val ious: List<IouEntity> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val accountBalances: List<AccountBalanceState> = emptyList(),
    val merchantRules: List<MerchantRuleEntity> = emptyList(),
    val pendingAlerts: List<PendingAlertEntity> = emptyList(),
    val netWorthItems: List<NetWorthItemEntity> = emptyList(),
    val netWorthSummary: NetWorthSummaryState = NetWorthSummaryState(0L, 0L, 0L, 0L, 0L, 0L, 0L),
    val cashRunway: CashRunwayState = CashRunwayState(false, 0L, 0L, null, 0L, 0f, emptyList()),
    val recentMerchants: List<RecentMerchantChip> = emptyList(),
    val netWorthTrend: List<NetWorthTrendPoint> = emptyList(),
    val monthlyStory: MonthlyStoryState = MonthlyStoryState(
        monthKey = LedgerDate.currentMonthKey(),
        monthLabel = LedgerDate.formatMonthHeader(LedgerDate.currentMonthKey()),
        hasData = false, 0L, 0L, 0L, 0, 0, null, 0L, 0, null, 0L, 0, 0, null, 0L, 0L, null,
        headlineVerdict = "", takeawayLine = ""
    )
)

class LedgerViewModel(
    private val repository: LedgerRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val selectedMonthKey = MutableStateFlow(LedgerDate.currentMonthKey())
    private val filterState = MutableStateFlow(FilterState())

    private val _events = MutableSharedFlow<LedgerSnackbarEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LedgerSnackbarEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            runCatching { repository.ensureDefaultRulesSeeded() }
        }
    }

    private val coreDataFlow = combine(
        repository.transactions,
        repository.budgets,
        repository.goals,
        repository.recurringItems,
        repository.ious
    ) { txs, budgets, goals, recurring, ious ->
        CoreDataBundle(txs, budgets, goals, recurring, ious)
    }

    private val fortressDataFlow = combine(
        repository.accounts,
        repository.merchantRules,
        repository.pendingAlerts,
        repository.netWorthItems
    ) { accounts, rules, alerts, netWorth ->
        FortressDataBundle(accounts, rules, alerts, netWorth)
    }

    val uiState: StateFlow<LedgerUiState> = combine(
        coreDataFlow,
        fortressDataFlow,
        preferencesRepository.preferences,
        selectedMonthKey,
        filterState
    ) { core, fortress, prefs, monthKey, filter ->
        val summary = LedgerCalculations.computeDashboardSummary(
            transactions = core.txs,
            budgets = core.budgets,
            goals = core.goals,
            recurringItems = core.recurring,
            selectedMonthKey = monthKey
        )
        val safeToSpend = InsightsEngine.computeSafeToSpend(
            transactions = core.txs,
            budgets = core.budgets,
            recurringItems = core.recurring,
            selectedMonthKey = monthKey
        )
        val heatmap = InsightsEngine.computeNoSpendHeatmap(
            transactions = core.txs,
            monthKey = monthKey
        )
        val radar = InsightsEngine.computeSubscriptionRadar(core.recurring)
        val forecast = InsightsEngine.computeForecastAndHabits(
            transactions = core.txs,
            selectedMonthKey = monthKey
        )
        val iouSummary = InsightsEngine.computeIouSummary(core.ious)
        val accountBalances = InsightsEngine.computeAccountBalances(fortress.accounts, core.txs)
        val netWorthSummary = InsightsEngine.computeNetWorthSummary(accountBalances, fortress.netWorth)
        val cashRunway = FlagshipInsights.computeCashRunwayAndBills(core.txs, accountBalances, core.recurring)
        val recentMerchants = FlagshipInsights.computeRecentMerchants(core.txs)
        val netWorthTrend = FlagshipInsights.computeNetWorthTrend(core.txs, netWorthSummary.netWorthCents, monthKey)
        val monthlyStory = FlagshipInsights.computeMonthlyStory(
            transactions = core.txs,
            budgets = core.budgets,
            recurringItems = core.recurring,
            netWorthSummary = netWorthSummary,
            runway = cashRunway,
            monthKey = monthKey
        )
        val grouped = LedgerCalculations.filterAndGroupTransactions(
            transactions = core.txs,
            query = filter.query,
            typeFilter = filter.typeFilter,
            categoryIdFilter = filter.categoryId,
            sourceFilter = filter.sourceFilter
        )
        val sourceCounts = mapOf(
            TransactionSourceFilter.ALL to core.txs.size,
            TransactionSourceFilter.MANUAL to core.txs.count { it.entrySource == EntrySource.MANUAL },
            TransactionSourceFilter.ALERT to core.txs.count { it.entrySource == EntrySource.ALERT_REVIEWED },
            TransactionSourceFilter.AUTO to core.txs.count { it.entrySource == EntrySource.ALERT_AUTO },
            TransactionSourceFilter.TRANSFER to core.txs.count { it.entrySource == EntrySource.TRANSFER }
        )
        val budgetProgress = LedgerCalculations.computeBudgetProgress(
            budgets = core.budgets,
            transactions = core.txs,
            monthKey = monthKey
        )
        LedgerUiState(
            isLoading = false,
            preferences = prefs,
            selectedMonthKey = monthKey,
            filter = filter,
            summary = summary,
            safeToSpend = safeToSpend,
            heatmap = heatmap,
            subscriptionRadar = radar,
            forecast = forecast,
            iouSummary = iouSummary,
            allTransactions = core.txs,
            groupedTransactions = grouped,
            sourceCounts = sourceCounts,
            budgetProgress = budgetProgress,
            goals = core.goals,
            recurringItems = core.recurring,
            ious = core.ious,
            accounts = fortress.accounts,
            accountBalances = accountBalances,
            merchantRules = fortress.rules,
            pendingAlerts = fortress.alerts,
            netWorthItems = fortress.netWorth,
            netWorthSummary = netWorthSummary,
            cashRunway = cashRunway,
            recentMerchants = recentMerchants,
            netWorthTrend = netWorthTrend,
            monthlyStory = monthlyStory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LedgerUiState()
    )

    fun shiftMonth(delta: Int) {
        selectedMonthKey.value = LedgerDate.shiftMonthKey(selectedMonthKey.value, delta)
    }

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(query = query)
    }

    fun updateTypeFilter(filter: TransactionFilter) {
        filterState.value = filterState.value.copy(typeFilter = filter, categoryId = null)
    }

    fun updateCategoryFilter(categoryId: String?) {
        filterState.value = filterState.value.copy(categoryId = categoryId)
    }

    fun updateSourceFilter(sourceFilter: TransactionSourceFilter) {
        filterState.value = filterState.value.copy(sourceFilter = sourceFilter)
    }

    fun clearFilters() {
        filterState.value = FilterState()
    }

    fun toggleTheme() {
        val current = uiState.value.preferences.themeMode
        val next = if (current == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            preferencesRepository.setThemeMode(next)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            preferencesRepository.setCurrency(currency)
        }
    }

    fun setAutoCaptureEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCaptureEnabled(enabled)
            _events.emit(
                LedgerSnackbarEvent.Message(
                    if (enabled) "Auto alert capture resumed" else "Auto alert capture paused"
                )
            )
        }
    }

    fun setAutoApproveAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoApproveAlertsEnabled(enabled)
            _events.emit(
                LedgerSnackbarEvent.Message(
                    if (enabled) {
                        "Auto-approve enabled for non-duplicate alerts"
                    } else {
                        "Auto-approve turned off — alerts will wait in Review Inbox"
                    }
                )
            )
        }
    }

    fun togglePrivacyMask() {
        val next = !uiState.value.preferences.privacyMaskEnabled
        viewModelScope.launch {
            preferencesRepository.setPrivacyMaskEnabled(next)
            _events.emit(
                LedgerSnackbarEvent.Message(
                    if (next) "Balances hidden for privacy" else "Balances visible"
                )
            )
        }
    }

    fun saveVaultPin(hashHex: String, saltHex: String, biometricEnabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.saveVaultPin(hashHex, saltHex, biometricEnabled)
            _events.emit(LedgerSnackbarEvent.Message("Vault Lock enabled"))
        }
    }

    fun setVaultBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setVaultBiometricEnabled(enabled)
        }
    }

    fun clearVaultPin() {
        viewModelScope.launch {
            preferencesRepository.clearVaultPin()
            _events.emit(LedgerSnackbarEvent.Message("Vault Lock disabled"))
        }
    }

    fun commitPaycheckSplit(
        totalAmountCents: Long,
        sourceTitle: String,
        accountId: Long?,
        goalAllocations: List<Pair<SavingsGoalEntity, Long>>
    ) {
        viewModelScope.launch {
            repository.commitPaycheckSplit(
                totalAmountCents = totalAmountCents,
                sourceTitle = sourceTitle,
                accountId = accountId,
                goalAllocations = goalAllocations
            )
            _events.emit(LedgerSnackbarEvent.Message("Paycheck recorded and split across goals"))
        }
    }

    fun addIgnoredKeyword(keyword: String) {
        viewModelScope.launch {
            val added = preferencesRepository.addIgnoredKeyword(keyword)
            val msg = if (added) "Added spam filter keyword" else "Keyword already listed or too short"
            _events.emit(LedgerSnackbarEvent.Message(msg))
        }
    }

    fun removeIgnoredKeyword(keyword: String) {
        viewModelScope.launch {
            preferencesRepository.removeIgnoredKeyword(keyword)
            _events.emit(LedgerSnackbarEvent.Message("Removed filter \"$keyword\""))
        }
    }

    fun dismissGuideCard() {
        viewModelScope.launch {
            preferencesRepository.setGuideCardDismissed(true)
        }
    }

    fun saveTransaction(
        entity: TransactionEntity,
        alsoCreateRecurringFrequency: RecurringFrequency? = null,
        removedReceiptPath: String? = null
    ) {
        viewModelScope.launch {
            try {
                var ruleId = entity.recurringRuleId
                if (alsoCreateRecurringFrequency != null && entity.id == 0L && ruleId == null) {
                    val nextDue = LedgerDate.advanceByFrequency(
                        entity.dateEpochDay,
                        alsoCreateRecurringFrequency
                    )
                    ruleId = repository.saveRecurringItem(
                        RecurringItemEntity(
                            title = entity.description,
                            type = entity.type,
                            amountCents = entity.amountCents,
                            categoryId = entity.categoryId,
                            frequency = alsoCreateRecurringFrequency,
                            nextDueEpochDay = nextDue,
                            isActive = true,
                            notes = entity.notes
                        )
                    )
                }
                repository.saveTransaction(
                    entity.copy(
                        isRecurring = entity.isRecurring || ruleId != null,
                        recurringRuleId = ruleId
                    )
                )
                if (removedReceiptPath != null && removedReceiptPath != entity.receiptPath) {
                    ReceiptStore.deleteReceiptIfExists(removedReceiptPath)
                }
                val msg = if (entity.id == 0L) {
                    if (entity.type == TransactionType.INCOME) "Income recorded" else "Expense recorded"
                } else {
                    "Entry updated"
                }
                _events.emit(LedgerSnackbarEvent.Message(msg))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save entry"))
            }
        }
    }

    fun deleteTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(entity)
                _events.emit(LedgerSnackbarEvent.DeletedTransaction(entity))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not delete entry"))
            }
        }
    }

    fun undoDeleteTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            try {
                repository.restoreTransaction(entity)
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not restore entry"))
            }
        }
    }

    fun saveBudget(entity: BudgetEntity) {
        viewModelScope.launch {
            try {
                val existing = uiState.value.budgetProgress
                    .firstOrNull { it.budget.categoryId == entity.categoryId && it.budget.monthKey == entity.monthKey }
                    ?.budget
                val toSave = if (entity.id == 0L && existing != null) {
                    entity.copy(id = existing.id)
                } else {
                    entity
                }
                repository.saveBudget(toSave)
                _events.emit(LedgerSnackbarEvent.Message("Budget saved"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save budget"))
            }
        }
    }

    fun deleteBudget(entity: BudgetEntity) {
        viewModelScope.launch {
            try {
                repository.deleteBudget(entity)
                _events.emit(LedgerSnackbarEvent.Message("Budget removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove budget"))
            }
        }
    }

    fun saveGoal(entity: SavingsGoalEntity) {
        viewModelScope.launch {
            try {
                repository.saveGoal(entity)
                _events.emit(LedgerSnackbarEvent.Message(if (entity.id == 0L) "Goal created" else "Goal updated"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save goal"))
            }
        }
    }

    fun deleteGoal(entity: SavingsGoalEntity) {
        viewModelScope.launch {
            try {
                repository.deleteGoal(entity)
                _events.emit(LedgerSnackbarEvent.Message("Goal removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove goal"))
            }
        }
    }

    fun contributeToGoal(goal: SavingsGoalEntity, amountCents: Long, alsoLogExpense: Boolean) {
        viewModelScope.launch {
            try {
                repository.contributeToGoal(goal, amountCents, alsoLogExpense)
                _events.emit(LedgerSnackbarEvent.Message("Added contribution to ${goal.name}"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not update goal"))
            }
        }
    }

    fun saveRecurringItem(entity: RecurringItemEntity) {
        viewModelScope.launch {
            try {
                repository.saveRecurringItem(entity)
                _events.emit(LedgerSnackbarEvent.Message("Recurring item saved"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save recurring item"))
            }
        }
    }

    fun toggleRecurringActive(entity: RecurringItemEntity) {
        viewModelScope.launch {
            try {
                repository.saveRecurringItem(entity.copy(isActive = !entity.isActive))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not update schedule"))
            }
        }
    }

    fun logRecurringNow(entity: RecurringItemEntity) {
        viewModelScope.launch {
            try {
                repository.logRecurringNow(entity, entity.nextDueEpochDay)
                _events.emit(LedgerSnackbarEvent.Message("Logged ${entity.title} to Ledger"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not log recurring item"))
            }
        }
    }

    fun deleteRecurringItem(entity: RecurringItemEntity) {
        viewModelScope.launch {
            try {
                repository.deleteRecurringItem(entity)
                _events.emit(LedgerSnackbarEvent.Message("Recurring item removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove item"))
            }
        }
    }

    fun saveIou(entity: IouEntity) {
        viewModelScope.launch {
            try {
                repository.saveIou(entity)
                _events.emit(LedgerSnackbarEvent.Message(if (entity.id == 0L) "Split recorded" else "Split updated"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save split"))
            }
        }
    }

    fun settleIou(entity: IouEntity, alsoLogTransaction: Boolean) {
        viewModelScope.launch {
            try {
                repository.settleIou(entity, alsoLogTransaction)
                _events.emit(LedgerSnackbarEvent.Message("Marked ${entity.personName} settled"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not settle split"))
            }
        }
    }

    fun reopenIou(entity: IouEntity) {
        viewModelScope.launch {
            try {
                repository.reopenIou(entity)
                _events.emit(LedgerSnackbarEvent.Message("Reopened split"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not reopen split"))
            }
        }
    }

    fun deleteIou(entity: IouEntity) {
        viewModelScope.launch {
            try {
                repository.deleteIou(entity)
                _events.emit(LedgerSnackbarEvent.Message("Split removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove split"))
            }
        }
    }

    // Accounts / Wallets & Transfers
    fun saveAccount(entity: AccountEntity) {
        viewModelScope.launch {
            try {
                repository.saveAccount(entity)
                _events.emit(LedgerSnackbarEvent.Message(if (entity.id == 0L) "Wallet added" else "Wallet updated"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save wallet"))
            }
        }
    }

    fun deleteAccount(entity: AccountEntity) {
        viewModelScope.launch {
            try {
                repository.deleteAccount(entity)
                _events.emit(LedgerSnackbarEvent.Message("Wallet removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove wallet"))
            }
        }
    }

    fun recordTransfer(
        fromAccount: AccountEntity,
        toAccount: AccountEntity,
        amountCents: Long,
        dateEpochDay: Long,
        notes: String
    ) {
        viewModelScope.launch {
            try {
                repository.recordTransfer(fromAccount, toAccount, amountCents, dateEpochDay, notes)
                _events.emit(LedgerSnackbarEvent.Message("Transferred to ${toAccount.name}"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not record transfer"))
            }
        }
    }

    // Merchant Auto-Rules
    fun saveMerchantRule(entity: MerchantRuleEntity) {
        viewModelScope.launch {
            try {
                repository.saveMerchantRule(entity)
                _events.emit(LedgerSnackbarEvent.Message("Rule saved"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save rule"))
            }
        }
    }

    fun toggleMerchantRule(entity: MerchantRuleEntity) {
        viewModelScope.launch {
            try {
                repository.saveMerchantRule(entity.copy(isEnabled = !entity.isEnabled))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not update rule"))
            }
        }
    }

    fun deleteMerchantRule(entity: MerchantRuleEntity) {
        viewModelScope.launch {
            try {
                repository.deleteMerchantRule(entity)
                _events.emit(LedgerSnackbarEvent.Message("Rule removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove rule"))
            }
        }
    }

    // Smart Alert Parsing & Review Inbox
    fun ingestAlertText(text: String, sourceApp: String = "Smart Paste") {
        viewModelScope.launch {
            try {
                val added = repository.ingestAlertText(
                    rawBlob = text,
                    sourceApp = sourceApp,
                    ignoredKeywords = uiState.value.preferences.ignoredAlertKeywords
                )
                if (added > 0) {
                    preferencesRepository.recordAlertCaptured(sourceLabel = sourceApp, incrementBy = added)
                }
                val message = when {
                    added == 0 -> "No payment alerts found (OTPs & filtered spam skipped)"
                    added == 1 -> "Added 1 alert to Review Inbox"
                    else -> "Added $added alerts to Review Inbox"
                }
                _events.emit(LedgerSnackbarEvent.Message(message))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not parse pasted alert"))
            }
        }
    }

    fun approveAlert(
        alert: PendingAlertEntity,
        categoryId: String,
        accountId: Long?,
        learnMerchantRule: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.approveAlert(alert, categoryId, accountId, learnMerchantRule)
                _events.emit(LedgerSnackbarEvent.Message("Approved ${alert.merchant} to Ledger"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not approve alert"))
            }
        }
    }

    fun ignoreAlert(alert: PendingAlertEntity) {
        viewModelScope.launch {
            try {
                repository.ignoreAlert(alert)
                _events.emit(LedgerSnackbarEvent.Message("Alert dismissed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not dismiss alert"))
            }
        }
    }

    fun deleteAlert(alert: PendingAlertEntity) {
        viewModelScope.launch {
            try {
                repository.deleteAlert(alert)
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not delete alert"))
            }
        }
    }

    // Net Worth Assets & Liabilities
    fun saveNetWorthItem(entity: NetWorthItemEntity) {
        viewModelScope.launch {
            try {
                repository.saveNetWorthItem(entity)
                _events.emit(LedgerSnackbarEvent.Message(if (entity.id == 0L) "Item added" else "Item updated"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not save item"))
            }
        }
    }

    fun deleteNetWorthItem(entity: NetWorthItemEntity) {
        viewModelScope.launch {
            try {
                repository.deleteNetWorthItem(entity)
                _events.emit(LedgerSnackbarEvent.Message("Item removed"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not remove item"))
            }
        }
    }

    // CSV Export
    fun exportCsv(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            try {
                val count = repository.exportTransactionsCsv(
                    contentResolver = contentResolver,
                    uri = uri,
                    currency = uiState.value.preferences.currency
                )
                _events.emit(LedgerSnackbarEvent.Message("Exported $count entries to CSV"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not export CSV file"))
            }
        }
    }

    // Encrypted Vault Export & Restore
    fun exportEncryptedVault(contentResolver: ContentResolver, uri: Uri, passphrase: String) {
        viewModelScope.launch {
            try {
                val count = repository.exportEncryptedVault(contentResolver, uri, passphrase)
                preferencesRepository.recordBackupExported()
                _events.emit(LedgerSnackbarEvent.Message("Encrypted vault saved ($count records)"))
            } catch (e: IllegalArgumentException) {
                _events.emit(LedgerSnackbarEvent.Message(e.message ?: "Invalid passphrase"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Could not export encrypted vault"))
            }
        }
    }

    fun importEncryptedVault(contentResolver: ContentResolver, uri: Uri, passphrase: String) {
        viewModelScope.launch {
            try {
                val count = repository.importEncryptedVault(contentResolver, uri, passphrase)
                _events.emit(LedgerSnackbarEvent.Message("Vault restored ($count records)"))
            } catch (e: IllegalArgumentException) {
                _events.emit(LedgerSnackbarEvent.Message(e.message ?: "Wrong passphrase or invalid file"))
            } catch (_: Exception) {
                _events.emit(LedgerSnackbarEvent.Message("Wrong passphrase or corrupted vault file"))
            }
        }
    }

    private data class CoreDataBundle(
        val txs: List<TransactionEntity>,
        val budgets: List<BudgetEntity>,
        val goals: List<SavingsGoalEntity>,
        val recurring: List<RecurringItemEntity>,
        val ious: List<IouEntity>
    )

    private data class FortressDataBundle(
        val accounts: List<AccountEntity>,
        val rules: List<MerchantRuleEntity>,
        val alerts: List<PendingAlertEntity>,
        val netWorth: List<NetWorthItemEntity>
    )

    class Factory(
        private val repository: LedgerRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LedgerViewModel(repository, preferencesRepository) as T
        }
    }
}
