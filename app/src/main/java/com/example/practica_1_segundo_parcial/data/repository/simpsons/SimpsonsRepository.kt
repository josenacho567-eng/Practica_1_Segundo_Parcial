package com.example.practica_1_segundo_parcial.data.repository.simpsons

import com.example.practica_1_segundo_parcial.data.local.SimpsonsCacheDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidadCache
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.mapper.toDomain
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.data.remote.SimpsonsApiService
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import com.example.practica_1_segundo_parcial.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

data class PaginaSimpsonsCargada(
    val pagina: Int,
    val hayMas: Boolean,
    val personajesDetalle: List<personajeDeLosSimpsons>
)

interface SimpsonsRepository {
    fun observarPersonajes(): Flow<List<SimpsonsResumen>>
    suspend fun hayPersonajesGuardados(): Boolean
    suspend fun cargarSiguientePagina(): Resultado<PaginaSimpsonsCargada>
}

class DefaultSimpsonsRepository(
    private val cacheDao: SimpsonsCacheDao,
    private val api: SimpsonsApiService = RetrofitClient.simpsonsApi
) : SimpsonsRepository {

    override fun observarPersonajes(): Flow<List<SimpsonsResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    override suspend fun hayPersonajesGuardados(): Boolean =
        cacheDao.contar() > 0

    override suspend fun cargarSiguientePagina(): Resultado<PaginaSimpsonsCargada> = llamarApi {
        val siguientePagina = (cacheDao.obtenerUltimaPagina() ?: 0) + 1
        val respuesta = api.getCharacters(siguientePagina).toDomain()
        val entidadesCache = respuesta.results.map { it.aResumen().aEntidadCache(siguientePagina) }
        cacheDao.insertarTodos(entidadesCache)
        PaginaSimpsonsCargada(
            pagina = siguientePagina,
            hayMas = siguientePagina < respuesta.pages && respuesta.next != null,
            personajesDetalle = respuesta.results
        )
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
