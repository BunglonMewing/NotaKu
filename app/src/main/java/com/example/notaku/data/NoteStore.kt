package com.example.notaku.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Penyimpanan offline: semua catatan di satu file JSON (filesDir/notes.json)
 * dan diekspos sebagai StateFlow. Tidak ada koneksi cloud sama sekali.
 * Singleton, diinisialisasi dari [com.example.notaku.NotaKuApp].
 */
object NoteStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val json = Json { ignoreUnknownKeys = true }
    private var file: File? = null

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    /** true setelah file selesai dibaca; dipakai UI untuk membedakan kosong vs loading. */
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    fun init(context: Context) {
        file = File(context.filesDir, "notes.json")
        scope.launch {
            _notes.value = load()
            _ready.value = true
        }
    }

    private suspend fun load(): List<Note> = withContext(Dispatchers.IO) {
        val f = file ?: return@withContext emptyList()
        runCatching {
            if (f.exists()) json.decodeFromString<List<Note>>(f.readText()) else emptyList()
        }.getOrElse { emptyList() }
    }

    private suspend fun persist() {
        val f = file ?: return
        val snapshot = _notes.value
        withContext(Dispatchers.IO) { f.writeText(json.encodeToString(snapshot)) }
    }

    fun upsert(note: Note) {
        val current = _notes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == note.id }
        if (idx >= 0) current[idx] = note else current.add(0, note)
        _notes.value = current
        scope.launch { persist() }
    }

    fun delete(id: String) {
        _notes.value = _notes.value.filterNot { it.id == id }
        scope.launch { persist() }
    }

    fun update(id: String, transform: (Note) -> Note) {
        _notes.value = _notes.value.map { if (it.id == id) transform(it) else it }
        scope.launch { persist() }
    }
}
