package com.aichat.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.api.ModelInfo
import com.aichat.app.data.datastore.ApiConfig
import com.aichat.app.data.repository.ChatRepository
import com.aichat.app.data.repository.ImageGenRepository
import com.aichat.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val chatRepository: ChatRepository,
    private val imageGenRepository: ImageGenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.apiConfig.collect { config ->
                _uiState.value = _uiState.value.copy(
                    chatBaseUrl = config.chatBaseUrl,
                    chatApiKey = config.chatApiKey,
                    chatModelName = config.chatModelName,
                    useSharedApi = config.useSharedApi,
                    imageBaseUrl = config.imageBaseUrl,
                    imageApiKey = config.imageApiKey,
                    imageModelName = config.imageModelName
                )
            }
        }
    }

    // ---- 聊天 API ----

    fun onChatBaseUrlChanged(url: String) {
        _uiState.value = _uiState.value.copy(chatBaseUrl = url)
    }

    fun onChatApiKeyChanged(key: String) {
        _uiState.value = _uiState.value.copy(chatApiKey = key)
    }

    // ---- 共享API开关 ----

    fun onUseSharedApiChanged(shared: Boolean) {
        _uiState.value = _uiState.value.copy(useSharedApi = shared)
    }

    // ---- 聊天模型 ----

    fun onChatModelNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(chatModelName = name)
    }

    fun onModelSourceModeChanged(manual: Boolean) {
        _uiState.value = _uiState.value.copy(isManualModelMode = manual)
    }

    fun onModelSelected(model: ModelInfo) {
        _uiState.value = _uiState.value.copy(
            chatModelName = model.id,
            isModelDropdownExpanded = false
        )
    }

    fun toggleModelDropdown() {
        _uiState.value = _uiState.value.copy(
            isModelDropdownExpanded = !_uiState.value.isModelDropdownExpanded
        )
    }

    fun dismissModelDropdown() {
        _uiState.value = _uiState.value.copy(isModelDropdownExpanded = false)
    }

    fun fetchModels() {
        _uiState.value = _uiState.value.copy(isFetchingModels = true, modelFetchError = null)
        viewModelScope.launch {
            try {
                val tempConfig = ApiConfig(
                    chatBaseUrl = _uiState.value.chatBaseUrl,
                    chatApiKey = _uiState.value.chatApiKey
                )
                val result = chatRepository.fetchModels(tempConfig)
                result.fold(
                    onSuccess = { models ->
                        // 如果当前模型不在列表中，自动选第一个
                        val currentModel = _uiState.value.chatModelName
                        val modelIds = models.map { it.effectiveId() }.toSet()
                        val newModelName = if (currentModel in modelIds) currentModel
                                          else models.firstOrNull()?.effectiveId() ?: currentModel
                        _uiState.value = _uiState.value.copy(
                            chatModelName = newModelName,
                            modelList = models,
                            isFetchingModels = false,
                            modelFetchError = "成功: ${models.size} 个模型"
                        )
                    },
                    onFailure = { e ->
                        _uiState.value = _uiState.value.copy(
                            isFetchingModels = false,
                            modelFetchError = "失败: ${e.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isFetchingModels = false,
                    modelFetchError = "异常: ${e.message}"
                )
            }
        }
    }

    // ---- 图片模型 ----

    fun onImageModelNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(imageModelName = name)
    }

    fun onImageModelSourceModeChanged(manual: Boolean) {
        _uiState.value = _uiState.value.copy(isManualImageModelMode = manual)
    }

    fun onImageModelSelected(model: ModelInfo) {
        _uiState.value = _uiState.value.copy(
            imageModelName = model.id,
            isImageModelDropdownExpanded = false
        )
    }

    fun toggleImageModelDropdown() {
        _uiState.value = _uiState.value.copy(
            isImageModelDropdownExpanded = !_uiState.value.isImageModelDropdownExpanded
        )
    }

    fun dismissImageModelDropdown() {
        _uiState.value = _uiState.value.copy(isImageModelDropdownExpanded = false)
    }

    fun fetchImageModels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isFetchingImageModels = true,
                imageModelFetchError = null
            )

            // 共享API模式下使用聊天接口的配置来获取模型
            val tempConfig = if (_uiState.value.useSharedApi) {
                ApiConfig(
                    chatBaseUrl = _uiState.value.chatBaseUrl,
                    chatApiKey = _uiState.value.chatApiKey,
                    useSharedApi = true
                )
            } else {
                ApiConfig(
                    imageBaseUrl = _uiState.value.imageBaseUrl,
                    imageApiKey = _uiState.value.imageApiKey
                )
            }

            val result = imageGenRepository.fetchModels(tempConfig)
            result.fold(
                onSuccess = { models ->
                        val currentModel = _uiState.value.imageModelName
                        val modelIds = models.map { it.effectiveId() }.toSet()
                        val newModelName = if (currentModel in modelIds) currentModel
                                          else models.firstOrNull()?.effectiveId() ?: currentModel
                        _uiState.value = _uiState.value.copy(
                            imageModelName = newModelName,
                            imageModelList = models,
                            isFetchingImageModels = false
                        )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isFetchingImageModels = false,
                        imageModelFetchError = e.message ?: "获取图片模型列表失败"
                    )
                }
            )
        }
    }

    // ---- 图片 API ----

    fun onImageBaseUrlChanged(url: String) {
        _uiState.value = _uiState.value.copy(imageBaseUrl = url)
    }

    fun onImageApiKeyChanged(key: String) {
        _uiState.value = _uiState.value.copy(imageApiKey = key)
    }

    // ---- 保存 ----

    fun saveConfig() {
        viewModelScope.launch {
            val config = ApiConfig(
                chatBaseUrl = _uiState.value.chatBaseUrl,
                chatApiKey = _uiState.value.chatApiKey,
                chatModelName = _uiState.value.chatModelName,
                useSharedApi = _uiState.value.useSharedApi,
                imageBaseUrl = _uiState.value.imageBaseUrl,
                imageApiKey = _uiState.value.imageApiKey,
                imageModelName = _uiState.value.imageModelName
            )
            settingsRepository.saveApiConfig(config)
            _uiState.value = _uiState.value.copy(saveSuccess = true)
        }
    }

    fun resetSaveSuccess() {
        _uiState.value = _uiState.value.copy(saveSuccess = false)
    }
}

data class SettingsUiState(
    // 聊天
    val chatBaseUrl: String = "",
    val chatApiKey: String = "",
    val chatModelName: String = "gpt-3.5-turbo",
    val isManualModelMode: Boolean = false,
    val modelList: List<ModelInfo> = emptyList(),
    val isFetchingModels: Boolean = false,
    val modelFetchError: String? = null,
    val isModelDropdownExpanded: Boolean = false,
    // 共享API
    val useSharedApi: Boolean = false,
    // 图片
    val imageBaseUrl: String = "",
    val imageApiKey: String = "",
    val imageModelName: String = "dall-e-3",
    val isManualImageModelMode: Boolean = false,
    val imageModelList: List<ModelInfo> = emptyList(),
    val isFetchingImageModels: Boolean = false,
    val imageModelFetchError: String? = null,
    val isImageModelDropdownExpanded: Boolean = false,
    // 通用
    val saveSuccess: Boolean = false
)
