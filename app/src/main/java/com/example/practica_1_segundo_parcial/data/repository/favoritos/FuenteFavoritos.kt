package com.example.practica_1_segundo_parcial.data.repository.favoritos

import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import kotlinx.coroutines.flow.Flow

/**
 * Contrato común para cualquier fuente de favoritos de una API.
 * Permite registrar nuevas APIs en [FavoritosGlobalRepository] sin modificar la pantalla global (OCP).
 */
interface FuenteFavoritos {
    val origen: OrigenFavorito
    fun observarFavoritosGlobal(): Flow<List<FavoritoItem>>
    suspend fun quitarPorId(id: Int)
}
