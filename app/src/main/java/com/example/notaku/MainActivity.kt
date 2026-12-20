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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notaku.ui.EditorScreen
import com.example.notaku.ui.HomeScreen
import com.example.notaku.ui.HomeViewModel
import com.example.notaku.ui.SyncScreen
import com.example.notaku.ui.theme.NotaKuTheme

sealed interface Screen {
    data object Home : Screen
    data class Editor(val noteId: String?) : Screen
    data object Sync : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotaKuTheme {
                val homeViewModel: HomeViewModel = viewModel()
                var screen by remember { mutableStateOf<Screen>(Screen.Home) }

                BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

                // Navigasi antar layar dengan transisi slide + fade.
                AnimatedContent(
                    targetState = screen,
                    label = "nav",
                    transitionSpec = {
                        if (targetState != Screen.Home) {
                            // masuk: layar baru meluncur dari kanan
                            (slideInHorizontally(tween(320)) { it } + fadeIn(tween(320)))
                                .togetherWith(slideOutHorizontally(tween(320)) { -it / 4 } + fadeOut(tween(320)))
                        } else {
                            // kembali: layar lama meluncur ke kanan
                            (slideInHorizontally(tween(320)) { -it / 4 } + fadeIn(tween(320)))
                                .togetherWith(slideOutHorizontally(tween(320)) { it } + fadeOut(tween(320)))
                        }.using(SizeTransform(clip = false))
                    },
                ) { target ->
                    when (target) {
                        Screen.Home -> HomeScreen(
                            viewModel = homeViewModel,
                            onOpenNote = { id -> screen = Screen.Editor(id) },
                            onSync = { screen = Screen.Sync },
                        )
                        is Screen.Editor -> EditorScreen(noteId = target.noteId, onBack = { screen = Screen.Home })
                        Screen.Sync -> SyncScreen(onBack = { screen = Screen.Home })
                    }
                }
            }
        }
    }
}
