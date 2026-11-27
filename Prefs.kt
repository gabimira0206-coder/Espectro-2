package com.proyecto.espectro

import android.content.Context

object Prefs {
    private const val FILE = "espectro_settings"
    fun getApiKey(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("api_key", "") ?: ""
    fun setApiKey(context: Context, key: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString("api_key", key.trim()).apply()
    }
    fun getModel(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("model", "gpt-4.1-mini") ?: "gpt-4.1-mini"
    fun setModel(context: Context, model: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString("model", model.trim()).apply()
    }
}
