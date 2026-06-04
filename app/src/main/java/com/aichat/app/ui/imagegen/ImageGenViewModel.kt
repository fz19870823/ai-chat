package com.aichat.app.ui.imagegen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.database.entity.GeneratedImage
import com.aichat.app.data.datastore.ApiConfig
import com.aichat.app.data.repository.ImageGenRepository
import com.aichat.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

    fun generateImage() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, generatedUrls = emptyList())

            try {
                val urls = imageGenRepository.generateImage(
                    prompt = prompt,
                    size = _uiState.value.selectedSize,
                    n = _uiState.value.imageCount,
                    apiConfig = currentApiConfig
                )

                urls.forEach { url ->
                    val image = GeneratedImage(
                        prompt = prompt,
                        imageUri = url
                    )
                    imageGenRepository.insertImage(image)
                }

                _uiState.value = _uiState.value.copy(generatedUrls = urls, prompt = "")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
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
    val generatedUrls: List<String> = emptyList()
)
