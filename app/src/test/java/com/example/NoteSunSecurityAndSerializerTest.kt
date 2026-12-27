package com.example

import com.example.data.model.CodeLanguage
import com.example.data.model.CodePayload
import com.example.data.model.EnvPair
import com.example.data.model.FormattingRun
import com.example.data.model.NoteLink
import com.example.data.model.RichNotePayload
import com.example.data.model.SecurePayload
import com.example.data.model.TextAlignOption
import com.example.data.model.VaultItemSerializer
import com.example.data.security.CryptoEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoteSunSecurityAndSerializerTest {

    @Test
    fun aes256Gcm_encryptDecryptRoundtrip_andRandomizedIv() {
        val engine = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        val secret = "sk-live-super-secret-value-98765"

        val enc1 = engine.encrypt(secret)
        val enc2 = engine.encrypt(secret)

        assertTrue(engine.isEncryptedEnvelope(enc1))
        assertNotEquals("Ciphertext must not equal plaintext", secret, enc1)
        assertNotEquals("Randomized IV must produce distinct ciphertexts", enc1, enc2)
        assertEquals(secret, engine.decrypt(enc1))
        assertEquals(secret, engine.decrypt(enc2))
    }

    @Test
    fun aes256Gcm_detectsTamperingAndWrongKey() {
        val engineA = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        val engineB = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        val ciphertext = engineA.encrypt("confidential-pin-4829")

        assertNull("Different key must fail decryption", engineB.decrypt(ciphertext))

        val tampered = ciphertext.dropLast(4) + "AAAA"
        assertNull("Tampered envelope must fail GCM authentication", engineA.decrypt(tampered))
    }

    @Test
    fun pbkdf2PinHashing_verifiesCorrectPinAndRejectsWrongPin() {
        val engine = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        val hash = engine.hashPin("741258")

        assertTrue(engine.verifyPin("741258", hash.hashBase64, hash.saltBase64))
        assertFalse(engine.verifyPin("741259", hash.hashBase64, hash.saltBase64))
        assertFalse(engine.verifyPin("", hash.hashBase64, hash.saltBase64))
    }

    @Test
    fun passwordBasedBackupEncryption_roundtripsAndRejectsWrongPassword() {
        val engine = CryptoEngine(CryptoEngine.InMemoryKeyProvider())
        val payload = "{\"items\":[{\"title\":\"Vault\"}]}".toByteArray()

        val blob = engine.encryptWithPassword(
            plainBytes = payload,
            password = "CorrectHorseBattery".toCharArray(),
            iterations = 10_000
        )
        val decrypted = engine.decryptWithPassword(
            ciphertext = blob.ciphertext,
            password = "CorrectHorseBattery".toCharArray(),
            saltBase64 = blob.saltBase64,
            ivBase64 = blob.ivBase64,
            iterations = 10_000
        )
        assertEquals(String(payload), String(decrypted))

        val failed = runCatching {
            engine.decryptWithPassword(
                ciphertext = blob.ciphertext,
                password = "WrongPassword!".toCharArray(),
                saltBase64 = blob.saltBase64,
                ivBase64 = blob.ivBase64,
                iterations = 10_000
            )
        }
        assertTrue("Wrong backup password must fail GCM decryption", failed.isFailure)
    }

    @Test
    fun strongPasswordGenerator_honorsLengthAndSelectedCharacterPools() {
        val pwd = CryptoEngine.generateStrongPassword(
            length = 24,
            includeUppercase = true,
            includeLowercase = true,
            includeDigits = true,
            includeSymbols = true
        )
        assertEquals(24, pwd.length)
        assertTrue(pwd.any { it.isUpperCase() })
        assertTrue(pwd.any { it.isLowerCase() })
        assertTrue(pwd.any { it.isDigit() })
        assertTrue(pwd.any { !it.isLetterOrDigit() })
    }

    @Test
    fun serializer_roundtripsRichNoteCodeSecureAndEnvPairs() {
        val note = RichNotePayload(
            body = "Hello NoteSun Vault",
            fontSizeSp = 18,
            alignment = TextAlignOption.CENTER,
            formattingRuns = listOf(FormattingRun(0, 5, bold = true, highlightHex = "#F59E0B")),
            links = listOf(NoteLink("CodeSun", "https://codesunorg.vercel.app"))
        )
        val decodedNote = VaultItemSerializer.decodeRichNote(VaultItemSerializer.encodeRichNote(note))
        assertEquals(note.body, decodedNote.body)
        assertEquals(18, decodedNote.fontSizeSp)
        assertEquals(TextAlignOption.CENTER, decodedNote.alignment)
        assertEquals(1, decodedNote.formattingRuns.size)
        assertEquals(1, decodedNote.links.size)

        val code = CodePayload(CodeLanguage.PYTHON, "print('offline')", "Scripts")
        val decodedCode = VaultItemSerializer.decodeCode(VaultItemSerializer.encodeCode(code))
        assertEquals(CodeLanguage.PYTHON, decodedCode.language)
        assertEquals("print('offline')", decodedCode.code)

        val envPairs = listOf(
            EnvPair(key = "DB_HOST", value = "127.0.0.1", comment = "Local host"),
            EnvPair(key = "APP_NAME", value = "NoteSun Vault")
        )
        val formattedEnv = VaultItemSerializer.formatEnvPairs(envPairs)
        val parsedEnv = VaultItemSerializer.parseEnvText(formattedEnv)
        assertEquals(2, parsedEnv.size)
        assertEquals("DB_HOST", parsedEnv[0].key)
        assertEquals("127.0.0.1", parsedEnv[0].value)
        assertEquals("NoteSun Vault", parsedEnv[1].value)

        val secure = SecurePayload(
            serviceName = "GitHub",
            username = "codewithrafsun",
            passwordOrSecret = "s3cr3t!",
            apiEndpoint = "https://api.example.com",
            envPairs = envPairs
        )
        val decodedSecure = VaultItemSerializer.decodeSecure(VaultItemSerializer.encodeSecure(secure))
        assertEquals("GitHub", decodedSecure.serviceName)
        assertEquals("s3cr3t!", decodedSecure.passwordOrSecret)
        assertNotNull(decodedSecure.envPairs.firstOrNull())
    }
}
