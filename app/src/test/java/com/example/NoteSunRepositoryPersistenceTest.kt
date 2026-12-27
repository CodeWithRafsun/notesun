package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.NoteSunDatabase
import com.example.data.model.ItemType
import com.example.data.model.SecurePayload
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.data.repository.VaultRepository
import com.example.data.security.CryptoEngine
import com.example.data.storage.LocalMediaStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoteSunRepositoryPersistenceTest {

    private lateinit var context: Context
    private lateinit var db: NoteSunDatabase
    private lateinit var crypto: CryptoEngine
    private lateinit var repo: VaultRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NoteSunDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        crypto = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        repo = VaultRepository(
            context = context,
            vaultDao = db.vaultDao(),
            cryptoEngine = crypto,
            mediaStorage = LocalMediaStorage(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_matchesNoteSun() {
        assertEquals("NoteSun", context.getString(R.string.app_name))
    }

    @Test
    fun sensitiveItem_isEncryptedAtRestInRoom_andDecryptedOnlyOnExplicitRead() = runTest {
        val secretValue = "ghp_SUPER_PRIVATE_TOKEN_123456"
        val item = VaultItem(
            id = "sec-1",
            title = "GitHub Token",
            description = "Personal access",
            type = ItemType.API_KEY,
            isLocked = true,
            rawPayloadJson = VaultItemSerializer.encodeSecure(
                SecurePayload(serviceName = "GitHub", passwordOrSecret = secretValue)
            )
        )

        repo.saveItem(item)

        // Verify raw SQLite row NEVER stores plaintext secret
        val entity = db.vaultDao().getById("sec-1")
        assertNotNull(entity)
        assertTrue(entity!!.isPayloadEncrypted)
        assertFalse(entity.payloadData.contains(secretValue))
        assertTrue(crypto.isEncryptedEnvelope(entity.payloadData))
        assertFalse(entity.previewSnippet.contains(secretValue))

        // Verify list flow redacts locked payload
        val listItem = repo.allItemsFlow.first().first()
        assertEquals("", listItem.rawPayloadJson)

        // Verify explicit decrypt restores exact secret
        val decrypted = repo.getDecryptedItem("sec-1")
        assertNotNull(decrypted)
        val decoded = VaultItemSerializer.decodeSecure(decrypted!!.rawPayloadJson)
        assertEquals(secretValue, decoded.passwordOrSecret)
    }

    @Test
    fun standardNote_persistsDuplicatesTogglesAndWipesCleanly() = runTest {
        val note = VaultItem(
            id = "note-1",
            title = "Architecture Ideas",
            type = ItemType.TEXT_NOTE,
            isLocked = false,
            rawPayloadJson = "{\"body\":\"Offline first vault\"}"
        )
        repo.saveItem(note)
        repo.togglePin(note.id, true)
        repo.toggleFavorite(note.id, true)

        val copy = repo.duplicateItem(note.id)
        assertNotNull(copy)
        assertTrue(copy!!.title.contains("(Copy)"))

        val all = repo.allItemsFlow.first()
        assertEquals(2, all.size)

        repo.wipeAllData()
        assertTrue(repo.allItemsFlow.first().isEmpty())
    }
}
