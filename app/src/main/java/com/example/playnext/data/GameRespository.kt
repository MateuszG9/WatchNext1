package com.example.playnext.data

import com.example.playnext.data.local.GameDao
import com.example.playnext.data.local.GameEntity
import com.example.playnext.data.remote.GameApiService
import com.example.playnext.data.remote.RemoteGame
import kotlinx.coroutines.flow.Flow

class GameRepository( // klasa łącząca Room (baza danych) z Retrofitem (sieć)
    private val gameDao: GameDao,
    private val apiService: GameApiService
) {
    // pobieranie filmów/seriali z lokalnej bazy danych -> zwraca Flow, czyli UI samo sie odswiezy
    val gamesToPlay: Flow<List<GameEntity>> = gameDao.getAllGames()

    // szukanie filmów/seriali w sieci za pomoca Retrofita
    suspend fun searchGamesFromApi(query: String, apiKey: String): List<RemoteGame> {
        return try {
            val response = apiService.searchGames(query, apiKey)
            response.results
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList() // w razie bledu zwraca pusta liste
        }
    }

    // wstawianie filmu/serialu do lokalnego backlogu
    suspend fun addGameToBacklog(game: GameEntity) {
        gameDao.insertGame(game)
    }

    // usuwa film/serial z listy
    suspend fun removeGameFromBacklog(game: GameEntity) {
        gameDao.deleteGame(game)
    }

    // zmiana statusu filmu/serialu
    suspend fun updateGameStatus(id: Int, newStatus: Int) {
        gameDao.updateGameStatus(id, newStatus)
    }
}