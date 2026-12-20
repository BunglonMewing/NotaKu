package com.example.notaku.data

import java.util.UUID

/** Siapa yang mengirim pesan di layar chat. */
enum class Sender { USER, BOT }

/** Satu bubble chat. [error] true bila bubble ini pesan gagal (bot). */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: Sender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val error: Boolean = false,
)
