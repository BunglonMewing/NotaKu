package com.example.notaku.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.notaku.data.ChecklistItem
import com.example.notaku.data.FirestoreSync
import com.example.notaku.data.Note
import com.example.notaku.data.NoteStore
import com.example.notaku.data.SyncResult
import com.example.notaku.ui.theme.CardPalettes
import com.example.notaku.ui.theme.noteCardColor
import kotlinx.coroutines.launch

@Composable
fun EditorScreen(noteId: String?, onBack: () -> Unit) {
    val initial = remember(noteId) {
        if (noteId.isNullOrBlank()) Note()
        else NoteStore.notes.value.firstOrNull { it.id == noteId } ?: Note()
    }
    var title by remember(noteId) { mutableStateOf(initial.title) }
    var body by remember(noteId) { mutableStateOf(initial.body) }
    var tagsText by remember(noteId) { mutableStateOf(initial.tags.joinToString(", ")) }
    var items by remember(noteId) { mutableStateOf(initial.items.toMutableList()) }
    var kind by remember(noteId) { mutableStateOf(initial.kind) }
    var colorIndex by remember(noteId) { mutableStateOf(initial.colorIndex) }
    var pinned by remember(noteId) { mutableStateOf(initial.pinned) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dark = isSystemInDarkTheme()

    fun buildNote(): Note = initial.copy(
        title = title.trim(),
        body = body,
        kind = kind,
        colorIndex = colorIndex,
        pinned = pinned,
        tags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
        items = items.filter { it.text.isNotBlank() },
        updatedAt = System.currentTimeMillis(),
    )

    fun finish(transform: (Note) -> Note = { it }, message: String? = null) {
        val n = transform(buildNote())
        if (n.isEmpty) {
            // Catatan kosong: jangan simpan (hapus jika tadinya sudah ada).
            if (NoteStore.notes.value.any { it.id == n.id }) NoteStore.delete(n.id)
        } else {
            NoteStore.upsert(n)
        }
        onBack()
        message?.let { /* snackbar tidak sempat tampil setelah onBack; pesan singkat di sini cukup */ }
    }

    val bg by animateColorAsState(noteCardColor(colorIndex), label = "editorBg")

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                // Baris aksi atas
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { pinned = !pinned }) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = "Sematkan",
                            tint = if (pinned) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        )
                    }
                    IconButton(onClick = {
                        kind = if (kind == "list") "text" else "list"
                    }) {
                        Icon(
                            imageVector = if (kind == "list") Icons.Filled.Subject else Icons.Filled.FormatListBulleted,
                            contentDescription = "Ganti mode",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                    IconButton(onClick = { finish({ it.copy(archived = true) }) }) {
                        Icon(Icons.Filled.Archive, contentDescription = "Arsipkan")
                    }
                    IconButton(onClick = {
                        val n = buildNote()
                        if (n.isEmpty) {
                            scope.launch { snackbar.showSnackbar("Catatan masih kosong") }
                        } else {
                            NoteStore.upsert(n)
                            scope.launch {
                                snackbar.showSnackbar("Mengunggah…")
                                val r = FirestoreSync.pushOne(n)
                                if (r is SyncResult.Ok) {
                                    NoteStore.markSynced()
                                    snackbar.showSnackbar("☁ Terunggah ke Firestore")
                                } else {
                                    snackbar.showSnackbar("✗ ${(r as SyncResult.Error).message}")
                                }
                            }
                        }
                    }) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = "Upload ke Firestore")
                    }
                    IconButton(onClick = { finish({ it.copy(trashed = true) }) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Buang ke sampah")
                    }
                }

                // Judul
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Judul") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    colors = transparentFieldColors(),
                )

                // Tag
                TextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    placeholder = { Text("Tag — pisahkan dengan koma") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = transparentFieldColors(),
                )

                Spacer(Modifier.height(12.dp))

                // Palet warna dengan animasi skala saat dipilih
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ColorSwatch(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        selected = colorIndex == -1,
                        onClick = { colorIndex = -1 },
                    )
                    CardPalettes.forEachIndexed { i, p ->
                        ColorSwatch(
                            color = if (dark) p.dark else p.light,
                            selected = colorIndex == i,
                            onClick = { colorIndex = i },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Isi: teks atau checklist, dengan transisi AnimatedContent
                AnimatedContent(
                    targetState = kind,
                    label = "kind",
                    transitionSpec = {
                        (slideInHorizontally(tween(250)) { it / 8 } + fadeIn(tween(250)))
                            .togetherWith(fadeOut(tween(150)))
                    },
                ) { currentKind ->
                    if (currentKind == "list") {
                        ChecklistEditor(items = items, onChange = { items = it.toMutableList() })
                    } else {
                        TextField(
                            value = body,
                            onValueChange = { body = it },
                            placeholder = { Text("Tulis catatan…", fontStyle = FontStyle.Italic) },
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = transparentFieldColors(),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // Baris bawah: statistik + tombol Selesai
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(bg)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (kind == "list") {
                    val done = items.count { it.done }
                    if (items.isEmpty()) "Checklist kosong" else "$done/${items.size} selesai"
                } else {
                    val words = body.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
                    "$words kata"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            )
            Spacer(Modifier.weight(1f))
            Button(onClick = { finish() }) { Text("Selesai") }
        }
    }
}

/** Warna TextField transparan agar menyatu dengan latar kartu berwarna. */
@Composable
private fun transparentFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
)

/** Lingkaran warna dengan animasi skala memantul saat dipilih. */
@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        if (selected) 1.22f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "swatch",
    )
    Box(
        modifier = Modifier
            .size(30.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
    )
}

/** Editor checklist: tiap item muncul dengan animasi masuk. */
@Composable
private fun ChecklistEditor(items: List<ChecklistItem>, onChange: (List<ChecklistItem>) -> Unit) {
    val newFocus = remember { FocusRequester() }
    var requestFocus by remember { mutableStateOf(false) }
    // Fokus dipindahkan setelah item baru selesai dikomposisi,
    // supaya FocusRequester sudah terpasang (menghindari crash).
    LaunchedEffect(items.size, requestFocus) {
        if (requestFocus && items.isNotEmpty()) {
            newFocus.requestFocus()
            requestFocus = false
        }
    }
    Column {
        items.forEachIndexed { index, item ->
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) +
                    fadeIn(tween(200)),
                exit = scaleOut() + fadeOut(tween(120)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = { done ->
                            onChange(items.mapIndexed { i, it ->
                                if (i == index) it.copy(done = done) else it
                            })
                        },
                    )
                    TextField(
                        value = item.text,
                        onValueChange = { text ->
                            onChange(items.mapIndexed { i, it ->
                                if (i == index) it.copy(text = text) else it
                            })
                        },
                        placeholder = { Text("Item…") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .then(if (index == items.size - 1) Modifier.focusRequester(newFocus) else Modifier),
                        colors = transparentFieldColors(),
                    )
                    IconButton(onClick = { onChange(items.filterIndexed { i, _ -> i != index }) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Hapus item")
                    }
                }
            }
        }
        TextButton(onClick = {
            onChange(items + ChecklistItem())
            requestFocus = true
        }) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Tambah item")
        }
    }
}
