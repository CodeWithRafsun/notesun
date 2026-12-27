package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vault_items",
    indices = [
        Index(value = ["type"]),
        Index(value = ["updatedAt"]),
        Index(value = ["isPinned"]),
        Index(value = ["isFavorite"]),
        Index(value = ["isArchived"])
    ]
)
data class VaultItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val type: String,
    val tagsJson: String,
    val isPinned: Boolean,
    val isFavorite: Boolean,
    val isArchived: Boolean,
    val isLocked: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val lastAccessedAt: Long,
    val previewSnippet: String,
    val codeLanguage: String,
    val mediaPath: String,
    val mediaMimeType: String,
    val mediaSizeBytes: Long,
    val originalFileName: String,
    /** Stored as AES-256-GCM ciphertext whenever isLocked==true or item is sensitive. */
    val payloadData: String,
    val isPayloadEncrypted: Boolean
)
