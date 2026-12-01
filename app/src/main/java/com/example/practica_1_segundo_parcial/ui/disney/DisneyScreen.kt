package com.example.practica_1_segundo_parcial.ui.disney

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica_1_segundo_parcial.model.DisneyResumen
import com.example.practica_1_segundo_parcial.ui.theme.Practica_1_Segundo_ParcialTheme

@Composable
fun DisneyScreen(
    modifier: Modifier = Modifier,
    onVerFavoritos: () -> Unit = {},
    viewModel: DisneyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisneyScreen(
        uiState = uiState,
        onCargarMas = viewModel::cargarMas,
        onToggleFavorite = viewModel::alternarFavorito,
        onVerFavoritos = onVerFavoritos,
        modifier = modifier
    )
}

@Composable
fun DisneyScreen(
    uiState: DisneyUiState,
    onCargarMas: () -> Unit,
    onToggleFavorite: (DisneyResumen) -> Unit = {},
    onVerFavoritos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Personajes de Disney",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onVerFavoritos) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Ver favoritos",
                    tint = Color(0xFFE53935)
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        when {
            uiState.cargando && uiState.personajes.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.error != null && uiState.personajes.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No se pudo cargar el catálogo.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onCargarMas) {
                        Text("Reintentar")
                    }
                }
            }

            else -> {
                val personajes = uiState.personajes
                if (personajes.isEmpty()) {
                    Text("No hay personajes guardados.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(personajes, key = { it.id }) { personaje ->
                        val esFavorito = personaje.id in uiState.favoritosIds
                        Card(
                            onClick = { selectedId = personaje.id },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = personaje.imagenUrl,
                                    contentDescription = personaje.nombre,
                                    modifier = Modifier.size(80.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = personaje.nombre,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(12.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    onClick = { onToggleFavorite(personaje) }
                                ) {
                                    Icon(
                                        imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                                        tint = if (esFavorito) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                uiState.cargando -> {
                                    CircularProgressIndicator()
                                }

                                uiState.error != null -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("No se pudieron cargar más personajes.")
                                        Spacer(Modifier.height(8.dp))
                                        Button(onClick = onCargarMas) {
                                            Text("Reintentar")
                                        }
                                    }
                                }

                                uiState.hayMas -> {
                                    OutlinedButton(onClick = onCargarMas) {
                                        Text("Cargar más")
                                    }
                                }
                            }
                        }
                    }
                }

                personajes.firstOrNull { it.id == selectedId }?.let { personaje ->
                    val esFavorito = personaje.id in uiState.favoritosIds
                    val detalle = uiState.detallesPorId[personaje.id]
                    AlertDialog(
                        onDismissRequest = { selectedId = null },
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = personaje.nombre,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onToggleFavorite(personaje) }
                                ) {
                                    Icon(
                                        imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                                        tint = if (esFavorito) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        text = {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    AsyncImage(
                                        model = personaje.imagenUrl,
                                        contentDescription = personaje.nombre,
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
                                        items(values) { Text(it.toString()) }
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
                            TextButton(onClick = { selectedId = null }) {
                                Text("Cerrar")
                            }
                        }
                    )
                }
            }
        }
    }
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
            onCargarMas = {}
        )
    }
}
