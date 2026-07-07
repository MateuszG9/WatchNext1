package com.example.playnext.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface GameApiService { //endpointy dla biblioteki Retrofit -> metody GET, POST itp.
    @GET("search/multi") // zadanie HTTP typu GET do endpointu wyszukiwania filmów i seriali w TMDB
    suspend fun searchGames( // wykonanie zapytania w tle aplikacji (zachowana nazwa dla spójności)
        @Query("query") query: String,    // TMDB wymaga parametru "query" dla szukanej frazy
        @Query("api_key") apiKey: String,  // TMDB wymaga parametru "api_key" dla klucza API
        @Query("language") language: String = "pl-PL" // Wyniki domyślnie po polsku
    ): GameSearchResponse

    companion object { // wywolanie metod bez tworzenia instancji interfejsu
        private const val BASE_URL = "https://api.themoviedb.org/3/" // bazowy adres URL serwera TMDB API

        fun create(): GameApiService { //funkcja do tworzenia i konfiguracji instancji GameApiService
            return Retrofit.Builder()
                .baseUrl(BASE_URL) // ustawienie adresu glownego serwera TMDB
                .addConverterFactory(GsonConverterFactory.create()) // konwerter Gson -> automatycznie tlumaczy dane
                .build() // buduje konfig Retrofita
                .create(GameApiService::class.java) // generuje gotowa implementacje interfejsu
        }
    }
}