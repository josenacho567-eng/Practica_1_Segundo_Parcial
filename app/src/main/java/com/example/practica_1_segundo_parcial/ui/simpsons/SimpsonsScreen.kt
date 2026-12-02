package com.example.practica_1_segundo_parcial.ui.simpsons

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import com.example.practica_1_segundo_parcial.ui.components.SimpsonsCard
import com.example.practica_1_segundo_parcial.ui.theme.Practica_1_Segundo_ParcialTheme

private val ColorFavoritoDetalle = Color(0xFFE53935)

@Composable
fun SimpsonsScreen(
    onVerFavoritos: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SimpsonsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SimpsonsScreen(
        uiState = uiState,
        onCargarMas = viewModel::cargarMas,
        onSelectCharacter = viewModel::seleccionarPersonaje,
        onDismissDetail = viewModel::cerrarDetalle,
        onFavoritoClick = viewModel::alternarFavorito,
        onFavoritoDetalleClick = viewModel::alternarFavoritoSeleccionado,
        onVerFavoritos = onVerFavoritos,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpsonsScreen(
    uiState: SimpsonsUiState,
    onCargarMas: () -> Unit,
    onSelectCharacter: (SimpsonsResumen) -> Unit,
    onDismissDetail: () -> Unit,
    onFavoritoClick: (SimpsonsResumen) -> Unit,
    onFavoritoDetalleClick: () -> Unit,
    onVerFavoritos: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Los Simpsons") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                actions = {
                    IconButton(onClick = onVerFavoritos) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Ver favoritos"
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
                uiState.resumenes.isEmpty() && uiState.cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.resumenes.isEmpty() && uiState.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
                        items(uiState.resumenes, key = { it.id }) { resumen ->
                            SimpsonsCard(
                                resumen = resumen,
                                esFavorito = resumen.id in uiState.favoritosIds,
                                onClick = { onSelectCharacter(resumen) },
                                onFavoritoClick = { onFavoritoClick(resumen) }
                            )
                        }

                        item(key = "pie_lista") {
                            SimpsonsListFooter(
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
        SimpsonsDetailDialog(
            personaje = uiState.personajeSeleccionado,
            resumen = uiState.resumenSeleccionado,
            esFavorito = uiState.esFavoritoSeleccionado,
            onFavoritoClick = onFavoritoDetalleClick,
            onDismiss = onDismissDetail
        )
    }
}

@Composable
private fun SimpsonsListFooter(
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
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onCargarMas) {
                    Text("Reintentar")
                }
            }

            hayMas -> Button(onClick = onCargarMas) {
                Text("Cargar más")
            }
        }
    }
}

@Composable
private fun SimpsonsDetailDialog(
    personaje: personajeDeLosSimpsons?,
    resumen: SimpsonsResumen?,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val titulo = personaje?.name ?: resumen?.nombre ?: return
    val imagenUrl = personaje?.imageUrl ?: resumen?.imagenUrl
    val ocupacion = personaje?.occupation ?: resumen?.ocupacion
    val estado = personaje?.status ?: resumen?.estado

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
                        tint = if (esFavorito) ColorFavoritoDetalle else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AsyncImage(
                        model = imagenUrl,
                        contentDescription = titulo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                item {
                    if (personaje != null) {
                        Text("Edad: ${personaje.age ?: "Desconocida"}")
                        Text("Fecha de Nacimiento: ${personaje.birthdate ?: "Desconocida"}")
                        Text("Género: ${personaje.gender ?: "Desconocido"}")
                    }
                    Text("Ocupación: ${ocupacion ?: "Desconocida"}")
                    Text("Estado: ${estado ?: "Desconocido"}")
                }
                personaje?.phrases?.takeIf { it.isNotEmpty() }?.let { phrases ->
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Frases célebres:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(phrases) { phrase ->
                        Text(
                            "• \"$phrase\"",
                            style = MaterialTheme.typography.bodySmall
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

private val sampleSimpsonsResumenes = listOf(
    SimpsonsResumen(
        id = 1,
        nombre = "Homer Simpson",
        ocupacion = "Safety Inspector",
        estado = "Alive",
        imagenUrl = "https://cdn.thesimpsonsapi.com/500/character/1.webp"
    ),
    SimpsonsResumen(
        id = 2,
        nombre = "Marge Simpson",
        ocupacion = "Unemployed",
        estado = "Alive",
        imagenUrl = "https://cdn.thesimpsonsapi.com/500/character/2.webp"
    )
)

private val sampleSimpsonsUiState = SimpsonsUiState(
    resumenes = sampleSimpsonsResumenes,
    cargando = false,
    error = null,
    hayMas = true,
    favoritosIds = setOf(1)
)

@Preview(showBackground = true)
@Composable
fun SimpsonsScreenPreview() {
    Practica_1_Segundo_ParcialTheme {
        SimpsonsScreen(
            uiState = sampleSimpsonsUiState,
            onCargarMas = {},
            onSelectCharacter = {},
            onDismissDetail = {},
            onFavoritoClick = {},
            onFavoritoDetalleClick = {},
            onVerFavoritos = {}
        )
    }
}
