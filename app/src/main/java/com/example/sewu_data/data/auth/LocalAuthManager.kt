package com.example.sewu_data.data.auth

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Autentikasi lokal. Password tidak pernah disimpan sebagai plaintext.
 * Penyimpanan SharedPreferences terpisah dari database Room.
 */
class LocalAuthManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun isConfigured(): Boolean =
        prefs.getBoolean(KEY_CONFIGURED, false) &&
            prefs.contains(KEY_ADMIN_SALT) &&
            prefs.contains(KEY_ADMIN_HASH) &&
            prefs.contains(KEY_MANAGER_SALT) &&
            prefs.contains(KEY_MANAGER_HASH)

    suspend fun configureInitialPasswords(
        adminPassword: String,
        managerPassword: String
    ) = withContext(Dispatchers.IO) {
        require(!isConfigured()) { "Password awal sudah pernah diatur." }
        requireValidPassword(adminPassword)
        requireValidPassword(managerPassword)

        val adminSalt = randomSalt()
        val managerSalt = randomSalt()
        val adminHash = pbkdf2HmacSha256(adminPassword, adminSalt)
        val managerHash = pbkdf2HmacSha256(managerPassword, managerSalt)

        val saved = prefs.edit()
            .putString(KEY_ADMIN_SALT, encode(adminSalt))
            .putString(KEY_ADMIN_HASH, encode(adminHash))
            .putString(KEY_MANAGER_SALT, encode(managerSalt))
            .putString(KEY_MANAGER_HASH, encode(managerHash))
            .putBoolean(KEY_CONFIGURED, true)
            .commit()

        check(saved) { "Pengaturan password gagal disimpan." }
    }

    suspend fun authenticate(username: String, password: String): String? =
        withContext(Dispatchers.IO) {
            if (!isConfigured() || password.isEmpty()) return@withContext null

            val normalized = username.trim().lowercase()
            val (saltKey, hashKey, role) = when (normalized) {
                "admin" -> Triple(KEY_ADMIN_SALT, KEY_ADMIN_HASH, "Admin")
                "manajer" -> Triple(KEY_MANAGER_SALT, KEY_MANAGER_HASH, "Manajer")
                else -> return@withContext null
            }

            val salt = decode(prefs.getString(saltKey, null))
                ?: return@withContext null
            val expected = decode(prefs.getString(hashKey, null))
                ?: return@withContext null

            val actual = pbkdf2HmacSha256(password, salt)
            if (MessageDigest.isEqual(expected, actual)) role else null
        }

    private fun requireValidPassword(password: String) {
        require(password.length >= MIN_PASSWORD_LENGTH) {
            "Password minimal $MIN_PASSWORD_LENGTH karakter."
        }
    }

    private fun randomSalt(): ByteArray =
        ByteArray(SALT_LENGTH).also { SecureRandom().nextBytes(it) }

    private fun encode(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun decode(value: String?): ByteArray? = try {
        value?.let { Base64.decode(it, Base64.NO_WRAP) }
    } catch (_: IllegalArgumentException) {
        null
    }

    /**
     * PBKDF2-HMAC-SHA256 RFC 8018, implementasi Mac agar kompatibel
     * dengan minSdk 24 tanpa bergantung pada provider PBKDF2 API tertentu.
     */
    private fun pbkdf2HmacSha256(password: String, salt: ByteArray): ByteArray {
        val passwordBytes = password.toByteArray(Charsets.UTF_8)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))

        val blockIndex = byteArrayOf(0, 0, 0, 1)
        val firstInput = salt + blockIndex
        var u = mac.doFinal(firstInput)
        val result = u.copyOf()

        repeat(ITERATIONS - 1) {
            u = mac.doFinal(u)
            for (i in result.indices) {
                result[i] = (result[i].toInt() xor u[i].toInt()).toByte()
            }
        }

        passwordBytes.fill(0)
        u.fill(0)
        return result
    }

    companion object {
        private const val PREFS_NAME = "sewu_local_auth_v1"
        private const val KEY_CONFIGURED = "configured"
        private const val KEY_ADMIN_SALT = "admin_salt"
        private const val KEY_ADMIN_HASH = "admin_hash"
        private const val KEY_MANAGER_SALT = "manager_salt"
        private const val KEY_MANAGER_HASH = "manager_hash"
        private const val MIN_PASSWORD_LENGTH = 8
        private const val SALT_LENGTH = 16
        private const val ITERATIONS = 120_000
    }
}
