package com.example.data.security

import com.example.data.local.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface PinVerificationResult {
    data object Success : PinVerificationResult
    data class Invalid(val attemptsRemaining: Int) : PinVerificationResult
    data class LockedOut(val remainingSeconds: Long) : PinVerificationResult
    data object NotConfigured : PinVerificationResult
}

class PinManager(
    private val preferencesManager: PreferencesManager,
    private val cryptoEngine: CryptoEngine
) {
    suspend fun isPinConfigured(): Boolean =
        preferencesManager.getPinCredentials() != null

    fun isValidPinFormat(pin: String): Boolean =
        pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { it.isDigit() }

    suspend fun setInitialPin(pin: String): Boolean {
        if (!isValidPinFormat(pin)) return false
        val hashed = withContext(Dispatchers.Default) {
            cryptoEngine.hashPin(pin)
        }
        preferencesManager.savePinCredentials(hashed.hashBase64, hashed.saltBase64)
        return true
    }

    suspend fun verifyPin(candidatePin: String): PinVerificationResult {
        val creds = preferencesManager.getPinCredentials() ?: return PinVerificationResult.NotConfigured
        val now = System.currentTimeMillis()
        val lockoutUntil = preferencesManager.getLockoutUntilMs()
        if (lockoutUntil > now) {
            return PinVerificationResult.LockedOut(((lockoutUntil - now) / 1000L).coerceAtLeast(1L))
        }

        val matches = withContext(Dispatchers.Default) {
            cryptoEngine.verifyPin(candidatePin, creds.first, creds.second)
        }
        return if (matches) {
            // Transparently upgrade any slow legacy 100k-iteration hash to the fast v2 format
            if (cryptoEngine.isLegacyPinHash(creds.first)) {
                val upgraded = withContext(Dispatchers.Default) {
                    cryptoEngine.hashPin(candidatePin)
                }
                preferencesManager.savePinCredentials(upgraded.hashBase64, upgraded.saltBase64)
            } else {
                preferencesManager.resetFailedAttempts()
            }
            PinVerificationResult.Success
        } else {
            val attempts = preferencesManager.getFailedAttempts() + 1
            if (attempts >= MAX_ATTEMPTS_BEFORE_LOCKOUT) {
                val penaltyMs = LOCKOUT_DURATION_MS
                preferencesManager.recordFailedAttempt(0, now + penaltyMs)
                PinVerificationResult.LockedOut(penaltyMs / 1000L)
            } else {
                preferencesManager.recordFailedAttempt(attempts, 0L)
                PinVerificationResult.Invalid(MAX_ATTEMPTS_BEFORE_LOCKOUT - attempts)
            }
        }
    }

    suspend fun changePin(currentPin: String, newPin: String): Boolean {
        if (!isValidPinFormat(newPin)) return false
        val verification = verifyPin(currentPin)
        if (verification !is PinVerificationResult.Success) return false
        val hashed = withContext(Dispatchers.Default) {
            cryptoEngine.hashPin(newPin)
        }
        preferencesManager.savePinCredentials(hashed.hashBase64, hashed.saltBase64)
        return true
    }

    companion object {
        const val MIN_PIN_LENGTH = 4
        const val MAX_PIN_LENGTH = 8
        const val MAX_ATTEMPTS_BEFORE_LOCKOUT = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }
}
