package com.example.notaku.data

import java.util.UUID

/** Item checklist di dalam catatan. */
data class ChecklistItem(
    val text: String = "",
    val done: Boolean = false,
)

/**
 * Model catatan. [colorIndex] merujuk ke palet warna kartu di theme
 * (-1 = warna permukaan default).
 */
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

/* ---------- Konversi ke/ dari Map Firestore ---------- */

@Suppress("UNCHECKED_CAST")
fun Note.toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "title" to title,
    "body" to body,
    "kind" to kind,
    "colorIndex" to colorIndex,
    "pinned" to pinned,
    "archived" to archived,
    "trashed" to trashed,
    "tags" to tags,
    "createdAt" to createdAt,
    "updatedAt" to updatedAt,
    "items" to items.map { mapOf("text" to it.text, "done" to it.done) },
)

@Suppress("UNCHECKED_CAST")
fun noteFromMap(map: Map<String, Any?>): Note = Note(
    id = (map["id"] as? String) ?: UUID.randomUUID().toString(),
    title = map["title"] as? String ?: "",
    body = map["body"] as? String ?: "",
    kind = map["kind"] as? String ?: "text",
    colorIndex = (map["colorIndex"] as? Long)?.toInt() ?: -1,
    pinned = map["pinned"] as? Boolean ?: false,
    archived = map["archived"] as? Boolean ?: false,
    trashed = map["trashed"] as? Boolean ?: false,
    tags = (map["tags"] as? List<Any?>).orEmpty().mapNotNull { it?.toString() },
    createdAt = (map["createdAt"] as? Long) ?: System.currentTimeMillis(),
    updatedAt = (map["updatedAt"] as? Long) ?: System.currentTimeMillis(),
    items = (map["items"] as? List<Any?>).orEmpty().mapNotNull { raw ->
        val m = raw as? Map<String, Any?> ?: return@mapNotNull null
        ChecklistItem(text = m["text"]?.toString() ?: "", done = m["done"] as? Boolean ?: false)
    },
)
