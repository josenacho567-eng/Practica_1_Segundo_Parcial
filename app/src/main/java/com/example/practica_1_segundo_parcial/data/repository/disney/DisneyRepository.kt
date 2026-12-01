package com.example.practica_1_segundo_parcial.data.repository.disney

import com.example.practica_1_segundo_parcial.data.local.DisneyCacheDao
import com.example.practica_1_segundo_parcial.data.mapper.aEntidadCache
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.mapper.toDomain
import com.example.practica_1_segundo_parcial.data.remote.DisneyApiService
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.model.Data
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import com.example.practica_1_segundo_parcial.model.disneyCharacter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.collections.plus

sealed interface ResultadoCarga {
    data class Exito(val hayMas: Boolean) : ResultadoCarga
    data class Error(val mensaje: String) : ResultadoCarga
}

class DisneyRepository(
    private val cacheDao: DisneyCacheDao,
    private val api: DisneyApiService = RetrofitClient.disneyApi
) {
    private val _detallesEnMemoria = MutableStateFlow<Map<Int, Data>>(emptyMap())
    val detallesEnMemoria: StateFlow<Map<Int, Data>> = _detallesEnMemoria.asStateFlow()

    // La lista que ve el usuario: lo que haya guardado en Room, con o sin internet.
    fun observarPersonajes(): Flow<List<DisneyResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayPersonajesGuardados(): Boolean = cacheDao.contar() > 0

    // Pide la pagina que sigue a la API y la GUARDA en Room. No devuelve la lista:
    // Room la emite sola.
    suspend fun cargarSiguientePagina(tamanoPagina: Int): ResultadoCarga = try {
        val guardados = cacheDao.contar()
        val pagina = ((guardados + tamanoPagina - 1) / tamanoPagina) + 1
        val respuesta = api.characters(pagina).toDomain()
        val nuevos = respuesta.data
        _detallesEnMemoria.update { actual ->
            actual + nuevos.associateBy { it._id }
        }
        cacheDao.insertarTodos(nuevos.map { it.aResumen().aEntidadCache() })
        ResultadoCarga.Exito(hayMas = respuesta.info.nextPage != null && nuevos.isNotEmpty())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultadoCarga.Error(e.localizedMessage ?: "No se pudo cargar el catálogo.")
    }
}
