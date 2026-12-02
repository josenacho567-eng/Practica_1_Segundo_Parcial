package com.example.practica_1_segundo_parcial.ui.simpsons

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.repository.simpsons.DefaultSimpsonsRepository
import com.example.practica_1_segundo_parcial.data.repository.simpsons.FavoritosSimpsonsRepository
import com.example.practica_1_segundo_parcial.data.repository.simpsons.SimpsonsRepository
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import com.example.practica_1_segundo_parcial.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SimpsonsUiState(
    val resumenes: List<SimpsonsResumen> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet(),
    val personajeSeleccionado: personajeDeLosSimpsons? = null,
    val resumenSeleccionado: SimpsonsResumen? = null
) {
    val idSeleccionado: Int?
        get() = personajeSeleccionado?.id ?: resumenSeleccionado?.id

    val esFavoritoSeleccionado: Boolean
        get() = idSeleccionado?.let { it in favoritosIds } == true
}

private data class EstadoRedSimpsons(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true,
    val personajeSeleccionado: personajeDeLosSimpsons? = null,
    val resumenSeleccionado: SimpsonsResumen? = null
)

class SimpsonsViewModel internal constructor(
    application: Application,
    private val repository: SimpsonsRepository,
    private val favoritosRepositorio: FavoritosSimpsonsRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = DefaultSimpsonsRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).simpsonsCacheDao()
        ),
        favoritosRepositorio = FavoritosSimpsonsRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoSimpsonsDao()
        )
    )

    private val _estadoRed = MutableStateFlow(EstadoRedSimpsons())
    private val personajesPorId = mutableMapOf<Int, personajeDeLosSimpsons>()

    val uiState: StateFlow<SimpsonsUiState> = combine(
        repository.observarPersonajes(),
        _estadoRed,
        favoritosRepositorio.observarIds()
    ) { resumenes, red, favoritosIds ->
        SimpsonsUiState(
            resumenes = resumenes,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds,
            personajeSeleccionado = red.personajeSeleccionado,
            resumenSeleccionado = red.resumenSeleccionado
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SimpsonsUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repository.hayPersonajesGuardados()) {
                // Ya hay datos en Room: se muestran al instante y NO se llama a la API.
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                // Primera vez (caché vacía): descargar la primera página.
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
        when (val resultado = repository.cargarSiguientePagina()) {
            is Resultado.Exito -> {
                resultado.datos.personajesDetalle.forEach { detalle ->
                    personajesPorId[detalle.id] = detalle
                }
                _estadoRed.update {
                    it.copy(
                        cargando = false,
                        error = null,
                        hayMas = resultado.datos.hayMas
                    )
                }
            }

            is Resultado.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    fun seleccionarPersonaje(resumen: SimpsonsResumen) {
        _estadoRed.update {
            it.copy(
                personajeSeleccionado = personajesPorId[resumen.id],
                resumenSeleccionado = resumen
            )
        }
    }

    fun cerrarDetalle() {
        _estadoRed.update {
            it.copy(
                personajeSeleccionado = null,
                resumenSeleccionado = null
            )
        }
    }

    fun alternarFavorito(personaje: SimpsonsResumen) {
        val esFavorito = personaje.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(personaje.id)
            else favoritosRepositorio.agregar(personaje)
        }
    }

    fun alternarFavoritoSeleccionado() {
        val estado = uiState.value
        val resumen = estado.personajeSeleccionado?.aResumen() ?: estado.resumenSeleccionado ?: return
        val esFavorito = resumen.id in estado.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(resumen.id)
            else favoritosRepositorio.agregar(resumen)
        }
    }
}
