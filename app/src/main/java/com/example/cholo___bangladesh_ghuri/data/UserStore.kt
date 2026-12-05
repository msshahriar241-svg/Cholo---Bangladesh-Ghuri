package com.example.cholo___bangladesh_ghuri.data

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private const val ITERATIONS = 120_000

// A normal (phone) account. Only the salted hash is kept, never the password itself.
data class UserAccount(
    val username: String,
    val phone: String,
    val algo: String,
    val salt: String,
    val hash: String
)

// Who is signed in. provider is "local" or "google". contact is the phone (local) or email (google).
data class Session(
    val username: String,
    val contact: String,
    val provider: String
)

class LocalUserStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("cholo_secure", Context.MODE_PRIVATE)

    // ACCOUNT STORAGE: the whole account list is encrypted before it is saved
    private fun loadAll(): MutableList<UserAccount> {
        val list = mutableListOf<UserAccount>()
        val encrypted = prefs.getString("accounts", null) ?: return list
        val json = SecureStorage.decrypt(encrypted) ?: return list
        val arr = JSONArray(json)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                UserAccount(
                    o.getString("username"),
                    o.getString("phone"),
                    o.getString("algo"),
                    o.getString("salt"),
                    o.getString("hash")
                )
            )
        }
        return list
    }

    private fun saveAll(list: List<UserAccount>) {
        val arr = JSONArray()
        list.forEach { u ->
            arr.put(
                JSONObject()
                    .put("username", u.username)
                    .put("phone", u.phone)
                    .put("algo", u.algo)
                    .put("salt", u.salt)
                    .put("hash", u.hash)
            )
        }
        prefs.edit().putString("accounts", SecureStorage.encrypt(arr.toString())).apply()
    }

    // PASSWORD HASHING: PBKDF2 with a random salt (one-way, cannot be decrypted)
    private fun defaultAlgo(): String =
        if (Build.VERSION.SDK_INT >= 26) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"

    private fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hash(password: String, salt: String, algo: String): String {
        val keyLength = if (algo.endsWith("SHA256")) 256 else 160
        val spec = PBEKeySpec(password.toCharArray(), salt.toByteArray(Charsets.UTF_8), ITERATIONS, keyLength)
        val bytes = SecretKeyFactory.getInstance(algo).generateSecret(spec).encoded
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun usernameTaken(username: String): Boolean =
        loadAll().any { it.username.equals(username, ignoreCase = true) }

    fun phoneTaken(phone: String): Boolean = loadAll().any { it.phone == phone }

    fun findByPhone(phone: String): UserAccount? =
        loadAll().firstOrNull { it.phone == phone }

    fun findByUsername(username: String): UserAccount? =
        loadAll().firstOrNull { it.username.equals(username, ignoreCase = true) }

    // Creates an account. Returns false if the username or phone is already used.
    fun signUp(username: String, phone: String, password: String): Boolean {
        val all = loadAll()
        if (all.any { it.username.equals(username, ignoreCase = true) || it.phone == phone }) return false
        val algo = defaultAlgo()
        val salt = newSalt()
        all.add(UserAccount(username, phone, algo, salt, hash(password, salt, algo)))
        saveAll(all)
        return true
    }

    // Returns the account when username and password match, otherwise null
    fun login(username: String, password: String): UserAccount? {
        val account = findByUsername(username) ?: return null
        val attempt = hash(password, account.salt, account.algo)
        return if (MessageDigest.isEqual(attempt.toByteArray(), account.hash.toByteArray())) account else null
    }

    // Immediately sets a new password for the account that owns this phone number
    fun resetPassword(phone: String, newPassword: String): Boolean {
        val all = loadAll()
        val index = all.indexOfFirst { it.phone == phone }
        if (index < 0) return false
        val algo = defaultAlgo()
        val salt = newSalt()
        all[index] = all[index].copy(algo = algo, salt = salt, hash = hash(newPassword, salt, algo))
        saveAll(all)
        return true
    }

    // SESSION: remembers who is signed in (also encrypted)
    fun saveSession(session: Session) {
        val json = JSONObject()
            .put("username", session.username)
            .put("contact", session.contact)
            .put("provider", session.provider)
        prefs.edit().putString("session", SecureStorage.encrypt(json.toString())).apply()
    }

    fun loadSession(): Session? {
        val encrypted = prefs.getString("session", null) ?: return null
        val json = SecureStorage.decrypt(encrypted) ?: return null
        return try {
            val o = JSONObject(json)
            Session(o.getString("username"), o.getString("contact"), o.getString("provider"))
        } catch (e: Exception) {
            null
        }
    }

    fun clearSession() {
        prefs.edit().remove("session").apply()
    }
}