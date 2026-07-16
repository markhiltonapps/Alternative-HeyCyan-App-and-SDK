package com.fersaiyan.cyanbridge.agent

import android.content.Context
import android.util.Base64
import android.util.Patterns
import java.security.SecureRandom
import java.util.Locale

object ProSubscriptionServerPrefs {
    private const val PREFS_NAME = "pro_subscription_server_prefs"
    private const val KEY_VERIFY_URL = "verify_url"
    private const val KEY_API_TOKEN = "api_token"
    private const val KEY_ACCOUNT_EMAIL = "account_email"
    private const val KEY_CHECKOUT_STATE = "checkout_state"
    private const val KEY_CHECKOUT_STATE_AT = "checkout_state_at"

    // Web-checkout callbacks must be honored only within this window after the app
    // initiated checkout, to limit replay of a leaked state nonce.
    private const val CHECKOUT_STATE_TTL_MS = 60L * 60L * 1000L

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getVerifyUrl(context: Context): String =
        prefs(context).getString(KEY_VERIFY_URL, "").orEmpty().trim()

    fun setVerifyUrl(context: Context, url: String?) {
        val value = url?.trim().orEmpty()
        prefs(context).edit().apply {
            if (value.isBlank()) remove(KEY_VERIFY_URL) else putString(KEY_VERIFY_URL, value)
        }.apply()
    }

    fun getApiToken(context: Context): String =
        prefs(context).getString(KEY_API_TOKEN, "").orEmpty().trim()

    fun setApiToken(context: Context, token: String?) {
        val value = token?.trim().orEmpty()
        prefs(context).edit().apply {
            if (value.isBlank()) remove(KEY_API_TOKEN) else putString(KEY_API_TOKEN, value)
        }.apply()
    }

    fun getAccountEmail(context: Context): String =
        sanitizeAccountEmail(prefs(context).getString(KEY_ACCOUNT_EMAIL, ""))

    fun setAccountEmail(context: Context, email: String?) {
        val value = sanitizeAccountEmail(email)
        prefs(context).edit().apply {
            if (value.isBlank()) remove(KEY_ACCOUNT_EMAIL) else putString(KEY_ACCOUNT_EMAIL, value)
        }.apply()
    }

    /**
     * Generates a one-time CSRF state nonce for a web-checkout launch and persists it.
     * The value is sent to the checkout server and must be echoed back on the callback
     * deep link, where [consumeCheckoutState] validates it.
     */
    fun generateCheckoutState(context: Context): String {
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        val state = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        prefs(context).edit()
            .putString(KEY_CHECKOUT_STATE, state)
            .putLong(KEY_CHECKOUT_STATE_AT, System.currentTimeMillis())
            .apply()
        return state
    }

    /**
     * Validates and consumes a checkout state nonce returned on the callback deep link.
     * Returns true only if it matches the pending nonce and has not expired. The nonce is
     * always cleared afterwards so it cannot be replayed.
     */
    fun consumeCheckoutState(context: Context, state: String?): Boolean {
        val expected = prefs(context).getString(KEY_CHECKOUT_STATE, "").orEmpty()
        val issuedAt = prefs(context).getLong(KEY_CHECKOUT_STATE_AT, 0L)
        clearCheckoutState(context)

        val provided = state?.trim().orEmpty()
        if (expected.isBlank() || provided.isBlank()) return false
        if (System.currentTimeMillis() - issuedAt > CHECKOUT_STATE_TTL_MS) return false
        return constantTimeEquals(expected, provided)
    }

    fun clearCheckoutState(context: Context) {
        prefs(context).edit()
            .remove(KEY_CHECKOUT_STATE)
            .remove(KEY_CHECKOUT_STATE_AT)
            .apply()
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        val aBytes = a.toByteArray(Charsets.UTF_8)
        val bBytes = b.toByteArray(Charsets.UTF_8)
        if (aBytes.size != bBytes.size) return false
        var result = 0
        for (i in aBytes.indices) {
            result = result or (aBytes[i].toInt() xor bBytes[i].toInt())
        }
        return result == 0
    }

    fun normalizeAccountEmail(email: String?): String =
        email?.trim()?.lowercase(Locale.US).orEmpty()

    fun isUsableAccountEmail(email: String?): Boolean {
        val normalized = normalizeAccountEmail(email)
        if (normalized.isBlank()) return false
        if (normalized.startsWith("relay_")) return false
        if (normalized.endsWith("@cyanbridge.placeholder")) return false
        return Patterns.EMAIL_ADDRESS.matcher(normalized).matches()
    }

    private fun sanitizeAccountEmail(email: String?): String {
        val normalized = normalizeAccountEmail(email)
        return if (isUsableAccountEmail(normalized)) normalized else ""
    }
}
