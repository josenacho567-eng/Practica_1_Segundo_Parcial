package com.example.practica_1_segundo_parcial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disneylist_cache")
data class DisneyCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String?
)