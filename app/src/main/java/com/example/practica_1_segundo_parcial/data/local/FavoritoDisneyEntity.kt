package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoritos_Disney")
data class FavoritoDisneyEntity(
// El id del Personaje ya es unico en la API: lo usamos como clave primaria.
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String?,
// Momento en que se marco como favorito; sirve para ordenar.
    val agregadoEn: Long = System.currentTimeMillis()
)
