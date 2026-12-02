package com.example.practica_1_segundo_parcial.model

enum class OrigenFavorito(val etiqueta: String) {
    DISNEY("Disney"),
    SIMPSONS("Los Simpsons"),
    MONSTER_HUNTER("Monster Hunter")
}

/**
 * Representación genérica de cualquier elemento favorito, independiente de la API de origen.
 */
data class FavoritoItem(
    val id: Int,
    val origen: OrigenFavorito,
    val nombre: String,
    val imagenUrl: String?,
    val subtitulo: String? = null,
    val detalleSecundario: String? = null
)
