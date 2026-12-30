package com.kurukshetra.game

import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Device-local account for Kurukshetra — one warrior-account per install,
 * locked to the device it was created on.
 *
 * The account lives entirely on this device (SharedPreferences): no server,
 * no network, nothing leaves the phone. Passwords are NEVER stored — only a
 * PBKDF2 hash (120,000 rounds, per-account random salt). The account is
 * additionally BOUND to the device's ANDROID_ID: even if the preferences
 * file is copied to another phone (adb, restore, cloned image), login,
 * session validation, and password recovery all refuse to succeed there.
 * The registered email and security question are the two keys a player can
 * use to recover a lost password — on the SAME device only.
 */
object Auth {
    private const val PREFS = "kk_auth"
    private const val ITERATIONS = 120_000
    private const val KEY_LEN = 256

    // Offline brute-force defense: after MAX_FAILS wrong password/security
    // answers, attempts are refused for LOCK_MS. All device-local, no network.
    private const val MAX_FAILS = 5
    private const val LOCK_MS = 30_000L

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Stable per-device identifier — the account's binding key. */
    fun deviceId(ctx: Context): String =
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "kk-unknown-device"

    private fun deviceMatches(ctx: Context): Boolean {
        val bound = prefs(ctx).getString("device", null) ?: return true // pre-binding account
        return bound == deviceId(ctx)
    }

    fun hasAccount(ctx: Context): Boolean = prefs(ctx).contains("email")

    /**
     * A session counts as valid ONLY on the device the account was created
     * on. A copied preferences file fails here, forcing sign-in — which
     * fails too, because login re-checks the device binding.
     */
    fun isLoggedIn(ctx: Context): Boolean =
        prefs(ctx).getBoolean("logged_in", false) && deviceMatches(ctx)

    fun sessionValid(ctx: Context): Boolean = hasAccount(ctx) && isLoggedIn(ctx)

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
            .putString("device", deviceId(ctx))   // bound to THIS device, forever
            .putBoolean("logged_in", true)
            .apply()
        return null
    }

    /** Verify email + password ON THIS DEVICE. Returns null on success, else an error message. */
    fun login(ctx: Context, email: String, password: String): String? {
        lockedMessage(ctx)?.let { return it }
        val mail = email.trim().lowercase()
        val stored = prefs(ctx).getString("email", null)
        if (stored == null) return "No account on this device — create one first."
        if (!deviceMatches(ctx)) {
            return "This account is bound to another device and cannot be used here."
        }
        if (mail != stored) return "Incorrect email or password."
        val salt = prefs(ctx).getString("salt", null) ?: return "Account corrupted — reinstall."
        if (hash(password, salt) != prefs(ctx).getString("hash", null)) {
            return recordFailure(ctx) ?: "Incorrect email or password."
        }
        clearFailures(ctx)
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
        lockedMessage(ctx)?.let { return it }
        val stored = prefs(ctx).getString("email", null)
        if (stored == null) return "No account on this device."
        if (!deviceMatches(ctx)) {
            return "Password recovery works only on the device the account was created on."
        }
        if (email.trim().lowercase() != stored) {
            return "That email does not match the account on this device."
        }
        val salt = prefs(ctx).getString("salt", null) ?: return "Account corrupted — reinstall."
        if (hash(securityAnswer.trim().lowercase(), salt) != prefs(ctx).getString("sec_answer", null)) {
            return recordFailure(ctx) ?: "The answer does not match — try again."
        }
        if (newPassword.length < 6) return "New password must be at least 6 characters."
        val newSalt = newSalt() // fresh salt with every password change
        clearFailures(ctx)
        prefs(ctx).edit()
            .putString("salt", newSalt)
            .putString("hash", hash(newPassword, newSalt))
            .putBoolean("logged_in", true)
            .apply()
        return null
    }

    fun signOut(ctx: Context) {
        prefs(ctx).edit().putBoolean("logged_in", false).apply()
    }

    // ------------------------------------------------------------ internals

    /** Non-null while failed attempts have triggered the cooldown. */
    private fun lockedMessage(ctx: Context): String? {
        val p = prefs(ctx)
        val until = p.getLong("fail_until", 0L)
        if (until > System.currentTimeMillis()) {
            val secs = ((until - System.currentTimeMillis()) + 999) / 1000
            return "Too many failed attempts — wait ${secs}s and try again."
        }
        return null
    }

    /** Count a failed attempt; when the cap is hit, start the cooldown. */
    private fun recordFailure(ctx: Context): String? {
        val p = prefs(ctx)
        val fails = p.getInt("fail_count", 0) + 1
        val edit = p.edit().putInt("fail_count", fails)
        if (fails >= MAX_FAILS) {
            edit.putLong("fail_until", System.currentTimeMillis() + LOCK_MS)
                .putInt("fail_count", 0)
                .apply()
            return "Too many failed attempts — wait ${LOCK_MS / 1000}s and try again."
        }
        edit.apply()
        return null
    }

    private fun clearFailures(ctx: Context) {
        prefs(ctx).edit().remove("fail_count").remove("fail_until").apply()
    }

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
