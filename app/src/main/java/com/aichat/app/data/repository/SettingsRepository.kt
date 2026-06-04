package com.aichat.app.data.repository

import com.aichat.app.data.datastore.ApiConfig
import com.aichat.app.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) {
    val apiConfig: Flow<ApiConfig> = settingsDataStore.apiConfig

    suspend fun saveApiConfig(config: ApiConfig) {
        settingsDataStore.saveApiConfig(config)
    }
}
