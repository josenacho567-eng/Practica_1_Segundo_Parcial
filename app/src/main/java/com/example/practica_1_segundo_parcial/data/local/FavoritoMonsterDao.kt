package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoMonsterDao {
    @Query("SELECT * FROM favoritos_Monster ORDER BY agregadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoMonsterEntity>>
    // Solo los ids: basta para pintar el corazon relleno o vacio.
    @Query("SELECT id FROM favoritos_Monster")
    fun observarIdsFavoritos(): Flow<List<Int>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoMonsterEntity)
    @Query("DELETE FROM favoritos_Monster WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}