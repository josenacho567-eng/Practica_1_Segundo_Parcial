package com.example.practica_1_segundo_parcial.ui.simpsons

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.data.repository.simpsons.FavoritosSimpsonsRepository
import com.example.practica_1_segundo_parcial.data.repository.simpsons.SimpsonsRepository
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SimpsonsState {
    data object Loading : SimpsonsState

    data class Content(
        val page: Int,
        val totalPages: Int,
        val hasPreviousPage: Boolean,
        val hasNextPage: Boolean,
        val resumenes: List<SimpsonsResumen>,
        val personajeSeleccionado: personajeDeLosSimpsons? = null,
        val favoritosIds: Set<Int> = emptySet()
    ) : SimpsonsState {
        val esFavoritoSeleccionado: Boolean
            get() = personajeSeleccionado?.id?.let { it in favoritosIds } == true
    }

    data class Error(val page: Int) : SimpsonsState
}

class SimpsonsViewModel internal constructor(
    application: Application,
    private val repository: SimpsonsRepository,
    private val favoritosRepositorio: FavoritosSimpsonsRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = SimpsonsRepository.instance,
        favoritosRepositorio = FavoritosSimpsonsRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoSimpsonsDao()
        )
    )

    private val _estadoApi = MutableStateFlow<SimpsonsState>(SimpsonsState.Loading)

    val state: StateFlow<SimpsonsState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        when (estadoApi) {
            is SimpsonsState.Content -> estadoApi.copy(favoritosIds = ids)
            SimpsonsState.Loading,
            is SimpsonsState.Error -> estadoApi
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SimpsonsState.Loading
    )

    private var personajesPorId: Map<Int, personajeDeLosSimpsons> = emptyMap()
    private var loadJob: Job? = null

    init {
        load(1)
    }

    fun load(page: Int) {
        loadJob?.cancel()
        _estadoApi.value = SimpsonsState.Loading
        loadJob = viewModelScope.launch {
            _estadoApi.value = try {
                val response = repository.getCharacters(page)
                personajesPorId = response.results.associateBy { it.id }
                SimpsonsState.Content(
                    page = page,
                    totalPages = response.pages,
                    hasPreviousPage = page > 1 && response.prev != null,
                    hasNextPage = page < response.pages && response.next != null,
                    resumenes = response.results.map { it.aResumen() }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SimpsonsState.Error(page)
            }
        }
    }

    fun seleccionarPersonaje(id: Int) {
        val personaje = personajesPorId[id] ?: return
        _estadoApi.update { current ->
            if (current is SimpsonsState.Content) {
                current.copy(personajeSeleccionado = personaje)
            } else {
                current
            }
        }
    }

    fun cerrarDetalle() {
        _estadoApi.update { current ->
            if (current is SimpsonsState.Content) {
                current.copy(personajeSeleccionado = null)
            } else {
                current
            }
        }
    }

    fun alternarFavorito(personaje: SimpsonsResumen) {
        val current = state.value as? SimpsonsState.Content ?: return
        val esFavorito = personaje.id in current.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(personaje.id)
            else favoritosRepositorio.agregar(personaje)
        }
    }

    fun alternarFavoritoSeleccionado() {
        val current = state.value as? SimpsonsState.Content ?: return
        val seleccionado = current.personajeSeleccionado ?: return
        val esFavorito = seleccionado.id in current.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(seleccionado.id)
            else favoritosRepositorio.agregar(seleccionado.aResumen())
        }
    }
}
