package com.example.di

import android.content.Context
import com.example.data.local.NoteSunDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.VaultRepository
import com.example.data.security.CryptoEngine
import com.example.data.security.PinManager
import com.example.data.security.SecureClipboard
import com.example.data.storage.ExportImportManager
import com.example.data.storage.LocalMediaStorage

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: NoteSunDatabase by lazy { NoteSunDatabase.getInstance(appContext) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(appContext) }
    val cryptoEngine: CryptoEngine by lazy { CryptoEngine() }
    val pinManager: PinManager by lazy { PinManager(preferencesManager, cryptoEngine) }
    val secureClipboard: SecureClipboard by lazy { SecureClipboard(appContext) }
    val mediaStorage: LocalMediaStorage by lazy { LocalMediaStorage(appContext) }
    val exportImportManager: ExportImportManager by lazy { ExportImportManager(appContext, cryptoEngine) }
    val vaultRepository: VaultRepository by lazy {
        VaultRepository(
            context = appContext,
            vaultDao = database.vaultDao(),
            cryptoEngine = cryptoEngine,
            mediaStorage = mediaStorage
        )
    }
}
