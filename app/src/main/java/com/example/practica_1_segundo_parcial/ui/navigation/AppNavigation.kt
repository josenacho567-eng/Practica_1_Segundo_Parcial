package com.example.practica_1_segundo_parcial.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practica_1_segundo_parcial.feature.trivia.presentation.TriviaScreen
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import com.example.practica_1_segundo_parcial.ui.detail.MonsterDetailScreen
import com.example.practica_1_segundo_parcial.ui.detail.MonsterDetailViewModel
import com.example.practica_1_segundo_parcial.ui.disney.DisneyScreen
import com.example.practica_1_segundo_parcial.ui.favoritos.FavoritosScreen
import com.example.practica_1_segundo_parcial.ui.favoritos.FavoritosViewModel
import com.example.practica_1_segundo_parcial.ui.list.MonsterListScreen
import com.example.practica_1_segundo_parcial.ui.simpsons.SimpsonsScreen

private const val RUTA_PRINCIPAL = "principal"
private const val RUTA_FAVORITOS = "favoritos"
private const val RUTA_MONSTER_DETALLE = "monster_detalle"

private val TABS = listOf("Disney", "Los Simpson", "Monster Hunter", "Trivia")

/**
 * Grafo de navegación global de la aplicación:
 *  - "principal" (pestañas de personajes por API)
 *  - "favoritos?origen={origen}" (pantalla global de favoritos filtrable por API)
 *  - "monster_detalle/{monsterId}" (detalle de Monster Hunter)
 */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val screenState = rememberSaveableStateHolder()

    fun navegarAFavoritos(origen: OrigenFavorito? = null) {
        val destino = if (origen != null) {
            "$RUTA_FAVORITOS?${FavoritosViewModel.ARG_ORIGEN}=${origen.name}"
        } else {
            RUTA_FAVORITOS
        }
        navController.navigate(destino)
    }

    NavHost(
        navController = navController,
        startDestination = RUTA_PRINCIPAL,
        modifier = modifier
    ) {
        composable(RUTA_PRINCIPAL) {
            Column(modifier = Modifier.fillMaxSize()) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    TABS.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
                screenState.SaveableStateProvider(selectedTab) {
                    when (selectedTab) {
                        0 -> DisneyScreen(
                            onVerFavoritos = { navegarAFavoritos(OrigenFavorito.DISNEY) }
                        )
                        1 -> SimpsonsScreen(
                            onVerFavoritos = { navegarAFavoritos(OrigenFavorito.SIMPSONS) }
                        )
                        2 -> MonsterListScreen(
                            onMonsterClick = { id ->
                                navController.navigate("$RUTA_MONSTER_DETALLE/$id")
                            },
                            onVerFavoritos = { navegarAFavoritos(OrigenFavorito.MONSTER_HUNTER) }
                        )
                        else -> TriviaScreen()
                    }
                }
            }
        }

        composable(
            route = "$RUTA_FAVORITOS?${FavoritosViewModel.ARG_ORIGEN}={${FavoritosViewModel.ARG_ORIGEN}}",
            arguments = listOf(
                navArgument(FavoritosViewModel.ARG_ORIGEN) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            FavoritosScreen(
                onVolver = { navController.popBackStack() },
                onItemClick = { item ->
                    if (item.origen == OrigenFavorito.MONSTER_HUNTER) {
                        navController.navigate("$RUTA_MONSTER_DETALLE/${item.id}")
                    }
                }
            )
        }

        composable(
            route = "$RUTA_MONSTER_DETALLE/{${MonsterDetailViewModel.ARG_MONSTER_ID}}",
            arguments = listOf(
                navArgument(MonsterDetailViewModel.ARG_MONSTER_ID) { type = NavType.IntType }
            )
        ) {
            MonsterDetailScreen(onVolver = { navController.popBackStack() })
        }
    }
}
