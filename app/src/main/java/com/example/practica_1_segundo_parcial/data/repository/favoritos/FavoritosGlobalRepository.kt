package com.example.practica_1_segundo_parcial.data.repository.favoritos

import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.repository.disney.FavoritosDisneyRepository
import com.example.practica_1_segundo_parcial.data.repository.monster.FavoritosMonsterRepository
import com.example.practica_1_segundo_parcial.data.repository.simpsons.FavoritosSimpsonsRepository
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/**
 * Repositorio global que agrega múltiples [FuenteFavoritos] (una por API).
 * Para soportar una nueva API solo basta implementar [FuenteFavoritos] y registrarla aquí.
 */
class FavoritosGlobalRepository(
    private val fuentes: List<FuenteFavoritos>
) {
    private val fuentesPorOrigen: Map<OrigenFavorito, FuenteFavoritos> =
        fuentes.associateBy { it.origen }

    fun observarTodos(): Flow<List<FavoritoItem>> {
        if (fuentes.isEmpty()) return flowOf(emptyList())
        return combine(fuentes.map { it.observarFavoritosGlobal() }) { listas ->
            listas.flatMap { it }
        }
    }

    suspend fun quitar(item: FavoritoItem) {
        fuentesPorOrigen[item.origen]?.quitarPorId(item.id)
    }

    companion object {
        fun crear(db: SimpsonsDisneyMonsterDatabase): FavoritosGlobalRepository =
            FavoritosGlobalRepository(
                fuentes = listOf(
                    FavoritosSimpsonsRepository(db.favoritoSimpsonsDao()),
                    FavoritosDisneyRepository(db.favoritoDisneyDao()),
                    FavoritosMonsterRepository(db.favoritoMonsterDao())
                )
            )
    }
}
