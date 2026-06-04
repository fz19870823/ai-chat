package com.aichat.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    companion object {
        private val KEY_CHAT_BASE_URL = stringPreferencesKey("chat_base_url")
        private val KEY_CHAT_API_KEY = stringPreferencesKey("chat_api_key")
        private val KEY_CHAT_MODEL_NAME = stringPreferencesKey("chat_model_name")
        private val KEY_USE_SHARED_API = booleanPreferencesKey("use_shared_api")
        private val KEY_IMAGE_BASE_URL = stringPreferencesKey("image_base_url")
        private val KEY_IMAGE_API_KEY = stringPreferencesKey("image_api_key")
        private val KEY_IMAGE_MODEL_NAME = stringPreferencesKey("image_model_name")
    }

    val apiConfig: Flow<ApiConfig> = context.dataStore.data.map { preferences ->
        ApiConfig(
            chatBaseUrl = preferences[KEY_CHAT_BASE_URL] ?: "",
            chatApiKey = preferences[KEY_CHAT_API_KEY] ?: "",
            chatModelName = preferences[KEY_CHAT_MODEL_NAME] ?: "gpt-3.5-turbo",
            useSharedApi = preferences[KEY_USE_SHARED_API] ?: false,
            imageBaseUrl = preferences[KEY_IMAGE_BASE_URL] ?: "",
            imageApiKey = preferences[KEY_IMAGE_API_KEY] ?: "",
            imageModelName = preferences[KEY_IMAGE_MODEL_NAME] ?: "dall-e-3"
        )
    }

    suspend fun saveApiConfig(config: ApiConfig) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CHAT_BASE_URL] = config.chatBaseUrl
            preferences[KEY_CHAT_API_KEY] = config.chatApiKey
            preferences[KEY_CHAT_MODEL_NAME] = config.chatModelName
            preferences[KEY_USE_SHARED_API] = config.useSharedApi
            preferences[KEY_IMAGE_BASE_URL] = config.imageBaseUrl
            preferences[KEY_IMAGE_API_KEY] = config.imageApiKey
            preferences[KEY_IMAGE_MODEL_NAME] = config.imageModelName
        }
    }
}
