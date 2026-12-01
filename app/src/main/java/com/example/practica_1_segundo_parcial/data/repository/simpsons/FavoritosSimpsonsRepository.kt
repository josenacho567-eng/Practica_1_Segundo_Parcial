package com.example.practica_1_segundo_parcial.data.repository.simpsons

import com.example.practica_1_segundo_parcial.data.local.FavoritoSimpsonsDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidad
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosSimpsonsRepository(private val dao: FavoritoSimpsonsDao) {
    fun observarFavoritos(): Flow<List<SimpsonsResumen>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(personaje: SimpsonsResumen) =
        dao.insertar(personaje.aEntidad())

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)
}
