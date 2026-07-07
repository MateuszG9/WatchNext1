package com.example.playnext.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playnext.data.GameRepository

class GameViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory { // przekazanie parametrów repozytorium do konstruktora ViewModel
    override fun <T : ViewModel> create(modelClass: Class<T>): T { // nadpisanie metody tworzenia instancji klas ViewModel
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) { // sprawdzenie czy system żąda utworzenia klasy GameViewModel
            @Suppress("UNCHECKED_CAST") // wyciszenie ostrzeżenia kompilatora
            return GameViewModel(repository) as T // tworzenie ViewModelu z repozytorium i rzutowanie na typ T
        }
        throw IllegalArgumentException("Unknown ViewModel class") // wyrzucenie błędu aplikacji przy nieznanej klasie
    }
}