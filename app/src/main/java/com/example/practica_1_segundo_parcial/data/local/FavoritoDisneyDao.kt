package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface FavoritoDisneyDao {
    @Query("SELECT * FROM favoritos_Disney ORDER BY agregadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoDisneyEntity>>
    // Solo los ids: basta para pintar el corazon relleno o vacio.
    @Query("SELECT id FROM favoritos_Disney")
    fun observarIdsFavoritos(): Flow<List<Int>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoDisneyEntity)
    @Query("DELETE FROM favoritos_Disney WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}

