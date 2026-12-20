package com.example.notaku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notaku.ui.ChatScreen
import com.example.notaku.ui.ChatViewModel
import com.example.notaku.ui.EditorScreen
import com.example.notaku.ui.NotesScreen
import com.example.notaku.ui.NotesViewModel
import com.example.notaku.ui.theme.NotaKuTheme

/** Tujuan navigasi aplikasi. */
sealed interface Destination {
    data object Notes : Destination
    data object Chat : Destination
    data class Editor(val noteId: String?) : Destination
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotaKuTheme {
                val notesViewModel: NotesViewModel = viewModel()
                val chatViewModel: ChatViewModel = viewModel()
                var destination by remember { mutableStateOf<Destination>(Destination.Notes) }

                // Tombol kembali dari editor pulang ke tab catatan.
                BackHandler(enabled = destination is Destination.Editor) {
                    destination = Destination.Notes
                }

                Scaffold(
                    bottomBar = {
                        // Navigasi hanya menampilkan tab yang benar-benar ada.
                        if (destination !is Destination.Editor) {
                            NavigationBar {
                                Tab(
                                    selected = destination == Destination.Notes,
                                    icon = Icons.Filled.Notes,
                                    label = "Catatan",
                                    onClick = { destination = Destination.Notes },
                                )
                                Tab(
                                    selected = destination == Destination.Chat,
                                    icon = Icons.Filled.ChatBubble,
                                    label = "Chat",
                                    onClick = { destination = Destination.Chat },
                                )
                            }
                        }
                    },
                ) { padding ->
                    AnimatedContent(
                        targetState = destination,
                        label = "nav",
                        transitionSpec = {
                            if (targetState is Destination.Editor) {
                                (slideInHorizontally(tween(320)) { it } + fadeIn(tween(320)))
                                    .togetherWith(slideOutHorizontally(tween(320)) { -it / 4 } + fadeOut(tween(320)))
                            } else {
                                fadeIn(tween(220)).togetherWith(fadeOut(tween(220)))
                            }.using(SizeTransform(clip = false))
                        },
                        modifier = Modifier.padding(padding),
                    ) { target ->
                        when (target) {
                            Destination.Notes -> NotesScreen(
                                viewModel = notesViewModel,
                                onOpenNote = { id -> destination = Destination.Editor(id) },
                            )
                            Destination.Chat -> ChatScreen(viewModel = chatViewModel)
                            is Destination.Editor -> EditorScreen(
                                noteId = target.noteId,
                                onBack = { destination = Destination.Notes },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Tab(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) },
    )
}
