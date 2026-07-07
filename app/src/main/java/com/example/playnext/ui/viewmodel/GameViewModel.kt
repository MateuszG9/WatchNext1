package com.example.playnext.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import java.util.Locale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playnext.data.local.GameEntity
import com.example.playnext.data.remote.RemoteGame
import com.example.playnext.data.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    private val apiKey = "cdac41e607997630c80115f564bd0bfd"

    val backlogGames = repository.gamesToPlay.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    var searchResults = mutableStateOf<List<RemoteGame>>(emptyList())
        private set

    var sortOrder = mutableStateOf("Brak")
        private set

    fun changeSortOrder(newOrder: String) {
        sortOrder.value = newOrder
    }

    fun searchGames(query: String) {
        viewModelScope.launch {
            if (query.isNotBlank()) {
                val apiData = repository.searchGamesFromApi(query, apiKey)

                // Pobieramy ID wszystkich filmów, które już mamy zapisane w bazie
                val existingIds = backlogGames.value.map { it.id }.toSet()

                // Mapujemy wyniki z API i ustawiamy flagę isAlreadyAdded na true, jeśli ID się pokrywa
                searchResults.value = apiData.map { remoteGame ->
                    remoteGame.copy(isAlreadyAdded = existingIds.contains(remoteGame.id))
                }
            }
        }
    }

    fun addGameToBacklog(remoteGame: RemoteGame) {
        viewModelScope.launch {
            val entity = GameEntity(
                id = remoteGame.id,
                title = remoteGame.displayName,
                backgroundImage = remoteGame.backgroundImage,
                releaseDate = remoteGame.displayReleaseDate,
                status = 0
            )
            repository.addGameToBacklog(entity)

            // Odświeżamy listę wyszukiwania, żeby nowo dodany element od razu zablokował się na zielono
            searchResults.value = searchResults.value.map {
                if (it.id == remoteGame.id) it.copy(isAlreadyAdded = true) else it
            }
        }
    }

    fun updateGameStatus(game: GameEntity, newStatus: Int) {
        viewModelScope.launch {
            val currentDateStr = if (newStatus == 2) {
                val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                formatter.format(Date())
            } else {
                null
            }
            repository.addGameToBacklog(game.copy(status = newStatus, completedAt = currentDateStr))
        }
    }

    fun removeGameFromBacklog(game: GameEntity) {
        viewModelScope.launch {
            repository.removeGameFromBacklog(game)
            // Jeśli usuniemy element z bazy, odblokowujemy go w aktualnych wynikach wyszukiwania
            searchResults.value = searchResults.value.map {
                if (it.id == game.id) it.copy(isAlreadyAdded = false) else it
            }
        }
    }
}