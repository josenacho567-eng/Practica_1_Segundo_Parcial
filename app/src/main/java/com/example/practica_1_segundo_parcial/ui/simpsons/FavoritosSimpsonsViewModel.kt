package com.example.practica_1_segundo_parcial.ui.simpsons

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.repository.simpsons.FavoritosSimpsonsRepository
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosSimpsonsUiState(
    val favoritos: List<SimpsonsResumen> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosSimpsonsViewModel internal constructor(
    application: Application,
    private val favoritosRepositorio: FavoritosSimpsonsRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        favoritosRepositorio = FavoritosSimpsonsRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoSimpsonsDao()
        )
    )

    val uiState: StateFlow<FavoritosSimpsonsUiState> = favoritosRepositorio.observarFavoritos()
        .map { lista -> FavoritosSimpsonsUiState(favoritos = lista, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosSimpsonsUiState()
        )

    fun quitar(personaje: SimpsonsResumen) {
        viewModelScope.launch { favoritosRepositorio.quitar(personaje.id) }
    }
}
