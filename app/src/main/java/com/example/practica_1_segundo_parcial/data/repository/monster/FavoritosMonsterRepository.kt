package com.example.practica_1_segundo_parcial.data.repository.monster

import com.example.practica_1_segundo_parcial.data.local.FavoritoMonsterDao
import com.example.practica_1_segundo_parcial.data.local.FavoritoMonsterEntity
import com.example.practica_1_segundo_parcial.data.mapper.aEntidad
import com.example.practica_1_segundo_parcial.modelMonster.MonsterItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosMonsterRepository(private val dao: FavoritoMonsterDao) {
    fun observarFavoritos(): Flow<List<FavoritoMonsterEntity>> =
        dao.observarFavoritos()

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(monstruo: MonsterItem) =
        dao.insertar(monstruo.aEntidad())

    suspend fun agregar(id: Int, nombre: String, imagenUrl: String? = null) =
        dao.insertar(FavoritoMonsterEntity(id = id, nombre = nombre, imagenUrl = imagenUrl))

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)
}
