package com.example.playnext

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.example.playnext.data.local.AppDatabase
import com.example.playnext.data.remote.GameApiService
import com.example.playnext.data.GameRepository
import com.example.playnext.ui.screens.BacklogScreen
import com.example.playnext.ui.screens.SearchScreen
import com.example.playnext.ui.theme.PlayNextTheme
import com.example.playnext.ui.viewmodel.GameViewModel
import com.example.playnext.ui.viewmodel.GameViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val apiService = GameApiService.create()

        val repository = GameRepository(database.gameDao(), apiService)

        val viewModel: GameViewModel by viewModels {
            GameViewModelFactory(repository)
        }

        setContent {
            PlayNextTheme {
                var currentScreen by remember { mutableStateOf("backlog") }
                when (currentScreen) {
                    "backlog" -> BacklogScreen(
                        viewModel = viewModel,
                        onNavigateToSearch = { currentScreen = "search" }
                    )
                    "search" -> SearchScreen(
                        viewModel = viewModel,
                        onNavigateBack = { currentScreen = "backlog" }
                    )
                }
            }
        }
    }
}