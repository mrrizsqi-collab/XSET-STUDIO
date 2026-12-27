package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class AuthUser(
    val fullName: String,
    val username: String
)

sealed class AuthResult {
    data class Success(val user: AuthUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Local authentication manager for offline zero-setup usage.
 * Stores passwords strictly as salted PBKDF2-HMAC-SHA256 hashes (never plaintext)
 * and uses constant-time comparison to verify credentials.
 */
class LocalAuthManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasAnyAccount(): Boolean = readUsersArray().length() > 0

    fun getActiveUser(): AuthUser? {
        val activeUsername = prefs.getString(KEY_ACTIVE_USERNAME, null)?.trim()
        if (activeUsername.isNullOrEmpty()) return null
        val users = readUsersArray()
        for (i in 0 until users.length()) {
            val obj = users.optJSONObject(i) ?: continue
            if (obj.optString("username").equals(activeUsername, ignoreCase = true)) {
                return AuthUser(
                    fullName = obj.optString("fullName"),
                    username = obj.optString("username")
                )
            }
        }
        return null
    }

    fun register(
        fullName: String,
        username: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        val cleanName = fullName.trim()
        val cleanUser = username.trim().lowercase()

        if (cleanName.length < 2) {
            return AuthResult.Error("Nama lengkap minimal 2 karakter.")
        }
        if (cleanUser.length < 3 || cleanUser.contains(" ")) {
            return AuthResult.Error("Username minimal 3 karakter tanpa spasi.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Kata sandi minimal 6 karakter.")
        }
        if (password != confirmPassword) {
            return AuthResult.Error("Konfirmasi kata sandi tidak cocok.")
        }

        val users = readUsersArray()
        for (i in 0 until users.length()) {
            val obj = users.optJSONObject(i) ?: continue
            if (obj.optString("username").equals(cleanUser, ignoreCase = true)) {
                return AuthResult.Error("Username sudah terdaftar. Silakan masuk.")
            }
        }

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPassword(password, salt)

        val record = JSONObject().apply {
            put("fullName", cleanName)
            put("username", cleanUser)
            put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            put("hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            put("createdAt", System.currentTimeMillis())
        }
        users.put(record)

        prefs.edit()
            .putString(KEY_USERS_JSON, users.toString())
            .putString(KEY_ACTIVE_USERNAME, cleanUser)
            .apply()

        return AuthResult.Success(AuthUser(cleanName, cleanUser))
    }

    fun login(username: String, password: String): AuthResult {
        val cleanUser = username.trim().lowercase()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Masukkan username dan kata sandi.")
        }

        val users = readUsersArray()
        for (i in 0 until users.length()) {
            val obj = users.optJSONObject(i) ?: continue
            if (!obj.optString("username").equals(cleanUser, ignoreCase = true)) continue

            val saltB64 = obj.optString("salt")
            val hashB64 = obj.optString("hash")
            if (saltB64.isBlank() || hashB64.isBlank()) {
                return AuthResult.Error("Data akun tidak valid.")
            }

            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
            val actualHash = hashPassword(password, salt)

            return if (MessageDigest.isEqual(expectedHash, actualHash)) {
                val user = AuthUser(
                    fullName = obj.optString("fullName"),
                    username = obj.optString("username")
                )
                prefs.edit().putString(KEY_ACTIVE_USERNAME, user.username).apply()
                AuthResult.Success(user)
            } else {
                AuthResult.Error("Username atau kata sandi salah.")
            }
        }
        return AuthResult.Error("Username atau kata sandi salah.")
    }

    fun logout() {
        prefs.edit().remove(KEY_ACTIVE_USERNAME).apply()
    }

    private fun readUsersArray(): JSONArray {
        val raw = prefs.getString(KEY_USERS_JSON, null) ?: return JSONArray()
        return runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
    }

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    companion object {
        private const val PREFS_NAME = "xset_studio_auth_prefs"
        private const val KEY_USERS_JSON = "registered_users_json"
        private const val KEY_ACTIVE_USERNAME = "active_username"
        private const val ITERATIONS = 12000
        private const val KEY_LENGTH_BITS = 256
    }
}
