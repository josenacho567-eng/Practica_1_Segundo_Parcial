package com.example.practica_1_segundo_parcial.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica_1_segundo_parcial.data.DefaultMonsterRepository
import com.example.practica_1_segundo_parcial.data.MonsterRepository
import com.example.practica_1_segundo_parcial.data.local.SimpsonsDisneyMonsterDatabase
import com.example.practica_1_segundo_parcial.data.repository.monster.FavoritosMonsterRepository
import com.example.practica_1_segundo_parcial.modelMonster.MonsterItem
import com.example.practica_1_segundo_parcial.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FiltroTipoMonstruo(val etiqueta: String) {
    TODOS("Todos"),
    GRANDES("Grandes"),
    PEQUENOS("Pequeños")
}

/** Estado completo e inmutable de la pantalla de lista de monstruos. */
data class MonsterListUiState(
    val monstruos: List<MonsterItem> = emptyList(),
    val totalFiltrados: Int = 0,
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = false,
    val busqueda: String = "",
    val filtroTipo: FiltroTipoMonstruo = FiltroTipoMonstruo.TODOS,
    val favoritosIds: Set<Int> = emptySet()
)

private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null
)

private data class EstadoFiltros(
    val busqueda: String = "",
    val filtroTipo: FiltroTipoMonstruo = FiltroTipoMonstruo.TODOS,
    val limiteMostrado: Int = 20
)

/**
 * ViewModel de la lista de monstruos (patrón MVVM + StateFlow + caché y favoritos en Room).
 */
class MonsterListViewModel internal constructor(
    application: Application,
    private val repositorio: MonsterRepository,
    private val favoritosRepositorio: FavoritosMonsterRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repositorio = DefaultMonsterRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).monsterCacheDao()
        ),
        favoritosRepositorio = FavoritosMonsterRepository(
            SimpsonsDisneyMonsterDatabase.obtener(application).favoritoMonsterDao()
        )
    )

    private val _estadoRed = MutableStateFlow(EstadoRed())
    private val _filtros = MutableStateFlow(EstadoFiltros())

    val uiState: StateFlow<MonsterListUiState> = combine(
        repositorio.observarMonstruos(),
        _estadoRed,
        _filtros,
        favoritosRepositorio.observarIds()
    ) { listaCompleta, red, filtros, favoritosIds ->
        val filtrados = listaCompleta.filter { monstruo ->
            val coincideTipo = when (filtros.filtroTipo) {
                FiltroTipoMonstruo.TODOS -> true
                FiltroTipoMonstruo.GRANDES -> monstruo.type.equals("large", ignoreCase = true)
                FiltroTipoMonstruo.PEQUENOS -> monstruo.type.equals("small", ignoreCase = true)
            }
            val consulta = filtros.busqueda.trim()
            val coincideBusqueda = consulta.isEmpty() ||
                monstruo.name.contains(consulta, ignoreCase = true) ||
                monstruo.species.contains(consulta, ignoreCase = true)
            coincideTipo && coincideBusqueda
        }
        val visibles = filtrados.take(filtros.limiteMostrado)

        MonsterListUiState(
            monstruos = visibles,
            totalFiltrados = filtrados.size,
            cargando = red.cargando,
            error = red.error,
            hayMas = visibles.size < filtrados.size,
            busqueda = filtros.busqueda,
            filtroTipo = filtros.filtroTipo,
            favoritosIds = favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonsterListUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayMonstruosGuardados()) {
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                recargar()
            }
        }
    }

    /** Descarga la lista completa desde https://mhw-db.com/monsters y la guarda en Room. */
    fun recargar() {
        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerMonstruos()) {
                is Resultado.Exito -> _estadoRed.update {
                    it.copy(cargando = false, error = null)
                }
                is Resultado.Error -> _estadoRed.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    fun cargarMas() {
        _filtros.update { it.copy(limiteMostrado = it.limiteMostrado + TAMANO_PAGINA) }
    }

    fun actualizarBusqueda(texto: String) {
        _filtros.update { it.copy(busqueda = texto, limiteMostrado = TAMANO_PAGINA) }
    }

    fun seleccionarFiltro(filtro: FiltroTipoMonstruo) {
        _filtros.update { it.copy(filtroTipo = filtro, limiteMostrado = TAMANO_PAGINA) }
    }

    fun alternarFavorito(monstruo: MonsterItem) {
        val esFavorito = monstruo.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) {
                favoritosRepositorio.quitar(monstruo.id)
            } else {
                favoritosRepositorio.agregar(monstruo)
            }
        }
    }

    private companion object {
        const val TAMANO_PAGINA = 20
    }
}
