package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesManager
import com.example.data.model.AutoLockTimeout
import com.example.data.model.ClipboardClearTimeout
import com.example.data.model.ExportFormat
import com.example.data.model.ItemType
import com.example.data.model.LibraryCategory
import com.example.data.model.MediaPayload
import com.example.data.model.SortOption
import com.example.data.model.StorageStats
import com.example.data.model.SunSpotPromo
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.data.repository.VaultRepository
import com.example.data.security.PinManager
import com.example.data.security.PinVerificationResult
import com.example.data.security.SecureClipboard
import com.example.data.storage.ExportImportManager
import com.example.data.storage.LocalMediaStorage
import com.example.di.AppContainer
import com.example.ui.components.SunSpotData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val selectedCategory: LibraryCategory = LibraryCategory.ALL,
    val sortOption: SortOption = SortOption.MODIFIED_DESC,
    val searchQuery: String = "",
    val selectedIds: Set<String> = emptySet(),
    val filteredItems: List<VaultItem> = emptyList()
)

class VaultViewModel(
    private val repository: VaultRepository,
    private val preferencesManager: PreferencesManager,
    private val pinManager: PinManager,
    val secureClipboard: SecureClipboard,
    val mediaStorage: LocalMediaStorage,
    val exportImportManager: ExportImportManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    val allItems: StateFlow<List<VaultItem>> = repository.allItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _libraryCategory = MutableStateFlow(LibraryCategory.ALL)
    private val _librarySort = MutableStateFlow(SortOption.MODIFIED_DESC)
    private val _librarySearch = MutableStateFlow("")
    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())

    val libraryState: StateFlow<LibraryUiState> = combine(
        allItems,
        _libraryCategory,
        _librarySort,
        _librarySearch,
        _selectedIds
    ) { items, category, sort, query, selected ->
        val filtered = items.filter { item ->
            val matchesCategory = when (category) {
                LibraryCategory.ALL -> !item.isArchived
                LibraryCategory.TEXT -> !item.isArchived && item.type == ItemType.TEXT_NOTE
                LibraryCategory.DOCUMENTS -> !item.isArchived && item.type == ItemType.DOCUMENT
                LibraryCategory.CODE -> !item.isArchived && item.type == ItemType.CODE_SNIPPET
                LibraryCategory.IMAGES -> !item.isArchived && item.type == ItemType.IMAGE
                LibraryCategory.VIDEOS -> !item.isArchived && item.type == ItemType.VIDEO
                LibraryCategory.PASSWORDS -> !item.isArchived && item.type == ItemType.PASSWORD
                LibraryCategory.API_KEYS -> !item.isArchived && item.type == ItemType.API_KEY
                LibraryCategory.CREDENTIALS -> !item.isArchived && item.type == ItemType.CREDENTIAL
                LibraryCategory.ENV_VARS -> !item.isArchived && item.type == ItemType.ENV_VAR
                LibraryCategory.FAVORITES -> !item.isArchived && item.isFavorite
                LibraryCategory.ARCHIVED -> item.isArchived
            }
            matchesCategory && matchesQueryRespectingSecurity(item, query)
        }.let { list ->
            when (sort) {
                SortOption.MODIFIED_DESC -> list.sortedWith(compareByDescending<VaultItem> { it.isPinned }.thenByDescending { it.updatedAt })
                SortOption.CREATED_DESC -> list.sortedByDescending { it.createdAt }
                SortOption.CREATED_ASC -> list.sortedBy { it.createdAt }
                SortOption.TITLE_ASC -> list.sortedBy { it.title.lowercase() }
                SortOption.TITLE_DESC -> list.sortedByDescending { it.title.lowercase() }
            }
        }
        LibraryUiState(
            selectedCategory = category,
            sortOption = sort,
            searchQuery = query,
            selectedIds = selected,
            filteredItems = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _isVerifyingPin = MutableStateFlow(false)
    val isVerifyingPin: StateFlow<Boolean> = _isVerifyingPin.asStateFlow()

    private val _sunSpotPopup = MutableStateFlow<SunSpotPromo?>(null)
    val sunSpotPopup: StateFlow<SunSpotPromo?> = _sunSpotPopup.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _activeEditorItem = MutableStateFlow<VaultItem?>(null)
    val activeEditorItem: StateFlow<VaultItem?> = _activeEditorItem.asStateFlow()

    private var lastBackgroundTimestampMs: Long = 0L

    init {
        viewModelScope.launch {
            preferencesManager.preferencesFlow.collect { prefs ->
                if (!_prefsLoaded.value) {
                    _prefsLoaded.value = true
                    if (!prefs.onboardingCompleted) {
                        _isVaultUnlocked.value = true
                    } else {
                        maybeShowSunSpotPopup(prefs)
                    }
                }
            }
        }
        refreshStorageStats()
    }

    fun onAppBackgrounded() {
        lastBackgroundTimestampMs = System.currentTimeMillis()
    }

    fun onAppResumed() {
        val prefs = preferences.value
        if (!prefs.onboardingCompleted) return
        val timeout = prefs.autoLockTimeout
        if (timeout.seconds >= 0 && lastBackgroundTimestampMs > 0L) {
            val elapsedMs = System.currentTimeMillis() - lastBackgroundTimestampMs
            if (elapsedMs >= timeout.seconds * 1000L) {
                _isVaultUnlocked.value = false
            }
        }
    }

    fun lockVaultNow() {
        _isVaultUnlocked.value = false
    }

    fun unlockWithBiometric() {
        _pinError.value = null
        _isVaultUnlocked.value = true
    }

    fun verifyPinAndUnlock(candidate: String, onSuccess: () -> Unit = {}) {
        if (_isVerifyingPin.value) return
        viewModelScope.launch {
            _isVerifyingPin.value = true
            _pinError.value = null
            try {
                when (val res = pinManager.verifyPin(candidate)) {
                    PinVerificationResult.Success -> {
                        _pinError.value = null
                        _isVaultUnlocked.value = true
                        onSuccess()
                    }
                    is PinVerificationResult.Invalid -> {
                        _pinError.value = "Incorrect PIN. ${res.attemptsRemaining} attempt${if (res.attemptsRemaining == 1) "" else "s"} left."
                    }
                    is PinVerificationResult.LockedOut -> {
                        _pinError.value = "Too many attempts. Try again in ${res.remainingSeconds}s."
                    }
                    PinVerificationResult.NotConfigured -> {
                        _pinError.value = null
                        _isVaultUnlocked.value = true
                        onSuccess()
                    }
                }
            } finally {
                _isVerifyingPin.value = false
            }
        }
    }

    suspend fun verifyPinSuspend(candidate: String): PinVerificationResult =
        pinManager.verifyPin(candidate)

    fun clearPinError() {
        _pinError.value = null
    }

    fun completeOnboarding(
        pin: String,
        enableBiometric: Boolean,
        blockScreenshots: Boolean,
        firstName: String = "",
        lastName: String = "",
        usageGoals: Set<String> = emptySet(),
        preferredStyle: String = "Rich Notes"
    ) {
        viewModelScope.launch {
            val saved = pinManager.setInitialPin(pin)
            if (saved) {
                preferencesManager.setUserName(firstName, lastName)
                preferencesManager.setOnboardingProfile(usageGoals, preferredStyle)
                preferencesManager.setBiometricEnabled(enableBiometric)
                preferencesManager.setScreenshotsBlocked(blockScreenshots)
                preferencesManager.setOnboardingCompleted(true)
                _isVaultUnlocked.value = true
                val greetingName = lastName.trim().ifBlank { firstName.trim() }
                _toastEvents.emit(
                    if (greetingName.isNotBlank()) "Welcome to NoteSun, $greetingName!"
                    else "Welcome to NoteSun. Your vault is ready."
                )
            } else {
                _toastEvents.emit("Please enter a valid 4–8 digit PIN.")
            }
        }
    }

    fun changePin(currentPin: String, newPin: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (!pinManager.isValidPinFormat(newPin)) {
                onResult(false, "New PIN must be 4 to 8 digits.")
                return@launch
            }
            val ok = pinManager.changePin(currentPin, newPin)
            if (ok) {
                onResult(true, "Vault PIN updated.")
                _toastEvents.emit("Vault PIN updated successfully.")
            } else {
                onResult(false, "Current PIN is incorrect.")
            }
        }
    }

    fun updateHomeSearch(query: String) {
        _homeSearchQuery.value = query
    }

    fun searchHomeItems(items: List<VaultItem>, query: String): List<VaultItem> {
        return items.filter { !it.isArchived && matchesQueryRespectingSecurity(it, query) }
    }

    /**
     * Respects encryption restrictions: locked/encrypted entries only match on
     * metadata (title, description, tags, category label), never decrypted payloads.
     */
    private fun matchesQueryRespectingSecurity(item: VaultItem, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        if (item.title.lowercase().contains(q)) return true
        if (item.description.lowercase().contains(q)) return true
        if (item.type.displayName.lowercase().contains(q)) return true
        if (item.tags.any { it.lowercase().contains(q) }) return true
        if (item.codeLanguage.lowercase().contains(q)) return true
        if (!item.isLocked && item.previewSnippet.lowercase().contains(q)) return true
        return false
    }

    fun setLibraryCategory(category: LibraryCategory) {
        _libraryCategory.value = category
    }

    fun setLibrarySort(sortOption: SortOption) {
        _librarySort.value = sortOption
    }

    fun setLibrarySearch(query: String) {
        _librarySearch.value = query
    }

    fun toggleSelection(id: String) {
        val current = _selectedIds.value.toMutableSet()
        if (!current.add(id)) current.remove(id)
        _selectedIds.value = current
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    fun loadItemForEditor(id: String, onLoaded: (VaultItem?) -> Unit) {
        viewModelScope.launch {
            val item = repository.getDecryptedItem(id)
            if (item != null) {
                repository.touchAccessed(item.id)
            }
            _activeEditorItem.value = item
            onLoaded(item)
        }
    }

    fun clearActiveEditorItem() {
        _activeEditorItem.value = null
    }

    fun saveVaultItem(item: VaultItem, showToast: Boolean = false, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveItem(item)
            refreshStorageStats()
            if (showToast) _toastEvents.emit("Saved to local vault.")
            onSaved()
        }
    }

    fun duplicateItem(id: String, onDuplicated: (VaultItem?) -> Unit = {}) {
        viewModelScope.launch {
            val copy = repository.duplicateItem(id)
            refreshStorageStats()
            if (copy != null) _toastEvents.emit("Duplicated \"${copy.title}\".")
            onDuplicated(copy)
        }
    }

    fun togglePin(item: VaultItem) {
        viewModelScope.launch {
            repository.togglePin(item.id, !item.isPinned)
        }
    }

    fun toggleFavorite(item: VaultItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun toggleArchived(item: VaultItem) {
        viewModelScope.launch {
            val next = !item.isArchived
            repository.toggleArchived(item.id, next)
            _toastEvents.emit(if (next) "Moved to Archive." else "Restored from Archive.")
        }
    }

    fun deleteItem(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteItem(id)
            refreshStorageStats()
            _toastEvents.emit("Deleted permanently.")
            onDone()
        }
    }

    fun deleteSelectedItems() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteItems(ids)
            _selectedIds.value = emptySet()
            refreshStorageStats()
            _toastEvents.emit("Deleted ${ids.size} items.")
        }
    }

    fun archiveSelectedItems() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { repository.toggleArchived(it, true) }
            _selectedIds.value = emptySet()
            _toastEvents.emit("Archived ${ids.size} items.")
        }
    }

    fun importMediaUri(
        uri: Uri,
        requestedType: ItemType,
        onImported: (VaultItem) -> Unit
    ) {
        viewModelScope.launch {
            val result = mediaStorage.importFromUri(uri)
            result.onSuccess { media: MediaPayload ->
                val resolvedType = when {
                    media.mimeType.startsWith("image/") -> ItemType.IMAGE
                    media.mimeType.startsWith("video/") -> ItemType.VIDEO
                    else -> requestedType
                }
                val item = VaultItem(
                    title = media.originalFileName.substringBeforeLast('.').ifBlank { resolvedType.displayName },
                    description = "",
                    type = resolvedType,
                    isLocked = false,
                    mediaPath = media.localRelativePath,
                    mediaMimeType = media.mimeType,
                    mediaSizeBytes = media.sizeBytes,
                    originalFileName = media.originalFileName,
                    rawPayloadJson = VaultItemSerializer.encodeMedia(media),
                    previewSnippet = "${media.originalFileName} · ${ExportImportManager.formatBytes(media.sizeBytes)}"
                )
                repository.saveItem(item)
                refreshStorageStats()
                _toastEvents.emit("Imported privately into NoteSun.")
                onImported(item)
            }.onFailure { err ->
                _toastEvents.emit(err.message ?: "Failed to import file.")
            }
        }
    }

    fun exportItemsToUri(
        uri: Uri,
        itemIds: List<String>,
        format: ExportFormat,
        backupPassword: String = "",
        exportAll: Boolean = false
    ) {
        viewModelScope.launch {
            val items = if (exportAll) {
                repository.getAllDecryptedItems()
            } else {
                repository.getDecryptedItems(itemIds)
            }
            if (items.isEmpty()) {
                _toastEvents.emit("No items to export.")
                return@launch
            }
            exportImportManager.exportToUri(uri, items, format, backupPassword)
                .onSuccess { msg -> _toastEvents.emit(msg) }
                .onFailure { err -> _toastEvents.emit(err.message ?: "Export failed.") }
        }
    }

    fun restoreEncryptedBackup(uri: Uri, password: String) {
        viewModelScope.launch {
            exportImportManager.importEncryptedBackup(uri, password)
                .onSuccess { items ->
                    repository.restoreItems(items)
                    refreshStorageStats()
                    _toastEvents.emit("Restored ${items.size} items from encrypted backup.")
                }
                .onFailure {
                    _toastEvents.emit("Restore failed. Check your backup file and password.")
                }
        }
    }

    suspend fun getExportItems(itemIds: List<String>, exportAll: Boolean): List<VaultItem> {
        return if (exportAll) repository.getAllDecryptedItems() else repository.getDecryptedItems(itemIds)
    }

    fun copyText(label: String, text: String, isSensitive: Boolean) {
        val timeoutSec = preferences.value.clipboardClearTimeout.seconds
        secureClipboard.copyText(label, text, isSensitive, timeoutSec)
        val suffix = if (isSensitive && timeoutSec > 0) " (auto-clears in ${timeoutSec}s)" else ""
        _toastEvents.tryEmit("Copied $label$suffix")
    }

    // Preferences setters
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch { preferencesManager.setBiometricEnabled(enabled) }
    fun setDefaultLockSensitive(enabled: Boolean) = viewModelScope.launch { preferencesManager.setDefaultLockSensitive(enabled) }
    fun setScreenshotsBlocked(blocked: Boolean) = viewModelScope.launch { preferencesManager.setScreenshotsBlocked(blocked) }
    fun setAutoLockTimeout(timeout: AutoLockTimeout) = viewModelScope.launch { preferencesManager.setAutoLockTimeout(timeout) }
    fun setClipboardClearTimeout(timeout: ClipboardClearTimeout) = viewModelScope.launch { preferencesManager.setClipboardClearTimeout(timeout) }
    fun setDefaultFontSize(sizeSp: Int) = viewModelScope.launch { preferencesManager.setDefaultEditorFontSize(sizeSp) }
    fun setDefaultExportFormat(format: ExportFormat) = viewModelScope.launch { preferencesManager.setDefaultExportFormat(format) }
    fun setSunSpotEnabled(enabled: Boolean) = viewModelScope.launch { preferencesManager.setSunSpotEnabled(enabled) }
    fun setUserName(firstName: String, lastName: String) = viewModelScope.launch { preferencesManager.setUserName(firstName, lastName) }
    fun setOnboardingProfile(goals: Set<String>, style: String) = viewModelScope.launch { preferencesManager.setOnboardingProfile(goals, style) }
    fun saveCustomEditorColor(hex: String) = viewModelScope.launch { preferencesManager.saveCustomColor(hex) }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageStats.value = repository.getStorageStats()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            val cleared = mediaStorage.clearCache()
            refreshStorageStats()
            _toastEvents.emit("Cleared ${ExportImportManager.formatBytes(cleared)} of temporary cache.")
        }
    }

    fun wipeAllLocalData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.wipeAllData()
            preferencesManager.clearAllPreferences()
            _selectedIds.value = emptySet()
            refreshStorageStats()
            _toastEvents.emit("All local NoteSun data has been permanently erased.")
            onComplete()
        }
    }

    private fun maybeShowSunSpotPopup(prefs: UserPreferences) {
        if (!prefs.sunSpotEnabled) return
        if (prefs.sunSpotShownCount >= SunSpotData.MAX_AUTO_POPUPS_PER_INSTALL) return
        val now = System.currentTimeMillis()
        if (prefs.sunSpotLastShownMs == 0L) return // Never interrupt first session immediately
        if (now - prefs.sunSpotLastShownMs < SunSpotData.COOLDOWN_MS) return
        val promo = SunSpotData.promotions[prefs.sunSpotShownCount % SunSpotData.promotions.size]
        _sunSpotPopup.value = promo
        viewModelScope.launch { preferencesManager.recordSunSpotShown(now) }
    }

    fun triggerSunSpotRecordInitial() {
        viewModelScope.launch {
            if (preferences.value.sunSpotLastShownMs == 0L) {
                preferencesManager.recordSunSpotShown(System.currentTimeMillis())
            }
        }
    }

    fun dismissSunSpotPopup() {
        _sunSpotPopup.value = null
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VaultViewModel(
                repository = container.vaultRepository,
                preferencesManager = container.preferencesManager,
                pinManager = container.pinManager,
                secureClipboard = container.secureClipboard,
                mediaStorage = container.mediaStorage,
                exportImportManager = container.exportImportManager
            ) as T
        }
    }
}
