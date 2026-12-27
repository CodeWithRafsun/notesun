package com.example.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Cryptographic engine for NoteSun.
 * - Uses Android Keystore (hardware-backed where available) for local AES-256-GCM master key.
 * - Supports a pure-key fallback interface for deterministic JVM unit testing.
 * - Uses PBKDF2-HMAC-SHA256 for PIN verification hashing and password-based encrypted backups.
 * - Never logs keys, PINs, IVs, or plaintext content.
 */
class CryptoEngine(
    private val keyProvider: KeyProvider = AndroidKeystoreKeyProvider()
) {

    interface KeyProvider {
        fun getOrCreateMasterKey(): SecretKey
    }

    class AndroidKeystoreKeyProvider(
        private val alias: String = DEFAULT_KEY_ALIAS
    ) : KeyProvider {
        override fun getOrCreateMasterKey(): SecretKey {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(alias, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            val spec = KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(AES_KEY_BITS)
                .setRandomizedEncryptionRequired(true)
                .build()
            keyGenerator.init(spec)
            return keyGenerator.generateKey()
        }
    }

    class InMemoryKeyProvider(rawKey: ByteArray = generateRandomBytes(32)) : KeyProvider {
        private val key: SecretKey = SecretKeySpec(rawKey, "AES")
        override fun getOrCreateMasterKey(): SecretKey = key
    }

    /**
     * Encrypts plaintext UTF-8 string using AES-256-GCM authenticated encryption.
     * Format: Base64(NO_WRAP) of "v1:" + iv(12 bytes) + ciphertextWithTag.
     */
    fun encrypt(plaintext: String): String {
        val secretKey = keyProvider.getOrCreateMasterKey()
        val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)
        return ENVELOPE_PREFIX + encodeBase64(combined)
    }

    /**
     * Decrypts an AES-256-GCM envelope produced by [encrypt].
     * Returns null if authentication fails or data is corrupted.
     */
    fun decrypt(envelope: String): String? {
        if (!envelope.startsWith(ENVELOPE_PREFIX)) return null
        return runCatching {
            val combined = decodeBase64(envelope.removePrefix(ENVELOPE_PREFIX))
            if (combined.size <= GCM_IV_LENGTH) return null
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val ciphertext = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
            cipher.init(
                Cipher.DECRYPT_MODE,
                keyProvider.getOrCreateMasterKey(),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )
            String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
        }.getOrNull()
    }

    fun isEncryptedEnvelope(value: String): Boolean = value.startsWith(ENVELOPE_PREFIX)

    /**
     * Encrypts bytes with a user-supplied backup password using PBKDF2-HMAC-SHA256 + AES-256-GCM.
     */
    fun encryptWithPassword(plainBytes: ByteArray, password: CharArray, iterations: Int = BACKUP_KDF_ITERATIONS): PasswordEncryptedBlob {
        val salt = generateRandomBytes(SALT_LENGTH)
        val iv = generateRandomBytes(GCM_IV_LENGTH)
        val key = deriveAesKey(password, salt, iterations)
        val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plainBytes)
        return PasswordEncryptedBlob(
            saltBase64 = encodeBase64(salt),
            ivBase64 = encodeBase64(iv),
            iterations = iterations,
            ciphertext = ciphertext
        )
    }

    /**
     * Decrypts bytes encrypted with [encryptWithPassword]. Throws exception on wrong password or tamper.
     */
    fun decryptWithPassword(
        ciphertext: ByteArray,
        password: CharArray,
        saltBase64: String,
        ivBase64: String,
        iterations: Int = BACKUP_KDF_ITERATIONS
    ): ByteArray {
        val salt = decodeBase64(saltBase64)
        val iv = decodeBase64(ivBase64)
        val key = deriveAesKey(password, salt, iterations)
        val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(ciphertext)
    }

    /**
     * Derives a salted PBKDF2-HMAC-SHA256 hash for application PIN storage.
     */
    fun hashPin(pin: String, saltBase64: String = encodeBase64(generateRandomBytes(SALT_LENGTH))): PinHash {
        val salt = decodeBase64(saltBase64)
        val spec = PBEKeySpec(pin.toCharArray(), salt, PIN_KDF_ITERATIONS, AES_KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
            val derived = factory.generateSecret(spec).encoded
            PinHash(hashBase64 = encodeBase64(derived), saltBase64 = saltBase64)
        } finally {
            spec.clearPassword()
        }
    }

    /**
     * Constant-time PIN verification to prevent timing side-channel leaks.
     */
    fun verifyPin(candidatePin: String, expectedHashBase64: String, saltBase64: String): Boolean {
        if (candidatePin.isBlank() || expectedHashBase64.isBlank() || saltBase64.isBlank()) {
            return false
        }
        val computed = hashPin(candidatePin, saltBase64)
        return MessageDigest.isEqual(
            decodeBase64(computed.hashBase64),
            decodeBase64(expectedHashBase64)
        )
    }

    private fun deriveAesKey(password: CharArray, salt: ByteArray, iterations: Int): SecretKey {
        val spec = PBEKeySpec(password, salt, iterations, AES_KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
            SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    data class PinHash(val hashBase64: String, val saltBase64: String)

    data class PasswordEncryptedBlob(
        val saltBase64: String,
        val ivBase64: String,
        val iterations: Int,
        val ciphertext: ByteArray
    )

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val DEFAULT_KEY_ALIAS = "notesun_vault_master_aes256_v1"
        private const val TRANSFORMATION_AES_GCM = "AES/GCM/NoPadding"
        private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val AES_KEY_BITS = 256
        private const val GCM_TAG_BITS = 128
        private const val GCM_IV_LENGTH = 12
        private const val SALT_LENGTH = 16
        const val PIN_KDF_ITERATIONS = 100_000
        const val BACKUP_KDF_ITERATIONS = 120_000
        private const val ENVELOPE_PREFIX = "ns_enc_v1:"

        private val secureRandom = SecureRandom()

        fun generateRandomBytes(length: Int): ByteArray = ByteArray(length).also {
            secureRandom.nextBytes(it)
        }

        fun generateStrongPassword(
            length: Int = 20,
            includeUppercase: Boolean = true,
            includeLowercase: Boolean = true,
            includeDigits: Boolean = true,
            includeSymbols: Boolean = true
        ): String {
            val pools = mutableListOf<String>()
            if (includeUppercase) pools.add("ABCDEFGHJKLMNPQRSTUVWXYZ")
            if (includeLowercase) pools.add("abcdefghijkmnopqrstuvwxyz")
            if (includeDigits) pools.add("23456789")
            if (includeSymbols) pools.add("!@#\$%^&*()-_=+[]{}?")
            if (pools.isEmpty()) pools.add("abcdefghijkmnopqrstuvwxyz23456789")

            val combined = pools.joinToString("")
            val safeLen = length.coerceIn(8, 64)
            val chars = CharArray(safeLen)
            // Guarantee at least one character from each selected pool
            pools.forEachIndexed { idx, pool ->
                if (idx < safeLen) {
                    chars[idx] = pool[secureRandom.nextInt(pool.length)]
                }
            }
            for (i in pools.size until safeLen) {
                chars[i] = combined[secureRandom.nextInt(combined.length)]
            }
            // Fisher-Yates shuffle with SecureRandom
            for (i in chars.lastIndex downTo 1) {
                val j = secureRandom.nextInt(i + 1)
                val tmp = chars[i]
                chars[i] = chars[j]
                chars[j] = tmp
            }
            return String(chars)
        }

        fun encodeBase64(bytes: ByteArray): String =
            Base64.encodeToString(bytes, Base64.NO_WRAP)

        fun decodeBase64(encoded: String): ByteArray =
            Base64.decode(encoded, Base64.NO_WRAP)
    }
}
