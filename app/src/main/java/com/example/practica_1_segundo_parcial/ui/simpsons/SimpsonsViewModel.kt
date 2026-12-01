package com.example.practica_1_segundo_parcial.ui.simpsons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.repository.simpsons.SimpsonsRepository
import com.example.practica_1_segundo_parcial.data.mapper.aResumen
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SimpsonsState {
    data object Loading : SimpsonsState
    data class Content(
        val page: Int,
        val totalPages: Int,
        val hasPreviousPage: Boolean,
        val hasNextPage: Boolean,
        val resumenes: List<SimpsonsResumen>,
        val personajeSeleccionado: personajeDeLosSimpsons? = null
    ) : SimpsonsState
    data class Error(val page: Int) : SimpsonsState
}

class SimpsonsViewModel(
    private val repository: SimpsonsRepository = SimpsonsRepository.instance
) : ViewModel() {
    private val mutableState = MutableStateFlow<SimpsonsState>(SimpsonsState.Loading)
    val state: StateFlow<SimpsonsState> = mutableState.asStateFlow()

    private var personajesPorId: Map<Int, personajeDeLosSimpsons> = emptyMap()
    private var loadJob: Job? = null

    init {
        load(1)
    }

    fun load(page: Int) {
        loadJob?.cancel()
        mutableState.value = SimpsonsState.Loading
        loadJob = viewModelScope.launch {
            mutableState.value = try {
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
        val current = mutableState.value as? SimpsonsState.Content ?: return
        val personaje = personajesPorId[id] ?: return
        mutableState.value = current.copy(personajeSeleccionado = personaje)
    }

    fun cerrarDetalle() {
        val current = mutableState.value as? SimpsonsState.Content ?: return
        mutableState.value = current.copy(personajeSeleccionado = null)
    }
}
