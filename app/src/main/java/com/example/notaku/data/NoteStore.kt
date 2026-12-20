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
import kotlinx.serialization.Serializable

/**
 * Penyimpanan lokal sederhana: semua catatan di satu file JSON
 * (`filesDir/notes.json`) dan diekspos sebagai StateFlow.
 * Singleton — diinisialisasi dari [com.example.notaku.NotaKuApp].
 */
object NoteStore {

    @Serializable
    private data class PersistedItem(val text: String, val done: Boolean)

    @Serializable
    private data class PersistedNote(
        val id: String,
        val title: String,
        val body: String,
        val items: List<PersistedItem>,
        val kind: String,
        val colorIndex: Int,
        val pinned: Boolean,
        val archived: Boolean,
        val trashed: Boolean,
        val tags: List<String>,
        val createdAt: Long,
        val updatedAt: Long,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val json = Json { ignoreUnknownKeys = true }
    private var file: File? = null

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val syncHolder = MutableStateFlow(0L)
    val lastSync: StateFlow<Long> = syncHolder.asStateFlow()

    fun init(context: Context) {
        file = File(context.filesDir, "notes.json")
        scope.launch {
            _notes.value = load()
        }
    }

    private suspend fun load(): List<Note> = withContext(Dispatchers.IO) {
        val f = file ?: return@withContext emptyList()
        runCatching {
            if (f.exists()) {
                json.decodeFromString<List<PersistedNote>>(f.readText())
                    .map { p ->
                        Note(
                            id = p.id, title = p.title, body = p.body, kind = p.kind,
                            colorIndex = p.colorIndex, pinned = p.pinned, archived = p.archived,
                            trashed = p.trashed, tags = p.tags,
                            createdAt = p.createdAt, updatedAt = p.updatedAt,
                            items = p.items.map { ChecklistItem(it.text, it.done) },
                        )
                    }
            } else emptyList()
        }.getOrElse { emptyList() }
    }

    private suspend fun persist() {
        val f = file ?: return
        val snapshot = _notes.value.map { n ->
            PersistedNote(
                n.id, n.title, n.body, n.items.map { PersistedItem(it.text, it.done) },
                n.kind, n.colorIndex, n.pinned, n.archived, n.trashed, n.tags,
                n.createdAt, n.updatedAt,
            )
        }
        withContext(Dispatchers.IO) { f.writeText(json.encodeToString(snapshot)) }
    }

    /** Ganti seluruh isi (dipakai pull dari Firestore). */
    fun replaceAll(newNotes: List<Note>) {
        _notes.value = newNotes.sortedByDescending { it.updatedAt }
        scope.launch { persist() }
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

    fun markSynced() {
        syncHolder.value = System.currentTimeMillis()
    }
}
