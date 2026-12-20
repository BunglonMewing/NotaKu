package com.example.notaku.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.notaku.data.FirestoreSync
import com.example.notaku.data.NoteStore
import com.example.notaku.data.SyncResult
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val notes by NoteStore.notes.collectAsState()
    val lastSync by NoteStore.lastSync.collectAsState()
    var status by remember { mutableStateOf("Belum ada sinkronisasi.") }
    var busy by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sinkronisasi Firestore") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Petunjuk setup
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cara hubungkan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "1. Buka console.firebase.google.com, buat project.\n" +
                            "2. Aktifkan Firestore Database (mode tes cukup untuk coba-coba).\n" +
                            "3. Tambahkan Android app dengan package com.example.notaku, unduh google-services.json, letakkan di folder app/.\n" +
                            "4. Sync Gradle, lalu tekan \"Tes koneksi\" di bawah.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row {
                        Icon(Icons.Filled.Info, contentDescription = null)
                    }
                }
            }

            // Aksi sinkronisasi
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sinkronkan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            busy = true
                            status = "Menguji koneksi…"
                            scope.launch {
                                status = when (val r = FirestoreSync.test()) {
                                    SyncResult.Ok -> "✓ Terhubung ke Firestore!"
                                    is SyncResult.Error -> "✗ ${r.message}"
                                    else -> status
                                }
                                busy = false
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null)
                        Spacer(Modifier.weight(1f))
                        Text("Tes koneksi")
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            busy = true
                            status = "Mengunggah ${notes.size} catatan…"
                            scope.launch {
                                status = when (val r = FirestoreSync.pushAll(notes)) {
                                    SyncResult.Ok -> {
                                        NoteStore.markSynced()
                                        "✓ ${notes.size} catatan terunggah ke collection \"notes\"."
                                    }
                                    is SyncResult.Error -> "✗ ${r.message}"
                                    else -> status
                                }
                                busy = false
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null)
                        Spacer(Modifier.weight(1f))
                        Text("⬆ Upload semua")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            busy = true
                            status = "Menarik data dari cloud…"
                            scope.launch {
                                val (r, added, updated) = FirestoreSync.pull(notes)
                                status = when (r) {
                                    SyncResult.Ok -> {
                                        NoteStore.markSynced()
                                        "✓ $added ditambahkan, $updated diperbarui."
                                    }
                                    is SyncResult.Error -> "✗ ${r.message}"
                                    else -> status
                                }
                                busy = false
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null)
                        Spacer(Modifier.weight(1f))
                        Text("⬇ Tarik dari cloud")
                    }
                }
            }

            // Status dengan animasi ganti teks
            AnimatedContent(
                targetState = status,
                label = "status",
                transitionSpec = {
                    (slideInVertically(tween(250)) { it / 2 } + fadeIn(tween(250)))
                        .togetherWith(fadeOut(tween(150)))
                },
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (text.startsWith("✓")) MaterialTheme.colorScheme.primary
                    else if (text.startsWith("✗")) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

            if (lastSync > 0) {
                Text(
                    text = "Sinkron terakhir: " +
                        SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(lastSync)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
