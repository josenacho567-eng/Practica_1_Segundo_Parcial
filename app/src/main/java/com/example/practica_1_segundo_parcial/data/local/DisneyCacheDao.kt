package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DisneyCacheDao {
    @Query("SELECT * FROM disneylist_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<DisneyCacheEntity>>
    // Cuantos hay guardados: tambien es el "offset" de la siguiente pagina de la API.
    @Query("SELECT COUNT(*) FROM disneylist_cache")
    suspend fun contar(): Int
    // Una sola llamada = una sola transaccion: la pagina se guarda completa o no se guarda.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(personajes: List<DisneyCacheEntity>)
}