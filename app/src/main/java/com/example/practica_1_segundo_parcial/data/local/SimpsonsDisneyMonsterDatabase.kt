package com.example.practica_1_segundo_parcial.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities  = [
        FavoritoSimpsonsEntity::class,
        FavoritoDisneyEntity::class,
        FavoritoMonsterEntity::class,
    ],
    version = 4,
    exportSchema = false
)
abstract class SimpsonsDisneyMonsterDatabase : RoomDatabase() {
    abstract fun favoritoSimpsonsDao(): FavoritoSimpsonsDao
    abstract fun favoritoDisneyDao(): FavoritoDisneyDao
    abstract fun favoritoMonsterDao(): FavoritoMonsterDao
    companion object {
        @Volatile
        private var instancia: SimpsonsDisneyMonsterDatabase? = null
        fun obtener(context: Context): SimpsonsDisneyMonsterDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    SimpsonsDisneyMonsterDatabase::class.java,
                    "PersonajesSimpsonsMonsterDisney.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}