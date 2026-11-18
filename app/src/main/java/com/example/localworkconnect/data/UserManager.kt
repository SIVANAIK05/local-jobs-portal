package com.example.localworkconnect.data

import android.content.Context
import android.content.SharedPreferences
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.ui.KaamSetuRole

data class UserProfile(
    val name: String,
    val phone: String,
    val role: KaamSetuRole,
    val language: AppLanguage,
    val isLoggedIn: Boolean
)

class UserManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("kaamsetu_user_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_NAME = "user_name"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_ROLE = "user_role"
        private const val KEY_LANGUAGE = "user_language"
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getProfile(): UserProfile {
        val name = prefs.getString(KEY_NAME, "Worker") ?: "Worker"
        val phone = prefs.getString(KEY_PHONE, "9876543210") ?: "9876543210"
        val roleStr = prefs.getString(KEY_ROLE, KaamSetuRole.WORKER.name) ?: KaamSetuRole.WORKER.name
        val role = try {
            KaamSetuRole.valueOf(roleStr)
        } catch (_: Exception) {
            KaamSetuRole.WORKER
        }
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code) ?: AppLanguage.ENGLISH.code
        val language = AppLanguage.fromCode(langCode)
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

        return UserProfile(
            name = name,
            phone = phone,
            role = role,
            language = language,
            isLoggedIn = isLoggedIn
        )
    }

    fun saveProfile(name: String, phone: String, role: KaamSetuRole, language: AppLanguage) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_NAME, name)
            .putString(KEY_PHONE, phone)
            .putString(KEY_ROLE, role.name)
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }

    fun updatePhone(newPhone: String) {
        prefs.edit()
            .putString(KEY_PHONE, newPhone)
            .apply()
    }

    fun updateRole(newRole: KaamSetuRole) {
        prefs.edit()
            .putString(KEY_ROLE, newRole.name)
            .apply()
    }

    fun updateLanguage(newLanguage: AppLanguage) {
        prefs.edit()
            .putString(KEY_LANGUAGE, newLanguage.code)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
