package com.example.practica_1_segundo_parcial.ui.disney

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.repository.disney.DefaultDisneyRepository
import com.example.practica_1_segundo_parcial.data.repository.disney.DisneyRepository
import com.example.practica_1_segundo_parcial.data.repository.disney.FavoritosDisneyRepository
import com.example.practica_1_segundo_parcial.model.Data
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import com.example.practica_1_segundo_parcial.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class EstadoRedDisney(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true,
    val resumenSeleccionado: DisneyResumen? = null
)

data class DisneyUiState(
    val personajes: List<DisneyResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet(),
    val personajeSeleccionado: Data? = null,
    val resumenSeleccionado: DisneyResumen? = null
) {
    val idSeleccionado: Int?
        get() = personajeSeleccionado?._id ?: resumenSeleccionado?.id

    val esFavoritoSeleccionado: Boolean
        get() = idSeleccionado?.let { it in favoritosIds } == true
}

class DisneyViewModel internal constructor(
    application: Application,
    private val repositorio: DisneyRepository,
    private val favoritosRepositorio: FavoritosDisneyRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repositorio = DefaultDisneyRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).disneyCacheDao()
        ),
        favoritosRepositorio = FavoritosDisneyRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoDisneyDao()
        )
    )

    private val _estadoRed = MutableStateFlow(EstadoRedDisney())

    val uiState: StateFlow<DisneyUiState> = combine(
        repositorio.observarPersonajes(),
        _estadoRed,
        favoritosRepositorio.observarIds(),
        repositorio.detallesEnMemoria
    ) { personajes, red, favoritosIds, detalles ->
        val resumenSel = red.resumenSeleccionado
        DisneyUiState(
            personajes = personajes,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds,
            personajeSeleccionado = resumenSel?.let { detalles[it.id] },
            resumenSeleccionado = resumenSel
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
                // Primera vez (caché vacía): hay que descargar la primera página.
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
            is Resultado.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.datos)
            }

            is Resultado.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    fun seleccionarPersonaje(resumen: DisneyResumen) {
        _estadoRed.update { it.copy(resumenSeleccionado = resumen) }
    }

    fun cerrarDetalle() {
        _estadoRed.update { it.copy(resumenSeleccionado = null) }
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

    fun alternarFavoritoSeleccionado() {
        val estado = uiState.value
        val resumen = estado.personajeSeleccionado?.aResumen() ?: estado.resumenSeleccionado ?: return
        alternarFavorito(resumen)
    }

    private companion object {
        const val TAMANO_PAGINA = 50
    }
}
