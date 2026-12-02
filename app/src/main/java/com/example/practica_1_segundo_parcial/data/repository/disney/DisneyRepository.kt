package com.example.practica_1_segundo_parcial.data.repository.disney

import com.example.practica_1_segundo_parcial.data.local.DisneyCacheDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidadCache
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.mapper.toDomain
import com.example.practica_1_segundo_parcial.data.remote.DisneyApiService
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.model.Data
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import com.example.practica_1_segundo_parcial.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

interface DisneyRepository {
    val detallesEnMemoria: StateFlow<Map<Int, Data>>
    fun observarPersonajes(): Flow<List<DisneyResumen>>
    suspend fun hayPersonajesGuardados(): Boolean
    suspend fun cargarSiguientePagina(tamanoPagina: Int): Resultado<Boolean>
}

class DefaultDisneyRepository(
    private val cacheDao: DisneyCacheDao,
    private val api: DisneyApiService = RetrofitClient.disneyApi
) : DisneyRepository {

    private val _detallesEnMemoria = MutableStateFlow<Map<Int, Data>>(emptyMap())
    override val detallesEnMemoria: StateFlow<Map<Int, Data>> = _detallesEnMemoria.asStateFlow()

    override fun observarPersonajes(): Flow<List<DisneyResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    override suspend fun hayPersonajesGuardados(): Boolean =
        cacheDao.contar() > 0

    override suspend fun cargarSiguientePagina(tamanoPagina: Int): Resultado<Boolean> = llamarApi {
        val guardados = cacheDao.contar()
        val pagina = ((guardados + tamanoPagina - 1) / tamanoPagina) + 1
        val respuesta = api.characters(pagina).toDomain()
        val nuevos = respuesta.data
        _detallesEnMemoria.update { actual ->
            actual + nuevos.associateBy { it._id }
        }
        cacheDao.insertarTodos(nuevos.map { it.aResumen().aEntidadCache() })
        respuesta.info.nextPage != null && nuevos.isNotEmpty()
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
