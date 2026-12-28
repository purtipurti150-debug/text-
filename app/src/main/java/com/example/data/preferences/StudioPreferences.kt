package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ProviderId
import com.example.data.security.ApiKeyCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "kala_studio_prefs")

data class StudioSettings(
    val apiKeys: Map<ProviderId, String> = emptyMap(),
    val customBaseUrls: Map<ProviderId, String> = emptyMap(),
    val isOfflineModeForced: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val lastPhotoModelId: String = "gemini-nano-banana-2.1",
    val lastVideoModelId: String = "kala-offline-motion"
) {
    fun getKeyFor(providerId: ProviderId): String = apiKeys[providerId].orEmpty()
    fun hasKeyFor(providerId: ProviderId): Boolean = getKeyFor(providerId).isNotBlank()
    fun getCustomUrl(providerId: ProviderId): String = customBaseUrls[providerId].orEmpty()
}

class StudioPreferences(private val context: Context) {
    private val offlineKey = booleanPreferencesKey("force_offline_mode")
    private val langKey = stringPreferencesKey("app_language")
    private val photoModelKey = stringPreferencesKey("last_photo_model")
    private val videoModelKey = stringPreferencesKey("last_video_model")

    private fun apiKeyPref(providerId: ProviderId) = stringPreferencesKey("enc_key_${providerId.name}")
    private fun urlPref(providerId: ProviderId) = stringPreferencesKey("base_url_${providerId.name}")

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val keys = mutableMapOf<ProviderId, String>()
        val urls = mutableMapOf<ProviderId, String>()
        ProviderId.entries.forEach { provider ->
            val enc = prefs[apiKeyPref(provider)].orEmpty()
            if (enc.isNotBlank()) {
                val dec = ApiKeyCrypto.decrypt(enc)
                if (dec.isNotBlank()) keys[provider] = dec
            }
            val url = prefs[urlPref(provider)].orEmpty()
            if (url.isNotBlank()) urls[provider] = url
        }
        StudioSettings(
            apiKeys = keys,
            customBaseUrls = urls,
            isOfflineModeForced = prefs[offlineKey] ?: false,
            language = if (prefs[langKey] == AppLanguage.HINDI.code) AppLanguage.HINDI else AppLanguage.ENGLISH,
            lastPhotoModelId = prefs[photoModelKey] ?: "gemini-nano-banana-2.1",
            lastVideoModelId = prefs[videoModelKey] ?: "kala-offline-motion"
        )
    }

    suspend fun saveApiKey(providerId: ProviderId, rawKey: String) {
        context.studioDataStore.edit { prefs ->
            val trimmed = rawKey.trim()
            if (trimmed.isEmpty()) {
                prefs.remove(apiKeyPref(providerId))
            } else {
                prefs[apiKeyPref(providerId)] = ApiKeyCrypto.encrypt(trimmed)
            }
        }
    }

    suspend fun saveCustomBaseUrl(providerId: ProviderId, rawUrl: String) {
        context.studioDataStore.edit { prefs ->
            val trimmed = rawUrl.trim()
            if (trimmed.isEmpty()) {
                prefs.remove(urlPref(providerId))
            } else {
                prefs[urlPref(providerId)] = trimmed
            }
        }
    }

    suspend fun setOfflineModeForced(forced: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[offlineKey] = forced
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.studioDataStore.edit { prefs ->
            prefs[langKey] = language.code
        }
    }

    suspend fun setLastPhotoModel(modelId: String) {
        context.studioDataStore.edit { prefs ->
            prefs[photoModelKey] = modelId
        }
    }

    suspend fun setLastVideoModel(modelId: String) {
        context.studioDataStore.edit { prefs ->
            prefs[videoModelKey] = modelId
        }
    }
}
