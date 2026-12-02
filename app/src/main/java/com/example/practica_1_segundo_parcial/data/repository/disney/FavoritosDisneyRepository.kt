package com.example.practica_1_segundo_parcial.data.repository.disney

import com.example.practica_1_segundo_parcial.data.local.FavoritoDisneyDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidad
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosDisneyRepository(private val dao: FavoritoDisneyDao) {
    fun observarFavoritos(): Flow<List<DisneyResumen>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(personaje: DisneyResumen) =
        dao.insertar(personaje.aEntidad())

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)
}
