package com.example.practica_1_segundo_parcial.data.repository.monster

import com.example.practica_1_segundo_parcial.data.local.FavoritoMonsterDao
import com.example.practica_1_segundo_parcial.data.local.FavoritoMonsterEntity
import com.example.practica_1_segundo_parcial.data.mapper.aFavoritoItem
import com.example.practica_1_segundo_parcial.data.repository.favoritos.FuenteFavoritos
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosMonsterRepository(private val dao: FavoritoMonsterDao) : FuenteFavoritos {
    override val origen: OrigenFavorito = OrigenFavorito.MONSTER_HUNTER

    override fun observarFavoritosGlobal(): Flow<List<FavoritoItem>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aFavoritoItem() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(id: Int, nombre: String, imagenUrl: String? = null) =
        dao.insertar(FavoritoMonsterEntity(id = id, nombre = nombre, imagenUrl = imagenUrl))

    suspend fun quitar(id: Int) =
        dao.eliminarPorId(id)

    override suspend fun quitarPorId(id: Int) = quitar(id)
}
