package com.simats.vidhyarakshak

import android.content.Context
import android.content.SharedPreferences

object PremiumSession {
    private const val PREF_NAME = "PremiumPrefs"
    private const val KEY_IS_PREMIUM = "is_premium"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isPremium(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_PREMIUM, false)
    }

    fun setPremium(context: Context, isPremium: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IS_PREMIUM, isPremium).apply()
    }
}
