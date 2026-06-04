package com.aichat.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.database.entity.ChatMessage
import com.aichat.app.data.datastore.ApiConfig
import com.aichat.app.data.repository.ChatRepository
import com.aichat.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val messages = chatRepository.getAllMessages()

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var currentApiConfig: ApiConfig = ApiConfig()

    init {
        viewModelScope.launch {
            settingsRepository.apiConfig.collect { config ->
                currentApiConfig = config
            }
        }
    }

    fun onMessageInputChanged(text: String) {
        _uiState.value = _uiState.value.copy(messageInput = text)
    }

    fun onAutoRetryToggleChanged(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(autoRetryEnabled = enabled)
    }

    fun sendMessage() {
        val messageText = _uiState.value.messageInput.trim()
        if (messageText.isEmpty() || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val userMessage = ChatMessage(
                role = "user",
                content = messageText
            )
            chatRepository.insertMessage(userMessage)

            _uiState.value = _uiState.value.copy(messageInput = "")

            try {
                val response = chatRepository.sendMessage(
                    messages = listOf(userMessage),
                    apiConfig = currentApiConfig,
                    autoRetryEnabled = _uiState.value.autoRetryEnabled
                )

                val assistantMessage = ChatMessage(
                    role = "assistant",
                    content = response
                )
                chatRepository.insertMessage(assistantMessage)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun clearMessages() {
        viewModelScope.launch {
            chatRepository.clearAllMessages()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ChatUiState(
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val autoRetryEnabled: Boolean = false,
    val error: String? = null
)
