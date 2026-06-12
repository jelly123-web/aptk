package com.example.apotek

import android.content.Context

class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveLogin(username: String, adminName: String, role: String, keepLoggedIn: Boolean) {
        preferences.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ADMIN_NAME, adminName)
            .putString(KEY_ROLE, role)
            .putBoolean(KEY_KEEP_LOGGED_IN, keepLoggedIn)
            .apply()
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserName(): String {
        return preferences.getString(KEY_ADMIN_NAME, "Pengguna").orEmpty()
    }

    fun getRole(): String {
        return preferences.getString(KEY_ROLE, ROLE_PETUGAS).orEmpty()
    }

    fun isAdmin(): Boolean {
        return getRole() == ROLE_ADMIN
    }

    fun logout() {
        preferences.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "apotek_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USERNAME = "username"
        private const val KEY_ADMIN_NAME = "admin_name"
        private const val KEY_ROLE = "role"
        private const val KEY_KEEP_LOGGED_IN = "keep_logged_in"

        const val ROLE_ADMIN = "admin"
        const val ROLE_PETUGAS = "petugas"
        const val ROLE_PELANGGAN = "pelanggan"
    }
}
