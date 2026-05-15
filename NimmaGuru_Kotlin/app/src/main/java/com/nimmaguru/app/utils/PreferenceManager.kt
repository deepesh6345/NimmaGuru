package com.nimmaguru.app.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.nimmaguru.app.models.User

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("NimmaGuruPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USER = "user_data"
        private const val KEY_PROFILE_COMPLETED = "profile_completed"
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_LANGUAGE = "app_language"
    }

    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit()
            .putString(KEY_USER, userJson)
            .putBoolean(KEY_PROFILE_COMPLETED, user.profileCompleted)
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
    }

    fun getUser(): User? {
        val userJson = prefs.getString(KEY_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, User::class.java)
        } else null
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
    }

    fun isProfileCompleted(): Boolean {
        return prefs.getBoolean(KEY_PROFILE_COMPLETED, false)
    }

    fun setLanguage(langCode: String) {
        prefs.edit().putString(KEY_LANGUAGE, langCode).apply()
    }

    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, "en") ?: "en"
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
