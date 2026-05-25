package com.autistasgourmet.pethub.ui.features.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autistasgourmet.pethub.domain.repository.PetRepository
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.model.Message
import com.autistasgourmet.pethub.domain.usecase.GetChatMessagesUseCase
import com.autistasgourmet.pethub.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getChatMessagesUseCase: GetChatMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val authRepository: AuthRepository,
    val petRepository: PetRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val matchId: String = savedStateHandle["matchId"] ?: ""
    
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var currentUserEmail: String? = null
    private var currentUserUid: String? = null

    init {
        loadMessages()
        observeUser()
    }

    private fun observeUser() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                currentUserEmail = user?.email
                currentUserUid = user?.uid
            }
        }
    }

    private fun loadMessages() {
        if (matchId.isBlank()) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getChatMessagesUseCase(matchId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { messages ->
                    _uiState.update { it.copy(isLoading = false, messages = messages) }
                }
        }
    }

    fun isMessageMine(senderId: String): Boolean {
        return senderId == currentUserEmail || senderId == currentUserUid
    }

    fun onSendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            sendMessageUseCase(matchId, text)
        }
    }
}
