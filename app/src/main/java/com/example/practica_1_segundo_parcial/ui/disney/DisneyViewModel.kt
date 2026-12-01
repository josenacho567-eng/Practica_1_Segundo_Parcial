package com.example.practica_1_segundo_parcial.ui.disney

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.repository.disney.DisneyRepository
import com.example.practica_1_segundo_parcial.data.repository.disney.FavoritoDisneyRepository
import com.example.practica_1_segundo_parcial.model.Data
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true
)

data class DisneyUiState(
    val personajes: List<DisneyResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet(),
    val detallesPorId: Map<Int, Data> = emptyMap()
)

class DisneyViewModel(application: Application) : AndroidViewModel(application) {
    private val baseDeDatos = SimpsonsDisneyMonsterDatabase.obtener(application)
    private val repositorio = DisneyRepository(baseDeDatos.disneyCacheDao())
    private val favoritosRepositorio = FavoritoDisneyRepository(baseDeDatos.favoritoDisneyDao())

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<DisneyUiState> = combine(
        repositorio.observarPersonajes(),
        _estadoRed,
        favoritosRepositorio.observarIds(),
        repositorio.detallesEnMemoria
    ) { personajes, red, favoritosIds, detalles ->
        DisneyUiState(
            personajes = personajes,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds,
            detallesPorId = detalles
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DisneyUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayPersonajesGuardados()) {
                // Ya hay datos en Room: se muestran al instante y NO se llama a la API.
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                // Primera vez (cache vacia): hay que descargar la primera pagina.
                pedirSiguientePagina()
            }
        }
    }

    fun cargarMas() {
        val red = _estadoRed.value
        if (red.cargando || !red.hayMas) return
        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    private suspend fun pedirSiguientePagina() {
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is ResultadoCarga.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.hayMas)
            }
            is ResultadoCarga.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    fun alternarFavorito(personaje: DisneyResumen) {
        val esFavorito = personaje.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) {
                favoritosRepositorio.quitar(personaje.id)
            } else {
                favoritosRepositorio.agregar(personaje)
            }
        }
    }

    private companion object {
        const val TAMANO_PAGINA = 50
    }
}
