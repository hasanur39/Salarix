package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.UserConfigEntity
import com.example.data.notifications.ReminderPreferences
import com.example.data.notifications.ReminderScheduler
import com.example.data.security.CryptoEncoding
import com.example.data.security.EncryptedBackupCrypto
import com.example.data.update.AppUpdateChecker
import com.example.data.update.InAppApkUpdater
import com.example.data.update.UpdateCheckStatus
import com.example.domain.model.MainTab
import com.example.domain.model.ReportSection
import com.example.ui.FinanceViewModel
import com.example.ui.UiEvent
import com.example.ui.components.AppFooter
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.CompactActionButton
import com.example.ui.components.DecryptBackupDialog
import com.example.ui.components.GlassTextField
import com.example.ui.components.LoanSetupDialog
import com.example.ui.components.LocalScreenLayout
import com.example.ui.components.OtSetupDialog
import com.example.ui.components.ReminderSettingsDialog
import com.example.ui.components.SalarySetupDialog
import com.example.ui.components.ScreenLayoutInfo
import com.example.ui.components.UpdateAvailablePromptDialog
import com.example.ui.components.softGlassCardBrush
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.MonthDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OtScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MyFinancesTheme
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.telemetryMonoStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: FinanceViewModel by viewModels {
        FinanceViewModel.Factory((application as MyFinancesApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.decorView.filterTouchesWhenObscured = true
        handleNotificationIntent(intent)
        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) {
                context.getSharedPreferences("ui_theme_prefs", Context.MODE_PRIVATE)
            }
            var isDarkTheme by remember {
                mutableStateOf(themePrefs.getBoolean("dark_mode", false))
            }
            var themePalette by remember {
                mutableStateOf(
                    AppThemePalette.fromPrefKey(themePrefs.getString("theme_palette", null))
                )
            }
            var heroCampFinishedForSession by remember { mutableStateOf(false) }
            var heroCampPlayKey by remember { mutableIntStateOf(0) }
            var wentToBackground by remember { mutableStateOf(false) }
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            viewModel.onInstallPermissionResume(context)
                        }
                        Lifecycle.Event.ON_STOP -> wentToBackground = true
                        Lifecycle.Event.ON_START -> {
                            if (wentToBackground) {
                                wentToBackground = false
                                heroCampPlayKey++
                                heroCampFinishedForSession = false
                            }
                        }
                        else -> {}
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val view = LocalView.current
            DisposableEffect(isDarkTheme, view) {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !isDarkTheme
                        isAppearanceLightNavigationBars = !isDarkTheme
                    }
                }
                onDispose {}
            }

            val state by viewModel.dashboardState.collectAsStateWithLifecycle()
            val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
            val activeReportSection by viewModel.activeReportSection.collectAsStateWithLifecycle()
            val selectedMonthId by viewModel.selectedMonthId.collectAsStateWithLifecycle()
            val editingOtRequest by viewModel.editingOtRequest.collectAsStateWithLifecycle()
            val editingLoanRequest by viewModel.editingLoanRequest.collectAsStateWithLifecycle()
            val updateStatus by viewModel.updateStatus.collectAsStateWithLifecycle()
            val apkDownloadState by viewModel.apkDownloadState.collectAsStateWithLifecycle()
            val isBn = state.config.languageCode == "bn"
            val strings = remember(isBn) { AppStrings(isBn) }

            MyFinancesTheme(darkTheme = isDarkTheme, palette = themePalette, isBengali = isBn) {
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val updatePrefs = remember(context) {
                    context.getSharedPreferences("app_update_prefs", Context.MODE_PRIVATE)
                }
                var savedGithubRepo by remember {
                    val stored = updatePrefs.getString("github_repo", null)
                    val migrated = if (stored.equals("hasanur39/Monthly-Finances-", ignoreCase = true)) {
                        updatePrefs.edit().putString("github_repo", AppUpdateChecker.DEFAULT_GITHUB_REPO).apply()
                        AppUpdateChecker.DEFAULT_GITHUB_REPO
                    } else {
                        stored
                    }
                    mutableStateOf(
                        if (migrated.isNullOrBlank()) AppUpdateChecker.DEFAULT_GITHUB_REPO else migrated
                    )
                }
                var skippedUpdateTag by remember {
                    mutableStateOf(updatePrefs.getString("skipped_tag", "") ?: "")
                }
                var lastUpdateCheckMs by remember {
                    mutableStateOf(updatePrefs.getLong("last_auto_check_ms", 0L))
                }
                var promptedSessionTag by remember { mutableStateOf("") }
                var showProfileDialog by remember { mutableStateOf(false) }
                var showSalarySetupDialog by remember { mutableStateOf(false) }
                var showOtSetupDialog by remember { mutableStateOf(false) }
                var showLoanSetupDialog by remember { mutableStateOf(false) }
                var showAppUpdateDialog by remember { mutableStateOf(false) }
                var showUpdatePromptDialog by remember { mutableStateOf(false) }
                var showReminderDialog by remember { mutableStateOf(false) }
                var reminderSettings by remember {
                    mutableStateOf(ReminderPreferences.load(context))
                }
                var pendingEncryptedRestorePayload by remember { mutableStateOf<String?>(null) }
                var decryptErrorText by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(isBn) {
                    ReminderPreferences.saveLanguage(context, isBn)
                    reminderSettings = reminderSettings.copy(isBengali = isBn)
                    ReminderScheduler.ensureChannels(context, isBn)
                }

                fun openReleaseLink(url: String) {
                    if (!AppUpdateChecker.isTrustedGitHubHttpsUrl(url)) {
                        viewModel.emitMessage(strings.updateNetworkErrorMsg)
                        return
                    }
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                            addCategory(Intent.CATEGORY_BROWSABLE)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        viewModel.emitMessage(strings.updateNetworkErrorMsg)
                    }
                }

                LaunchedEffect(Unit) {
                    InAppApkUpdater.cleanupOldApks(context.applicationContext)
                }

                LaunchedEffect(state.isLoaded, state.config.onboardingCompleted) {
                    if (
                        state.isLoaded &&
                        state.config.onboardingCompleted &&
                        savedGithubRepo.isNotBlank() &&
                        AppUpdateChecker.shouldAutoCheck(lastUpdateCheckMs)
                    ) {
                        viewModel.checkForUpdates(
                            repoInput = savedGithubRepo,
                            silent = true,
                            onComplete = { result ->
                                if (
                                    result is UpdateCheckStatus.UpToDate ||
                                    result is UpdateCheckStatus.UpdateAvailable
                                ) {
                                    val now = System.currentTimeMillis()
                                    lastUpdateCheckMs = now
                                    updatePrefs.edit().putLong("last_auto_check_ms", now).apply()
                                }
                            }
                        )
                    }
                }

                LaunchedEffect(updateStatus, skippedUpdateTag, showAppUpdateDialog) {
                    val available = updateStatus as? UpdateCheckStatus.UpdateAvailable
                    if (
                        available != null &&
                        !showAppUpdateDialog &&
                        available.release.tagName != skippedUpdateTag &&
                        available.release.tagName != promptedSessionTag
                    ) {
                        promptedSessionTag = available.release.tagName
                        showUpdatePromptDialog = true
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                        }
                    }
                }

                // SAF Document Launchers (zero storage permissions required)
                val backupJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            try {
                                val outputText = viewModel.exportBackupJson()
                                withContext(Dispatchers.IO) {
                                    val stream = context.contentResolver.openOutputStream(uri)
                                        ?: throw IllegalStateException("Unable to open output stream")
                                    stream.use { out ->
                                        out.write(outputText.toByteArray(Charsets.UTF_8))
                                    }
                                }
                                viewModel.emitMessage(strings.backupSavedMsg)
                            } catch (_: Exception) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            }
                        }
                    }
                }

                val exportCsvLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("text/csv")
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            try {
                                val csv = viewModel.exportCsvContent()
                                withContext(Dispatchers.IO) {
                                    val stream = context.contentResolver.openOutputStream(uri)
                                        ?: throw IllegalStateException("Unable to open output stream")
                                    stream.use { out ->
                                        out.write(csv.toByteArray(Charsets.UTF_8))
                                    }
                                }
                                viewModel.emitMessage(strings.csvSavedMsg)
                            } catch (_: Exception) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            }
                        }
                    }
                }

                val restoreJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            try {
                                val raw = withContext(Dispatchers.IO) {
                                    readBoundedTextFromUri(context, uri, maxBytes = 6 * 1024 * 1024)
                                }
                                if (raw == null) {
                                    viewModel.emitMessage(strings.invalidBackupMsg)
                                } else if (EncryptedBackupCrypto.isEncryptedEnvelope(raw)) {
                                    decryptErrorText = null
                                    pendingEncryptedRestorePayload = raw
                                } else {
                                    viewModel.restoreFromBackup(
                                        rawJson = raw,
                                        invalidMessage = strings.invalidBackupMsg,
                                        successMessage = strings.restoreSuccessMsg
                                    )
                                }
                            } catch (_: Exception) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            }
                        }
                    }
                }

                if (state.isLoaded && state.config.onboardingCompleted && activeTab != MainTab.OVERVIEW) {
                    BackHandler { viewModel.navigateBackToOverview() }
                }

                // Color-graded Salarix backdrop behind frosted soft-glass cards + root screen layout measurement
                val bgColor = MaterialTheme.colorScheme.background
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bgColor)
                ) {
                    SalarixBackdrop(isDarkTheme = isDarkTheme, palette = themePalette)
                    val layoutInfo = remember(maxWidth) {
                        ScreenLayoutInfo(
                            isWide = maxWidth >= 600.dp,
                            isNarrow = maxWidth < 350.dp,
                            isExtraNarrow = maxWidth < 310.dp
                        )
                    }
                    CompositionLocalProvider(LocalScreenLayout provides layoutInfo) {
                        val isWide = LocalScreenLayout.current.isWide
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(
                                            WindowInsets.statusBars
                                                .union(WindowInsets.displayCutout)
                                                .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                                        )
                                        .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    ScaffoldTopHeader(
                                        config = state.config,
                                        strings = strings,
                                        isDarkTheme = isDarkTheme,
                                        themePalette = themePalette,
                                        canOpenSetupMenu = state.config.onboardingCompleted,
                                        hasAvailableUpdate = updateStatus is UpdateCheckStatus.UpdateAvailable,
                                        onOpenProfileSetup = { showProfileDialog = true },
                                        onOpenSalarySetup = { showSalarySetupDialog = true },
                                        onOpenLoanSetup = { showLoanSetupDialog = true },
                                        onOpenOtSetup = { showOtSetupDialog = true },
                                        onOpenReminders = { showReminderDialog = true },
                                        onOpenAppUpdates = { showAppUpdateDialog = true },
                                        onSelectPalette = { next ->
                                            themePalette = next
                                            themePrefs.edit().putString("theme_palette", next.prefKey).apply()
                                        },
                                        onToggleTheme = {
                                            val next = !isDarkTheme
                                            isDarkTheme = next
                                            themePrefs.edit().putBoolean("dark_mode", next).apply()
                                        },
                                        onToggleLanguage = { viewModel.toggleLanguage() }
                                    )
                                }
                            },
                            bottomBar = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (state.isLoaded && state.config.onboardingCompleted && !isWide) {
                                        BottomNavBar(
                                            activeTab = activeTab,
                                            strings = strings,
                                            onSelectTab = { tab ->
                                                when (tab) {
                                                    MainTab.MONTH -> viewModel.openRunningMonth(MainTab.MONTH)
                                                    MainTab.EXPENSES -> viewModel.openRunningMonth(MainTab.EXPENSES)
                                                    else -> viewModel.selectTab(tab)
                                                }
                                            }
                                        )
                                    }
                                    AppFooter(
                                        copyrightText = strings.copyrightNotice,
                                        modifier = Modifier.padding(top = 0.dp, bottom = 3.dp)
                                    )
                                }
                            }
                        ) { innerPadding ->
                            if (!state.isLoaded) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            } else if (!state.config.onboardingCompleted) {
                                OnboardingScreen(
                                    initialConfig = state.config,
                                    strings = strings,
                                    onComplete = { viewModel.completeOnboarding(it) },
                                    onBackupClick = { backupJsonLauncher.launch("salarix-backup.json") },
                                    onRestoreFileClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onRestoreText = { txt ->
                                        if (EncryptedBackupCrypto.isEncryptedEnvelope(txt)) {
                                            decryptErrorText = null
                                            pendingEncryptedRestorePayload = txt
                                        } else {
                                            viewModel.restoreFromBackup(
                                                rawJson = txt,
                                                invalidMessage = strings.invalidBackupMsg,
                                                successMessage = strings.restoreSuccessMsg
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .padding(innerPadding)
                                        .consumeWindowInsets(innerPadding)
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .consumeWindowInsets(innerPadding)
                                ) {
                                    if (isWide) {
                                        SideNavRail(
                                            activeTab = activeTab,
                                            strings = strings,
                                            onSelectTab = { tab ->
                                                when (tab) {
                                                    MainTab.MONTH -> viewModel.openRunningMonth(MainTab.MONTH)
                                                    MainTab.EXPENSES -> viewModel.openRunningMonth(MainTab.EXPENSES)
                                                    else -> viewModel.selectTab(tab)
                                                }
                                            }
                                        )
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        Crossfade(
                                            targetState = activeTab,
                                            animationSpec = tween(140),
                                            label = "main_tab_crossfade"
                                        ) { tab ->
                                            when (tab) {
                                                MainTab.OVERVIEW -> OverviewScreen(
                                                    state = state,
                                                    strings = strings,
                                                    onOpenSalaryTab = {
                                                        val targetId = selectedMonthId.ifEmpty {
                                                            state.months.lastOrNull()?.record?.monthId ?: ""
                                                        }
                                                        if (targetId.isNotEmpty()) viewModel.openMonth(targetId)
                                                    },
                                                    onOpenExpenses = {
                                                        val targetId = selectedMonthId.ifEmpty {
                                                            state.months.lastOrNull()?.record?.monthId ?: ""
                                                        }
                                                        viewModel.openExpenses(targetId.ifEmpty { null })
                                                    },
                                                    onSelectMonth = { mId -> viewModel.openMonth(mId) },
                                                    onOpenOt = { viewModel.selectTab(MainTab.OT) },
                                                    onOpenLoans = { viewModel.selectTab(MainTab.LOANS) },
                                                    onOpenReports = { section -> viewModel.openReports(section) },
                                                    onAddMonth = { mId -> viewModel.addOrOpenMonth(mId) },
                                                    onBackupClick = { backupJsonLauncher.launch("salarix-backup.json") },
                                                    onRestoreFileClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                                    onRestoreText = { txt ->
                                                        if (EncryptedBackupCrypto.isEncryptedEnvelope(txt)) {
                                                            decryptErrorText = null
                                                            pendingEncryptedRestorePayload = txt
                                                        } else {
                                                            viewModel.restoreFromBackup(
                                                                rawJson = txt,
                                                                invalidMessage = strings.invalidBackupMsg,
                                                                successMessage = strings.restoreSuccessMsg
                                                            )
                                                        }
                                                    },
                                                    onExportCsvClick = { exportCsvLauncher.launch("salarix.csv") },
                                                    onResetData = { viewModel.resetAllData() },
                                                    showHeroCampOverlay = !heroCampFinishedForSession,
                                                    heroCampPlayKey = heroCampPlayKey,
                                                    onHeroCampAddExpense = {
                                                        heroCampFinishedForSession = true
                                                        val targetId = selectedMonthId.ifEmpty {
                                                            state.months.lastOrNull()?.record?.monthId ?: ""
                                                        }
                                                        viewModel.openExpenses(targetId.ifEmpty { null })
                                                    },
                                                    onHeroCampFinished = { heroCampFinishedForSession = true }
                                                )

                                                MainTab.OT -> OtScreen(
                                                    state = state,
                                                    editingRequest = editingOtRequest,
                                                    strings = strings,
                                                    onSaveOt = { viewModel.saveOtEntry(it) },
                                                    onClearEditing = { viewModel.clearEditingOt() },
                                                    onOpenOtReport = { viewModel.openReports(ReportSection.OT) },
                                                    onShowMessage = { viewModel.emitMessage(it) }
                                                )

                                                MainTab.LOANS -> LoansScreen(
                                                    state = state,
                                                    editingRequest = editingLoanRequest,
                                                    strings = strings,
                                                    onSaveLoan = { viewModel.saveLoan(it) },
                                                    onAddLoanPayment = { lId, amt, dt, nt ->
                                                        viewModel.addLoanPayment(lId, amt, dt, nt)
                                                    },
                                                    onUpdateLoanPayment = { payment ->
                                                        viewModel.updateLoanPayment(payment)
                                                    },
                                                    onDeleteLoanPayment = { pId ->
                                                        viewModel.deleteLoanPayment(pId)
                                                    },
                                                    onClearEditing = { viewModel.clearEditingLoan() },
                                                    onOpenLoansReport = { viewModel.openReports(ReportSection.LOANS) },
                                                    onShowMessage = { viewModel.emitMessage(it) }
                                                )

                                                MainTab.MONTH -> MonthDetailScreen(
                                                    state = state,
                                                    selectedMonthId = selectedMonthId,
                                                    strings = strings,
                                                    onSelectMonth = { mId -> viewModel.openMonth(mId) },
                                                    onAddNextMonth = { viewModel.addNextMonth(MainTab.MONTH) },
                                                    onDeleteMonth = { mId -> viewModel.deleteMonth(mId) },
                                                    onOpenOtTab = { viewModel.selectTab(MainTab.OT) },
                                                    onOpenSalarySetup = { showSalarySetupDialog = true },
                                                    onOpenMonthlyReport = { viewModel.openReports(ReportSection.MONTHS) },
                                                    onOpenExpenses = { viewModel.openExpenses(selectedMonthId.ifEmpty { null }) },
                                                    onSaveEarnings = { mId, ot, att, tif, absDays, recv, openBal ->
                                                        viewModel.saveMonthEarnings(mId, ot, att, tif, absDays, recv, openBal)
                                                    },
                                                    onSaveNote = { mId, note -> viewModel.saveMonthNote(mId, note) },
                                                    onShowMessage = { viewModel.emitMessage(it) }
                                                )

                                                MainTab.EXPENSES -> ExpensesScreen(
                                                    state = state,
                                                    selectedMonthId = selectedMonthId,
                                                    strings = strings,
                                                    onSelectMonth = { mId -> viewModel.openExpenses(mId) },
                                                    onAddNextMonth = { viewModel.addNextMonth(MainTab.EXPENSES) },
                                                    onDeleteMonth = { mId -> viewModel.deleteMonth(mId) },
                                                    onOpenExpensesReport = { viewModel.openReports(ReportSection.EXPENSES) },
                                                    onSaveFixedExpenses = { mId, r, w, e, g, i, f, med, sh ->
                                                        viewModel.saveMonthFixedExpenses(mId, r, w, e, g, i, f, med, sh)
                                                    },
                                                    onAddMisc = { mId, lbl, amt -> viewModel.addMiscExpense(mId, lbl, amt) },
                                                    onUpdateMisc = { item -> viewModel.updateMiscExpense(item) },
                                                    onDeleteMisc = { id -> viewModel.deleteMiscExpense(id) },
                                                    onShowMessage = { viewModel.emitMessage(it) }
                                                )

                                                MainTab.REPORTS -> ReportsScreen(
                                                    state = state,
                                                    activeSection = activeReportSection,
                                                    strings = strings,
                                                    onSelectSection = { viewModel.selectReportSection(it) },
                                                    onOpenMonth = { mId -> viewModel.openMonth(mId) },
                                                    onDeleteMonth = { mId -> viewModel.deleteMonth(mId) },
                                                    onUpdateFixedExpense = { mId, key, v ->
                                                        viewModel.updateFixedExpense(mId, key, v)
                                                    },
                                                    onAddMiscExpense = { mId, lbl, amt ->
                                                        viewModel.addMiscExpense(mId, lbl, amt)
                                                    },
                                                    onUpdateMiscExpense = { item -> viewModel.updateMiscExpense(item) },
                                                    onDeleteMiscExpense = { id -> viewModel.deleteMiscExpense(id) },
                                                    onEditOt = { entry -> viewModel.startEditOt(entry) },
                                                    onDeleteOt = { id -> viewModel.deleteOtEntry(id) },
                                                    onEditLoan = { loan -> viewModel.startEditLoan(loan) },
                                                    onDeleteLoan = { id -> viewModel.deleteLoan(id) },
                                                    onAddLoanPayment = { lId, amt, dt, nt ->
                                                        viewModel.addLoanPayment(lId, amt, dt, nt)
                                                    },
                                                    onUpdateLoanPayment = { payment ->
                                                        viewModel.updateLoanPayment(payment)
                                                    },
                                                    onDeleteLoanPayment = { pId -> viewModel.deleteLoanPayment(pId) },
                                                    onExportCsvClick = { exportCsvLauncher.launch("salarix.csv") },
                                                    onShowMessage = { viewModel.emitMessage(it) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showProfileDialog) {
                    EditProfileDialog(
                        config = state.config,
                        strings = strings,
                        onSave = { updated ->
                            viewModel.updateConfig(updated)
                            showProfileDialog = false
                            viewModel.emitMessage(strings.savedMsg)
                        },
                        onDismiss = { showProfileDialog = false }
                    )
                }

                if (showSalarySetupDialog) {
                    SalarySetupDialog(
                        config = state.config,
                        strings = strings,
                        onSave = { updated ->
                            viewModel.updateConfig(updated)
                            showSalarySetupDialog = false
                            viewModel.emitMessage(strings.savedMsg)
                        },
                        onDismiss = { showSalarySetupDialog = false }
                    )
                }

                if (showOtSetupDialog) {
                    OtSetupDialog(
                        config = state.config,
                        strings = strings,
                        onSave = { updated ->
                            viewModel.updateConfig(updated)
                            showOtSetupDialog = false
                            viewModel.emitMessage(strings.savedMsg)
                        },
                        onOpenOtPage = {
                            showOtSetupDialog = false
                            viewModel.selectTab(MainTab.OT)
                        },
                        onDismiss = { showOtSetupDialog = false }
                    )
                }

                if (showLoanSetupDialog) {
                    LoanSetupDialog(
                        loanTotals = state.loanTotals,
                        strings = strings,
                        onOpenLoansPage = {
                            showLoanSetupDialog = false
                            viewModel.selectTab(MainTab.LOANS)
                        },
                        onDismiss = { showLoanSetupDialog = false }
                    )
                }

                if (showReminderDialog) {
                    ReminderSettingsDialog(
                        initialSettings = reminderSettings,
                        strings = strings,
                        onSave = { updated ->
                            val clean = updated.copy(isBengali = isBn)
                            ReminderPreferences.save(context, clean)
                            ReminderScheduler.scheduleAll(context, clean)
                            reminderSettings = clean
                            showReminderDialog = false
                            viewModel.emitMessage(strings.remindersSavedMsg)
                        },
                        onTestSent = { msg -> viewModel.emitMessage(msg) },
                        onDismiss = { showReminderDialog = false }
                    )
                }

                if (showAppUpdateDialog) {
                    AppUpdateDialog(
                        savedRepo = savedGithubRepo,
                        lastCheckedMs = lastUpdateCheckMs,
                        updateStatus = updateStatus,
                        downloadState = apkDownloadState,
                        strings = strings,
                        onSaveAndCheck = { rawRepo ->
                            val cleanRepo = AppUpdateChecker.normalizeGitHubRepo(rawRepo) ?: rawRepo
                            savedGithubRepo = cleanRepo
                            updatePrefs.edit().putString("github_repo", cleanRepo).apply()
                            viewModel.checkForUpdates(
                                repoInput = cleanRepo,
                                silent = false,
                                onComplete = { result ->
                                    if (
                                        result is UpdateCheckStatus.UpToDate ||
                                        result is UpdateCheckStatus.UpdateAvailable
                                    ) {
                                        val now = System.currentTimeMillis()
                                        lastUpdateCheckMs = now
                                        updatePrefs.edit().putLong("last_auto_check_ms", now).apply()
                                    }
                                }
                            )
                        },
                        onStartDownload = { release ->
                            viewModel.startApkDownload(context, release)
                        },
                        onCancelDownload = { viewModel.cancelApkDownload() },
                        onInstallReady = { viewModel.installReadyApk(context) },
                        onOpenBrowserUrl = { url -> openReleaseLink(url) },
                        onDismiss = { showAppUpdateDialog = false }
                    )
                }

                val availableUpdate = updateStatus as? UpdateCheckStatus.UpdateAvailable
                if (showUpdatePromptDialog && availableUpdate != null) {
                    UpdateAvailablePromptDialog(
                        currentVersion = availableUpdate.currentVersion,
                        release = availableUpdate.release,
                        downloadState = apkDownloadState,
                        strings = strings,
                        onStartDownload = { release ->
                            viewModel.startApkDownload(context, release)
                        },
                        onCancelDownload = { viewModel.cancelApkDownload() },
                        onInstallReady = { viewModel.installReadyApk(context) },
                        onUpdatePageOpen = { pageUrl ->
                            openReleaseLink(pageUrl)
                        },
                        onSkipVersion = {
                            skippedUpdateTag = availableUpdate.release.tagName
                            updatePrefs.edit().putString("skipped_tag", availableUpdate.release.tagName).apply()
                            showUpdatePromptDialog = false
                            viewModel.resetDownloadState()
                        },
                        onLater = {
                            showUpdatePromptDialog = false
                            viewModel.resetDownloadState()
                        }
                    )
                }

                val encRestorePayload = pendingEncryptedRestorePayload
                if (encRestorePayload != null) {
                    DecryptBackupDialog(
                        strings = strings,
                        errorMessage = decryptErrorText,
                        onDecrypt = { passChars ->
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    try {
                                        EncryptedBackupCrypto.decryptJson(encRestorePayload, passChars)
                                    } finally {
                                        CryptoEncoding.wipe(passChars)
                                    }
                                }
                                res.fold(
                                    onSuccess = { decryptedJson ->
                                        pendingEncryptedRestorePayload = null
                                        decryptErrorText = null
                                        viewModel.restoreFromBackup(
                                            rawJson = decryptedJson,
                                            invalidMessage = strings.invalidBackupMsg,
                                            successMessage = strings.restoreSuccessMsg
                                        )
                                    },
                                    onFailure = {
                                        decryptErrorText = strings.wrongBackupPasswordMsg
                                    }
                                )
                            }
                        },
                        onDismiss = {
                            pendingEncryptedRestorePayload = null
                            decryptErrorText = null
                        }
                    )
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val target = intent?.getStringExtra(ReminderScheduler.EXTRA_TARGET_TAB) ?: return
        intent.removeExtra(ReminderScheduler.EXTRA_TARGET_TAB)
        when (target) {
            "OT" -> viewModel.selectTab(MainTab.OT)
            "EXPENSES" -> viewModel.openExpenses(com.example.domain.FinanceCalculator.currentMonthId())
            "MONTH" -> viewModel.openMonth(com.example.domain.FinanceCalculator.currentMonthId())
        }
    }
}

@Composable
private fun ScaffoldTopHeader(
    config: UserConfigEntity,
    strings: AppStrings,
    isDarkTheme: Boolean,
    themePalette: AppThemePalette,
    canOpenSetupMenu: Boolean,
    hasAvailableUpdate: Boolean,
    onOpenProfileSetup: () -> Unit,
    onOpenSalarySetup: () -> Unit,
    onOpenLoanSetup: () -> Unit,
    onOpenOtSetup: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAppUpdates: () -> Unit,
    onSelectPalette: (AppThemePalette) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var menuExpanded by remember { mutableStateOf(false) }
    val trimmedName = config.name.trim()
    val subtitle = listOfNotNull(
        config.employeeId.takeIf { it.isNotBlank() }?.let { "ID $it" },
        config.section.takeIf { it.isNotBlank() },
        config.company.takeIf { it.isNotBlank() }
    ).joinToString(" · ").ifEmpty { strings.appSubtitle }

    val headerShape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softRoundedShadow(
                cornerRadius = 20.dp,
                color = ext.glassShadowSpot,
                elevation = 6.dp,
                maxAlpha = if (ext.isDark) 0.22f else 0.06f,
                offsetY = 2.dp
            )
            .clip(headerShape)
            .background(softGlassCardBrush(ext.isDark))
            .border(0.85.dp, softGlassRimBrush(ext.isDark), headerShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .let { m ->
                            if (canOpenSetupMenu) {
                                m.clickable { menuExpanded = true }
                                    .testTag("top_left_setup_menu")
                            } else m
                        }
                        .padding(vertical = 2.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .softRoundedShadow(
                                    cornerRadius = 13.dp,
                                    color = ext.burgundy,
                                    elevation = 4.dp,
                                    maxAlpha = if (ext.isDark) 0.28f else 0.11f,
                                    offsetY = 1.5.dp
                                )
                                .clip(RoundedCornerShape(13.dp))
                                .border(0.9.dp, ext.heroText.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.salarix_icon_fg),
                                contentDescription = strings.appTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (canOpenSetupMenu) {
                            Box(
                                modifier = Modifier
                                    .size(17.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(ext.champagne)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = strings.profileSetup,
                                    tint = ext.burgundy,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = trimmedName.ifEmpty { strings.appTitle },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (canOpenSetupMenu) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Text(
                            text = subtitle,
                            style = if (config.employeeId.isNotBlank()) telemetryMonoStyle(strings.isBengali, 10.5f) else MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (canOpenSetupMenu) {
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = ext.glassDialogBg,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark))
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.profileSetup, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenProfileSetup()
                            }
                        )
                        HorizontalDivider(color = ext.border.copy(alpha = 0.55f))
                        DropdownMenuItem(
                            text = { Text(strings.salarySetup, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Work, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenSalarySetup()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.loanSetup, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Handshake, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenLoanSetup()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.otSetup, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenOtSetup()
                            }
                        )
                        HorizontalDivider(color = ext.border.copy(alpha = 0.55f))
                        DropdownMenuItem(
                            text = { Text(strings.remindersTitle, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenReminders()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.appUpdates, fontWeight = FontWeight.Medium)
                                    if (hasAvailableUpdate) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(ext.positive)
                                        )
                                    }
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.SystemUpdateAlt,
                                    contentDescription = null,
                                    tint = if (hasAvailableUpdate) ext.positive else MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenAppUpdates()
                            }
                        )
                    }
                }
            }
            var paletteMenuExpanded by remember { mutableStateOf(false) }
            Box {
                IconButton(
                    onClick = { paletteMenuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("theme_palette_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .softRoundedShadow(
                                cornerRadius = 999.dp,
                                color = ext.glassShadowSpot,
                                elevation = 3.dp,
                                maxAlpha = if (ext.isDark) 0.22f else 0.06f,
                                offsetY = 1.5.dp
                            )
                            .clip(CircleShape)
                            .background(ext.glassInputBg)
                            .border(0.9.dp, softGlassRimBrush(ext.isDark), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = strings.themeStyleLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = paletteMenuExpanded,
                    onDismissRequest = { paletteMenuExpanded = false },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = ext.glassDialogBg,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark))
                ) {
                    Column(
                        modifier = Modifier
                            .width(176.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.themeStyleLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.mutedText,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        ThemePaletteChip(
                            label = strings.themeBurgundy,
                            swatch = BurgundyDeep,
                            selected = themePalette == AppThemePalette.BURGUNDY,
                            onClick = {
                                onSelectPalette(AppThemePalette.BURGUNDY)
                                paletteMenuExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("palette_burgundy_chip")
                        )
                        ThemePaletteChip(
                            label = strings.themeSlateBlue,
                            swatch = SlateBlue,
                            selected = themePalette == AppThemePalette.SLATE_BLUE,
                            onClick = {
                                onSelectPalette(AppThemePalette.SLATE_BLUE)
                                paletteMenuExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("palette_slate_blue_chip")
                        )
                    }
                }
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("theme_toggle_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .softRoundedShadow(
                            cornerRadius = 999.dp,
                            color = ext.glassShadowSpot,
                            elevation = 3.dp,
                            maxAlpha = if (ext.isDark) 0.22f else 0.06f,
                            offsetY = 1.5.dp
                        )
                        .clip(CircleShape)
                        .background(ext.glassInputBg)
                        .border(0.9.dp, softGlassRimBrush(ext.isDark), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "Light theme" else "Dark theme",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(2.dp))
            CompactActionButton(
                text = strings.langToggleLabel,
                onClick = onToggleLanguage,
                containerColor = ext.glassInputBg,
                contentColor = MaterialTheme.colorScheme.primary,
                borderColor = ext.border.copy(alpha = 0.78f),
                shape = RoundedCornerShape(999.dp),
                visualHeight = 32.dp,
                horizontalPadding = 11.dp,
                modifier = Modifier.testTag("language_toggle_button")
            )
    }
}

@Composable
private fun BottomNavBar(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFinanceColors.current
    val isNarrow = LocalScreenLayout.current.isNarrow
    val dockShape = RoundedCornerShape(26.dp)
    val items = listOf(
        Triple(MainTab.OVERVIEW, Icons.Rounded.Home, strings.navOverview),
        Triple(MainTab.OT, Icons.Rounded.Schedule, strings.navOt),
        Triple(MainTab.LOANS, Icons.Rounded.Handshake, strings.navLoans),
        Triple(MainTab.MONTH, Icons.Rounded.AccountBalanceWallet, strings.navMonths),
        Triple(MainTab.EXPENSES, Icons.Rounded.Receipt, strings.navExpenses),
        Triple(MainTab.REPORTS, Icons.Rounded.Assessment, strings.navReports)
    )
    val activeBg = ext.navActiveBg

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Layout(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .softRoundedShadow(
                    cornerRadius = 24.dp,
                    color = ext.glassShadowSpot,
                    elevation = 7.dp,
                    maxAlpha = if (ext.isDark) 0.28f else 0.08f,
                    offsetY = 2.5.dp
                )
                .clip(dockShape)
                .background(softGlassCardBrush(ext.isDark))
                .border(0.85.dp, softGlassRimBrush(ext.isDark), dockShape)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            content = {
                items.forEach { (tab, icon, label) ->
                    val selected = activeTab == tab
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        ext.mutedText
                    }
                    val itemShape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(itemShape)
                            .background(if (selected) activeBg else Color.Transparent)
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = if (isNarrow) 5.dp else 7.dp, vertical = 4.dp)
                            .testTag("bottom_nav_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = if (isNarrow) 8.5.sp else 9.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        ) { measurables, constraints ->
            val count = measurables.size
            val maxW = constraints.maxWidth
            val minItemH = constraints.minHeight
            val loose = Constraints(
                minWidth = 0,
                maxWidth = maxW,
                minHeight = minItemH,
                maxHeight = constraints.maxHeight
            )
            val naturalPlaceables = measurables.map { it.measure(loose) }
            val totalNaturalW = naturalPlaceables.sumOf { it.width }
            val placeables = if (totalNaturalW <= maxW || count == 0) {
                naturalPlaceables
            } else {
                // Gracefully clamp overly wide labels proportionally on extra-narrow phones
                val maxEach = (maxW / count).coerceAtLeast(1)
                measurables.map {
                    it.measure(
                        Constraints(
                            minWidth = 0,
                            maxWidth = maxEach,
                            minHeight = minItemH,
                            maxHeight = constraints.maxHeight
                        )
                    )
                }
            }
            val height = placeables.maxOfOrNull { it.height } ?: minItemH
            val totalW = placeables.sumOf { it.width }
            val gap = if (count > 1) ((maxW - totalW).coerceAtLeast(0)) / (count - 1).toFloat() else 0f

            layout(maxW, height) {
                var x = 0f
                placeables.forEach { p ->
                    val y = (height - p.height) / 2
                    p.placeRelative(kotlin.math.round(x).toInt(), y)
                    x += p.width + gap
                }
            }
        }
    }
}

@Composable
private fun SideNavRail(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFinanceColors.current
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = ext.navActiveBg,
        unselectedIconColor = ext.mutedText,
        unselectedTextColor = ext.mutedText
    )
    NavigationRail(
        containerColor = Color.Transparent,
        modifier = Modifier
            .softRoundedShadow(
                cornerRadius = 24.dp,
                color = ext.glassShadowSpot,
                elevation = 10.dp,
                maxAlpha = if (ext.isDark) 0.30f else 0.08f,
                offsetY = 2.dp
            )
            .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
            .background(softGlassCardBrush(ext.isDark))
            .border(1.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Bottom)
            )
    ) {
        NavigationRailItem(
            selected = activeTab == MainTab.OVERVIEW,
            onClick = { onSelectTab(MainTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.Home, contentDescription = strings.navOverview) },
            label = { Text(strings.navOverview) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.OT,
            onClick = { onSelectTab(MainTab.OT) },
            icon = { Icon(Icons.Rounded.Schedule, contentDescription = strings.navOt) },
            label = { Text(strings.navOt) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.LOANS,
            onClick = { onSelectTab(MainTab.LOANS) },
            icon = { Icon(Icons.Rounded.Handshake, contentDescription = strings.navLoans) },
            label = { Text(strings.navLoans) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.MONTH,
            onClick = { onSelectTab(MainTab.MONTH) },
            icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = strings.navMonths) },
            label = { Text(strings.navMonths) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.EXPENSES,
            onClick = { onSelectTab(MainTab.EXPENSES) },
            icon = { Icon(Icons.Rounded.Receipt, contentDescription = strings.navExpenses) },
            label = { Text(strings.navExpenses) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.REPORTS,
            onClick = { onSelectTab(MainTab.REPORTS) },
            icon = { Icon(Icons.Rounded.Assessment, contentDescription = strings.navReports) },
            label = { Text(strings.navReports) },
            colors = railColors
        )
    }
}

@Composable
private fun EditProfileDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var name by remember(config) { mutableStateOf(config.name) }
    var company by remember(config) { mutableStateOf(config.company) }
    var section by remember(config) { mutableStateOf(config.section) }
    var empId by remember(config) { mutableStateOf(config.employeeId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.profile) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = strings.yourName,
                    leadingIcon = Icons.Rounded.Person,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = company,
                    onValueChange = { company = it },
                    placeholder = strings.companyOptional,
                    leadingIcon = Icons.Rounded.Business,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = section,
                    onValueChange = { section = it },
                    placeholder = strings.sectionOptional,
                    leadingIcon = Icons.Rounded.WorkOutline,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = empId,
                    onValueChange = { empId = it },
                    placeholder = strings.idOptional,
                    leadingIcon = Icons.Rounded.Badge,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            name = name.trim(),
                            company = company.trim(),
                            section = section.trim(),
                            employeeId = empId.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

private fun readBoundedTextFromUri(
    context: Context,
    uri: Uri,
    maxBytes: Int
): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(8192)
            var total = 0
            while (true) {
                val read = stream.read(buf)
                if (read == -1) break
                total += read
                if (total > maxBytes) return null
                out.write(buf, 0, read)
            }
            val bytes = out.toByteArray()
            val decoded = when {
                bytes.size >= 3 &&
                    bytes[0] == 0xEF.toByte() &&
                    bytes[1] == 0xBB.toByte() &&
                    bytes[2] == 0xBF.toByte() ->
                    String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
                bytes.size >= 2 &&
                    bytes[0] == 0xFF.toByte() &&
                    bytes[1] == 0xFE.toByte() ->
                    String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
                bytes.size >= 2 &&
                    bytes[0] == 0xFE.toByte() &&
                    bytes[1] == 0xFF.toByte() ->
                    String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
                else -> String(bytes, Charsets.UTF_8)
            }
            decoded.trimStart('\uFEFF')
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ThemePaletteChip(
    label: String,
    swatch: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else ext.glassInputBg,
        border = BorderStroke(
            width = if (selected) 1.2.dp else 0.8.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border.copy(alpha = 0.65f)
        ),
        modifier = modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .border(0.7.dp, Color.White.copy(alpha = 0.7f), CircleShape)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SalarixBackdrop(
    isDarkTheme: Boolean,
    palette: AppThemePalette
) {
    val ext = LocalFinanceColors.current
    val veilBrush = remember(ext.backdropVeilTop, ext.backdropVeilMid, ext.backdropVeilBottom) {
        Brush.verticalGradient(
            colors = listOf(ext.backdropVeilTop, ext.backdropVeilMid, ext.backdropVeilBottom)
        )
    }
    Crossfade(
        targetState = isDarkTheme to palette,
        animationSpec = tween(durationMillis = 320),
        label = "salarix_backdrop"
    ) { (dark, pal) ->
        val colorFilter = remember(pal) {
            if (pal == AppThemePalette.SLATE_BLUE) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.06f) })
            } else {
                null
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(
                    id = if (dark) R.drawable.img_app_bg_dark else R.drawable.img_app_bg_light
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(veilBrush)
            )
        }
    }
}
