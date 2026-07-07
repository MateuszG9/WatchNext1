package com.example.playnext.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games_to_play") // tabela w bazie danych (zachowana nazwa dla spójności z DAO)
data class GameEntity(
    @PrimaryKey val id: Int, // unikalne id każdego filmu/serialu w bazie danych
    val title: String, // nazwa filmu lub serialu
    val backgroundImage: String?, // ścieżka pliku graficznego/plakatu z TMDB (może być nullem)
    val releaseDate: String?, // data premiery (może być nullem)
    val status: Int = 0, // 0 - zaplanowane (domyślnie), 1: W trakcie oglądania, 2: Obejrzane
    val completedAt: String? = null // data i godzina zakończenia oglądania
)