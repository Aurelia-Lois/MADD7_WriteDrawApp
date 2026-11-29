package com.example.madd7_writedrawapp.ui.theme

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_DATA = "user_data"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    fun saveSession(user: User, token: AuthToken) {
        val userJson = JSONObject().apply {
            put("id", user.id)
            put("email", user.email)
            put("handle", user.handle)
            put("displayName", user.displayName)
            put("avatarLetter", user.avatarLetter)
            put("streakCount", user.streakCount)
        }

        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, token.accessToken)
            .putString(KEY_REFRESH_TOKEN, token.refreshToken)
            .putString(KEY_USER_DATA, userJson.toString())
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }

    fun getSavedUser(): User? {
        val jsonStr = prefs.getString(KEY_USER_DATA, null) ?: return null
        return try {
            val json = JSONObject(jsonStr)
            User(
                id = json.optString("id", "user_default"),
                email = json.optString("email", ""),
                handle = json.optString("handle", "@user"),
                displayName = json.optString("displayName", "Creator"),
                avatarLetter = json.optString("avatarLetter", "C"),
                streakCount = json.optInt("streakCount", 1)
            )
        } catch (e: Exception) {
            null
        }
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
