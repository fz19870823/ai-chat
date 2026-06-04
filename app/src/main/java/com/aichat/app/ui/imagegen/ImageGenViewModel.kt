package com.aichat.app.ui.imagegen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.database.entity.GeneratedImage
import com.aichat.app.data.datastore.ApiConfig
import com.aichat.app.data.repository.ImageGenRepository
import com.aichat.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageGenViewModel @Inject constructor(
    private val imageGenRepository: ImageGenRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val images = imageGenRepository.getAllImages()

    private val _uiState = MutableStateFlow(ImageGenUiState())
    val uiState: StateFlow<ImageGenUiState> = _uiState.asStateFlow()

    private var currentApiConfig: ApiConfig = ApiConfig()

    init {
        viewModelScope.launch {
            settingsRepository.apiConfig.collect { config ->
                currentApiConfig = config
            }
        }
    }

    fun onPromptChanged(text: String) {
        _uiState.value = _uiState.value.copy(prompt = text)
    }

    fun onSizeChanged(size: String) {
        _uiState.value = _uiState.value.copy(selectedSize = size)
    }

    fun onCountChanged(count: Int) {
        _uiState.value = _uiState.value.copy(imageCount = count)
    }

    fun onAutoRetryToggleChanged(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(autoRetryEnabled = enabled)
    }

    fun generateImage() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                generatedUrls = emptyList(),
                retryStatus = null
            )

            val maxRetries = if (_uiState.value.autoRetryEnabled) 3 else 1
            var urls: List<String> = emptyList()
            var lastError: String? = null

            for (attempt in 1..maxRetries) {
                try {
                    urls = imageGenRepository.generateImage(
                        prompt = prompt,
                        size = _uiState.value.selectedSize,
                        n = _uiState.value.imageCount,
                        apiConfig = currentApiConfig
                    )

                    if (urls.isNotEmpty()) break

                    if (attempt < maxRetries && _uiState.value.autoRetryEnabled) {
                        val msg = "未检测到图片，自动重试 ($attempt/$maxRetries)..."
                        _uiState.value = _uiState.value.copy(retryStatus = msg)
                        delay(1500)
                    } else {
                        lastError = "未检测到图片"
                    }
                } catch (e: Exception) {
                    lastError = e.message
                    if (attempt < maxRetries && _uiState.value.autoRetryEnabled) {
                        val msg = "失败，自动重试 ($attempt/$maxRetries)..."
                        _uiState.value = _uiState.value.copy(retryStatus = msg)
                        delay(1500)
                    }
                }
            }

            if (urls.isNotEmpty()) {
                urls.forEach { url ->
                    val image = GeneratedImage(
                        prompt = prompt,
                        imageUri = url
                    )
                    imageGenRepository.insertImage(image)
                }
                _uiState.value = _uiState.value.copy(
                    generatedUrls = urls,
                    prompt = "",
                    retryStatus = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    error = lastError,
                    retryStatus = null
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ImageGenUiState(
    val prompt: String = "",
    val selectedSize: String = "1024x1024",
    val imageCount: Int = 1,
    val isLoading: Boolean = false,
    val error: String? = null,
    val generatedUrls: List<String> = emptyList(),
    val autoRetryEnabled: Boolean = true,
    val retryStatus: String? = null
)
