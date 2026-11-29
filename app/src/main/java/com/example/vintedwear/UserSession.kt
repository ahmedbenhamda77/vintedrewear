
package com.example.vintedwear

import android.content.Context

class UserSession(context: Context) {

    private val preferences = context.getSharedPreferences(
        "VintedWearSession",
        Context.MODE_PRIVATE
    )

    fun saveUser(email: String) {
        preferences.edit()
            .putString("user_email", email)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun getUserEmail(): String? {
        return preferences.getString("user_email", null)
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("is_logged_in", false)
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }
}
