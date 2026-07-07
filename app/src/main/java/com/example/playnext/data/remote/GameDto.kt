package com.example.playnext.data.remote

import com.google.gson.annotations.SerializedName

data class GameSearchResponse( // glowny obiekt odpowiedzi z API TMDB
    @SerializedName("results") val results: List<RemoteGame> // łączy klucz z pliku JSON ze zmienną Kotlina
)

data class RemoteGame( // model pojedynczego filmu/serialu prosto z internetu
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("poster_path") val backgroundImage: String?,
    @SerializedName("release_date") val releaseDateMovie: String?,
    @SerializedName("first_air_date") val releaseDateTV: String?,
    val isAlreadyAdded: Boolean = false // NOWE: Flaga informująca, czy pozycja jest już w bazie danych
) {
    val displayName: String
        get() = title ?: name ?: "Brak tytułu"

    val displayReleaseDate: String?
        get() = releaseDateMovie ?: releaseDateTV
}