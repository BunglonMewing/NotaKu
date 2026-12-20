package com.example.notaku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notaku.data.ChatApi
import com.example.notaku.data.ChatMessage
import com.example.notaku.data.ChatResult
import com.example.notaku.data.Sender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State layar chat. Riwayat percakapan hidup di memori selama sesi ini;
 * sengaja tidak dipersistenkan supaya chatbot terasa ringan dan segar.
 */
data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val waiting: Boolean = false,
    val input: String = "",
)

class ChatViewModel : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    fun setInput(text: String) = _state.update { it.copy(input = text) }

    /** Kirim pesan; disabled saat masih menunggu jawaban (mencegah dobel request). */
    fun send() {
        val text = _state.value.input.trim()
        if (text.isEmpty() || _state.value.waiting) return

        val userMsg = ChatMessage(sender = Sender.USER, text = text)
        _state.update {
            it.copy(messages = it.messages + userMsg, waiting = true, input = "")
        }

        viewModelScope.launch {
            val botMsg = when (val r = ChatApi.ask(text)) {
                is ChatResult.Ok -> ChatMessage(sender = Sender.BOT, text = r.text)
                is ChatResult.Error -> ChatMessage(sender = Sender.BOT, text = r.message, error = true)
            }
            _state.update { it.copy(messages = it.messages + botMsg, waiting = false) }
        }
    }

    /** Ulangi pesan terakhir yang gagal (bubble error). */
    fun retry(messageId: String) {
        val s = _state.value
        if (s.waiting) return
        val failed = s.messages.find { it.id == messageId && it.error } ?: return
        val prompt = s.messages.lastOrNull { it.sender == Sender.USER }?.text ?: return
        // buang bubble gagal, ganti dengan proses baru
        _state.update {
            it.copy(messages = it.messages.filterNot { m -> m.id == failed.id }, waiting = true)
        }
        viewModelScope.launch {
            val botMsg = when (val r = ChatApi.ask(prompt)) {
                is ChatResult.Ok -> ChatMessage(sender = Sender.BOT, text = r.text)
                is ChatResult.Error -> ChatMessage(sender = Sender.BOT, text = r.message, error = true)
            }
            _state.update { it.copy(messages = it.messages + botMsg, waiting = false) }
        }
    }

    fun clearChat() = _state.update { ChatUiState() }
}
