package com.example.practica_1_segundo_parcial.ui.simpsons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica_1_segundo_parcial.model.SimpsonsResumen
import com.example.practica_1_segundo_parcial.model.personajeDeLosSimpsons
import com.example.practica_1_segundo_parcial.ui.components.SimpsonsCard
import com.example.practica_1_segundo_parcial.ui.theme.Practica_1_Segundo_ParcialTheme

@Composable
fun SimpsonsScreen(
    modifier: Modifier = Modifier,
    viewModel: SimpsonsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SimpsonsScreen(
        state = state,
        onLoadPage = viewModel::load,
        onSelectCharacter = viewModel::seleccionarPersonaje,
        onDismissDetail = viewModel::cerrarDetalle,
        modifier = modifier
    )
}

@Composable
fun SimpsonsScreen(
    state: SimpsonsState,
    onLoadPage: (Int) -> Unit,
    onSelectCharacter: (Int) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Personajes de Los Simpsons",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (val current = state) {
            SimpsonsState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is SimpsonsState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error al cargar los personajes.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { onLoadPage(current.page) }) {
                        Text("Reintentar")
                    }
                }
            }

            is SimpsonsState.Content -> {
                val resumenes = current.resumenes
                if (resumenes.isEmpty()) {
                    Text("No se encontraron personajes en esta página.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(resumenes, key = { it.id }) { resumen ->
                        SimpsonsCard(
                            resumen = resumen,
                            onClick = { onSelectCharacter(resumen.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                SimpsonsPaginationBar(
                    page = current.page,
                    totalPages = current.totalPages,
                    hasPreviousPage = current.hasPreviousPage,
                    hasNextPage = current.hasNextPage,
                    onPrevious = { onLoadPage(current.page - 1) },
                    onNext = { onLoadPage(current.page + 1) }
                )

                current.personajeSeleccionado?.let { personaje ->
                    SimpsonsDetailDialog(
                        personaje = personaje,
                        onDismiss = onDismissDetail
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpsonsPaginationBar(
    page: Int,
    totalPages: Int,
    hasPreviousPage: Boolean,
    hasNextPage: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onPrevious,
            enabled = hasPreviousPage
        ) {
            Text("Anterior")
        }

        Text("$page / $totalPages")

        TextButton(
            onClick = onNext,
            enabled = hasNextPage
        ) {
            Text("Siguiente")
        }
    }
}

@Composable
private fun SimpsonsDetailDialog(
    personaje: personajeDeLosSimpsons,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(personaje.name) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AsyncImage(
                        model = personaje.imageUrl,
                        contentDescription = personaje.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                item {
                    Text("Edad: ${personaje.age ?: "Desconocida"}")
                    Text("Fecha de Nacimiento: ${personaje.birthdate ?: "Desconocida"}")
                    Text("Género: ${personaje.gender ?: "Desconocido"}")
                    Text("Ocupación: ${personaje.occupation ?: "Desconocida"}")
                    Text("Estado: ${personaje.status ?: "Desconocido"}")
                }
                personaje.phrases.takeIf { it.isNotEmpty() }?.let { phrases ->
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

private val sampleSimpsonsState = SimpsonsState.Content(
    page = 1,
    totalPages = 60,
    hasPreviousPage = false,
    hasNextPage = true,
    resumenes = sampleSimpsonsResumenes
)

@Preview(showBackground = true)
@Composable
fun SimpsonsScreenPreview() {
    Practica_1_Segundo_ParcialTheme {
        SimpsonsScreen(
            state = sampleSimpsonsState,
            onLoadPage = {},
            onSelectCharacter = {},
            onDismissDetail = {}
        )
    }
}
