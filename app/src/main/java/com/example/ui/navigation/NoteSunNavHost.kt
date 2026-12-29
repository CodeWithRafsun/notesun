package com.example.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ExportFormat
import com.example.data.model.ItemType
import com.example.data.model.LibraryCategory
import com.example.data.model.VaultItem
import com.example.data.security.BiometricHelper
import com.example.data.security.PinVerificationResult
import com.example.ui.components.KeownAssistantSheet
import com.example.ui.components.PinVerificationOverlay
import com.example.ui.components.SunSpotPopupDialog
import com.example.ui.screens.about.AboutScreen
import com.example.ui.screens.create.CreateItemBottomSheet
import com.example.ui.screens.editor.CodeEditorScreen
import com.example.ui.screens.editor.MediaItemScreen
import com.example.ui.screens.editor.RichNoteEditorScreen
import com.example.ui.screens.editor.SecureItemEditorScreen
import com.example.ui.screens.export.ExportBottomSheet
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.viewmodel.VaultViewModel
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val EDITOR = "editor/{itemType}?itemId={itemId}"

    fun editor(type: ItemType, itemId: String? = null): String =
        if (itemId != null) "editor/${type.name}?itemId=$itemId" else "editor/${type.name}"
}

/**
 * Navigation host redesigned around design.md (NO bottom navigation bar!).
 * Home is the hub with header buttons for Settings & Sparkle quick menu
 * (Library, About/CodeSun, Lock Vault), outline funnel to full Library,
 * and centered floating orange pill FAB opening the Create sheet.
 */
@Composable
fun NoteSunMainShell(
    viewModel: VaultViewModel,
    onSensitiveScreenVisible: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val homeSearch by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val sunSpotPopup by viewModel.sunSpotPopup.collectAsStateWithLifecycle()
    val activeEditorItem by viewModel.activeEditorItem.collectAsStateWithLifecycle()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME
    val isHome = currentRoute == Routes.HOME

    var showCreateSheet by remember { mutableStateOf(false) }
    var showKeownSheet by remember { mutableStateOf(false) }

    var pendingItemToOpen by remember { mutableStateOf<VaultItem?>(null) }
    var gatePinError by remember { mutableStateOf<String?>(null) }
    var isGateVerifying by remember { mutableStateOf(false) }

    var showExportSheet by remember { mutableStateOf(false) }
    var exportItemIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var exportAllMode by remember { mutableStateOf(false) }
    var exportIncludesSensitive by remember { mutableStateOf(false) }
    var pendingExportFormat by remember { mutableStateOf(ExportFormat.PDF) }
    var pendingExportPassword by remember { mutableStateOf("") }
    var awaitingPinForExport by remember { mutableStateOf(false) }
    var restorePasswordPending by remember { mutableStateOf("") }

    val biometricAvailable = remember(context) { BiometricHelper.isBiometricAvailable(context) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.triggerSunSpotRecordInitial()
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportItemsToUri(
                uri = uri,
                itemIds = exportItemIds,
                format = pendingExportFormat,
                backupPassword = pendingExportPassword,
                exportAll = exportAllMode
            )
            pendingExportPassword = ""
        }
    }

    val restoreDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null && restorePasswordPending.isNotBlank()) {
            viewModel.restoreEncryptedBackup(uri, restorePasswordPending)
            restorePasswordPending = ""
        }
    }

    fun launchSafExport(format: ExportFormat, password: String) {
        pendingExportFormat = format
        pendingExportPassword = password
        scope.launch {
            val items = viewModel.getExportItems(exportItemIds, exportAllMode)
            val suggested = viewModel.exportImportManager.suggestedFileName(items, format)
            createDocumentLauncher.launch(suggested)
        }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun sendEmail(address: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address")).apply {
                putExtra(Intent.EXTRA_SUBJECT, "NoteSun Feedback")
            }
            context.startActivity(intent)
        }
    }

    fun handleItemClick(item: VaultItem) {
        if (item.isLocked) {
            pendingItemToOpen = item
            gatePinError = null
        } else {
            viewModel.loadItemForEditor(item.id) {
                navController.navigate(Routes.editor(item.type, item.id))
            }
        }
    }

    fun startExportFlow(ids: List<String>, all: Boolean) {
        exportItemIds = ids
        exportAllMode = all
        exportIncludesSensitive = if (all) {
            allItems.any { it.isLocked || it.type.isSensitiveByDefault }
        } else {
            allItems.filter { it.id in ids }.any { it.isLocked || it.type.isSensitiveByDefault }
        }
        showExportSheet = true
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (isHome) 92.dp else 12.dp)
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(Routes.HOME) {
                    DisposableEffect(Unit) { onSensitiveScreenVisible(false); onDispose {} }
                    HomeScreen(
                        allItems = allItems,
                        searchQuery = homeSearch,
                        userLastName = preferences.greetingLastName,
                        onOpenKeown = { showKeownSheet = true },
                        onSearchChange = viewModel::updateHomeSearch,
                        onItemClick = ::handleItemClick,
                        onCreateClick = { showCreateSheet = true },
                        onCreateTypeClick = { type ->
                            viewModel.clearActiveEditorItem()
                            navController.navigate(Routes.editor(type, null))
                        },
                        onOpenLibrary = { cat ->
                            if (cat != null) viewModel.setLibraryCategory(cat)
                            navController.navigate(Routes.LIBRARY)
                        },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenAbout = { navController.navigate(Routes.ABOUT) },
                        onLockVault = viewModel::lockVaultNow
                    )
                }

                composable(Routes.LIBRARY) {
                    DisposableEffect(Unit) { onSensitiveScreenVisible(false); onDispose {} }
                    LibraryScreen(
                        state = libraryState,
                        onCategorySelected = viewModel::setLibraryCategory,
                        onSortSelected = viewModel::setLibrarySort,
                        onSearchChange = viewModel::setLibrarySearch,
                        onItemClick = ::handleItemClick,
                        onToggleSelect = viewModel::toggleSelection,
                        onClearSelection = viewModel::clearSelection,
                        onBatchExport = { ids -> startExportFlow(ids, all = false) },
                        onBatchArchive = viewModel::archiveSelectedItems,
                        onBatchDelete = viewModel::deleteSelectedItems,
                        onCreateClick = { showCreateSheet = true },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    DisposableEffect(Unit) {
                        viewModel.refreshStorageStats()
                        onSensitiveScreenVisible(false)
                        onDispose {}
                    }
                    SettingsScreen(
                        preferences = preferences,
                        storageStats = storageStats,
                        biometricAvailable = biometricAvailable,
                        onThemeChange = viewModel::setThemeMode,
                        onChangePin = viewModel::changePin,
                        onBiometricChange = viewModel::setBiometricEnabled,
                        onDefaultLockChange = viewModel::setDefaultLockSensitive,
                        onScreenshotBlockChange = viewModel::setScreenshotsBlocked,
                        onAutoLockChange = viewModel::setAutoLockTimeout,
                        onClipboardTimeoutChange = viewModel::setClipboardClearTimeout,
                        onDefaultFontSizeChange = viewModel::setDefaultFontSize,
                        onDefaultExportFormatChange = viewModel::setDefaultExportFormat,
                        onSunSpotChange = viewModel::setSunSpotEnabled,
                        onBackupAllClick = { startExportFlow(emptyList(), all = true) },
                        onRestoreBackupClick = { pw ->
                            restorePasswordPending = pw
                            restoreDocumentLauncher.launch(arrayOf("application/zip", "*/*"))
                        },
                        onClearCache = viewModel::clearCache,
                        onWipeAllData = { viewModel.wipeAllLocalData() },
                        onUpdateUserName = viewModel::setUserName,
                        onOpenAbout = { navController.navigate(Routes.ABOUT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ABOUT) {
                    DisposableEffect(Unit) { onSensitiveScreenVisible(false); onDispose {} }
                    AboutScreen(
                        showSunSpotPromos = preferences.sunSpotEnabled,
                        onOpenUrl = ::openExternalUrl,
                        onSendEmail = ::sendEmail,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.EDITOR,
                    arguments = listOf(
                        navArgument("itemType") { type = NavType.StringType },
                        navArgument("itemId") { type = NavType.StringType; nullable = true; defaultValue = null }
                    )
                ) { entry ->
                    val type = ItemType.fromName(entry.arguments?.getString("itemType") ?: ItemType.TEXT_NOTE.name)
                    val itemId = entry.arguments?.getString("itemId")
                    val existing = remember(itemId, activeEditorItem?.id) {
                        if (itemId != null && activeEditorItem?.id == itemId) activeEditorItem else null
                    }

                    DisposableEffect(type, existing?.isLocked) {
                        val isSensitive = type.isSensitiveByDefault || existing?.isLocked == true
                        onSensitiveScreenVisible(isSensitive)
                        onDispose { onSensitiveScreenVisible(false) }
                    }

                    when (type) {
                        ItemType.TEXT_NOTE -> RichNoteEditorScreen(
                            existingItem = existing,
                            defaultFontSizeSp = preferences.defaultEditorFontSizeSp,
                            recentCustomColors = preferences.customColorsHex,
                            onSaveCustomColor = viewModel::saveCustomEditorColor,
                            onSave = { item, toast -> viewModel.saveVaultItem(item, toast) },
                            onDuplicate = { id ->
                                viewModel.duplicateItem(id) { navController.popBackStack() }
                            },
                            onDelete = { id -> viewModel.deleteItem(id) { navController.popBackStack() } },
                            onExport = { item -> startExportFlow(listOf(item.id), all = false) },
                            onBack = {
                                viewModel.clearActiveEditorItem()
                                navController.popBackStack()
                            }
                        )
                        ItemType.CODE_SNIPPET -> CodeEditorScreen(
                            existingItem = existing,
                            onSave = { item, toast -> viewModel.saveVaultItem(item, toast) },
                            onCopyCode = { code -> viewModel.copyText("code snippet", code, isSensitive = false) },
                            onDuplicate = { id -> viewModel.duplicateItem(id) { navController.popBackStack() } },
                            onDelete = { id -> viewModel.deleteItem(id) { navController.popBackStack() } },
                            onExport = { item -> startExportFlow(listOf(item.id), all = false) },
                            onBack = {
                                viewModel.clearActiveEditorItem()
                                navController.popBackStack()
                            }
                        )
                        ItemType.IMAGE, ItemType.VIDEO, ItemType.DOCUMENT -> MediaItemScreen(
                            requestedType = type,
                            existingItem = existing,
                            mediaStorage = viewModel.mediaStorage,
                            onImportUri = { uri, reqType ->
                                viewModel.importMediaUri(uri, reqType) { imported ->
                                    viewModel.loadItemForEditor(imported.id) {
                                        navController.navigate(Routes.editor(imported.type, imported.id)) {
                                            popUpTo(Routes.EDITOR) { inclusive = true }
                                        }
                                    }
                                }
                            },
                            onSave = { item, toast -> viewModel.saveVaultItem(item, toast) },
                            onDelete = { id -> viewModel.deleteItem(id) { navController.popBackStack() } },
                            onBack = {
                                viewModel.clearActiveEditorItem()
                                navController.popBackStack()
                            }
                        )
                        ItemType.PASSWORD, ItemType.API_KEY, ItemType.CREDENTIAL, ItemType.ENV_VAR, ItemType.OTHER_SECURE ->
                            SecureItemEditorScreen(
                                itemType = type,
                                existingItem = existing,
                                onSave = { item, toast -> viewModel.saveVaultItem(item, toast) },
                                onCopyField = { label, value -> viewModel.copyText(label, value, isSensitive = true) },
                                onDelete = { id -> viewModel.deleteItem(id) { navController.popBackStack() } },
                                onExport = { item -> startExportFlow(listOf(item.id), all = false) },
                                onBack = {
                                    viewModel.clearActiveEditorItem()
                                    navController.popBackStack()
                                }
                            )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateItemBottomSheet(
            onDismiss = { showCreateSheet = false },
            onSelectType = { type ->
                showCreateSheet = false
                viewModel.clearActiveEditorItem()
                navController.navigate(Routes.editor(type, null))
            }
        )
    }

    if (showExportSheet) {
        val count = if (exportAllMode) allItems.size else exportItemIds.size
        ExportBottomSheet(
            itemCount = count,
            includesSensitive = exportIncludesSensitive,
            defaultFormat = preferences.defaultExportFormat,
            onDismiss = { showExportSheet = false },
            onProceedExport = { format, password ->
                showExportSheet = false
                pendingExportFormat = format
                pendingExportPassword = password
                if (exportIncludesSensitive) {
                    awaitingPinForExport = true
                    gatePinError = null
                } else {
                    launchSafExport(format, password)
                }
            }
        )
    }

    if (showKeownSheet) {
        KeownAssistantSheet(
            preferences = preferences,
            allItems = allItems,
            onDismiss = { showKeownSheet = false },
            onCreateType = { type ->
                viewModel.clearActiveEditorItem()
                navController.navigate(Routes.editor(type, null))
            },
            onOpenLibrary = { cat ->
                viewModel.setLibraryCategory(cat)
                navController.navigate(Routes.LIBRARY)
            },
            onOpenBackupSettings = { navController.navigate(Routes.SETTINGS) },
            onLockVault = viewModel::lockVaultNow
        )
    }

    if (pendingItemToOpen != null) {
        val target = pendingItemToOpen!!
        val activity = context as? FragmentActivity
        PinVerificationOverlay(
            title = "Unlock Protected Item",
            subtitle = "Verify PIN to view \"${target.title}\"",
            errorMessage = gatePinError,
            isVerifying = isGateVerifying,
            showBiometric = preferences.biometricEnabled && biometricAvailable && activity != null,
            dismissible = true,
            onBiometricClick = {
                if (activity != null) {
                    BiometricHelper.authenticate(
                        activity = activity,
                        onSuccess = {
                            pendingItemToOpen = null
                            viewModel.loadItemForEditor(target.id) {
                                navController.navigate(Routes.editor(target.type, target.id))
                            }
                        },
                        onError = { gatePinError = it }
                    )
                }
            },
            onVerify = { pin ->
                if (isGateVerifying) return@PinVerificationOverlay
                scope.launch {
                    isGateVerifying = true
                    gatePinError = null
                    try {
                        when (val res = viewModel.verifyPinSuspend(pin)) {
                            PinVerificationResult.Success, PinVerificationResult.NotConfigured -> {
                                gatePinError = null
                                pendingItemToOpen = null
                                viewModel.loadItemForEditor(target.id) {
                                    navController.navigate(Routes.editor(target.type, target.id))
                                }
                            }
                            is PinVerificationResult.Invalid -> gatePinError = "Incorrect PIN (${res.attemptsRemaining} left)"
                            is PinVerificationResult.LockedOut -> gatePinError = "Locked out. Retry in ${res.remainingSeconds}s"
                        }
                    } finally {
                        isGateVerifying = false
                    }
                }
            },
            onDismiss = { pendingItemToOpen = null; gatePinError = null; isGateVerifying = false }
        )
    }

    if (awaitingPinForExport) {
        PinVerificationOverlay(
            title = "Authorize Sensitive Export",
            subtitle = "Verify your Vault PIN before exporting encrypted items.",
            errorMessage = gatePinError,
            isVerifying = isGateVerifying,
            dismissible = true,
            onVerify = { pin ->
                if (isGateVerifying) return@PinVerificationOverlay
                scope.launch {
                    isGateVerifying = true
                    gatePinError = null
                    try {
                        when (val res = viewModel.verifyPinSuspend(pin)) {
                            PinVerificationResult.Success, PinVerificationResult.NotConfigured -> {
                                gatePinError = null
                                awaitingPinForExport = false
                                launchSafExport(pendingExportFormat, pendingExportPassword)
                            }
                            is PinVerificationResult.Invalid -> gatePinError = "Incorrect PIN (${res.attemptsRemaining} left)"
                            is PinVerificationResult.LockedOut -> gatePinError = "Locked out. Retry in ${res.remainingSeconds}s"
                        }
                    } finally {
                        isGateVerifying = false
                    }
                }
            },
            onDismiss = { awaitingPinForExport = false; gatePinError = null; isGateVerifying = false }
        )
    }

    if (sunSpotPopup != null && isHome) {
        SunSpotPopupDialog(
            promo = sunSpotPopup!!,
            onOpenUrl = ::openExternalUrl,
            onDismiss = viewModel::dismissSunSpotPopup
        )
    }
}
