package com.example.practica_1_segundo_parcial.data.local
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
@Dao
interface MonsterCacheDao {
    @Query("SELECT * FROM monster_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<MonsterCacheEntity>>
    @Query("SELECT * FROM monster_cache WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): MonsterCacheEntity?
    @Query("SELECT COUNT(*) FROM monster_cache")
    suspend fun contar(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(monstruos: List<MonsterCacheEntity>)
    @Query("DELETE FROM monster_cache")
    suspend fun borrarTodos()
    @Transaction
    suspend fun reemplazarTodos(monstruos: List<MonsterCacheEntity>) {
        borrarTodos()
        insertarTodos(monstruos)
    }
}
