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

enum class Filter { ALL, PINNED, ARCHIVE, TRASH }

data class HomeUiState(
    val query: String = "",
    val filter: Filter = Filter.ALL,
    val activeTag: String? = null,
    val gridLayout: Boolean = true,
)

class HomeViewModel : ViewModel() {

    data class HomeData(val notes: List<Note>, val tags: List<String>)

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    /** Catatan terfilter + semua tag yang tersedia. */
    val data: StateFlow<HomeData> = combine(NoteStore.notes, _ui) { notes, ui ->
        val tags = notes.asSequence()
            .filter { !it.trashed }
            .flatMap { it.tags }
            .distinct()
            .sorted()
            .toList()
        val filtered = notes.filter { n ->
            val byView = when {
                ui.filter == Filter.TRASH -> n.trashed
                n.trashed -> false
                ui.filter == Filter.ARCHIVE -> n.archived
                ui.filter == Filter.PINNED -> !n.archived && n.pinned
                ui.activeTag != null -> !n.archived && n.tags.contains(ui.activeTag)
                else -> !n.archived
            }
            byView && n.matches(ui.query)
        }.sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })
        HomeData(filtered, tags)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HomeData(emptyList(), emptyList()))

    fun setQuery(q: String) = _ui.update { it.copy(query = q) }
    fun setFilter(f: Filter) = _ui.update { it.copy(filter = f, activeTag = null) }
    fun setTag(t: String) = _ui.update { it.copy(filter = Filter.ALL, activeTag = t) }
    fun toggleLayout() = _ui.update { it.copy(gridLayout = !it.gridLayout) }

    fun togglePin(id: String) = NoteStore.update(id) {
        it.copy(pinned = !it.pinned, updatedAt = System.currentTimeMillis())
    }

    fun restore(id: String) = NoteStore.update(id) {
        it.copy(trashed = false, updatedAt = System.currentTimeMillis())
    }

    fun deleteForever(id: String) = NoteStore.delete(id)
}
