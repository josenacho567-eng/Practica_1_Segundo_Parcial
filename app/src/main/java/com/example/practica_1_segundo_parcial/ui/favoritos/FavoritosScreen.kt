package com.example.practica_1_segundo_parcial.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica_1_segundo_parcial.model.FavoritoItem
import com.example.practica_1_segundo_parcial.model.OrigenFavorito
import com.example.practica_1_segundo_parcial.ui.components.FavoritoItemCard
import com.example.practica_1_segundo_parcial.ui.theme.Practica_1_Segundo_ParcialTheme

/**
 * Pantalla global de favoritos que reúne los favoritos de cualquier API registrada.
 */
@Composable
fun FavoritosScreen(
    onVolver: () -> Unit,
    onItemClick: (FavoritoItem) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: FavoritosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritosContent(
        uiState = uiState,
        onVolver = onVolver,
        onSeleccionarFiltro = viewModel::seleccionarFiltro,
        onQuitar = viewModel::quitar,
        onItemClick = onItemClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosContent(
    uiState: FavoritosUiState,
    onVolver: () -> Unit,
    onSeleccionarFiltro: (OrigenFavorito?) -> Unit,
    onQuitar: (FavoritoItem) -> Unit,
    onItemClick: (FavoritoItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var seleccionado by remember { mutableStateOf<FavoritoItem?>(null) }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Favoritos") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.filtroOrigen == null,
                        onClick = { onSeleccionarFiltro(null) },
                        label = { Text("Todos") }
                    )
                }
                items(OrigenFavorito.entries) { origen ->
                    FilterChip(
                        selected = uiState.filtroOrigen == origen,
                        onClick = { onSeleccionarFiltro(origen) },
                        label = { Text(origen.etiqueta) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                when {
                    uiState.cargando -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    uiState.favoritos.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.filtroOrigen?.let {
                                    "Aún no tienes favoritos en ${it.etiqueta}"
                                } ?: "Aún no tienes favoritos",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = uiState.favoritos,
                                key = { "${it.origen.name}_${it.id}" }
                            ) { item ->
                                FavoritoItemCard(
                                    item = item,
                                    onClick = {
                                        if (item.origen == OrigenFavorito.MONSTER_HUNTER) {
                                            onItemClick(item)
                                        } else {
                                            seleccionado = item
                                        }
                                    },
                                    onQuitarClick = { onQuitar(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    seleccionado?.let { item ->
        AlertDialog(
            onDismissRequest = { seleccionado = null },
            title = { Text(item.nombre) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.imagenUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = item.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Text("Origen: ${item.origen.etiqueta}")
                    item.subtitulo?.let { subtitulo ->
                        Text(
                            if (item.origen == OrigenFavorito.SIMPSONS) {
                                "Ocupación: $subtitulo"
                            } else {
                                subtitulo
                            }
                        )
                    }
                    item.detalleSecundario?.let { Text(it) }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onQuitar(item)
                        seleccionado = null
                    }
                ) {
                    Text("Quitar de favoritos")
                }
            },
            confirmButton = {
                TextButton(onClick = { seleccionado = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritosScreenPreview() {
    Practica_1_Segundo_ParcialTheme {
        FavoritosContent(
            uiState = FavoritosUiState(
                favoritos = listOf(
                    FavoritoItem(
                        id = 1,
                        origen = OrigenFavorito.SIMPSONS,
                        nombre = "Homer Simpson",
                        imagenUrl = "https://cdn.thesimpsonsapi.com/500/character/1.webp",
                        subtitulo = "Safety Inspector",
                        detalleSecundario = "Estado: Alive"
                    ),
                    FavoritoItem(
                        id = 112,
                        origen = OrigenFavorito.DISNEY,
                        nombre = "Mickey Mouse",
                        imagenUrl = "https://static.wikia.nocookie.net/disney/images/7/7f/Mickey_Mouse_Pose_02.png"
                    )
                ),
                filtroOrigen = null,
                cargando = false
            ),
            onVolver = {},
            onSeleccionarFiltro = {},
            onQuitar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritosVacioPreview() {
    Practica_1_Segundo_ParcialTheme {
        FavoritosContent(
            uiState = FavoritosUiState(
                favoritos = emptyList(),
                filtroOrigen = null,
                cargando = false
            ),
            onVolver = {},
            onSeleccionarFiltro = {},
            onQuitar = {}
        )
    }
}
