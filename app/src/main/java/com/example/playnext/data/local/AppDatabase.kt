package com.example.playnext.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GameEntity::class], version = 2, exportSchema = false) //konfiguracja bazy danych Room
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao //abstrakcyjna funkcja dajaca dostep do interfejsu z zapytaniami SQL
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Wzorzec Singleton, żeby nie tworzyć wielu instancji bazy danych na raz
        fun getDatabase(context: Context): AppDatabase { //gwaranncja ze w calej apce bedzie tylko jedna instancja bazy danych
            return INSTANCE ?: synchronized(this) { //tylko jeden wątek na raz moze wejsc do tworzenia bazy danych
                val instance = Room.databaseBuilder(
                    context.applicationContext, // brak wycieku pamieci powiazanej z danym ekranem - activity
                    AppDatabase::class.java,
                    "playnext_database"
                )
                    .fallbackToDestructiveMigration() // Czyszczenie starej bazy gier przy przejściu na nową strukturę filmów/seriali
                    .build()
                INSTANCE = instance
                instance // zwraca nowo utworzona instancje bazy danych
            }
        }
    }
}