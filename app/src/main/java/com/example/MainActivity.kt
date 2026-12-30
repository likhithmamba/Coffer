package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.AccountEntity
import com.example.data.BudgetEntity
import com.example.data.IouEntity
import com.example.data.LedgerDatabase
import com.example.data.LedgerDate
import com.example.data.LedgerRepository
import com.example.data.NetWorthItemEntity
import com.example.data.PreferencesRepository
import com.example.data.RecurringItemEntity
import com.example.data.SavingsGoalEntity
import com.example.data.ThemeMode
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.BottomFadeScrim
import com.example.ui.components.FloatingGlassDock
import com.example.ui.components.FloatingGlassFab
import com.example.ui.components.GlassDockItem
import com.example.ui.components.LocalPrivacyMask
import com.example.ui.components.TopFadeScrim
import com.example.ui.components.glassSurface
import com.example.ui.screens.LedgerSubTab
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.PlanSubTab
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplitsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.security.VaultLockScreen
import com.example.ui.sheets.AccountEditorSheet
import com.example.ui.sheets.AlertImportSheet
import com.example.ui.sheets.BudgetEditorSheet
import com.example.ui.sheets.GoalContributeSheet
import com.example.ui.sheets.GoalEditorSheet
import com.example.ui.sheets.HowItWorksSheet
import com.example.ui.sheets.IgnoreKeywordsSheet
import com.example.ui.sheets.IouEditorSheet
import com.example.ui.sheets.IouSettleSheet
import com.example.ui.sheets.MerchantRulesSheet
import com.example.ui.sheets.MonthlyStoryDeckDialog
import com.example.ui.sheets.NetWorthItemSheet
import com.example.ui.sheets.PaycheckSplitterSheet
import com.example.ui.sheets.RecurringEditorSheet
import com.example.ui.sheets.TransactionEditorSheet
import com.example.ui.sheets.TransferSheet
import com.example.ui.sheets.VaultPinSetupSheet
import com.example.ui.sheets.VaultRestorePassphraseDialog
import com.example.ui.sheets.VaultSecuritySheet
import com.example.ui.state.LedgerDestination
import com.example.ui.state.LedgerSnackbarEvent
import com.example.ui.state.LedgerViewModel
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerAppTheme
import com.example.ui.theme.LedgerTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val sharedAlertText = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureSharedText(intent)

        val database = LedgerDatabase.getInstance(applicationContext)
        val repository = LedgerRepository(database)
        val preferencesRepository = PreferencesRepository(applicationContext)

        setContent {
            val viewModel: LedgerViewModel = viewModel(
                factory = LedgerViewModel.Factory(repository, preferencesRepository)
            )
            val pendingShared by sharedAlertText.collectAsStateWithLifecycle()
            CofferApp(
                viewModel = viewModel,
                sharedAlertText = pendingShared,
                onConsumeSharedAlert = { sharedAlertText.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureSharedText(intent)
    }

    private fun captureSharedText(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.take(40_000)
            if (!text.isNullOrBlank()) {
                sharedAlertText.value = text
            }
        }
    }
}

private data class NavItemSpec(
    val destination: LedgerDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val CofferNavItems = listOf(
    NavItemSpec(LedgerDestination.OVERVIEW, Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(
        LedgerDestination.LEDGER,
        Icons.AutoMirrored.Filled.ReceiptLong,
        Icons.AutoMirrored.Outlined.ReceiptLong
    ),
    NavItemSpec(LedgerDestination.PLAN, Icons.Filled.PieChart, Icons.Outlined.PieChartOutline),
    NavItemSpec(LedgerDestination.SCHEDULE, Icons.Filled.Repeat, Icons.Outlined.Repeat),
    NavItemSpec(LedgerDestination.SPLITS, Icons.Filled.Group, Icons.Outlined.Group)
)

@Composable
private fun CofferApp(
    viewModel: LedgerViewModel,
    sharedAlertText: String?,
    onConsumeSharedAlert: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(LedgerDestination.OVERVIEW) }
    var ledgerSubTab by remember { mutableStateOf(LedgerSubTab.ENTRIES) }
    var planSubTab by remember { mutableStateOf(PlanSubTab.BUDGETS) }

    // Sheet state
    var txEditorOpen by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var isTxPrefillTemplate by remember { mutableStateOf(false) }

    var budgetEditorOpen by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }

    var goalEditorOpen by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    var recurringEditorOpen by remember { mutableStateOf(false) }
    var editingRecurring by remember { mutableStateOf<RecurringItemEntity?>(null) }

    var iouEditorOpen by remember { mutableStateOf(false) }
    var editingIou by remember { mutableStateOf<IouEntity?>(null) }
    var settlingIou by remember { mutableStateOf<IouEntity?>(null) }

    var accountEditorOpen by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var transferSheetOpen by remember { mutableStateOf(false) }

    var netWorthEditorOpen by remember { mutableStateOf(false) }
    var editingNetWorth by remember { mutableStateOf<NetWorthItemEntity?>(null) }

    var alertImportOpen by remember { mutableStateOf(false) }
    var alertImportPrefill by remember { mutableStateOf("") }

    var merchantRulesOpen by remember { mutableStateOf(false) }
    var ignoreKeywordsOpen by remember { mutableStateOf(false) }
    var howItWorksOpen by remember { mutableStateOf(false) }
    var vaultSecurityOpen by remember { mutableStateOf(false) }
    var vaultPinSetupOpen by remember { mutableStateOf(false) }
    var monthlyStoryOpen by remember { mutableStateOf(false) }
    var paycheckSplitterOpen by remember { mutableStateOf(false) }
    var pendingVaultExportPassphrase by remember { mutableStateOf<String?>(null) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }

    var utilitiesOpen by remember { mutableStateOf(false) }

    // Vault Lock session state — re-locks whenever app moves to background
    var isVaultLocked by remember { mutableStateOf(true) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                isVaultLocked = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(context.contentResolver, uri)
        }
    }

    val vaultExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val pass = pendingVaultExportPassphrase
        pendingVaultExportPassphrase = null
        if (uri != null && !pass.isNullOrBlank()) {
            viewModel.exportEncryptedVault(context.contentResolver, uri, pass)
        }
    }

    val vaultRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    // Handle incoming Share-to-Coffer text intents
    LaunchedEffect(sharedAlertText) {
        if (!sharedAlertText.isNullOrBlank()) {
            currentDestination = LedgerDestination.LEDGER
            ledgerSubTab = LedgerSubTab.INBOX
            alertImportPrefill = sharedAlertText
            alertImportOpen = true
            onConsumeSharedAlert()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is LedgerSnackbarEvent.Message -> snackbarHostState.showSnackbar(event.text)
                is LedgerSnackbarEvent.DeletedTransaction -> {
                    val result = snackbarHostState.showSnackbar(
                        message = "Entry deleted",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDeleteTransaction(event.entity)
                    }
                }
            }
        }
    }

    BackHandler(enabled = currentDestination != LedgerDestination.OVERVIEW) {
        currentDestination = LedgerDestination.OVERVIEW
    }

    val isDark = uiState.preferences.themeMode == ThemeMode.DARK
    val pendingAlertCount = uiState.pendingAlerts.size
    val totalVaultRecords = uiState.allTransactions.size +
        uiState.budgetProgress.size +
        uiState.goals.size +
        uiState.recurringItems.size +
        uiState.ious.size +
        uiState.accounts.size +
        uiState.merchantRules.size +
        uiState.pendingAlerts.size +
        uiState.netWorthItems.size

    LedgerAppTheme(darkTheme = isDark) {
        CompositionLocalProvider(
            LocalPrivacyMask provides uiState.preferences.privacyMaskEnabled
        ) {
        val palette = LedgerTheme.palette

        if (uiState.preferences.isVaultLockEnabled && isVaultLocked) {
            VaultLockScreen(
                storedPinHash = uiState.preferences.vaultPinHash,
                storedPinSalt = uiState.preferences.vaultPinSalt,
                biometricEnabled = uiState.preferences.vaultBiometricEnabled,
                onUnlocked = { isVaultLocked = false }
            )
            return@CompositionLocalProvider
        }

        AmbientGlassBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 720.dp
                val dockItems = remember(pendingAlertCount) {
                    CofferNavItems.map { spec ->
                        GlassDockItem(
                            destination = spec.destination,
                            selectedIcon = spec.selectedIcon,
                            unselectedIcon = spec.unselectedIcon,
                            badgeCount = if (spec.destination == LedgerDestination.LEDGER) pendingAlertCount else 0
                        )
                    }
                }
                val handlePrimaryFab: () -> Unit = {
                    when (currentDestination) {
                        LedgerDestination.LEDGER -> {
                            if (ledgerSubTab == LedgerSubTab.INBOX) {
                                alertImportPrefill = ""
                                alertImportOpen = true
                            } else {
                                editingTx = null
                                isTxPrefillTemplate = false
                                txEditorOpen = true
                            }
                        }
                        LedgerDestination.PLAN -> when (planSubTab) {
                            PlanSubTab.BUDGETS -> {
                                editingBudget = null
                                budgetEditorOpen = true
                            }
                            PlanSubTab.GOALS -> {
                                editingGoal = null
                                goalEditorOpen = true
                            }
                            PlanSubTab.WALLETS -> {
                                editingAccount = null
                                accountEditorOpen = true
                            }
                        }
                        LedgerDestination.SCHEDULE -> {
                            editingRecurring = null
                            recurringEditorOpen = true
                        }
                        LedgerDestination.SPLITS -> {
                            editingIou = null
                            iouEditorOpen = true
                        }
                        else -> {
                            editingTx = null
                            isTxPrefillTemplate = false
                            txEditorOpen = true
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            Row(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .background(palette.dockSurface)
                            ) {
                                NavigationRail(
                                    containerColor = Color.Transparent,
                                    contentColor = palette.ink,
                                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                                ) {
                                    Spacer(Modifier.height(12.dp))
                                    CofferBrandCrest()
                                    Spacer(Modifier.height(20.dp))
                                    CofferNavItems.forEach { item ->
                                        val selected = item.destination == currentDestination
                                        val showBadge = item.destination == LedgerDestination.LEDGER && pendingAlertCount > 0
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                currentDestination = item.destination
                                            },
                                            icon = {
                                                BadgedBox(
                                                    badge = {
                                                        if (showBadge) {
                                                            Badge(
                                                                containerColor = palette.accent,
                                                                contentColor = Color.White
                                                            ) {
                                                                Text(pendingAlertCount.coerceAtMost(99).toString())
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.destination.label,
                                                        modifier = Modifier.size(21.dp)
                                                    )
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = item.destination.label,
                                                    fontFamily = InterFamily,
                                                    fontSize = 10.5.sp
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = if (palette.isDark) palette.heroGold else palette.ink,
                                                selectedTextColor = palette.ink,
                                                indicatorColor = palette.dockActivePill,
                                                unselectedIconColor = palette.ink3,
                                                unselectedTextColor = palette.ink3
                                            )
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(palette.glassBorderHighlight.copy(alpha = 0.45f))
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            CofferTopBar(
                                currentDestination = currentDestination,
                                isDark = isDark,
                                isPrivacyMasked = uiState.preferences.privacyMaskEnabled,
                                isVaultLockEnabled = uiState.preferences.isVaultLockEnabled,
                                showCrest = !useRail,
                                onPanicLock = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isVaultLocked = true
                                },
                                onTogglePrivacy = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.togglePrivacyMask()
                                },
                                onToggleTheme = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleTheme()
                                },
                                onOpenUtilities = { utilitiesOpen = true }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                AnimatedContent(
                                    targetState = currentDestination,
                                    transitionSpec = {
                                        (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                            slideInVertically(
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            ) { it / 26 })
                                            .togetherWith(fadeOut(tween(140)))
                                    },
                                    label = "destination_transition",
                                    modifier = Modifier.fillMaxSize()
                                ) { destination ->
                            when (destination) {
                                LedgerDestination.OVERVIEW -> OverviewScreen(
                                    uiState = uiState,
                                    onShiftMonth = viewModel::shiftMonth,
                                    onTogglePrivacy = viewModel::togglePrivacyMask,
                                    onOpenVaultSecurity = { vaultSecurityOpen = true },
                                    onOpenMonthlyStory = { monthlyStoryOpen = true },
                                    onQuickExpense = {
                                        editingTx = TransactionEntity(
                                            type = TransactionType.EXPENSE,
                                            amountCents = 0L,
                                            categoryId = com.example.data.LedgerCategory.GROCERIES.id,
                                            description = "",
                                            notes = "",
                                            dateEpochDay = LedgerDate.todayEpochDay()
                                        )
                                        isTxPrefillTemplate = true
                                        txEditorOpen = true
                                    },
                                    onQuickIncome = {
                                        editingTx = TransactionEntity(
                                            type = TransactionType.INCOME,
                                            amountCents = 0L,
                                            categoryId = com.example.data.LedgerCategory.SALARY.id,
                                            description = "",
                                            notes = "",
                                            dateEpochDay = LedgerDate.todayEpochDay()
                                        )
                                        isTxPrefillTemplate = true
                                        txEditorOpen = true
                                    },
                                    onOpenPaycheckSplitter = { paycheckSplitterOpen = true },
                                    onOpenTransfer = { transferSheetOpen = true },
                                    onTapRecentMerchant = { chip ->
                                        editingTx = TransactionEntity(
                                            type = chip.type,
                                            amountCents = chip.lastAmountCents,
                                            categoryId = chip.categoryId,
                                            description = chip.merchant,
                                            notes = "",
                                            dateEpochDay = LedgerDate.todayEpochDay()
                                        )
                                        isTxPrefillTemplate = true
                                        txEditorOpen = true
                                    },
                                    onEditTransaction = {
                                        editingTx = it
                                        isTxPrefillTemplate = false
                                        txEditorOpen = true
                                    },
                                    onAddNetWorthItem = {
                                        editingNetWorth = null
                                        netWorthEditorOpen = true
                                    },
                                    onEditNetWorthItem = {
                                        editingNetWorth = it
                                        netWorthEditorOpen = true
                                    },
                                    onDeleteNetWorthItem = viewModel::deleteNetWorthItem,
                                    onOpenGuide = { howItWorksOpen = true },
                                    onDismissGuideCard = viewModel::dismissGuideCard,
                                    onNavigate = { currentDestination = it }
                                )
                                LedgerDestination.LEDGER -> TransactionsScreen(
                                    uiState = uiState,
                                    activeTab = ledgerSubTab,
                                    onSelectTab = { ledgerSubTab = it },
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onTypeFilterChange = viewModel::updateTypeFilter,
                                    onCategoryFilterChange = viewModel::updateCategoryFilter,
                                    onSourceFilterChange = viewModel::updateSourceFilter,
                                    onClearFilters = viewModel::clearFilters,
                                    onAddTransaction = {
                                        editingTx = null
                                        isTxPrefillTemplate = false
                                        txEditorOpen = true
                                    },
                                    onEditTransaction = {
                                        editingTx = it
                                        isTxPrefillTemplate = false
                                        txEditorOpen = true
                                    },
                                    onDeleteTransaction = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.deleteTransaction(it)
                                    },
                                    onToggleAutoCapture = viewModel::setAutoCaptureEnabled,
                                    onToggleAutoApproveAlerts = viewModel::setAutoApproveAlertsEnabled,
                                    onOpenSpamFilters = { ignoreKeywordsOpen = true },
                                    onOpenSmartPaste = {
                                        alertImportPrefill = ""
                                        alertImportOpen = true
                                    },
                                    onApproveAlert = viewModel::approveAlert,
                                    onIgnoreAlert = viewModel::ignoreAlert
                                )
                                LedgerDestination.PLAN -> PlanScreen(
                                    uiState = uiState,
                                    activeTab = planSubTab,
                                    onSelectTab = { planSubTab = it },
                                    onShiftMonth = viewModel::shiftMonth,
                                    onAddBudget = {
                                        editingBudget = null
                                        budgetEditorOpen = true
                                    },
                                    onEditBudget = {
                                        editingBudget = it
                                        budgetEditorOpen = true
                                    },
                                    onDeleteBudget = viewModel::deleteBudget,
                                    onAddGoal = {
                                        editingGoal = null
                                        goalEditorOpen = true
                                    },
                                    onEditGoal = {
                                        editingGoal = it
                                        goalEditorOpen = true
                                    },
                                    onContributeGoal = { contributingGoal = it },
                                    onDeleteGoal = viewModel::deleteGoal,
                                    onAddAccount = {
                                        editingAccount = null
                                        accountEditorOpen = true
                                    },
                                    onEditAccount = {
                                        editingAccount = it
                                        accountEditorOpen = true
                                    },
                                    onDeleteAccount = viewModel::deleteAccount,
                                    onOpenTransfer = { transferSheetOpen = true }
                                )
                                LedgerDestination.SCHEDULE -> ScheduleScreen(
                                    uiState = uiState,
                                    onAddRecurring = {
                                        editingRecurring = null
                                        recurringEditorOpen = true
                                    },
                                    onEditRecurring = {
                                        editingRecurring = it
                                        recurringEditorOpen = true
                                    },
                                    onToggleActive = viewModel::toggleRecurringActive,
                                    onLogNow = viewModel::logRecurringNow,
                                    onDeleteRecurring = viewModel::deleteRecurringItem
                                )
                                LedgerDestination.SPLITS -> SplitsScreen(
                                    uiState = uiState,
                                    onAddIou = {
                                        editingIou = null
                                        iouEditorOpen = true
                                    },
                                    onEditIou = {
                                        editingIou = it
                                        iouEditorOpen = true
                                    },
                                    onSettleIou = { settlingIou = it },
                                    onReopenIou = viewModel::reopenIou,
                                    onDeleteIou = viewModel::deleteIou
                                )
                            }
                                }
                                // Soft fading edge scrim under top bar
                                TopFadeScrim(
                                    height = 18.dp,
                                    modifier = Modifier.align(Alignment.TopCenter)
                                )
                            }
                        }
                    }

                    // Soft fading edge scrim & floating frosted glass bottom dock
                    if (!useRail) {
                        BottomFadeScrim(
                            height = 116.dp,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                        FloatingGlassDock(
                            items = dockItems,
                            selectedDestination = currentDestination,
                            onSelect = { currentDestination = it },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    // Sculpted Obsidian/Champagne glass FAB hovering cleanly above dock
                    FloatingGlassFab(
                        contentDescription = stringResource(R.string.cd_add_transaction),
                        onClick = handlePrimaryFab,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 18.dp, bottom = if (useRail) 20.dp else 94.dp)
                    )

                    // Snackbar positioned cleanly above floating dock
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (useRail) 16.dp else 156.dp, start = 16.dp, end = 16.dp)
                    )
                }

            if (txEditorOpen) {
                TransactionEditorSheet(
                    existing = editingTx,
                    currency = uiState.preferences.currency,
                    accounts = uiState.accounts,
                    merchantRules = uiState.merchantRules,
                    isPrefillTemplate = isTxPrefillTemplate,
                    onDismiss = {
                        txEditorOpen = false
                        isTxPrefillTemplate = false
                    },
                    onSave = { entity, freq, removedReceiptPath ->
                        viewModel.saveTransaction(entity, freq, removedReceiptPath)
                        txEditorOpen = false
                        isTxPrefillTemplate = false
                    }
                )
            }

            if (budgetEditorOpen) {
                BudgetEditorSheet(
                    existing = editingBudget,
                    monthKey = uiState.selectedMonthKey,
                    currency = uiState.preferences.currency,
                    onDismiss = { budgetEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveBudget(entity)
                        budgetEditorOpen = false
                    }
                )
            }

            if (goalEditorOpen) {
                GoalEditorSheet(
                    existing = editingGoal,
                    currency = uiState.preferences.currency,
                    onDismiss = { goalEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveGoal(entity)
                        goalEditorOpen = false
                    }
                )
            }

            contributingGoal?.let { goal ->
                GoalContributeSheet(
                    goal = goal,
                    currency = uiState.preferences.currency,
                    onDismiss = { contributingGoal = null },
                    onContribute = { amountCents, alsoLog ->
                        viewModel.contributeToGoal(goal, amountCents, alsoLog)
                        contributingGoal = null
                    }
                )
            }

            if (recurringEditorOpen) {
                RecurringEditorSheet(
                    existing = editingRecurring,
                    currency = uiState.preferences.currency,
                    onDismiss = { recurringEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveRecurringItem(entity)
                        recurringEditorOpen = false
                    }
                )
            }

            if (iouEditorOpen) {
                IouEditorSheet(
                    existing = editingIou,
                    currency = uiState.preferences.currency,
                    onDismiss = { iouEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveIou(entity)
                        iouEditorOpen = false
                    }
                )
            }

            settlingIou?.let { iou ->
                IouSettleSheet(
                    iou = iou,
                    currency = uiState.preferences.currency,
                    onDismiss = { settlingIou = null },
                    onConfirmSettle = { alsoLog ->
                        viewModel.settleIou(iou, alsoLog)
                        settlingIou = null
                    }
                )
            }

            if (accountEditorOpen) {
                AccountEditorSheet(
                    existing = editingAccount,
                    currency = uiState.preferences.currency,
                    onDismiss = { accountEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveAccount(entity)
                        accountEditorOpen = false
                    }
                )
            }

            if (transferSheetOpen) {
                TransferSheet(
                    accounts = uiState.accounts,
                    currency = uiState.preferences.currency,
                    onDismiss = { transferSheetOpen = false },
                    onTransfer = { from, to, amount, date, notes ->
                        viewModel.recordTransfer(from, to, amount, date, notes)
                        transferSheetOpen = false
                    }
                )
            }

            if (netWorthEditorOpen) {
                NetWorthItemSheet(
                    existing = editingNetWorth,
                    currency = uiState.preferences.currency,
                    onDismiss = { netWorthEditorOpen = false },
                    onSave = { entity ->
                        viewModel.saveNetWorthItem(entity)
                        netWorthEditorOpen = false
                    }
                )
            }

            if (alertImportOpen) {
                AlertImportSheet(
                    initialText = alertImportPrefill,
                    rules = uiState.merchantRules,
                    ignoredKeywords = uiState.preferences.ignoredAlertKeywords,
                    onImport = { text ->
                        viewModel.ingestAlertText(text, sourceApp = "Smart Paste")
                        alertImportOpen = false
                        alertImportPrefill = ""
                    },
                    onDismiss = {
                        alertImportOpen = false
                        alertImportPrefill = ""
                    }
                )
            }

            if (merchantRulesOpen) {
                MerchantRulesSheet(
                    rules = uiState.merchantRules,
                    onSaveRule = viewModel::saveMerchantRule,
                    onToggleRule = viewModel::toggleMerchantRule,
                    onDeleteRule = viewModel::deleteMerchantRule,
                    onDismiss = { merchantRulesOpen = false }
                )
            }

            if (ignoreKeywordsOpen) {
                IgnoreKeywordsSheet(
                    ignoredKeywords = uiState.preferences.ignoredAlertKeywords,
                    onAddKeyword = viewModel::addIgnoredKeyword,
                    onRemoveKeyword = viewModel::removeIgnoredKeyword,
                    onDismiss = { ignoreKeywordsOpen = false }
                )
            }

            if (howItWorksOpen) {
                HowItWorksSheet(
                    currency = uiState.preferences.currency,
                    autoCaptureEnabled = uiState.preferences.autoCaptureEnabled,
                    autoApproveAlertsEnabled = uiState.preferences.autoApproveAlertsEnabled,
                    ignoredKeywords = uiState.preferences.ignoredAlertKeywords,
                    accounts = uiState.accounts,
                    rules = uiState.merchantRules,
                    onToggleAutoCapture = viewModel::setAutoCaptureEnabled,
                    onToggleAutoApproveAlerts = viewModel::setAutoApproveAlertsEnabled,
                    onOpenSpamFilters = {
                        howItWorksOpen = false
                        ignoreKeywordsOpen = true
                    },
                    onOpenVaultSecurity = {
                        howItWorksOpen = false
                        vaultSecurityOpen = true
                    },
                    onDismiss = { howItWorksOpen = false }
                )
            }

            if (vaultSecurityOpen) {
                VaultSecuritySheet(
                    totalRecordCount = totalVaultRecords,
                    autoCaptureEnabled = uiState.preferences.autoCaptureEnabled,
                    autoApproveAlertsEnabled = uiState.preferences.autoApproveAlertsEnabled,
                    ignoredKeywordsCount = uiState.preferences.ignoredAlertKeywords.size,
                    isVaultLockEnabled = uiState.preferences.isVaultLockEnabled,
                    vaultBiometricEnabled = uiState.preferences.vaultBiometricEnabled,
                    onOpenVaultPinSetup = {
                        vaultSecurityOpen = false
                        vaultPinSetupOpen = true
                    },
                    onToggleAutoCapture = viewModel::setAutoCaptureEnabled,
                    onToggleAutoApproveAlerts = viewModel::setAutoApproveAlertsEnabled,
                    onOpenSpamFilters = {
                        vaultSecurityOpen = false
                        ignoreKeywordsOpen = true
                    },
                    onRequestExportVault = { passphrase ->
                        pendingVaultExportPassphrase = passphrase
                        vaultSecurityOpen = false
                        val filename = "coffer_vault_${LedgerDate.formatIsoDate(LedgerDate.todayEpochDay())}.coffer"
                        vaultExportLauncher.launch(filename)
                    },
                    onRequestRestoreVault = {
                        vaultSecurityOpen = false
                        vaultRestoreLauncher.launch(arrayOf("*/*"))
                    },
                    onDismiss = { vaultSecurityOpen = false }
                )
            }

            if (vaultPinSetupOpen) {
                VaultPinSetupSheet(
                    isCurrentlyEnabled = uiState.preferences.isVaultLockEnabled,
                    biometricEnabled = uiState.preferences.vaultBiometricEnabled,
                    onSavePin = { hashHex, saltHex, bio ->
                        viewModel.saveVaultPin(hashHex, saltHex, bio)
                        isVaultLocked = false
                        vaultPinSetupOpen = false
                    },
                    onToggleBiometric = viewModel::setVaultBiometricEnabled,
                    onDisableLock = {
                        viewModel.clearVaultPin()
                        isVaultLocked = false
                        vaultPinSetupOpen = false
                    },
                    onDismiss = { vaultPinSetupOpen = false }
                )
            }

            if (monthlyStoryOpen) {
                MonthlyStoryDeckDialog(
                    story = uiState.monthlyStory,
                    currency = uiState.preferences.currency,
                    onDismiss = { monthlyStoryOpen = false }
                )
            }

            if (paycheckSplitterOpen) {
                PaycheckSplitterSheet(
                    currency = uiState.preferences.currency,
                    accounts = uiState.accounts,
                    goals = uiState.goals,
                    onCommit = { amountCents, title, accountId, allocations ->
                        viewModel.commitPaycheckSplit(amountCents, title, accountId, allocations)
                        paycheckSplitterOpen = false
                    },
                    onDismiss = { paycheckSplitterOpen = false }
                )
            }

            pendingRestoreUri?.let { uri ->
                VaultRestorePassphraseDialog(
                    onConfirm = { passphrase ->
                        pendingRestoreUri = null
                        viewModel.importEncryptedVault(context.contentResolver, uri, passphrase)
                    },
                    onDismiss = { pendingRestoreUri = null }
                )
            }

            AnimatedVisibility(
                visible = utilitiesOpen,
                enter = fadeIn(tween(240)) + slideInVertically(
                    initialOffsetY = { it / 16 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                exit = fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 18 })
            ) {
                AmbientGlassBackdrop {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        SettingsScreen(
                            uiState = uiState,
                            totalVaultRecords = totalVaultRecords,
                            onBack = { utilitiesOpen = false },
                            onSelectTheme = viewModel::setThemeMode,
                            onSelectCurrency = viewModel::setCurrency,
                            onTogglePrivacy = viewModel::togglePrivacyMask,
                            onPanicLock = {
                                utilitiesOpen = false
                                isVaultLocked = true
                            },
                            onOpenVaultPinSetup = { vaultPinSetupOpen = true },
                            onEnableBiometric = { viewModel.setVaultBiometricEnabled(true) },
                            onOpenVaultSecurity = { vaultSecurityOpen = true },
                            onToggleAutoCapture = viewModel::setAutoCaptureEnabled,
                            onToggleAutoApproveAlerts = viewModel::setAutoApproveAlertsEnabled,
                            onOpenSmartPaste = {
                                alertImportPrefill = ""
                                alertImportOpen = true
                            },
                            onOpenMerchantRules = { merchantRulesOpen = true },
                            onOpenSpamFilters = { ignoreKeywordsOpen = true },
                            onOpenGuide = { howItWorksOpen = true },
                            onExportCsv = {
                                val filename = "coffer_export_${LedgerDate.formatIsoDate(LedgerDate.todayEpochDay())}.csv"
                                csvLauncher.launch(filename)
                            }
                        )
                    }
                }
            }
        }
        }
        }
    }
}

@Composable
private fun CofferBrandCrest() {
    val palette = LedgerTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.coffer_icon_fg_1798652940467)
    } else {
        null
    }
    AsyncImage(
        model = R.drawable.coffer_icon_fg_1798652940467,
        contentDescription = "Coffer monogram crest",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(1.dp, palette.line2, CircleShape)
    )
}

@Composable
private fun CofferTopBar(
    currentDestination: LedgerDestination,
    isDark: Boolean,
    isPrivacyMasked: Boolean,
    isVaultLockEnabled: Boolean,
    showCrest: Boolean,
    onPanicLock: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenUtilities: () -> Unit
) {
    val palette = LedgerTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showCrest) {
                CofferBrandCrest()
            }
            val title = buildAnnotatedString {
                if (currentDestination == LedgerDestination.OVERVIEW) {
                    append("Coffer")
                    withStyle(SpanStyle(color = palette.amber, fontStyle = FontStyle.Italic)) {
                        append(".")
                    }
                } else {
                    append(currentDestination.label)
                }
            }
            Text(
                text = title,
                fontFamily = InstrumentSerifFamily,
                fontSize = 28.sp,
                color = palette.ink
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isVaultLockEnabled) {
                IconButton(onClick = onPanicLock, modifier = Modifier.testTag("topbar_panic_lock")) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Lock Vault Now",
                        tint = palette.accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            IconButton(onClick = onTogglePrivacy, modifier = Modifier.testTag("topbar_privacy_toggle")) {
                Icon(
                    imageVector = if (isPrivacyMasked) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (isPrivacyMasked) "Show balances" else "Hide balances",
                    tint = if (isPrivacyMasked) palette.amber else palette.ink2,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("topbar_theme_toggle")) {
                Icon(
                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = palette.ink2,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onOpenUtilities, modifier = Modifier.testTag("topbar_utilities_button")) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Open Settings",
                    tint = palette.ink2,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
