package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoritos_simpsons")
data class FavoritoSimpsonsEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String?,
    val agregadoEn: Long = System.currentTimeMillis()
)