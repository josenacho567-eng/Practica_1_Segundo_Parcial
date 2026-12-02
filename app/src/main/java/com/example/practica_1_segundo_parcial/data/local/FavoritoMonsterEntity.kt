package com.example.practica_1_segundo_parcial.data.local
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoritos_Monster")
data class FavoritoMonsterEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String?,
    val agregadoEn: Long = System.currentTimeMillis()
)


