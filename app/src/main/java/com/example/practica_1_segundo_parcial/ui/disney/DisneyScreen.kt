package com.example.practica_1_segundo_parcial.ui.disney

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica_1_segundo_parcial.model.Data
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import com.example.practica_1_segundo_parcial.ui.components.DisneyCard
import com.example.practica_1_segundo_parcial.ui.theme.Practica_1_Segundo_ParcialTheme

private val ColorFavoritoDetalleDisney = Color(0xFFE53935)

@Composable
fun DisneyScreen(
    onVerFavoritos: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DisneyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisneyScreen(
        uiState = uiState,
        onCargarMas = viewModel::cargarMas,
        onSelectCharacter = viewModel::seleccionarPersonaje,
        onDismissDetail = viewModel::cerrarDetalle,
        onToggleFavorite = viewModel::alternarFavorito,
        onToggleSelectedFavorite = viewModel::alternarFavoritoSeleccionado,
        onVerFavoritos = onVerFavoritos,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisneyScreen(
    uiState: DisneyUiState,
    onCargarMas: () -> Unit,
    onSelectCharacter: (DisneyResumen) -> Unit,
    onDismissDetail: () -> Unit,
    onToggleFavorite: (DisneyResumen) -> Unit,
    onToggleSelectedFavorite: () -> Unit,
    onVerFavoritos: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Disney") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                actions = {
                    IconButton(onClick = onVerFavoritos) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Ver favoritos de Disney"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingInterno ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(horizontal = 16.dp)
        ) {
            when {
                uiState.cargando && uiState.personajes.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.error != null && uiState.personajes.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onCargarMas) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.personajes, key = { it.id }) { personaje ->
                            DisneyCard(
                                resumen = personaje,
                                esFavorito = personaje.id in uiState.favoritosIds,
                                onClick = { onSelectCharacter(personaje) },
                                onFavoritoClick = { onToggleFavorite(personaje) }
                            )
                        }

                        item(key = "pie_disney") {
                            DisneyListFooter(
                                cargando = uiState.cargando,
                                error = uiState.error,
                                hayMas = uiState.hayMas,
                                onCargarMas = onCargarMas
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.personajeSeleccionado != null || uiState.resumenSeleccionado != null) {
        DisneyDetailDialog(
            detalle = uiState.personajeSeleccionado,
            resumen = uiState.resumenSeleccionado,
            esFavorito = uiState.esFavoritoSeleccionado,
            onFavoritoClick = onToggleSelectedFavorite,
            onDismiss = onDismissDetail
        )
    }
}

@Composable
private fun DisneyListFooter(
    cargando: Boolean,
    error: String?,
    hayMas: Boolean,
    onCargarMas: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            cargando -> CircularProgressIndicator()

            error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onCargarMas) {
                    Text("Reintentar")
                }
            }

            hayMas -> OutlinedButton(onClick = onCargarMas) {
                Text("Cargar más")
            }
        }
    }
}

@Composable
private fun DisneyDetailDialog(
    detalle: Data?,
    resumen: DisneyResumen?,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val titulo = detalle?.name ?: resumen?.nombre ?: return
    val imagenUrl = detalle?.imageUrl ?: resumen?.imagenUrl

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titulo,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onFavoritoClick) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = if (esFavorito) ColorFavoritoDetalleDisney else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    AsyncImage(
                        model = imagenUrl,
                        contentDescription = titulo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                if (detalle != null) {
                    val groups = listOf(
                        "Películas" to detalle.films,
                        "Series" to detalle.tvShows,
                        "Cortos" to detalle.shortFilms,
                        "Videojuegos" to detalle.videoGames,
                        "Atracciones" to detalle.parkAttractions,
                        "Aliados" to detalle.allies,
                        "Enemigos" to detalle.enemies
                    )
                    groups.filter { it.second.isNotEmpty() }.forEach { (title, values) ->
                        item { Text(title, style = MaterialTheme.typography.titleMedium) }
                        items(values) { Text(it) }
                    }
                } else {
                    item {
                        Text(
                            text = "Mostrando resumen guardado sin conexión.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

private val sampleDisneyList = listOf(
    DisneyResumen(
        id = 112,
        nombre = "Mickey Mouse",
        imagenUrl = "https://static.wikia.nocookie.net/disney/images/7/7f/Mickey_Mouse_Pose_02.png"
    ),
    DisneyResumen(
        id = 113,
        nombre = "Donald Duck",
        imagenUrl = "https://static.wikia.nocookie.net/disney/images/6/6b/Donald_Duck_pose.png"
    )
)

@Preview(showBackground = true)
@Composable
fun DisneyScreenPreview() {
    Practica_1_Segundo_ParcialTheme {
        DisneyScreen(
            uiState = DisneyUiState(
                personajes = sampleDisneyList,
                favoritosIds = setOf(112)
            ),
            onCargarMas = {},
            onSelectCharacter = {},
            onDismissDetail = {},
            onToggleFavorite = {},
            onToggleSelectedFavorite = {},
            onVerFavoritos = {}
        )
    }
}
