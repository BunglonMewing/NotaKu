package com.example.notaku.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Hasil operasi sinkronisasi. */
sealed class SyncResult {
    data object Ok : SyncResult()
    data class Info(val message: String) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

/**
 * Sinkronisasi ke collection "notes" di Cloud Firestore.
 * Butuh google-services.json + Firestore aktif; jika tidak ada,
 * pemanggilan melempar IllegalStateException yang ditangkap UI.
 */
object FirestoreSync {

    private const val COLLECTION = "notes"
    private const val BATCH_SIZE = 400

    private fun db(): FirebaseFirestore = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        throw IllegalStateException(
            "Firebase belum dikonfigurasi. Tambahkan google-services.json ke folder app/ lalu sync.", e
        )
    }

    /** Tes koneksi: baca 1 dokumen. */
    suspend fun test(): SyncResult = runCatching {
        db().collection(COLLECTION).limit(1).get().await()
        SyncResult.Ok
    }.getOrElse { SyncResult.Error(it.message ?: "Gagal terhubung") }

    /** Upload semua catatan (batch 400). */
    suspend fun pushAll(notes: List<Note>): SyncResult = runCatching {
        val firestore = db()
        val col = firestore.collection(COLLECTION)
        notes.chunked(BATCH_SIZE).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { note -> batch.set(col.document(note.id), note.toMap()) }
            batch.commit().await()
        }
        SyncResult.Ok
    }.getOrElse { SyncResult.Error(it.message ?: "Gagal upload") }

    /** Upload satu catatan. */
    suspend fun pushOne(note: Note): SyncResult = runCatching {
        db().collection(COLLECTION).document(note.id).set(note.toMap()).await()
        SyncResult.Ok
    }.getOrElse { SyncResult.Error(it.message ?: "Gagal upload") }

    /**
     * Tarik semua dari cloud dan gabungkan lokal:
     * catatan cloud yang lebih baru menang; yang belum ada ditambahkan.
     * Mengembalikan (hasil, jumlah ditambahkan, jumlah diperbarui).
     */
    suspend fun pull(local: List<Note>): Triple<SyncResult, Int, Int> = runCatching {
        val snap = db().collection(COLLECTION).get().await()
        val merged = local.toMutableList()
        var added = 0
        var updated = 0
        snap.documents.forEach { doc ->
            val remote = noteFromMap(doc.data ?: return@forEach)
            val idx = merged.indexOfFirst { it.id == remote.id }
            if (idx < 0) { merged.add(remote); added++ }
            else if (remote.updatedAt > merged[idx].updatedAt) { merged[idx] = remote; updated++ }
        }
        NoteStore.replaceAll(merged)
        Triple(SyncResult.Ok as SyncResult, added, updated)
    }.getOrElse { Triple(SyncResult.Error(it.message ?: "Gagal menarik data"), 0, 0) }
}
