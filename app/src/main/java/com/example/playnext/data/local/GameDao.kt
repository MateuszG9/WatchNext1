package com.example.playnext.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao //biblioteka Room -> zapytania SQL
interface GameDao {
    @Query("SELECT * FROM games_to_play") // pobieranie wszystkich filmów/seriali z tabeli za pomocą reaktywnego strumienia danych -> Flow
    fun getAllGames(): Flow<List<GameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) // wstawianie nowego filmu/serialu lub aktualizacja całego obiektu
    suspend fun insertGame(game: GameEntity)

    @Delete // usuwanie filmu/serialu z bazy danych
    suspend fun deleteGame(game: GameEntity)

    @Query("UPDATE games_to_play SET status = :newStatus WHERE id = :id") // aktualizacja konkretnej kolumny (statusu) dla wybranego filmu/serialu
    suspend fun updateGameStatus(id: Int, newStatus: Int)
}