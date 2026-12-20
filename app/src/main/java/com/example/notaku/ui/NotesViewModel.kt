package com.example.notaku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notaku.data.Note
import com.example.notaku.data.NoteStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class NoteFilter { ALL, PINNED, ARCHIVE, TRASH }

data class NotesUiState(
    val query: String = "",
    val filter: NoteFilter = NoteFilter.ALL,
    val activeTag: String? = null,
    val gridLayout: Boolean = true,
)

class NotesViewModel : ViewModel() {

    data class NotesData(val notes: List<Note>, val tags: List<String>, val ready: Boolean)

    private val _ui = MutableStateFlow(NotesUiState())
    val ui: StateFlow<NotesUiState> = _ui.asStateFlow()

    /** Catatan terfilter + semua tag yang tersedia + status siap baca. */
    val data: StateFlow<NotesData> =
        combine(NoteStore.notes, NoteStore.ready, _ui) { notes, ready, ui ->
            val tags = notes.asSequence()
                .filter { !it.trashed }
                .flatMap { it.tags }
                .distinct()
                .sorted()
                .toList()
            val filtered = notes.filter { n ->
                val byView = when {
                    ui.filter == NoteFilter.TRASH -> n.trashed
                    n.trashed -> false
                    ui.filter == NoteFilter.ARCHIVE -> n.archived
                    ui.filter == NoteFilter.PINNED -> !n.archived && n.pinned
                    ui.activeTag != null -> !n.archived && n.tags.contains(ui.activeTag)
                    else -> !n.archived
                }
                byView && n.matches(ui.query)
            }.sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })
            NotesData(filtered, tags, ready)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, NotesData(emptyList(), emptyList(), false))

    fun setQuery(q: String) = _ui.update { it.copy(query = q) }
    fun setFilter(f: NoteFilter) = _ui.update { it.copy(filter = f, activeTag = null) }
    fun setTag(t: String) = _ui.update { it.copy(filter = NoteFilter.ALL, activeTag = t) }
    fun toggleLayout() = _ui.update { it.copy(gridLayout = !it.gridLayout) }

    fun togglePin(id: String) = NoteStore.update(id) {
        it.copy(pinned = !it.pinned, updatedAt = System.currentTimeMillis())
    }

    fun restore(id: String) = NoteStore.update(id) {
        it.copy(trashed = false, updatedAt = System.currentTimeMillis())
    }

    fun deleteForever(id: String) = NoteStore.delete(id)
}
