package com.example.data.repository

import android.content.Context
import com.example.data.local.NoteSunDatabase
import com.example.data.local.VaultDao
import com.example.data.local.VaultItemEntity
import com.example.data.model.ItemType
import com.example.data.model.StorageStats
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.data.security.CryptoEngine
import com.example.data.storage.LocalMediaStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class VaultRepository(
    private val context: Context,
    private val vaultDao: VaultDao,
    private val cryptoEngine: CryptoEngine,
    private val mediaStorage: LocalMediaStorage
) {

    /**
     * Reactive stream of vault metadata + non-sensitive payloads.
     * Locked / encrypted payloads remain encrypted until explicitly opened via [getDecryptedItem].
     */
    val allItemsFlow: Flow<List<VaultItem>> = vaultDao.observeAll().map { entities ->
        entities.map { entity ->
            if (entity.isPayloadEncrypted) {
                entity.toDomain(rawPayload = "")
            } else {
                entity.toDomain(rawPayload = entity.payloadData)
            }
        }
    }

    suspend fun getDecryptedItem(id: String): VaultItem? = withContext(Dispatchers.IO) {
        val entity = vaultDao.getById(id) ?: return@withContext null
        val decrypted = if (entity.isPayloadEncrypted) {
            cryptoEngine.decrypt(entity.payloadData).orEmpty()
        } else {
            entity.payloadData
        }
        entity.toDomain(rawPayload = decrypted)
    }

    suspend fun getDecryptedItems(ids: List<String>): List<VaultItem> = withContext(Dispatchers.IO) {
        ids.mapNotNull { getDecryptedItem(it) }
    }

    suspend fun getAllDecryptedItems(): List<VaultItem> = withContext(Dispatchers.IO) {
        vaultDao.getAllOnce().map { entity ->
            val payload = if (entity.isPayloadEncrypted) {
                cryptoEngine.decrypt(entity.payloadData).orEmpty()
            } else {
                entity.payloadData
            }
            entity.toDomain(rawPayload = payload)
        }
    }

    suspend fun saveItem(item: VaultItem) = withContext(Dispatchers.IO) {
        val shouldEncrypt = item.isLocked || item.type.isSensitiveByDefault
        val storedPayload = if (shouldEncrypt && item.rawPayloadJson.isNotEmpty()) {
            cryptoEngine.encrypt(item.rawPayloadJson)
        } else {
            item.rawPayloadJson
        }
        val safePreview = if (shouldEncrypt) {
            "Encrypted · Unlock with PIN to view"
        } else {
            buildPreviewSnippet(item)
        }

        val entity = VaultItemEntity(
            id = item.id,
            title = item.title.ifBlank { "Untitled ${item.type.displayName}" },
            description = item.description,
            type = item.type.name,
            tagsJson = VaultItemSerializer.encodeTags(item.tags),
            isPinned = item.isPinned,
            isFavorite = item.isFavorite,
            isArchived = item.isArchived,
            isLocked = shouldEncrypt,
            createdAt = item.createdAt,
            updatedAt = System.currentTimeMillis(),
            lastAccessedAt = item.lastAccessedAt,
            previewSnippet = safePreview,
            codeLanguage = item.codeLanguage,
            mediaPath = item.mediaPath,
            mediaMimeType = item.mediaMimeType,
            mediaSizeBytes = item.mediaSizeBytes,
            originalFileName = item.originalFileName,
            payloadData = storedPayload,
            isPayloadEncrypted = shouldEncrypt
        )
        vaultDao.upsert(entity)
    }

    suspend fun restoreItems(items: List<VaultItem>) = withContext(Dispatchers.IO) {
        items.forEach { item ->
            saveItem(item.copy(updatedAt = item.updatedAt))
        }
    }

    suspend fun duplicateItem(id: String): VaultItem? = withContext(Dispatchers.IO) {
        val existing = getDecryptedItem(id) ?: return@withContext null
        val copy = existing.copy(
            id = UUID.randomUUID().toString(),
            title = "${existing.title} (Copy)",
            isPinned = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            lastAccessedAt = 0L
        )
        saveItem(copy)
        copy
    }

    suspend fun togglePin(id: String, pinned: Boolean) =
        vaultDao.setPinned(id, pinned, System.currentTimeMillis())

    suspend fun toggleFavorite(id: String, favorite: Boolean) =
        vaultDao.setFavorite(id, favorite, System.currentTimeMillis())

    suspend fun toggleArchived(id: String, archived: Boolean) =
        vaultDao.setArchived(id, archived, System.currentTimeMillis())

    suspend fun touchAccessed(id: String) =
        vaultDao.touchAccessed(id, System.currentTimeMillis())

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        val existing = vaultDao.getById(id)
        if (existing != null && existing.mediaPath.isNotBlank()) {
            mediaStorage.deleteFile(existing.mediaPath)
        }
        vaultDao.deleteById(id)
    }

    suspend fun deleteItems(ids: List<String>) = withContext(Dispatchers.IO) {
        ids.forEach { id ->
            vaultDao.getById(id)?.mediaPath?.takeIf { it.isNotBlank() }?.let {
                mediaStorage.deleteFile(it)
            }
        }
        vaultDao.deleteByIds(ids)
    }

    suspend fun wipeAllData() = withContext(Dispatchers.IO) {
        vaultDao.deleteAll()
        mediaStorage.deleteAllMedia()
        mediaStorage.clearCache()
    }

    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        val items = vaultDao.getAllOnce()
        val dbFile: File = context.getDatabasePath(NoteSunDatabase.DATABASE_NAME)
        val dbBytes = if (dbFile.exists()) dbFile.length() else 0L
        val walFile = File(dbFile.path + "-wal")
        val shmFile = File(dbFile.path + "-shm")
        val totalDb = dbBytes + (if (walFile.exists()) walFile.length() else 0L) +
            (if (shmFile.exists()) shmFile.length() else 0L)

        StorageStats(
            databaseBytes = totalDb,
            mediaBytes = mediaStorage.calculateMediaBytes(),
            cacheBytes = mediaStorage.calculateCacheBytes(),
            totalItemCount = items.size,
            encryptedItemCount = items.count { it.isLocked || it.isPayloadEncrypted },
            mediaFileCount = mediaStorage.countMediaFiles()
        )
    }

    /**
     * Builds a safe preview snippet for non-locked entries only.
     */
    private fun buildPreviewSnippet(item: VaultItem): String {
        val raw = when (item.type) {
            ItemType.TEXT_NOTE -> VaultItemSerializer.decodeRichNote(item.rawPayloadJson).body
            ItemType.CODE_SNIPPET -> VaultItemSerializer.decodeCode(item.rawPayloadJson).code
            ItemType.IMAGE, ItemType.VIDEO, ItemType.DOCUMENT ->
                item.originalFileName.ifBlank { item.description }
            else -> item.description
        }
        return raw.replace(Regex("\\s+"), " ").trim().take(160)
    }

    private fun VaultItemEntity.toDomain(rawPayload: String): VaultItem = VaultItem(
        id = id,
        title = title,
        description = description,
        type = ItemType.fromName(type),
        tags = VaultItemSerializer.decodeTags(tagsJson),
        isPinned = isPinned,
        isFavorite = isFavorite,
        isArchived = isArchived,
        isLocked = isLocked,
        createdAt = createdAt,
        updatedAt = updatedAt,
        lastAccessedAt = lastAccessedAt,
        previewSnippet = previewSnippet,
        codeLanguage = codeLanguage,
        mediaPath = mediaPath,
        mediaMimeType = mediaMimeType,
        mediaSizeBytes = mediaSizeBytes,
        originalFileName = originalFileName,
        rawPayloadJson = rawPayload,
        isPayloadEncryptedInDb = isPayloadEncrypted
    )
}
