package com.nuvio.app.features.simkl

import java.security.MessageDigest
import java.security.SecureRandom

internal actual object SimklPlatformClock {
    actual fun nowEpochMs(): Long = System.currentTimeMillis()
}

internal actual object SimklPkceCrypto {
    private val random = SecureRandom()
    actual fun secureRandomBytes(size: Int): ByteArray = ByteArray(size).also(random::nextBytes)
    actual fun sha256(value: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(value)
}
