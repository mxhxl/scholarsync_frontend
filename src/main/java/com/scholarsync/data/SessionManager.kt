package com.scholarsync.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Holds the current user's display name (signed up or logged in).
 * Persists across app restarts.
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDisplayName(): String? =
        prefs.getString(KEY_DISPLAY_NAME, null)?.takeIf { it.isNotBlank() }

    fun setDisplayName(name: String) {
        prefs.edit().putString(KEY_DISPLAY_NAME, name.trim()).apply()
    }

    fun clearDisplayName() {
        prefs.edit().remove(KEY_DISPLAY_NAME).apply()
    }

    fun getApiBaseUrl(): String = prefs.getString(KEY_API_BASE_URL, DEFAULT_API_BASE_URL) ?: DEFAULT_API_BASE_URL

    fun setApiBaseUrl(url: String) {
        prefs.edit().putString(KEY_API_BASE_URL, url.trim()).apply()
    }

    fun getApiKey(): String? = prefs.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }

    fun setApiKey(key: String?) {
        if (key.isNullOrBlank()) prefs.edit().remove(KEY_API_KEY).apply()
        else prefs.edit().putString(KEY_API_KEY, key.trim()).apply()
    }

    /** Login activity entries: (timestampMs, deviceLabel). Newest first. */
    fun getLoginActivityList(): List<Pair<Long, String>> {
        val json = prefs.getString(KEY_LOGIN_ACTIVITY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                obj.getLong("t") to obj.optString("d", "Unknown device")
            }.sortedByDescending { it.first }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Append a login event (e.g. "This device", "Android"). Keeps last MAX_LOGIN_ACTIVITY entries. */
    fun recordLoginActivity(deviceLabel: String = "This device") {
        val list = getLoginActivityList().toMutableList()
        list.add(0, System.currentTimeMillis() to deviceLabel)
        val trimmed = list.take(MAX_LOGIN_ACTIVITY)
        val arr = JSONArray()
        trimmed.forEach { (t, d) ->
            arr.put(JSONObject().put("t", t).put("d", d))
        }
        prefs.edit().putString(KEY_LOGIN_ACTIVITY, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "scholarsync_session"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_API_BASE_URL = "api_base_url"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_LOGIN_ACTIVITY = "login_activity"
        private const val MAX_LOGIN_ACTIVITY = 50
        /** Default backend URL for emulator (10.0.2.2 = host localhost). */
        const val DEFAULT_API_BASE_URL = "http://10.0.2.2:8000"
    }
}
