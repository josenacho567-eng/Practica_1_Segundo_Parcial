package com.example.practica_1_segundo_parcial.data.local
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "monster_cache")
data class MonsterCacheEntity(@PrimaryKey val id: Int, val json: String)
