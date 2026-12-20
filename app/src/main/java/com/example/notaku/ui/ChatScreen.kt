package com.example.notaku.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.notaku.data.ChatMessage
import com.example.notaku.data.Sender

/**
 * Layar chatbot. Kelebihan aplikasi ini: tanya apa saja, jawaban datang dari
 * layanan NexaDev. Ada saran cepat saat percakapan masih kosong, indikator
 * saat menunggu, dan tombol "coba lagi" pada jawaban yang gagal.
 */
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    // Gulir ke pesan terbaru setiap ada pesan baru.
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Scaffold(
        floatingActionButton = {
            AnimatedVisibility(
                visible = state.messages.isNotEmpty() && !state.waiting,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(200)),
                exit = scaleOut() + fadeOut(tween(150)),
            ) {
                IconButton(onClick = { viewModel.clearChat() }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Kosongkan percakapan",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.padding(top = 16.dp, start = 20.dp, end = 16.dp, bottom = 8.dp)) {
                Text(
                    text = "Teman Ngobrol",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (state.waiting) "Sedang menulis jawaban…" else "Bertanya apa saja, jawaban langsung",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (state.messages.isEmpty()) {
                EmptyChat(onPick = { viewModel.setInput(it) }, modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.messages, key = { it.id }) { msg ->
                        MessageBubble(msg = msg, onRetry = { viewModel.retry(msg.id) })
                    }
                    if (state.waiting) {
                        item { TypingBubble() }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.input,
                    onValueChange = viewModel::setInput,
                    placeholder = { Text("Tulis pertanyaan…") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 4,
                )
                Spacer(Modifier.width(8.dp))
                val canSend = state.input.isNotBlank() && !state.waiting
                val sendAlpha by animateFloatAsState(if (canSend) 1f else 0.4f, label = "send")
                androidx.compose.material3.FilledIconButton(
                    onClick = { viewModel.send() },
                    enabled = canSend,
                    modifier = Modifier.alpha(sendAlpha).size(52.dp),
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Kirim")
                }
            }
        }
    }
}

/** Saran pertanyaan saat chat masih kosong; mencontohkan apa yang bisa ditanyakan. */
@Composable
private fun EmptyChat(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val suggestions = listOf(
        "Jelaskan apa itu Node.js",
        "Bantu aku merapikan jadwal belajar",
        "Ide masakan dari telur dan nasi",
    )
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💬", style = MaterialTheme.typography.displaySmall, modifier = Modifier.alpha(0.4f))
            Spacer(Modifier.height(12.dp))
            Text(
                "Mulai percakapan pertamamu.\nAtau pilih salah satu di bawah.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            suggestions.forEach { s ->
                TextButton(onClick = { onPick(s) }) { Text(s) }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, onRetry: () -> Unit) {
    val mine = msg.sender == Sender.USER
    val bg = when {
        mine -> MaterialTheme.colorScheme.primary
        msg.error -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when {
        mine -> MaterialTheme.colorScheme.onPrimary
        msg.error -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (mine) 16.dp else 4.dp,
        bottomEnd = if (mine) 4.dp else 16.dp,
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(text = msg.text, style = MaterialTheme.typography.bodyMedium, color = fg)
        }
        if (msg.error) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onRetry) {
                Text("Tidak terkirim. Coba lagi", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** Indikator "sedang mengetik": lingkaran putar kecil di bubble bot. */
@Composable
private fun TypingBubble() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
    }
}
