package com.example.practica_1_segundo_parcial.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.mapper.aFavoritoItem
import com.example.practica_1_segundo_parcial.data.repository.disney.FavoritosDisneyRepository
import com.example.practica_1_segundo_parcial.data.repository.monster.FavoritosMonsterRepository
import com.example.practica_1_segundo_parcial.data.repository.simpsons.FavoritosSimpsonsRepository
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<FavoritoItem> = emptyList(),
    val filtroOrigen: OrigenFavorito? = null,
    val cargando: Boolean = true
)

class FavoritosViewModel internal constructor(
    application: Application,
    private val simpsonsFavoritos: FavoritosSimpsonsRepository,
    private val disneyFavoritos: FavoritosDisneyRepository,
    private val monsterFavoritos: FavoritosMonsterRepository,
    origenInicial: OrigenFavorito? = null
) : AndroidViewModel(application) {

    constructor(
        application: Application,
        savedStateHandle: SavedStateHandle
    ) : this(
        application = application,
        simpsonsFavoritos = FavoritosSimpsonsRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoSimpsonsDao()
        ),
        disneyFavoritos = FavoritosDisneyRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoDisneyDao()
        ),
        monsterFavoritos = FavoritosMonsterRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoMonsterDao()
        ),
        origenInicial = savedStateHandle.get<String>(ARG_ORIGEN)
            ?.let { nombre -> OrigenFavorito.entries.firstOrNull { it.name == nombre } }
    )

    private val _filtroOrigen = MutableStateFlow(origenInicial)

    val uiState: StateFlow<FavoritosUiState> = combine(
        simpsonsFavoritos.observarFavoritos(),
        disneyFavoritos.observarFavoritos(),
        monsterFavoritos.observarFavoritos(),
        _filtroOrigen
    ) { simpsons, disney, monsters, filtro ->
        val todos = buildList {
            addAll(simpsons.map { it.aFavoritoItem() })
            addAll(disney.map { it.aFavoritoItem() })
            addAll(monsters.map { it.aFavoritoItem() })
        }
        val filtrados = if (filtro == null) todos else todos.filter { it.origen == filtro }
        FavoritosUiState(
            favoritos = filtrados,
            filtroOrigen = filtro,
            cargando = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritosUiState(filtroOrigen = origenInicial, cargando = true)
    )

    fun seleccionarFiltro(origen: OrigenFavorito?) {
        _filtroOrigen.value = origen
    }

    fun quitar(item: FavoritoItem) {
        viewModelScope.launch {
            when (item.origen) {
                OrigenFavorito.SIMPSONS -> simpsonsFavoritos.quitar(item.id)
                OrigenFavorito.DISNEY -> disneyFavoritos.quitar(item.id)
                OrigenFavorito.MONSTER_HUNTER -> monsterFavoritos.quitar(item.id)
            }
        }
    }

    companion object {
        const val ARG_ORIGEN = "origen"
    }
}
