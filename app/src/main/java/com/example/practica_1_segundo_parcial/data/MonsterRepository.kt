package com.example.practica_1_segundo_parcial.data
import android.content.Context
import com.example.practica_1_segundo_parcial.data.local.MonsterCacheDao
import com.example.practica_1_segundo_parcial.data.local.MonsterCacheEntity
import com.example.practica_1_segundo_parcial.data.local.MonsterDatabase
import com.example.practica_1_segundo_parcial.data.remote.MonsterApiService
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.modelMonster.MonsterItem
import com.example.practica_1_segundo_parcial.util.Resultado
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class MonsterRepository(
    context: Context,
    private val api: MonsterApiService = RetrofitClient.monsterApi,
    private val cacheDao: MonsterCacheDao = MonsterDatabase.obtener(context).monsterCacheDao()
) {
    private val gson = Gson()
    fun observarMonstruos(): Flow<List<MonsterItem>> = cacheDao.observarTodos().map { rows ->
        rows.map { gson.fromJson(it.json, MonsterItem::class.java) }
    }
    suspend fun hayMonstruosGuardados(): Boolean = cacheDao.contar() > 0
    suspend fun obtenerMonstruos(): Resultado<Unit> = llamarApi {
        val nuevos = api.obtenerMonstruos().map { MonsterCacheEntity(it.id, gson.toJson(it)) }
        cacheDao.reemplazarTodos(nuevos)
    }
    suspend fun obtenerMonstruo(id: Int): Resultado<MonsterItem> {
        val guardado = cacheDao.buscarPorId(id)
        if (guardado != null) return Resultado.Exito(gson.fromJson(guardado.json, MonsterItem::class.java))
        return llamarApi {
            val monstruo = api.obtenerMonstruo(id)
            cacheDao.insertarTodos(listOf(MonsterCacheEntity(id, gson.toJson(monstruo))))
            monstruo
        }
    }
    private suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> = try {
        Resultado.Exito(llamada())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
    } catch (e: IOException) {
        Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
    } catch (e: Exception) {
        Resultado.Error("Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}")
    }
}
