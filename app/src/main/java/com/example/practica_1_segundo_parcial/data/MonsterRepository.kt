package com.example.practica_1_segundo_parcial.data

import com.example.practica_1_segundo_parcial.data.local.MonsterCacheDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidadCache
import com.example.practica_1_segundo_parcial.data.mapper.toDomain
import com.example.practica_1_segundo_parcial.data.remote.MonsterApiService
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.modelMonster.MonsterItem
import com.example.practica_1_segundo_parcial.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/**
 * Contrato de la capa de datos para los monstruos de Monster Hunter World (DIP).
 */
interface MonsterRepository {
    fun observarMonstruos(): Flow<List<MonsterItem>>
    suspend fun hayMonstruosGuardados(): Boolean
    suspend fun obtenerMonstruos(): Resultado<Unit>
    suspend fun obtenerMonstruo(id: Int): Resultado<MonsterItem>
}

/**
 * Implementación offline-first que coordina la API remota con la caché en Room.
 */
class DefaultMonsterRepository(
    private val cacheDao: MonsterCacheDao,
    private val api: MonsterApiService = RetrofitClient.monsterApi
) : MonsterRepository {

    override fun observarMonstruos(): Flow<List<MonsterItem>> =
        cacheDao.observarTodos().map { filas -> filas.map { it.toDomain() } }

    override suspend fun hayMonstruosGuardados(): Boolean =
        cacheDao.contar() > 0

    override suspend fun obtenerMonstruos(): Resultado<Unit> = llamarApi {
        val nuevos = api.obtenerMonstruos()
            .map { it.toDomain().aEntidadCache() }
        cacheDao.reemplazarTodos(nuevos)
    }

    override suspend fun obtenerMonstruo(id: Int): Resultado<MonsterItem> {
        val guardado = cacheDao.buscarPorId(id)
        if (guardado != null) {
            return Resultado.Exito(guardado.toDomain())
        }
        return llamarApi {
            val monstruo = api.obtenerMonstruo(id).toDomain()
            cacheDao.insertarTodos(listOf(monstruo.aEntidadCache()))
            monstruo
        }
    }

    private suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> =
        try {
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
