package com.xuanphong2026.tvailauncher.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("tv_ai_launcher_prefs")

class PrefsManager(private val context: Context) {
    private val apiKey = stringPreferencesKey("gemini_api_key")
    private val stock = stringPreferencesKey("stock_launcher_pkg")
    private val favorites = stringSetPreferencesKey("favorite_packages")
    private val defaults = setOf("com.google.android.youtube.morphe", "com.google.android.youtube.tv",
        "com.spotify.tv.android", "com.android.tv.settings")

    val apiKeyFlow = context.dataStore.data.map { it[apiKey]?.let(KeyCipher::decrypt) ?: "" }
    private val model = stringPreferencesKey("gemini_model")
    val modelFlow = context.dataStore.data.map { it[model] ?: "" }
    suspend fun saveModel(v: String) { context.dataStore.edit { it[model] = v } }
    val stockLauncherFlow = context.dataStore.data.map { it[stock] ?: "com.google.android.tvlauncher" }
    val favoritesFlow = context.dataStore.data.map { p -> p[favorites]?.takeIf { it.isNotEmpty() } ?: defaults }

    suspend fun saveApiKey(v: String) { context.dataStore.edit { it[apiKey] = KeyCipher.encrypt(v.trim()) } }
    suspend fun saveStockLauncher(v: String) { context.dataStore.edit { it[stock] = v.trim() } }
    suspend fun saveFavorites(v: Set<String>) { context.dataStore.edit { it[favorites] = v } }
}
