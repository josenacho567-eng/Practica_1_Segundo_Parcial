package com.example.practica_1_segundo_parcial.data.repository.simpsons

import com.example.practica_1_segundo_parcial.data.local.FavoritoSimpsonsDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidad
import com.example.practica_1_segundo_parcial.data.mapper.aFavoritoItem
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.repository.favoritos.FuenteFavoritos
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosSimpsonsRepository(private val dao: FavoritoSimpsonsDao) : FuenteFavoritos {
    override val origen: OrigenFavorito = OrigenFavorito.SIMPSONS

    fun observarFavoritos(): Flow<List<SimpsonsResumen>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    override fun observarFavoritosGlobal(): Flow<List<FavoritoItem>> =
        observarFavoritos().map { lista -> lista.map { it.aFavoritoItem() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(personaje: SimpsonsResumen) =
        dao.insertar(personaje.aEntidad())

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)

    override suspend fun quitarPorId(id: Int) = quitar(id)
}
