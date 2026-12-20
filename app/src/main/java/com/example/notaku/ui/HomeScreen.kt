package com.example.notaku.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.items as gridItems
import kotlinx.coroutines.delay
import com.example.notaku.data.Note
import com.example.notaku.ui.theme.CardPalettes
import com.example.notaku.ui.theme.noteCardColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenNote: (String) -> Unit,
    onSync: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()
    val data by viewModel.data.collectAsState()
    var searchActive by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Note?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp, start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NotaKu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { viewModel.toggleLayout() }) {
                    Icon(
                        imageVector = if (ui.gridLayout) Icons.Filled.ViewList else Icons.Filled.GridView,
                        contentDescription = "Ganti tampilan",
                    )
                }
                IconButton(onClick = onSync) {
                    Icon(Icons.Filled.CloudSync, contentDescription = "Sinkronisasi")
                }
            }

            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = ui.query,
                        onQueryChange = viewModel::setQuery,
                        onSearch = { searchActive = false },
                        expanded = searchActive,
                        onExpandedChange = { searchActive = it },
                        placeholder = { Text("Cari catatan…") },
                    )
                },
                expanded = searchActive,
                onExpandedChange = { searchActive = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {}

            // Chips filter + tag
            LazyRow(
                modifier = Modifier.padding(top = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = ui.filter == Filter.ALL && ui.activeTag == null,
                        onClick = { viewModel.setFilter(Filter.ALL) },
                        label = { Text("Semua") },
                    )
                }
                item {
                    FilterChip(
                        selected = ui.filter == Filter.PINNED,
                        onClick = { viewModel.setFilter(Filter.PINNED) },
                        label = { Text("📌 Tersemat") },
                    )
                }
                items(data.tags) { tag ->
                    FilterChip(
                        selected = ui.activeTag == tag,
                        onClick = { viewModel.setTag(tag) },
                        label = { Text("#$tag") },
                    )
                }
                item {
                    FilterChip(
                        selected = ui.filter == Filter.ARCHIVE,
                        onClick = { viewModel.setFilter(Filter.ARCHIVE) },
                        label = { Text("📦 Arsip") },
                    )
                }
                item {
                    FilterChip(
                        selected = ui.filter == Filter.TRASH,
                        onClick = { viewModel.setFilter(Filter.TRASH) },
                        label = { Text("🗑 Sampah") },
                    )
                }
            }

            // Daftar catatan: grid <-> list dengan animasi
            AnimatedContent(
                targetState = ui.gridLayout,
                label = "layout",
                transitionSpec = {
                    (slideInVertically(tween(300)) { it / 6 } + fadeIn(tween(300)))
                        .togetherWith(fadeOut(tween(200)))
                },
                modifier = Modifier.fillMaxSize(),
            ) { grid ->
                if (data.notes.isEmpty()) {
                    EmptyState(ui.filter, ui.activeTag != null)
                } else if (grid) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        gridItems(data.notes, key = { it.id }) { note ->
                            StaggeredNoteCard(
                                note = note,
                                inTrash = ui.filter == Filter.TRASH,
                                compact = true,
                                onOpen = { onOpenNote(note.id) },
                                onRestore = { viewModel.restore(note.id) },
                                onDeleteForever = { confirmDelete = note },
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(data.notes, key = { it.id }) { note ->
                            StaggeredNoteCard(
                                note = note,
                                inTrash = ui.filter == Filter.TRASH,
                                compact = false,
                                onOpen = { onOpenNote(note.id) },
                                onRestore = { viewModel.restore(note.id) },
                                onDeleteForever = { confirmDelete = note },
                            )
                        }
                    }
                }
            }
        }

        // FAB muncul dengan animasi skala
        AnimatedVisibility(
            visible = ui.filter != Filter.TRASH,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) +
                fadeIn(tween(200)),
            exit = scaleOut() + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomEnd),
        ) {
            Button(
                onClick = { onOpenNote("") },
                modifier = Modifier.padding(20.dp).height(56.dp),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Catatan baru")
            }
        }
    }

    confirmDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Hapus permanen?") },
            text = { Text("Catatan \"${note.title.ifBlank { "tanpa judul" }}\" akan dihapus selamanya.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteForever(note.id)
                    confirmDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("Batal") }
            },
        )
    }
}

/** Kartu dengan animasi muncul berurutan (staggered) — tiap kartu punya delay kecil. */
@Composable
private fun StaggeredNoteCard(
    note: Note,
    inTrash: Boolean,
    compact: Boolean,
    onOpen: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    // Delay kecil berbasis id agar kartu muncul bergantian, bukan serentak.
    val delayMs = remember(note.id) { (note.id.hashCode() and 0xFFFF) % 150 }
    LaunchedEffect(note.id) {
        delay(delayMs.toLong())
        visible = true
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = if (visible) 1f else 0f
                alpha = p
                scaleX = 0.92f + 0.08f * p
                scaleY = 0.92f + 0.08f * p
                translationY = (1f - p) * 40f
            },
    ) {
        NoteCard(
            note = note,
            inTrash = inTrash,
            compact = compact,
            onOpen = onOpen,
            onRestore = onRestore,
            onDeleteForever = onDeleteForever,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun NoteCard(
    note: Note,
    inTrash: Boolean,
    compact: Boolean,
    onOpen: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(noteCardColor(note.colorIndex), label = "cardBg")
    Card(
        modifier = modifier.clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (note.title.isNotBlank()) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (note.pinned) Icon(Icons.Filled.PushPin, contentDescription = "Tersemat", modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(6.dp))
            if (note.kind == "list") {
                note.visibleItems.take(5).forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (item.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (item.done) 0.5f else 1f),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
                if (note.visibleItems.size > 5) {
                    Text("+${note.visibleItems.size - 5} lainnya", style = MaterialTheme.typography.labelSmall, modifier = Modifier.alpha(0.6f))
                }
            } else if (note.body.isNotBlank()) {
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = if (compact) 6 else 10,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = relativeTime(note.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.alpha(0.55f),
                )
                Spacer(Modifier.weight(1f))
                note.tags.take(2).forEach { tag ->
                    Text(
                        text = "#$tag",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp).copy(alpha = 0.7f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
            if (inTrash) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onRestore, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pulihkan")
                    }
                    TextButton(onClick = onDeleteForever, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(filter: Filter, isTag: Boolean) {
    val msg = when {
        isTag -> "Tidak ada catatan dengan tag ini."
        filter == Filter.PINNED -> "Tidak ada catatan tersemat."
        filter == Filter.ARCHIVE -> "Arsip kosong."
        filter == Filter.TRASH -> "Sampah kosong."
        else -> "Belum ada catatan — buat yang pertama!"
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📝", style = MaterialTheme.typography.displaySmall, modifier = Modifier.alpha(0.4f))
            Spacer(Modifier.height(12.dp))
            Text(msg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.alpha(0.5f))
        }
    }
}

private fun relativeTime(ts: Long): String {
    val d = System.currentTimeMillis() - ts
    return when {
        d < 60_000 -> "baru saja"
        d < 3_600_000 -> "${d / 60_000} mnt lalu"
        d < 86_400_000 -> "${d / 3_600_000} jam lalu"
        d < 7L * 86_400_000 -> "${d / 86_400_000} hr lalu"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ts))
    }
}
