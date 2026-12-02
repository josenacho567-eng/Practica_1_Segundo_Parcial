package com.example.practica_1_segundo_parcial.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoritoSimpsonsEntity::class,
        FavoritoDisneyEntity::class,
        FavoritoMonsterEntity::class,
        SimpsonsCacheEntity::class,
        DisneyCacheEntity::class,
        MonsterCacheEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class SimpsonsDisneyMonsterDatabase : RoomDatabase() {
    abstract fun favoritoSimpsonsDao(): FavoritoSimpsonsDao
    abstract fun favoritoDisneyDao(): FavoritoDisneyDao
    abstract fun favoritoMonsterDao(): FavoritoMonsterDao
    abstract fun simpsonsCacheDao(): SimpsonsCacheDao
    abstract fun disneyCacheDao(): DisneyCacheDao
    abstract fun monsterCacheDao(): MonsterCacheDao

    companion object {
        @Volatile
        private var instancia: SimpsonsDisneyMonsterDatabase? = null

        private val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `simpsons_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`ocupacion` TEXT, " +
                        "`estado` TEXT, " +
                        "`imagenUrl` TEXT, " +
                        "`pagina` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `disneylist_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`imagenUrl` TEXT, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `monster_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`json` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        fun obtener(context: Context): SimpsonsDisneyMonsterDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    SimpsonsDisneyMonsterDatabase::class.java,
                    "PersonajesSimpsonsMonsterDisney.db"
                )
                    .addMigrations(MIGRACION_4_5, MIGRACION_5_6, MIGRACION_6_7)
                    .build()
                    .also { instancia = it }
            }
    }
}
