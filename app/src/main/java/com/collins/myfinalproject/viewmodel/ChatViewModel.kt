package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Message
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.ChatRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatViewModel(
    val authRepository: AuthRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<Resource<List<Message>>>(Resource.Loading)
    val messages: StateFlow<Resource<List<Message>>> = _messages

    fun fetchMessages(chatId: String) {
        viewModelScope.launch {
            chatRepository.getMessages(chatId).collectLatest { result ->
                _messages.value = result
            }
        }
    }

    fun sendMessage(chatId: String, text: String) {
        val currentUser = authRepository.currentUser ?: return
        if (text.isBlank()) return

        val message = Message(
            text = text,
            senderId = currentUser.id
        )

        viewModelScope.launch {
            chatRepository.sendMessage(chatId, message)
        }
    }
}
