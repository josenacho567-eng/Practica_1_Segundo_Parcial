package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simpsons_cache")
data class SimpsonsCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val ocupacion: String?,
    val estado: String?,
    val imagenUrl: String?,
    val pagina: Int
)
