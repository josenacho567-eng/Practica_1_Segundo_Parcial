package com.example.practica_1_segundo_parcial.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [MonsterCacheEntity::class], version = 1, exportSchema = false)
abstract class MonsterDatabase : RoomDatabase() {
    abstract fun monsterCacheDao(): MonsterCacheDao
    companion object {
        @Volatile private var instancia: MonsterDatabase? = null
        fun obtener(context: Context): MonsterDatabase = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, MonsterDatabase::class.java, "monster_cache.db")
                .build().also { instancia = it }
        }
    }
}
