package com.kurukshetra.game

import android.content.Context
import android.content.SharedPreferences
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Device-local account for Kurukshetra — one warrior-account per install.
 *
 * The account lives entirely on this device (SharedPreferences): no server,
 * no network, nothing leaves the phone. Passwords are NEVER stored — only a
 * PBKDF2 hash (120,000 rounds, per-account random salt). The registered email
 * and security question are the two keys a player can use to recover a lost
 * password; the security answer is verified against its own hash.
 */
object Auth {
    private const val PREFS = "kk_auth"
    private const val ITERATIONS = 120_000
    private const val KEY_LEN = 256

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasAccount(ctx: Context): Boolean = prefs(ctx).contains("email")

    /** A signed-in session persists for the life of the install until sign-out. */
    fun isLoggedIn(ctx: Context): Boolean = prefs(ctx).getBoolean("logged_in", false)

    fun accountEmail(ctx: Context): String? = prefs(ctx).getString("email", null)

    fun securityQuestion(ctx: Context): String? = prefs(ctx).getString("sec_question", null)

    /**
     * Create the device account. Returns null on success, or an error message
     * for the player.
     */
    fun register(
        ctx: Context,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String,
    ): String? {
        val mail = email.trim().lowercase()
        if (!mail.contains("@") || mail.length < 5) return "Enter a valid email address."
        if (password.length < 6) return "Password must be at least 6 characters."
        if (securityQuestion.isBlank()) return "Choose a security question."
        if (securityAnswer.isBlank()) return "Answer your security question."
        if (hasAccount(ctx)) return "An account already exists on this device — sign in instead."
        val salt = newSalt()
        prefs(ctx).edit()
            .putString("email", mail)
            .putString("salt", salt)
            .putString("hash", hash(password, salt))
            .putString("sec_question", securityQuestion.trim())
            .putString("sec_answer", hash(securityAnswer.trim().lowercase(), salt))
            .putBoolean("logged_in", true)
            .apply()
        return null
    }

    /** Verify email + password. Returns null on success, else an error message. */
    fun login(ctx: Context, email: String, password: String): String? {
        val mail = email.trim().lowercase()
        val stored = prefs(ctx).getString("email", null)
        if (stored == null) return "No account on this device — create one first."
        if (mail != stored) return "Incorrect email or password."
        val salt = prefs(ctx).getString("salt", null) ?: return "Account corrupted — reinstall."
        if (hash(password, salt) != prefs(ctx).getString("hash", null)) {
            return "Incorrect email or password."
        }
        prefs(ctx).edit().putBoolean("logged_in", true).apply()
        return null
    }

    /**
     * Lost-password recovery: the registered email must match AND the security
     * answer must verify. Returns null on success, else an error message.
     */
    fun resetPassword(
        ctx: Context,
        email: String,
        securityAnswer: String,
        newPassword: String,
    ): String? {
        val stored = prefs(ctx).getString("email", null)
        if (stored == null) return "No account on this device."
        if (email.trim().lowercase() != stored) {
            return "That email does not match the account on this device."
        }
        val salt = prefs(ctx).getString("salt", null) ?: return "Account corrupted — reinstall."
        if (hash(securityAnswer.trim().lowercase(), salt) != prefs(ctx).getString("sec_answer", null)) {
            return "The answer does not match — try again."
        }
        if (newPassword.length < 6) return "New password must be at least 6 characters."
        prefs(ctx).edit()
            .putString("salt", salt)
            .putString("hash", hash(newPassword, salt))
            .putBoolean("logged_in", true)
            .apply()
        return null
    }

    fun signOut(ctx: Context) {
        prefs(ctx).edit().putBoolean("logged_in", false).apply()
    }

    // ------------------------------------------------------------ internals

    private fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /** PBKDF2-HMAC-SHA1 (available on every supported Android API), 120k rounds. */
    private fun hash(password: String, saltHex: String): String {
        val salt = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LEN)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        return factory.generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
    }
}
