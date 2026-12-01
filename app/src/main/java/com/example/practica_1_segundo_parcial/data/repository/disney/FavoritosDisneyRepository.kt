package com.example.practica_1_segundo_parcial.data.repository.disney

import com.example.practica_1_segundo_parcial.data.local.FavoritoDisneyDao
import com.example.practica_1_segundo_parcial.data.local.FavoritoDisneyEntity
import com.example.practica_1_segundo_parcial.data.mapper.aFavoritoItem
import com.example.practica_1_segundo_parcial.data.repository.favoritos.FuenteFavoritos
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosDisneyRepository(private val dao: FavoritoDisneyDao) : FuenteFavoritos {
    override val origen: OrigenFavorito = OrigenFavorito.DISNEY

    override fun observarFavoritosGlobal(): Flow<List<FavoritoItem>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aFavoritoItem() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(id: Int, nombre: String, imagenUrl: String?) =
        dao.insertar(FavoritoDisneyEntity(id = id, nombre = nombre, imagenUrl = imagenUrl))

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)

    override suspend fun quitarPorId(id: Int) = quitar(id)
}
