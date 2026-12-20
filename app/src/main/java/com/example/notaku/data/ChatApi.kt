package com.example.notaku.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Bentuk respons API: {"status":true,"author":"NexaDev","result":"..."} */
@Serializable
private data class ChatResponse(
    val status: Boolean = false,
    val result: String = "",
)

/** Hasil satu panggilan chatbot. */
sealed class ChatResult {
    data class Ok(val text: String) : ChatResult()
    data class Error(val message: String) : ChatResult()
}

/**
 * Klien chatbot: GET ke api.nexadev.my.id/ai/deepsek?text=...
 * Dipakai hanya oleh ChatViewModel; UI tidak menyentuh kelas ini langsung.
 */
object ChatApi {

    private const val BASE_URL = "https://api.nexadev.my.id/ai/deepsek"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ask(prompt: String): ChatResult = withContext(Dispatchers.IO) {
        runCatching {
            val url = BASE_URL.toHttpUrl().newBuilder()
                .addQueryParameter("text", prompt)
                .build()
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@runCatching ChatResult.Error("Server menjawab ${resp.code}. Coba lagi sebentar lagi.")
                }
                val body = resp.body?.string().orEmpty()
                val parsed = runCatching { json.decodeFromString<ChatResponse>(body) }.getOrNull()
                when {
                    parsed == null -> ChatResult.Error("Jawaban tidak bisa dibaca.")
                    !parsed.status -> ChatResult.Error("API menolak permintaan ini.")
                    parsed.result.isBlank() -> ChatResult.Error("Jawaban kosong dari server.")
                    else -> ChatResult.Ok(parsed.result.trim())
                }
            }
        }.getOrElse { e ->
            ChatResult.Error(
                when {
                    e is java.net.UnknownHostException || e is java.net.ConnectException ->
                        "Tidak bisa terhubung. Periksa koneksi internetmu."
                    e is java.net.SocketTimeoutException ->
                        "Server terlalu lama menjawab. Coba lagi."
                    else -> e.message ?: "Terjadi kesalahan jaringan."
                }
            )
        }
    }
}
