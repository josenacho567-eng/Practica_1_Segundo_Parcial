package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimpsonsCacheDao {
    @Query("SELECT * FROM simpsons_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<SimpsonsCacheEntity>>

    @Query("SELECT COUNT(*) FROM simpsons_cache")
    suspend fun contar(): Int

    @Query("SELECT MAX(pagina) FROM simpsons_cache")
    suspend fun obtenerUltimaPagina(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(personajes: List<SimpsonsCacheEntity>)
}
