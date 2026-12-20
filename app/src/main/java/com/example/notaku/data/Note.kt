package com.example.notaku.data

import java.util.UUID
import kotlinx.serialization.Serializable

/** Item checklist di dalam catatan. */
@Serializable
data class ChecklistItem(
    val text: String = "",
    val done: Boolean = false,
)

/**
 * Model catatan. [colorIndex] merujuk ke palet warna kartu di theme
 * (-1 = warna permukaan default).
 */
@Serializable
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val body: String = "",
    val items: List<ChecklistItem> = emptyList(),
    val kind: String = "text", // "text" | "list"
    val colorIndex: Int = -1,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val trashed: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val isEmpty: Boolean
        get() = title.isBlank() && body.isBlank() && items.none { it.text.isNotBlank() }

    val visibleItems: List<ChecklistItem>
        get() = items.filter { it.text.isNotBlank() }

    fun matches(query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase()
        return title.lowercase().contains(q) ||
            body.lowercase().contains(q) ||
            tags.any { it.lowercase().contains(q) } ||
            items.any { it.text.lowercase().contains(q) }
    }
}
