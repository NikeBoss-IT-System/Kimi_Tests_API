package dev.bloger.aikeyshell

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object KeyStore {
    private const val FILE = "ai_key_shell_secure_v1"
    private const val KEY_API = "api_key"
    private const val KEY_ENDPOINT = "endpoint_hint"

    fun save(context: Context, apiKey: String, endpointHint: String?) {
        prefs(context).edit()
            .putString(KEY_API, apiKey.trim())
            .putString(KEY_ENDPOINT, endpointHint?.trim().orEmpty())
            .apply()
    }

    fun apiKey(context: Context): String = prefs(context).getString(KEY_API, "").orEmpty()
    fun endpoint(context: Context): String = prefs(context).getString(KEY_ENDPOINT, "").orEmpty()
    fun hasKey(context: Context): Boolean = apiKey(context).length >= 8

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun prefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
}
